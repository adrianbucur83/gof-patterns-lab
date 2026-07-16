package com.interview.prep.patterns.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.interview.prep.patterns.domain.Coffee;
import com.interview.prep.patterns.domain.Customer;
import com.interview.prep.patterns.domain.Order;
import com.interview.prep.patterns.domain.OrderLineItem;
import com.interview.prep.patterns.domain.OrderStatus;
import com.interview.prep.patterns.repository.InMemoryStore;
import com.interview.prep.patterns.web.CreateOrderRequest;
import com.interview.prep.patterns.web.OrderItemRequest;

@Service
public class OrderService {

	private final InMemoryStore store;

	public OrderService(InMemoryStore store) {
		this.store = store;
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
			BigDecimal unitPrice = calculatePrice(coffee);
			OrderLineItem lineItem = new OrderLineItem(coffee.id(), coffee.name(), itemRequest.quantity(), unitPrice);
			order.addItem(lineItem);
			total = total.add(lineItem.lineTotal());
		}

		order.setTotal(total);
		return store.saveOrder(order);
	}

	// Intentional smell: branching on drink name — Factory Method refactor target.
	BigDecimal calculatePrice(Coffee coffee) {
		BigDecimal price = coffee.basePrice();

		if ("Espresso".equalsIgnoreCase(coffee.name())) {
			price = price.add(new BigDecimal("0.50"));
		}
		else if ("Latte".equalsIgnoreCase(coffee.name())) {
			price = price.add(new BigDecimal("1.00"));
			if ("oat".equalsIgnoreCase(coffee.milk())) {
				price = price.add(new BigDecimal("2.00"));
			}
		}
		else if ("Cappuccino".equalsIgnoreCase(coffee.name())) {
			price = price.add(new BigDecimal("0.75"));
		}
		else if ("Americano".equalsIgnoreCase(coffee.name())) {
			if ("large".equalsIgnoreCase(coffee.size())) {
				price = price.add(new BigDecimal("1.50"));
			}
		}
		else if ("Mocha".equalsIgnoreCase(coffee.name())) {
			price = price.add(new BigDecimal("1.25"));
			if ("oat".equalsIgnoreCase(coffee.milk())) {
				price = price.add(new BigDecimal("2.00"));
			}
		}

		return price;
	}
}
