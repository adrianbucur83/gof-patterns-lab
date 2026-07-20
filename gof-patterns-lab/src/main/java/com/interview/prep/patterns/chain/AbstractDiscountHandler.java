package com.interview.prep.patterns.chain;

import java.math.BigDecimal;
import java.math.RoundingMode;

import com.interview.prep.patterns.domain.Order;

abstract class AbstractDiscountHandler implements DiscountHandler {

	private DiscountHandler next;

	@Override
	public DiscountHandler setNext(DiscountHandler next) {
		this.next = next;
		return next;
	}

	@Override
	public void handle(Order order, DiscountAccumulator accumulator) {
		apply(order, accumulator);
		if (next != null) {
			next.handle(order, accumulator);
		}
	}

	protected abstract void apply(Order order, DiscountAccumulator accumulator);

	protected BigDecimal percentOf(BigDecimal base, int percent) {
		return base.multiply(BigDecimal.valueOf(percent))
				.divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
	}
}
