package com.interview.prep.patterns.decorator;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;

class DrinkDecoratorTest {

	private final DrinkDecoratorFactory factory = new DrinkDecoratorFactory();

	@Test
	void layersAddDescriptionAndCost() {
		PricedDrink drink = factory.wrap(List.of("shot", "oat", "syrup"));

		assertThat(drink.description()).isEqualTo("Coffee + shot + oat milk + syrup");
		assertThat(drink.cost()).isEqualByComparingTo("14.50");
	}

	@Test
	void plainCoffeeWhenNoAddons() {
		PricedDrink drink = factory.wrap(List.of());

		assertThat(drink.description()).isEqualTo("Coffee");
		assertThat(drink.cost()).isEqualByComparingTo("10.00");
	}
}
