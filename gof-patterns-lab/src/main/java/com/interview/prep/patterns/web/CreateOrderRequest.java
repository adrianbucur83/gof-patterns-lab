package com.interview.prep.patterns.web;

import java.util.List;

public record CreateOrderRequest(Long customerId, List<OrderItemRequest> items) {
}
