package com.interview.prep.patterns.facade;

import org.springframework.stereotype.Component;

import com.interview.prep.patterns.abstractfactory.ServiceStyle;
import com.interview.prep.patterns.domain.Customer;
import com.interview.prep.patterns.domain.Order;
import com.interview.prep.patterns.web.CreateOrderRequest;
import com.interview.prep.patterns.web.OrderItemRequest;

/**
 * Facade: one simple entry point over the order subsystem.
 * Callers don't need DrinkFactory, ServingKitFactory, or InMemoryStore.
 */
@Component
public class CoffeeShopFacade {

	private final OrderSubsystem orders;

	public CoffeeShopFacade(OrderSubsystem orders) {
		this.orders = orders;
	}

	/** Minimal API — customer + one coffee, defaults to takeaway. */
	public Order quickOrder(Long customerId, Long coffeeId) {
		return quickOrder(customerId, coffeeId, 1, ServiceStyle.TAKEAWAY);
	}

	public Order quickOrder(Long customerId, Long coffeeId, int quantity, ServiceStyle style) {
		Customer customer = orders.findCustomer(customerId);
		Order order = orders.newOrderShell(customer);
		orders.addCatalogItem(order, orders.findCoffee(coffeeId), quantity);
		orders.applyServingKit(order, style);
		return orders.save(order);
	}

	public Order placeOrder(CreateOrderRequest request) {
		Customer customer = orders.findCustomer(request.customerId());
		Order order = orders.newOrderShell(customer);
		for (OrderItemRequest item : request.items()) {
			orders.addCatalogItem(order, orders.findCoffee(item.coffeeId()), item.quantity());
		}
		orders.applyServingKit(order, request.serviceStyle());
		return orders.save(order);
	}
}
