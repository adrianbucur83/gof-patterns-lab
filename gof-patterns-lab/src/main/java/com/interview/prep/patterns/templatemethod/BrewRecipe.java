package com.interview.prep.patterns.templatemethod;

public abstract class BrewRecipe {

	public final String brew(String drinkName) {
		String ground = grind();
		String extracted = extract(drinkName);
		return finish(drinkName, ground, extracted);
	}

	protected abstract String grind();

	protected abstract String extract(String drinkName);

	protected abstract String finish(String drinkName, String ground, String extracted);
}
