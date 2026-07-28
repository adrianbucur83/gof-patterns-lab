package com.interview.prep.patterns.visitor;

import java.math.BigDecimal;

import com.interview.prep.patterns.domain.OrderLineItem;

public final class VisitableDrinkFactory {

	private VisitableDrinkFactory() {
	}

	public static VisitableDrink fromLineItem(OrderLineItem item) {
		int calories = estimateCalories(item.coffeeName()) * item.quantity();
		return new VisitableDrink(item.coffeeName(), item.lineTotal(), calories);
	}

	public static VisitableDrink fromCoffee(String name, BigDecimal price) {
		return new VisitableDrink(name, price, estimateCalories(name));
	}

	private static int estimateCalories(String name) {
		return switch (name.toLowerCase()) {
			case "espresso" -> 5;
			case "latte", "cappuccino" -> 150;
			case "americano" -> 10;
			case "mocha" -> 250;
			default -> 100;
		};
	}
}
