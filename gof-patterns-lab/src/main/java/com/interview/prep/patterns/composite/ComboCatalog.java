package com.interview.prep.patterns.composite;

import java.math.BigDecimal;

import org.springframework.stereotype.Component;

@Component
public class ComboCatalog {

	/** Breakfast: latte + croissant (combo price = sum of parts). */
	public MenuCombo breakfastDeal() {
		return new MenuCombo("Breakfast Deal")
				.add(new MenuItem("Latte", new BigDecimal("14.00")))
				.add(new MenuItem("Croissant", new BigDecimal("8.00")));
	}

	/** Nested: breakfast deal + espresso shot as a “power pack”. */
	public MenuCombo powerPack() {
		return new MenuCombo("Power Pack")
				.add(breakfastDeal())
				.add(new MenuItem("Extra Espresso", new BigDecimal("8.50")));
	}
}
