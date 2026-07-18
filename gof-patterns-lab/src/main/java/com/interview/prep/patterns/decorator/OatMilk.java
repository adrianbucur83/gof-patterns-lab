package com.interview.prep.patterns.decorator;

import java.math.BigDecimal;

public final class OatMilk extends DrinkAddon {

	public OatMilk(PricedDrink wrappee) {
		super(wrappee);
	}

	@Override
	public String description() {
		return wrappee.description() + " + oat milk";
	}

	@Override
	public BigDecimal cost() {
		return wrappee.cost().add(new BigDecimal("2.00"));
	}
}
