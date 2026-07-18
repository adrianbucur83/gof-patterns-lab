package com.interview.prep.patterns.builder;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class CustomDrinkBuilderTest {

	@Test
	void buildsStepByStepWithExtras() {
		CustomDrink drink = new CustomDrinkBuilder()
				.size("large")
				.milk("oat")
				.shots(3)
				.syrup(true)
				.build();

		assertThat(drink.name()).contains("large").contains("3 shots");
		assertThat(drink.price()).isEqualByComparingTo("18.00"); // 10 + 2 + 2 + 3 + 1
	}

	@Test
	void defaultsToMediumWholeOneShot() {
		CustomDrink drink = new CustomDrinkBuilder().build();

		assertThat(drink.size()).isEqualTo("medium");
		assertThat(drink.milk()).isEqualTo("whole");
		assertThat(drink.shots()).isEqualTo(1);
		assertThat(drink.price()).isEqualByComparingTo("10.00");
	}
}
