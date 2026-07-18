package com.interview.prep.patterns.bridge;

public final class IcedBeverage extends Beverage {

	public IcedBeverage(String drinkName, Brewer brewer) {
		super(drinkName, brewer);
	}

	@Override
	public String prepare() {
		return brewer.brew(drinkName) + " poured over ice";
	}
}
