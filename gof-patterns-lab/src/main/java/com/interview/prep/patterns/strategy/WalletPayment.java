package com.interview.prep.patterns.strategy;

import org.springframework.stereotype.Component;

import com.interview.prep.patterns.domain.Order;

@Component
public class WalletPayment implements PaymentStrategy {

	@Override
	public String pay(Order order) {
		return "Wallet debited %s for order #%d".formatted(order.getTotal(), order.getId());
	}
}
