package com.interview.prep.patterns.state;

import com.interview.prep.patterns.domain.OrderStatus;

public final class PreparingState implements OrderState {

	public static final PreparingState INSTANCE = new PreparingState();

	private PreparingState() {
	}

	@Override
	public void pay(OrderContext ctx) {
		throw invalid("pay", OrderStatus.PREPARING);
	}

	@Override
	public void prepare(OrderContext ctx) {
		throw invalid("prepare", OrderStatus.PREPARING);
	}

	@Override
	public void ready(OrderContext ctx) {
		ctx.transitionTo(ReadyState.INSTANCE);
	}

	@Override
	public void complete(OrderContext ctx) {
		throw invalid("complete", OrderStatus.PREPARING);
	}

	@Override
	public OrderStatus status() {
		return OrderStatus.PREPARING;
	}

	private static IllegalStateException invalid(String action, OrderStatus status) {
		return new IllegalStateException("Cannot %s order in %s state".formatted(action, status));
	}
}
