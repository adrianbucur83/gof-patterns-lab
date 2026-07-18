package com.interview.prep.patterns.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.interview.prep.patterns.abstractfactory.Cup;
import com.interview.prep.patterns.abstractfactory.LoyaltyPerk;
import com.interview.prep.patterns.abstractfactory.ServingKitFactory;
import com.interview.prep.patterns.abstractfactory.ServingKitFactoryProvider;
import com.interview.prep.patterns.builder.CustomDrink;
import com.interview.prep.patterns.builder.CustomDrinkBuilder;
import com.interview.prep.patterns.composite.ComboCatalog;
import com.interview.prep.patterns.composite.MenuComponent;
import com.interview.prep.patterns.decorator.DrinkDecoratorFactory;
import com.interview.prep.patterns.decorator.PricedDrink;
import com.interview.prep.patterns.domain.Coffee;
import com.interview.prep.patterns.domain.Customer;
import com.interview.prep.patterns.domain.Order;
import com.interview.prep.patterns.domain.OrderLineItem;
import com.interview.prep.patterns.domain.OrderStatus;
import com.interview.prep.patterns.factory.Drink;
import com.interview.prep.patterns.factory.DrinkFactory;
import com.interview.prep.patterns.repository.InMemoryStore;
import com.interview.prep.patterns.web.ComboOrderRequest;
import com.interview.prep.patterns.web.CreateOrderRequest;
import com.interview.prep.patterns.web.CustomDrinkOrderRequest;
import com.interview.prep.patterns.web.DecoratedDrinkOrderRequest;
import com.interview.prep.patterns.web.OrderItemRequest;

@Service
public class OrderService {

	private final InMemoryStore store;
	private final DrinkFactory drinkFactory;
	private final ServingKitFactoryProvider servingKits;
	private final ComboCatalog comboCatalog;
	private final DrinkDecoratorFactory drinkDecorators;

	public OrderService(InMemoryStore store, DrinkFactory drinkFactory, ServingKitFactoryProvider servingKits,
			ComboCatalog comboCatalog, DrinkDecoratorFactory drinkDecorators) {
		this.store = store;
		this.drinkFactory = drinkFactory;
		this.servingKits = servingKits;
		this.comboCatalog = comboCatalog;
		this.drinkDecorators = drinkDecorators;
	}

	public List<Customer> listCustomers() {
		return store.findAllCustomers();
	}

	public Customer getCustomer(Long id) {
		return store.findCustomerById(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Customer not found: " + id));
	}

	public List<Coffee> listCoffees() {
		return store.findAllCoffees();
	}

	public Coffee getCoffee(Long id) {
		return store.findCoffeeById(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Coffee not found: " + id));
	}

	public List<Order> listOrders() {
		return store.findAllOrders();
	}

	public Order getOrder(Long id) {
		return store.findOrderById(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found: " + id));
	}

	public Order placeOrder(CreateOrderRequest request) {
		Customer customer = getCustomer(request.customerId());

		Order order = new Order();
		order.setCustomerId(customer.id());
		order.setCustomerName(customer.name());
		order.setStatus(OrderStatus.NEW);
		order.setCreatedAt(LocalDateTime.now());

		BigDecimal total = BigDecimal.ZERO;
		for (OrderItemRequest itemRequest : request.items()) {
			Coffee coffee = getCoffee(itemRequest.coffeeId());
			Drink drink = drinkFactory.create(coffee);
			OrderLineItem lineItem = new OrderLineItem(
					coffee.id(), drink.name(), itemRequest.quantity(), drink.price());
			order.addItem(lineItem);
			total = total.add(lineItem.lineTotal());
		}

		ServingKitFactory kit = servingKits.get(request.serviceStyle());
		Cup cup = kit.createCup();
		LoyaltyPerk perk = kit.createLoyaltyPerk();
		order.setCup(cup.material() + (cup.hasLid() ? " + lid" : ""));
		order.setLoyaltyPerk(perk.channel() + " +" + perk.points() + " pts");

		order.setTotal(total);
		return store.saveOrder(order);
	}

	/** Build a custom drink step-by-step, then place it as a one-line order. */
	public Order placeCustomDrink(CustomDrinkOrderRequest request) {
		Customer customer = getCustomer(request.customerId());

		CustomDrinkBuilder builder = new CustomDrinkBuilder();
		if (request.size() != null) {
			builder.size(request.size());
		}
		if (request.milk() != null) {
			builder.milk(request.milk());
		}
		if (request.shots() != null) {
			builder.shots(request.shots());
		}
		if (request.syrup() != null) {
			builder.syrup(request.syrup());
		}
		CustomDrink drink = builder.build();

		Order order = new Order();
		order.setCustomerId(customer.id());
		order.setCustomerName(customer.name());
		order.setStatus(OrderStatus.NEW);
		order.setCreatedAt(LocalDateTime.now());
		order.addItem(new OrderLineItem(null, drink.name(), 1, drink.price()));
		order.setTotal(drink.price());

		ServingKitFactory kit = servingKits.get(request.serviceStyle());
		Cup cup = kit.createCup();
		LoyaltyPerk perk = kit.createLoyaltyPerk();
		order.setCup(cup.material() + (cup.hasLid() ? " + lid" : ""));
		order.setLoyaltyPerk(perk.channel() + " +" + perk.points() + " pts");

		return store.saveOrder(order);
	}

	/** Reorder: clone an existing order via Prototype ({@link Order#copyAsNew()}). */
	public Order reorder(Long orderId) {
		Order prototype = getOrder(orderId);
		return store.saveOrder(prototype.copyAsNew());
	}

	public List<ComboSummary> listCombos() {
		return List.of(comboCatalog.breakfastDeal(), comboCatalog.powerPack()).stream()
				.map(c -> new ComboSummary(c.name(), c.price()))
				.toList();
	}

	public record ComboSummary(String name, BigDecimal price) {
	}

	/** Place a combo — treated as one MenuComponent (leaf or nested tree). */
	public Order placeCombo(ComboOrderRequest request) {
		Customer customer = getCustomer(request.customerId());
		MenuComponent combo = resolveCombo(request.combo());

		Order order = new Order();
		order.setCustomerId(customer.id());
		order.setCustomerName(customer.name());
		order.setStatus(OrderStatus.NEW);
		order.setCreatedAt(LocalDateTime.now());
		order.addItem(new OrderLineItem(null, combo.name(), 1, combo.price()));
		order.setTotal(combo.price());

		ServingKitFactory kit = servingKits.get(request.serviceStyle());
		Cup cup = kit.createCup();
		LoyaltyPerk perk = kit.createLoyaltyPerk();
		order.setCup(cup.material() + (cup.hasLid() ? " + lid" : ""));
		order.setLoyaltyPerk(perk.channel() + " +" + perk.points() + " pts");

		return store.saveOrder(order);
	}

	private MenuComponent resolveCombo(String name) {
		if (name == null) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "combo is required");
		}
		return switch (name.trim().toLowerCase()) {
			case "breakfast", "breakfast deal" -> comboCatalog.breakfastDeal();
			case "power", "power pack" -> comboCatalog.powerPack();
			default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown combo: " + name);
		};
	}

	/** Wrap a plain coffee with addon decorators (shot / oat / syrup). */
	public Order placeDecoratedDrink(DecoratedDrinkOrderRequest request) {
		Customer customer = getCustomer(request.customerId());
		PricedDrink drink = drinkDecorators.wrap(request.addons());

		Order order = new Order();
		order.setCustomerId(customer.id());
		order.setCustomerName(customer.name());
		order.setStatus(OrderStatus.NEW);
		order.setCreatedAt(LocalDateTime.now());
		order.addItem(new OrderLineItem(null, drink.description(), 1, drink.cost()));
		order.setTotal(drink.cost());

		ServingKitFactory kit = servingKits.get(request.serviceStyle());
		Cup cup = kit.createCup();
		LoyaltyPerk perk = kit.createLoyaltyPerk();
		order.setCup(cup.material() + (cup.hasLid() ? " + lid" : ""));
		order.setLoyaltyPerk(perk.channel() + " +" + perk.points() + " pts");

		return store.saveOrder(order);
	}
}
