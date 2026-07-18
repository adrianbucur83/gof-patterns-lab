package com.interview.prep.patterns.web;

import java.util.List;

import com.interview.prep.patterns.abstractfactory.ServiceStyle;

public record CreateOrderRequest(Long customerId, List<OrderItemRequest> items, ServiceStyle serviceStyle) {
}
