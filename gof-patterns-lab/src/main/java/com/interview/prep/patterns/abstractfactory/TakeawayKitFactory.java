package com.interview.prep.patterns.abstractfactory;

import org.springframework.stereotype.Component;

@Component
public class TakeawayKitFactory implements ServingKitFactory {

	@Override
	public Cup createCup() {
		return new Cup("paper", true);
	}

	@Override
	public LoyaltyPerk createLoyaltyPerk() {
		return new LoyaltyPerk("stamp-card", 1);
	}
}
