package com.interview.prep.patterns.factory;

import java.math.BigDecimal;

import com.interview.prep.patterns.domain.Coffee;

final class Cappuccino extends CatalogDrink {

	Cappuccino(Coffee coffee) {
		super(coffee);
	}

	@Override
	public BigDecimal price() {
		return basePrice().add(new BigDecimal("0.75"));
	}
}
