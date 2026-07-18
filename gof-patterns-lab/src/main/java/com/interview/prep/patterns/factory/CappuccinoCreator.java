package com.interview.prep.patterns.factory;

import org.springframework.stereotype.Component;

import com.interview.prep.patterns.domain.Coffee;

@Component
public class CappuccinoCreator implements DrinkCreator {

	@Override
	public boolean supports(String coffeeName) {
		return "Cappuccino".equalsIgnoreCase(coffeeName);
	}

	@Override
	public Drink create(Coffee coffee) {
		return new Cappuccino(coffee);
	}
}
