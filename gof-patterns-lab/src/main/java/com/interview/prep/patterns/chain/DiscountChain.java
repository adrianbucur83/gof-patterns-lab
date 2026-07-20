package com.interview.prep.patterns.chain;

import org.springframework.stereotype.Component;

import com.interview.prep.patterns.domain.Order;

/** Builds the discount handler chain and runs it on an order. */
@Component
public class DiscountChain {

	private final DiscountHandler head;

	public DiscountChain(LargeOrderDiscountHandler largeOrder, LoyaltyDiscountHandler loyalty) {
		head = largeOrder;
		largeOrder.setNext(loyalty);
	}

	public void apply(Order order) {
		if (order.getTotal() == null) {
			return;
		}
		DiscountAccumulator accumulator = new DiscountAccumulator(order.getTotal());
		head.handle(order, accumulator);
		order.setTotal(accumulator.finalTotal());
		order.setDiscountApplied(accumulator.summary());
	}
}
