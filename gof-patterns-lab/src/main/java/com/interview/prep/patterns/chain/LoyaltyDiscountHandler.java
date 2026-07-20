package com.interview.prep.patterns.chain;

import org.springframework.stereotype.Component;

import com.interview.prep.patterns.domain.Order;

/** 5% off for customer #1 (loyalty regular). */
@Component
public class LoyaltyDiscountHandler extends AbstractDiscountHandler {

	@Override
	protected void apply(Order order, DiscountAccumulator accumulator) {
		if (Long.valueOf(1L).equals(order.getCustomerId())) {
			accumulator.apply("Loyalty 5%", percentOf(accumulator.finalTotal(), 5));
		}
	}
}
