package com.interview.prep.patterns.abstractfactory;

import org.springframework.stereotype.Component;

@Component
public class DineInKitFactory implements ServingKitFactory {

	@Override
	public Cup createCup() {
		return new Cup("ceramic", false);
	}

	@Override
	public LoyaltyPerk createLoyaltyPerk() {
		return new LoyaltyPerk("table-qr", 2);
	}
}
