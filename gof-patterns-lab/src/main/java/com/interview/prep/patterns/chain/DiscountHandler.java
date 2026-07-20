package com.interview.prep.patterns.chain;

import com.interview.prep.patterns.domain.Order;

/** Handler in the Chain of Responsibility. */
public interface DiscountHandler {

	DiscountHandler setNext(DiscountHandler next);

	void handle(Order order, DiscountAccumulator accumulator);
}
