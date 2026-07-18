package com.interview.prep.patterns.abstractfactory;

/**
 * Abstract Factory: creates a consistent family of serving products.
 * Client code never mixes takeaway cups with dine-in loyalty, etc.
 */
public interface ServingKitFactory {

	Cup createCup();

	LoyaltyPerk createLoyaltyPerk();
}
