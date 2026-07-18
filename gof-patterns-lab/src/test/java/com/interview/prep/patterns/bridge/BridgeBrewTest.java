package com.interview.prep.patterns.bridge;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class BridgeBrewTest {

	private final BrewService brewService = new BrewService(new EspressoMachine(), new PourOverBrewer());

	@Test
	void hotOnEspressoMachine() {
		assertThat(brewService.prepare("Latte", "HOT", "ESPRESSO"))
				.isEqualTo("espresso-machine[Latte] served hot");
	}

	@Test
	void icedOnPourOver() {
		assertThat(brewService.prepare("Americano", "ICED", "POUROVER"))
				.isEqualTo("pour-over[Americano] poured over ice");
	}

	@Test
	void combinationsAreIndependent() {
		assertThat(brewService.prepare("Mocha", "ICED", "ESPRESSO"))
				.isEqualTo("espresso-machine[Mocha] poured over ice");
		assertThat(brewService.prepare("Mocha", "HOT", "POUROVER"))
				.isEqualTo("pour-over[Mocha] served hot");
	}
}
