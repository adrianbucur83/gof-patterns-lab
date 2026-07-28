package com.interview.prep.patterns.templatemethod;

import org.springframework.stereotype.Component;

@Component
public class BrewRecipeService {

	private final EspressoRecipe espressoRecipe;
	private final FilterRecipe filterRecipe;

	public BrewRecipeService(EspressoRecipe espressoRecipe, FilterRecipe filterRecipe) {
		this.espressoRecipe = espressoRecipe;
		this.filterRecipe = filterRecipe;
	}

	public String brew(String drinkName, String style) {
		return switch (style.toUpperCase()) {
			case "ESPRESSO" -> espressoRecipe.brew(drinkName);
			case "FILTER" -> filterRecipe.brew(drinkName);
			default -> throw new IllegalArgumentException("Unknown brew style: " + style);
		};
	}
}
