package com.interview.prep.patterns.proxy;

import java.util.List;

import org.springframework.stereotype.Component;

import com.interview.prep.patterns.domain.Coffee;

/**
 * Proxy: same {@link CoffeeMenu} interface, but loads from {@link RealCoffeeMenu} only on first call.
 * Startup stays cheap if nobody reads the menu.
 */
@Component
public class LazyCoffeeMenuProxy implements CoffeeMenu {

	private final RealCoffeeMenu realMenu;
	private List<Coffee> cache;

	public LazyCoffeeMenuProxy(RealCoffeeMenu realMenu) {
		this.realMenu = realMenu;
	}

	@Override
	public List<Coffee> list() {
		if (cache == null) {
			cache = List.copyOf(realMenu.loadAll());
		}
		return cache;
	}

	@Override
	public boolean isLoaded() {
		return cache != null;
	}
}
