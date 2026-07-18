package com.interview.prep.patterns.bridge;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

@Component
public class BrewService {

	private final EspressoMachine espressoMachine;
	private final PourOverBrewer pourOverBrewer;

	public BrewService(EspressoMachine espressoMachine, PourOverBrewer pourOverBrewer) {
		this.espressoMachine = espressoMachine;
		this.pourOverBrewer = pourOverBrewer;
	}

	public String prepare(String drinkName, String serving, String machine) {
		Brewer brewer = switch (machine == null ? "ESPRESSO" : machine.toUpperCase()) {
			case "ESPRESSO" -> espressoMachine;
			case "POUROVER", "POUR_OVER" -> pourOverBrewer;
			default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown machine: " + machine);
		};

		Beverage beverage = switch (serving == null ? "HOT" : serving.toUpperCase()) {
			case "HOT" -> new HotBeverage(drinkName, brewer);
			case "ICED" -> new IcedBeverage(drinkName, brewer);
			default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown serving: " + serving);
		};

		return beverage.prepare();
	}
}
