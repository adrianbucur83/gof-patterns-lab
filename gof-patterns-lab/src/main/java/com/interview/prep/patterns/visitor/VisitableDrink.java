package com.interview.prep.patterns.visitor;

import java.math.BigDecimal;

public record VisitableDrink(String name, BigDecimal price, int calories) implements MenuElement {

	@Override
	public void accept(MenuVisitor visitor) {
		visitor.visitDrink(this);
	}
}
