package com.interview.prep.patterns.templatemethod;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class BrewRecipeServiceTest {

	private BrewRecipeService service;

	@BeforeEach
	void setUp() {
		service = new BrewRecipeService(new EspressoRecipe(), new FilterRecipe());
	}

	@Test
	void espressoAndFilterProduceDifferentOutput() {
		String espresso = service.brew("Latte", "ESPRESSO");
		String filter = service.brew("Latte", "FILTER");

		assertThat(espresso).contains("fine espresso grind", "pull 25s shot", "demitasse");
		assertThat(filter).contains("medium filter grind", "pour-over drip", "mug");
		assertThat(espresso).isNotEqualTo(filter);
	}
}
