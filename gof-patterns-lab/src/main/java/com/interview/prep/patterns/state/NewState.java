package com.interview.prep.patterns.state;

import com.interview.prep.patterns.domain.OrderStatus;

public final class NewState implements OrderState {

	public static final NewState INSTANCE = new NewState();

	private NewState() {
	}

	@Override
	public void pay(OrderContext ctx) {
		ctx.transitionTo(PaidState.INSTANCE);
	}

	@Override
	public void prepare(OrderContext ctx) {
		throw invalid("prepare", OrderStatus.NEW);
	}

	@Override
	public void ready(OrderContext ctx) {
		throw invalid("ready", OrderStatus.NEW);
	}

	@Override
	public void complete(OrderContext ctx) {
		throw invalid("complete", OrderStatus.NEW);
	}

	@Override
	public OrderStatus status() {
		return OrderStatus.NEW;
	}

	private static IllegalStateException invalid(String action, OrderStatus status) {
		return new IllegalStateException("Cannot %s order in %s state".formatted(action, status));
	}
}
