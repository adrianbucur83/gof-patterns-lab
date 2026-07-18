package com.interview.prep.patterns.factory;

import org.springframework.stereotype.Component;

import com.interview.prep.patterns.domain.Coffee;

@Component
public class MochaCreator implements DrinkCreator {

	@Override
	public boolean supports(String coffeeName) {
		return "Mocha".equalsIgnoreCase(coffeeName);
	}

	@Override
	public Drink create(Coffee coffee) {
		return new Mocha(coffee);
	}
}
