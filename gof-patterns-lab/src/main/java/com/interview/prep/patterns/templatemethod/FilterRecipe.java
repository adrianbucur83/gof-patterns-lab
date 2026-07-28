package com.interview.prep.patterns.templatemethod;

import org.springframework.stereotype.Component;

@Component
public class FilterRecipe extends BrewRecipe {

	@Override
	protected String grind() {
		return "medium filter grind";
	}

	@Override
	protected String extract(String drinkName) {
		return "pour-over drip of " + drinkName;
	}

	@Override
	protected String finish(String drinkName, String ground, String extracted) {
		return drinkName + ": " + ground + " -> " + extracted + " -> served in mug";
	}
}
