package com.interview.prep.patterns.bridge;

import org.springframework.stereotype.Component;

@Component
public class EspressoMachine implements Brewer {

	@Override
	public String brew(String drinkName) {
		return "espresso-machine[" + drinkName + "]";
	}
}
