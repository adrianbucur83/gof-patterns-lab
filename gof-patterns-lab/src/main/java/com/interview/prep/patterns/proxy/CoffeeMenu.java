package com.interview.prep.patterns.proxy;

import java.util.List;

import com.interview.prep.patterns.domain.Coffee;

/** Subject: something that can list the coffee menu. */
public interface CoffeeMenu {

	List<Coffee> list();

	boolean isLoaded();
}
