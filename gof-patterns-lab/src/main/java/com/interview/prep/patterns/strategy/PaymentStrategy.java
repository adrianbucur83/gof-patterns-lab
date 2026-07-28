package com.interview.prep.patterns.strategy;

import com.interview.prep.patterns.domain.Order;

public interface PaymentStrategy {

	String pay(Order order);
}
