package com.interview.prep.patterns.decorator;

/** Decorator base: wraps another {@link PricedDrink} and adds behavior. */
public abstract class DrinkAddon implements PricedDrink {

	protected final PricedDrink wrappee;

	protected DrinkAddon(PricedDrink wrappee) {
		this.wrappee = wrappee;
	}
}
