package com.interview.prep.patterns.chain;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import com.interview.prep.patterns.domain.Order;

/** Collects discounts as the chain walks handlers. */
final class DiscountAccumulator {

	private BigDecimal total;
	private final List<String> labels = new ArrayList<>();

	DiscountAccumulator(BigDecimal startingTotal) {
		this.total = startingTotal;
	}

	void apply(String label, BigDecimal amount) {
		if (amount.compareTo(BigDecimal.ZERO) > 0) {
			total = total.subtract(amount);
			labels.add(label);
		}
	}

	BigDecimal finalTotal() {
		return total.max(BigDecimal.ZERO);
	}

	String summary() {
		return labels.isEmpty() ? null : String.join(", ", labels);
	}
}
