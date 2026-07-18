package com.interview.prep.patterns.web;

import com.interview.prep.patterns.abstractfactory.ServiceStyle;

public record CustomDrinkOrderRequest(
		Long customerId,
		String size,
		String milk,
		Integer shots,
		Boolean syrup,
		ServiceStyle serviceStyle) {
}
