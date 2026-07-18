package com.interview.prep.patterns.composite;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

class MenuComboTest {

	private final ComboCatalog catalog = new ComboCatalog();

	@Test
	void comboPriceIsSumOfLeaves() {
		assertThat(catalog.breakfastDeal().price()).isEqualByComparingTo("22.00");
	}

	@Test
	void nestedComboSumsRecursively() {
		MenuCombo power = catalog.powerPack();
		assertThat(power.parts()).hasSize(2);
		assertThat(power.price()).isEqualByComparingTo("30.50");
	}

	@Test
	void leafAndComboShareSameApi() {
		MenuComponent leaf = new MenuItem("Muffin", new BigDecimal("6.00"));
		MenuComponent combo = catalog.breakfastDeal();

		assertThat(leaf.name()).isNotBlank();
		assertThat(combo.name()).isNotBlank();
		assertThat(leaf.price()).isPositive();
		assertThat(combo.price()).isPositive();
	}
}
