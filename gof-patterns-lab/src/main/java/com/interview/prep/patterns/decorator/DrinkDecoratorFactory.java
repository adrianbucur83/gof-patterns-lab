package com.interview.prep.patterns.decorator;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

@Component
public class DrinkDecoratorFactory {

	public PricedDrink wrap(List<String> addons) {
		PricedDrink drink = new SimpleCoffee();
		if (addons == null) {
			return drink;
		}
		for (String addon : addons) {
			drink = switch (addon.trim().toLowerCase()) {
				case "shot", "extra_shot", "extrashot" -> new ExtraShot(drink);
				case "oat", "oat_milk", "oatmilk" -> new OatMilk(drink);
				case "syrup" -> new Syrup(drink);
				default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown addon: " + addon);
			};
		}
		return drink;
	}
}
