package com.interview.prep.patterns.builder;

import java.math.BigDecimal;

import com.interview.prep.patterns.flyweight.DrinkAttributePool;
import com.interview.prep.patterns.flyweight.MilkType;
import com.interview.prep.patterns.flyweight.Size;

/**
 * Builder: assemble a custom drink step by step, then {@link #build()}.
 * Uses {@link DrinkAttributePool} flyweights for size/milk instead of duplicating strings.
 */
public final class CustomDrinkBuilder {

	private final DrinkAttributePool attributes;
	private String size = "medium";
	private String milk = "whole";
	private int shots = 1;
	private boolean syrup;

	public CustomDrinkBuilder(DrinkAttributePool attributes) {
		this.attributes = attributes;
	}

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
		Size sizeFlyweight = attributes.size(size);
		MilkType milkFlyweight = attributes.milk(milk);

		BigDecimal price = new BigDecimal("10.00")
				.add(sizeFlyweight.surcharge())
				.add(milkFlyweight.surcharge());
		price = price.add(new BigDecimal("1.50").multiply(BigDecimal.valueOf(shots - 1L)));
		if (syrup) {
		 price = price.add(new BigDecimal("1.00"));
		}

		String name = "Custom " + sizeFlyweight.name() + " (" + shots + " shot" + (shots == 1 ? "" : "s") + ")";
		return new CustomDrink(name, sizeFlyweight.name(), milkFlyweight.name(), shots, syrup, price);
	}
}
