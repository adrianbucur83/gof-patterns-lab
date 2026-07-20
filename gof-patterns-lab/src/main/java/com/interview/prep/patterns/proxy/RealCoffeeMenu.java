package com.interview.prep.patterns.proxy;

import java.util.List;

import org.springframework.stereotype.Component;

import com.interview.prep.patterns.domain.Coffee;
import com.interview.prep.patterns.repository.InMemoryStore;

/** Real subject: loads the full menu from the database. */
@Component
class RealCoffeeMenu {

	private final InMemoryStore store;

	RealCoffeeMenu(InMemoryStore store) {
		this.store = store;
	}

	List<Coffee> loadAll() {
		return store.findAllCoffees();
	}
}
