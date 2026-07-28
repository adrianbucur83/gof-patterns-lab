package com.interview.prep.patterns.state;

import org.springframework.stereotype.Component;

import com.interview.prep.patterns.domain.Order;
import com.interview.prep.patterns.domain.OrderStatus;
import com.interview.prep.patterns.observer.OrderStatusPublisher;
import com.interview.prep.patterns.repository.InMemoryStore;

@Component
public class OrderStateMachine {

	private final InMemoryStore store;
	private final OrderStatusPublisher publisher;

	public OrderStateMachine(InMemoryStore store, OrderStatusPublisher publisher) {
		this.store = store;
		this.publisher = publisher;
	}

	public Order advance(Order order, String action) {
		OrderStatus previous = order.getStatus();
		OrderContext ctx = new OrderContext(order);

		switch (action.toLowerCase()) {
			case "pay" -> ctx.pay();
			case "prepare" -> ctx.prepare();
			case "ready" -> ctx.ready();
			case "complete" -> ctx.complete();
			default -> throw new IllegalArgumentException("Unknown action: " + action);
		}

		store.saveOrder(order);
		publisher.notify(order, previous, order.getStatus());
		return order;
	}
}
