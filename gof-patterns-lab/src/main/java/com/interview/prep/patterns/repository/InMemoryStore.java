package com.interview.prep.patterns.repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.stereotype.Repository;

import com.interview.prep.patterns.domain.Coffee;
import com.interview.prep.patterns.domain.Customer;
import com.interview.prep.patterns.domain.Order;
import com.interview.prep.patterns.domain.OrderLineItem;
import com.interview.prep.patterns.domain.OrderStatus;

import jakarta.annotation.PostConstruct;

@Repository
public class InMemoryStore {

	private final Map<Long, Customer> customers = new ConcurrentHashMap<>();
	private final Map<Long, Coffee> coffees = new ConcurrentHashMap<>();
	private final Map<Long, Order> orders = new ConcurrentHashMap<>();
	private final AtomicLong orderIdSequence = new AtomicLong(100);

	@PostConstruct
	void seed() {
		customers.put(1L, new Customer(1L, "Ana Popescu", "ana@example.com"));
		customers.put(2L, new Customer(2L, "Mihai Ionescu", "mihai@example.com"));
		customers.put(3L, new Customer(3L, "Elena Dumitrescu", "elena@example.com"));

		coffees.put(1L, new Coffee(1L, "Espresso", "single", "none", new BigDecimal("8.00")));
		coffees.put(2L, new Coffee(2L, "Latte", "medium", "whole", new BigDecimal("14.00")));
		coffees.put(3L, new Coffee(3L, "Cappuccino", "medium", "whole", new BigDecimal("13.00")));
		coffees.put(4L, new Coffee(4L, "Americano", "large", "none", new BigDecimal("11.00")));
		coffees.put(5L, new Coffee(5L, "Mocha", "medium", "oat", new BigDecimal("16.00")));

		Order order1 = new Order(1L, 1L, "Ana Popescu", OrderStatus.READY, new BigDecimal("22.00"),
				LocalDateTime.now().minusMinutes(12));
		order1.addItem(new OrderLineItem(1L, "Espresso", 1, new BigDecimal("8.00")));
		order1.addItem(new OrderLineItem(2L, "Latte", 1, new BigDecimal("14.00")));
		orders.put(1L, order1);

		Order order2 = new Order(2L, 2L, "Mihai Ionescu", OrderStatus.PREPARING, new BigDecimal("27.00"),
				LocalDateTime.now().minusMinutes(4));
		order2.addItem(new OrderLineItem(4L, "Americano", 1, new BigDecimal("11.00")));
		order2.addItem(new OrderLineItem(5L, "Mocha", 1, new BigDecimal("16.00")));
		orders.put(2L, order2);
	}

	public List<Customer> findAllCustomers() {
		return new ArrayList<>(customers.values());
	}

	public Optional<Customer> findCustomerById(Long id) {
		return Optional.ofNullable(customers.get(id));
	}

	public List<Coffee> findAllCoffees() {
		return new ArrayList<>(coffees.values());
	}

	public Optional<Coffee> findCoffeeById(Long id) {
		return Optional.ofNullable(coffees.get(id));
	}

	public List<Order> findAllOrders() {
		return new ArrayList<>(orders.values());
	}

	public Optional<Order> findOrderById(Long id) {
		return Optional.ofNullable(orders.get(id));
	}

	public Order saveOrder(Order order) {
		if (order.getId() == null) {
			order.setId(orderIdSequence.incrementAndGet());
		}
		orders.put(order.getId(), order);
		return order;
	}
}
