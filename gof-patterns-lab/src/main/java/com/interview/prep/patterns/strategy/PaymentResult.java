package com.interview.prep.patterns.strategy;

import com.interview.prep.patterns.domain.Order;

public record PaymentResult(Order order, String paymentNote) {
}
