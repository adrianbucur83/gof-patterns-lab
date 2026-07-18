package com.interview.prep.patterns.factory;

import java.math.BigDecimal;

import com.interview.prep.patterns.domain.Coffee;

final class Americano extends CatalogDrink {

	Americano(Coffee coffee) {
		super(coffee);
	}

	@Override
	public BigDecimal price() {
		BigDecimal price = basePrice();
		if ("large".equalsIgnoreCase(size())) {
			price = price.add(new BigDecimal("1.50"));
		}
		return price;
	}
}
