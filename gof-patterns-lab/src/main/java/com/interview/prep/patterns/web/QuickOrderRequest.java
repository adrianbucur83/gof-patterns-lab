package com.interview.prep.patterns.web;

import com.interview.prep.patterns.abstractfactory.ServiceStyle;

public record QuickOrderRequest(Long customerId, Long coffeeId, Integer quantity, ServiceStyle serviceStyle) {
}
