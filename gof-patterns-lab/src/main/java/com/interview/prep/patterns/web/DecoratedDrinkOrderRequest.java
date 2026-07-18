package com.interview.prep.patterns.web;

import java.util.List;

import com.interview.prep.patterns.abstractfactory.ServiceStyle;

public record DecoratedDrinkOrderRequest(Long customerId, List<String> addons, ServiceStyle serviceStyle) {
}
