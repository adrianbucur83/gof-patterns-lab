package com.interview.prep.patterns.composite;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/** Composite: a combo that holds other {@link MenuComponent}s (items or nested combos). */
public final class MenuCombo implements MenuComponent {

	private final String name;
	private final List<MenuComponent> parts = new ArrayList<>();

	public MenuCombo(String name) {
		this.name = name;
	}

	public MenuCombo add(MenuComponent part) {
		parts.add(part);
		return this;
	}

	@Override
	public String name() {
		return name;
	}

	@Override
	public BigDecimal price() {
		return parts.stream()
				.map(MenuComponent::price)
				.reduce(BigDecimal.ZERO, BigDecimal::add);
	}

	public List<MenuComponent> parts() {
		return List.copyOf(parts);
	}
}
