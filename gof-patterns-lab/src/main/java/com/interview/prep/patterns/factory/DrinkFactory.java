package com.interview.prep.patterns.factory;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import com.interview.prep.patterns.domain.Coffee;

/**
 * Resolves the matching {@link DrinkCreator} and asks it to create the product.
 * OrderService depends on this — not on concrete drink classes.
 */
@Component
public class DrinkFactory {

	private final List<DrinkCreator> creators;

	public DrinkFactory(List<DrinkCreator> creators) {
		this.creators = creators;
	}

	public Drink create(Coffee coffee) {
		return creators.stream()
				.filter(creator -> creator.supports(coffee.name()))
				.findFirst()
				.map(creator -> creator.create(coffee))
				.orElseThrow(() -> new ResponseStatusException(
						HttpStatus.BAD_REQUEST, "No drink creator for: " + coffee.name()));
	}
}
