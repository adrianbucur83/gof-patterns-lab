package com.interview.prep.patterns.builder;

import java.math.BigDecimal;

/**
 * Builder: assemble a custom drink step by step, then {@link #build()}.
 * Avoids a telescoping constructor of optional extras.
 */
public final class CustomDrinkBuilder {

	private String size = "medium";
	private String milk = "whole";
	private int shots = 1;
	private boolean syrup;

	public CustomDrinkBuilder size(String size) {
		this.size = size;
		return this;
	}

	public CustomDrinkBuilder milk(String milk) {
		this.milk = milk;
		return this;
	}

	public CustomDrinkBuilder shots(int shots) {
		this.shots = Math.max(1, shots);
		return this;
	}

	public CustomDrinkBuilder syrup(boolean syrup) {
		this.syrup = syrup;
		return this;
	}

	public CustomDrink build() {
		BigDecimal price = new BigDecimal("10.00");
		if ("large".equalsIgnoreCase(size)) {
			price = price.add(new BigDecimal("2.00"));
		}
		if ("oat".equalsIgnoreCase(milk)) {
			price = price.add(new BigDecimal("2.00"));
		}
		price = price.add(new BigDecimal("1.50").multiply(BigDecimal.valueOf(shots - 1L)));
		if (syrup) {
			price = price.add(new BigDecimal("1.00"));
		}
		String name = "Custom " + size + " (" + shots + " shot" + (shots == 1 ? "" : "s") + ")";
		return new CustomDrink(name, size, milk, shots, syrup, price);
	}
}
