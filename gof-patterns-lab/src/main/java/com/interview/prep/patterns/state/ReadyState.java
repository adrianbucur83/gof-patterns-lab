package com.interview.prep.patterns.state;

import com.interview.prep.patterns.domain.OrderStatus;

public final class ReadyState implements OrderState {

	public static final ReadyState INSTANCE = new ReadyState();

	private ReadyState() {
	}

	@Override
	public void pay(OrderContext ctx) {
		throw invalid("pay", OrderStatus.READY);
	}

	@Override
	public void prepare(OrderContext ctx) {
		throw invalid("prepare", OrderStatus.READY);
	}

	@Override
	public void ready(OrderContext ctx) {
		throw invalid("ready", OrderStatus.READY);
	}

	@Override
	public void complete(OrderContext ctx) {
		ctx.transitionTo(CompletedState.INSTANCE);
	}

	@Override
	public OrderStatus status() {
		return OrderStatus.READY;
	}

	private static IllegalStateException invalid(String action, OrderStatus status) {
		return new IllegalStateException("Cannot %s order in %s state".formatted(action, status));
	}
}
