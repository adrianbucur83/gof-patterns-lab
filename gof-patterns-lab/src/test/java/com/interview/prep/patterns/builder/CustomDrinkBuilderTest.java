package com.interview.prep.patterns.builder;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import com.interview.prep.patterns.flyweight.DrinkAttributePool;

class CustomDrinkBuilderTest {

	private final DrinkAttributePool pool = new DrinkAttributePool();

	@Test
	void buildsStepByStepWithExtras() {
		CustomDrink drink = new CustomDrinkBuilder(pool)
				.size("large")
				.milk("oat")
				.shots(3)
				.syrup(true)
				.build();

		assertThat(drink.name()).contains("large").contains("3 shots");
		assertThat(drink.price()).isEqualByComparingTo("18.00");
	}

	@Test
	void defaultsToMediumWholeOneShot() {
		CustomDrink drink = new CustomDrinkBuilder(pool).build();

		assertThat(drink.size()).isEqualTo("medium");
		assertThat(drink.milk()).isEqualTo("whole");
		assertThat(drink.shots()).isEqualTo(1);
		assertThat(drink.price()).isEqualByComparingTo("10.00");
	}
}
