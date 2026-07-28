package com.interview.prep.patterns.visitor;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class TaxVisitor implements MenuVisitor {

	private static final BigDecimal RATE = new BigDecimal("0.09");

	private BigDecimal taxTotal = BigDecimal.ZERO;

	@Override
	public void visitDrink(VisitableDrink drink) {
		taxTotal = taxTotal.add(drink.price().multiply(RATE));
	}

	public BigDecimal tax() {
		return taxTotal.setScale(2, RoundingMode.HALF_UP);
	}

	public String report() {
		return "Tax (9%%): %s".formatted(tax());
	}
}
