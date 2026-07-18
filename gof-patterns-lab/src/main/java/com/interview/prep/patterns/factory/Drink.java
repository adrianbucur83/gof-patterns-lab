package com.interview.prep.patterns.factory;

import java.math.BigDecimal;

/**
 * Product in the Factory Method pattern.
 * Each concrete drink owns its own pricing rules.
 */
public interface Drink {

	String name();

	String size();

	String milk();

	BigDecimal price();
}
