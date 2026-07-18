package com.interview.prep.patterns.bridge;

/**
 * Abstraction: what we serve (hot vs iced).
 * Holds a {@link Brewer} so serving style and machine vary independently.
 */
public abstract class Beverage {

	protected final Brewer brewer;
	protected final String drinkName;

	protected Beverage(String drinkName, Brewer brewer) {
		this.drinkName = drinkName;
		this.brewer = brewer;
	}

	public abstract String prepare();
}
