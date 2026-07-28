package com.interview.prep.patterns.state;

import com.interview.prep.patterns.domain.OrderStatus;

public final class PaidState implements OrderState {

	public static final PaidState INSTANCE = new PaidState();

	private PaidState() {
	}

	@Override
	public void pay(OrderContext ctx) {
		throw invalid("pay", OrderStatus.PAID);
	}

	@Override
	public void prepare(OrderContext ctx) {
		ctx.transitionTo(PreparingState.INSTANCE);
	}

	@Override
	public void ready(OrderContext ctx) {
		throw invalid("ready", OrderStatus.PAID);
	}

	@Override
	public void complete(OrderContext ctx) {
		throw invalid("complete", OrderStatus.PAID);
	}

	@Override
	public OrderStatus status() {
		return OrderStatus.PAID;
	}

	private static IllegalStateException invalid(String action, OrderStatus status) {
		return new IllegalStateException("Cannot %s order in %s state".formatted(action, status));
	}
}
