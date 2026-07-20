package com.interview.prep.patterns.chain;

import java.math.BigDecimal;

import org.springframework.stereotype.Component;

import com.interview.prep.patterns.domain.Order;

/** 10% off orders of 25+ (before other discounts in chain). */
@Component
public class LargeOrderDiscountHandler extends AbstractDiscountHandler {

	@Override
	protected void apply(Order order, DiscountAccumulator accumulator) {
		BigDecimal subtotal = order.getTotal();
		if (subtotal != null && subtotal.compareTo(new BigDecimal("25.00")) >= 0) {
			accumulator.apply("Large order 10%", percentOf(subtotal, 10));
		}
	}
}
