package com.interview.prep.patterns.factory;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import com.interview.prep.patterns.domain.Coffee;

/**
 * Simple factory: one place that picks the concrete {@link Drink}.
 * Pricing rules live on the products — not here, and not in OrderService.
 */
@Component
public class DrinkFactory {

	public Drink create(Coffee coffee) {
		return switch (coffee.name().toLowerCase()) {
			case "espresso" -> new Espresso(coffee);
			case "latte" -> new Latte(coffee);
			case "cappuccino" -> new Cappuccino(coffee);
			case "americano" -> new Americano(coffee);
			case "mocha" -> new Mocha(coffee);
			default -> throw new ResponseStatusException(
					HttpStatus.BAD_REQUEST, "Unknown drink: " + coffee.name());
		};
	}
}
