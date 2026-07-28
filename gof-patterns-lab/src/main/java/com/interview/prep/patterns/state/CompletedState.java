package com.interview.prep.patterns.state;

import com.interview.prep.patterns.domain.OrderStatus;

public final class CompletedState implements OrderState {

	public static final CompletedState INSTANCE = new CompletedState();

	private CompletedState() {
	}

	@Override
	public void pay(OrderContext ctx) {
		throw invalid("pay", OrderStatus.COMPLETED);
	}

	@Override
	public void prepare(OrderContext ctx) {
		throw invalid("prepare", OrderStatus.COMPLETED);
	}

	@Override
	public void ready(OrderContext ctx) {
		throw invalid("ready", OrderStatus.COMPLETED);
	}

	@Override
	public void complete(OrderContext ctx) {
		throw invalid("complete", OrderStatus.COMPLETED);
	}

	@Override
	public OrderStatus status() {
		return OrderStatus.COMPLETED;
	}

	private static IllegalStateException invalid(String action, OrderStatus status) {
		return new IllegalStateException("Cannot %s order in %s state".formatted(action, status));
	}
}
