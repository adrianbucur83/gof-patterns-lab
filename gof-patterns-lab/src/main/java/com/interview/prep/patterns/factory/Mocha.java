package com.interview.prep.patterns.factory;

import java.math.BigDecimal;

import com.interview.prep.patterns.domain.Coffee;

final class Mocha extends CatalogDrink {

	Mocha(Coffee coffee) {
		super(coffee);
	}

	@Override
	public BigDecimal price() {
		BigDecimal price = basePrice().add(new BigDecimal("1.25"));
		if ("oat".equalsIgnoreCase(milk())) {
			price = price.add(new BigDecimal("2.00"));
		}
		return price;
	}
}
