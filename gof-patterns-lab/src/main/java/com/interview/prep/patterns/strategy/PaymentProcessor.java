package com.interview.prep.patterns.strategy;

import java.util.Map;

import org.springframework.stereotype.Component;

import com.interview.prep.patterns.domain.Order;

@Component
public class PaymentProcessor {

	private final Map<String, PaymentStrategy> strategies;

	public PaymentProcessor(CardPayment card, CashPayment cash, WalletPayment wallet) {
		strategies = Map.of(
				"CARD", card,
				"CASH", cash,
				"WALLET", wallet);
	}

	public String pay(Order order, String method) {
		PaymentStrategy strategy = strategies.get(method.toUpperCase());
		if (strategy == null) {
			throw new IllegalArgumentException("Unknown payment method: " + method);
		}
		return strategy.pay(order);
	}
}
