package com.interview.prep.patterns.domain;

import java.math.BigDecimal;

public record OrderLineItem(Long coffeeId, String coffeeName, int quantity, BigDecimal unitPrice) {

	public BigDecimal lineTotal() {
		return unitPrice.multiply(BigDecimal.valueOf(quantity));
	}
}
