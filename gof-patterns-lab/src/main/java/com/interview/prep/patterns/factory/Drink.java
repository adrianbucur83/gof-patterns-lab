package com.interview.prep.patterns.factory;

import java.math.BigDecimal;

import com.interview.prep.patterns.domain.Coffee;

/**
 * Product: catalog coffee turned into a priced drink.
 * Subclasses only override {@link #price()}.
 */
public abstract class Drink {

	protected final Coffee coffee;

	protected Drink(Coffee coffee) {
		this.coffee = coffee;
	}

	public String name() {
		return coffee.name();
	}

	public String size() {
		return coffee.size();
	}

	public String milk() {
		return coffee.milk();
	}

	protected BigDecimal basePrice() {
		return coffee.basePrice();
	}

	public abstract BigDecimal price();
}
