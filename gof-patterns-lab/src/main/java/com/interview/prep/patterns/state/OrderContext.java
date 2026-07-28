package com.interview.prep.patterns.state;

import com.interview.prep.patterns.domain.Order;
import com.interview.prep.patterns.domain.OrderStatus;

public class OrderContext {

	private final Order order;
	private OrderState currentState;

	public OrderContext(Order order) {
		this.order = order;
		this.currentState = stateFor(order.getStatus());
	}

	public Order getOrder() {
		return order;
	}

	public OrderState getCurrentState() {
		return currentState;
	}

	public void transitionTo(OrderState next) {
		this.currentState = next;
		order.setStatus(next.status());
	}

	public void pay() {
		currentState.pay(this);
	}

	public void prepare() {
		currentState.prepare(this);
	}

	public void ready() {
		currentState.ready(this);
	}

	public void complete() {
		currentState.complete(this);
	}

	private static OrderState stateFor(OrderStatus status) {
		return switch (status) {
			case NEW -> NewState.INSTANCE;
			case PAID -> PaidState.INSTANCE;
			case PREPARING -> PreparingState.INSTANCE;
			case READY -> ReadyState.INSTANCE;
			case COMPLETED -> CompletedState.INSTANCE;
		};
	}
}
