package com.interview.prep.patterns.strategy;

import org.springframework.stereotype.Component;

import com.interview.prep.patterns.domain.Order;

@Component
public class CashPayment implements PaymentStrategy {

	@Override
	public String pay(Order order) {
		return "Cash received %s for order #%d".formatted(order.getTotal(), order.getId());
	}
}
