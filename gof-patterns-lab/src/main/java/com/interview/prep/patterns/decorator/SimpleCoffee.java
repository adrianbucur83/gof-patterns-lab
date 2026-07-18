package com.interview.prep.patterns.decorator;

import java.math.BigDecimal;

/** Concrete component: plain coffee. */
public final class SimpleCoffee implements PricedDrink {

	@Override
	public String description() {
		return "Coffee";
	}

	@Override
	public BigDecimal cost() {
		return new BigDecimal("10.00");
	}
}
