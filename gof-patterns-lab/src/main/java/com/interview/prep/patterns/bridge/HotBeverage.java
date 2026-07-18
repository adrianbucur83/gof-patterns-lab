package com.interview.prep.patterns.bridge;

public final class HotBeverage extends Beverage {

	public HotBeverage(String drinkName, Brewer brewer) {
		super(drinkName, brewer);
	}

	@Override
	public String prepare() {
		return brewer.brew(drinkName) + " served hot";
	}
}
