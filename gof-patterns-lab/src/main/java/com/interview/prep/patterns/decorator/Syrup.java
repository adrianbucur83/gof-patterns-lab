package com.interview.prep.patterns.decorator;

import java.math.BigDecimal;

public final class Syrup extends DrinkAddon {

	public Syrup(PricedDrink wrappee) {
		super(wrappee);
	}

	@Override
	public String description() {
		return wrappee.description() + " + syrup";
	}

	@Override
	public BigDecimal cost() {
		return wrappee.cost().add(new BigDecimal("1.00"));
	}
}
