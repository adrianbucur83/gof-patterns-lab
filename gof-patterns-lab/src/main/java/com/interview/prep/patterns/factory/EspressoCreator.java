package com.interview.prep.patterns.factory;

import org.springframework.stereotype.Component;

import com.interview.prep.patterns.domain.Coffee;

@Component
public class EspressoCreator implements DrinkCreator {

	@Override
	public boolean supports(String coffeeName) {
		return "Espresso".equalsIgnoreCase(coffeeName);
	}

	@Override
	public Drink create(Coffee coffee) {
		return new Espresso(coffee);
	}
}
