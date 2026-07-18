package com.interview.prep.patterns.factory;

import com.interview.prep.patterns.domain.Coffee;

/**
 * Creator in the Factory Method pattern.
 * Each implementation decides which concrete {@link Drink} to instantiate.
 */
public interface DrinkCreator {

	boolean supports(String coffeeName);

	Drink create(Coffee coffee);
}
