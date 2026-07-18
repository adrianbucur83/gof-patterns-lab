package com.interview.prep.patterns.decorator;

import java.math.BigDecimal;

/** Component: something you can describe and price (base drink or decorated). */
public interface PricedDrink {

	String description();

	BigDecimal cost();
}
