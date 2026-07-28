package com.interview.prep.patterns.templatemethod;

import org.springframework.stereotype.Component;

@Component
public class EspressoRecipe extends BrewRecipe {

	@Override
	protected String grind() {
		return "fine espresso grind";
	}

	@Override
	protected String extract(String drinkName) {
		return "pull 25s shot of " + drinkName;
	}

	@Override
	protected String finish(String drinkName, String ground, String extracted) {
		return drinkName + ": " + ground + " -> " + extracted + " -> served in demitasse";
	}
}
