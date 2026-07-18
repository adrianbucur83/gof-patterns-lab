package com.interview.prep.patterns.factory;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.interview.prep.patterns.domain.Coffee;

class DrinkFactoryTest {

	private DrinkFactory factory;

	@BeforeEach
	void setUp() {
		factory = new DrinkFactory(List.of(
				new EspressoCreator(),
				new LatteCreator(),
				new CappuccinoCreator(),
				new AmericanoCreator(),
				new MochaCreator()));
	}

	@Test
	void espressoAddsShotSurcharge() {
		Coffee coffee = new Coffee(1L, "Espresso", "single", "none", new BigDecimal("8.00"));
		assertThat(factory.create(coffee).price()).isEqualByComparingTo("8.50");
	}

	@Test
	void latteAddsMilkSurchargeAndOatPremium() {
		Coffee coffee = new Coffee(2L, "Latte", "medium", "oat", new BigDecimal("14.00"));
		assertThat(factory.create(coffee).price()).isEqualByComparingTo("17.00");
	}

	@Test
	void cappuccinoAddsFoamSurcharge() {
		Coffee coffee = new Coffee(3L, "Cappuccino", "medium", "whole", new BigDecimal("13.00"));
		assertThat(factory.create(coffee).price()).isEqualByComparingTo("13.75");
	}

	@Test
	void largeAmericanoAddsSizeSurcharge() {
		Coffee coffee = new Coffee(4L, "Americano", "large", "none", new BigDecimal("11.00"));
		assertThat(factory.create(coffee).price()).isEqualByComparingTo("12.50");
	}

	@Test
	void mochaAddsChocolateAndOatPremium() {
		Coffee coffee = new Coffee(5L, "Mocha", "medium", "oat", new BigDecimal("16.00"));
		assertThat(factory.create(coffee).price()).isEqualByComparingTo("19.25");
	}
}
