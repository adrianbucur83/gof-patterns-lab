package com.interview.prep.patterns.factory;

import org.springframework.stereotype.Component;

import com.interview.prep.patterns.domain.Coffee;

@Component
public class AmericanoCreator implements DrinkCreator {

	@Override
	public boolean supports(String coffeeName) {
		return "Americano".equalsIgnoreCase(coffeeName);
	}

	@Override
	public Drink create(Coffee coffee) {
		return new Americano(coffee);
	}
}
