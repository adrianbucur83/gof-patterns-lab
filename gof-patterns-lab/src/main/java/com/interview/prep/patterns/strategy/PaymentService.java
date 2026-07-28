package com.interview.prep.patterns.strategy;

import org.springframework.stereotype.Service;

import com.interview.prep.patterns.domain.Order;
import com.interview.prep.patterns.domain.OrderStatus;
import com.interview.prep.patterns.repository.InMemoryStore;
import com.interview.prep.patterns.state.OrderStateMachine;

@Service
public class PaymentService {

	private final InMemoryStore store;
	private final PaymentProcessor processor;
	private final OrderStateMachine stateMachine;

	public PaymentService(InMemoryStore store, PaymentProcessor processor, OrderStateMachine stateMachine) {
		this.store = store;
		this.processor = processor;
		this.stateMachine = stateMachine;
	}

	public PaymentResult pay(Long orderId, String method) {
		Order order = store.findOrderById(orderId)
				.orElseThrow(() -> new IllegalArgumentException("Order not found: " + orderId));

		String note = processor.pay(order, method);
		order.setPaymentMethod(method);

		if (order.getStatus() == OrderStatus.NEW) {
			stateMachine.advance(order, "pay");
		} else {
			store.saveOrder(order);
		}

		return new PaymentResult(order, note);
	}
}
