package com.interview.prep.patterns.factory;

import java.math.BigDecimal;

import com.interview.prep.patterns.domain.Coffee;

final class Latte extends CatalogDrink {

	Latte(Coffee coffee) {
		super(coffee);
	}

	@Override
	public BigDecimal price() {
		BigDecimal price = basePrice().add(new BigDecimal("1.00"));
		if ("oat".equalsIgnoreCase(milk())) {
			price = price.add(new BigDecimal("2.00"));
		}
		return price;
	}
}
