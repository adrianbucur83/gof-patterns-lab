package com.interview.prep.patterns.bridge;

/** Implementor: how the drink is actually brewed. */
public interface Brewer {

	String brew(String drinkName);
}
