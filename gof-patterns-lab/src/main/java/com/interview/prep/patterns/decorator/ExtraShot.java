package com.interview.prep.patterns.decorator;

import java.math.BigDecimal;

public final class ExtraShot extends DrinkAddon {

	public ExtraShot(PricedDrink wrappee) {
		super(wrappee);
	}

	@Override
	public String description() {
		return wrappee.description() + " + shot";
	}

	@Override
	public BigDecimal cost() {
		return wrappee.cost().add(new BigDecimal("1.50"));
	}
}
