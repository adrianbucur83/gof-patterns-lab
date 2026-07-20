package com.interview.prep.patterns.facade;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.springframework.stereotype.Component;

import com.interview.prep.patterns.abstractfactory.Cup;
import com.interview.prep.patterns.abstractfactory.LoyaltyPerk;
import com.interview.prep.patterns.abstractfactory.ServiceStyle;
import com.interview.prep.patterns.abstractfactory.ServingKitFactory;
import com.interview.prep.patterns.abstractfactory.ServingKitFactoryProvider;
import com.interview.prep.patterns.chain.DiscountChain;
import com.interview.prep.patterns.domain.Coffee;
import com.interview.prep.patterns.domain.Customer;
import com.interview.prep.patterns.domain.Order;
import com.interview.prep.patterns.domain.OrderLineItem;
import com.interview.prep.patterns.domain.OrderStatus;
import com.interview.prep.patterns.factory.Drink;
import com.interview.prep.patterns.factory.DrinkFactory;
import com.interview.prep.patterns.repository.InMemoryStore;

/**
 * Subsystem: coordinates store, drink pricing, and serving kits.
 * Clients should not call this directly — use {@link CoffeeShopFacade}.
 */
@Component
class OrderSubsystem {

	private final InMemoryStore store;
	private final DrinkFactory drinkFactory;
	private final ServingKitFactoryProvider servingKits;
	private final DiscountChain discountChain;

	OrderSubsystem(InMemoryStore store, DrinkFactory drinkFactory, ServingKitFactoryProvider servingKits,
			DiscountChain discountChain) {
		this.store = store;
		this.drinkFactory = drinkFactory;
		this.servingKits = servingKits;
		this.discountChain = discountChain;
	}

	Customer findCustomer(Long id) {
		return store.findCustomerById(id)
				.orElseThrow(() -> new IllegalArgumentException("Customer not found: " + id));
	}

	Coffee findCoffee(Long id) {
		return store.findCoffeeById(id)
				.orElseThrow(() -> new IllegalArgumentException("Coffee not found: " + id));
	}

	Order newOrderShell(Customer customer) {
		Order order = new Order();
		order.setCustomerId(customer.id());
		order.setCustomerName(customer.name());
		order.setStatus(OrderStatus.NEW);
		order.setCreatedAt(LocalDateTime.now());
		return order;
	}

	void addCatalogItem(Order order, Coffee coffee, int quantity) {
		Drink drink = drinkFactory.create(coffee);
		OrderLineItem line = new OrderLineItem(coffee.id(), drink.name(), quantity, drink.price());
		order.addItem(line);
		order.setTotal(order.getTotal() == null ? line.lineTotal()
				: order.getTotal().add(line.lineTotal()));
	}

	void applyServingKit(Order order, ServiceStyle style) {
		ServingKitFactory kit = servingKits.get(style);
		Cup cup = kit.createCup();
		LoyaltyPerk perk = kit.createLoyaltyPerk();
		order.setCup(cup.material() + (cup.hasLid() ? " + lid" : ""));
		order.setLoyaltyPerk(perk.channel() + " +" + perk.points() + " pts");
	}

	Order save(Order order) {
		if (order.getTotal() == null) {
			order.setTotal(BigDecimal.ZERO);
		}
		discountChain.apply(order);
		return store.saveOrder(order);
	}
}
