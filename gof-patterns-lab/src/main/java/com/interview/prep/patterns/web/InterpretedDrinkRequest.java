package com.interview.prep.patterns.web;

import com.interview.prep.patterns.abstractfactory.ServiceStyle;

public record InterpretedDrinkRequest(
		Long customerId,
		String spec,
		String milk,
		Boolean syrup,
		ServiceStyle serviceStyle) {
}
