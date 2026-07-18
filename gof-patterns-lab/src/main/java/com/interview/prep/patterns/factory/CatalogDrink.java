package com.interview.prep.patterns.factory;

import java.math.BigDecimal;

import com.interview.prep.patterns.domain.Coffee;

abstract class CatalogDrink implements Drink {

	protected final Coffee coffee;

	protected CatalogDrink(Coffee coffee) {
		this.coffee = coffee;
	}

	@Override
	public String name() {
		return coffee.name();
	}

	@Override
	public String size() {
		return coffee.size();
	}

	@Override
	public String milk() {
		return coffee.milk();
	}

	protected BigDecimal basePrice() {
		return coffee.basePrice();
	}
}
