package com.interview.prep.patterns.bridge;

import org.springframework.stereotype.Component;

@Component
public class PourOverBrewer implements Brewer {

	@Override
	public String brew(String drinkName) {
		return "pour-over[" + drinkName + "]";
	}
}
