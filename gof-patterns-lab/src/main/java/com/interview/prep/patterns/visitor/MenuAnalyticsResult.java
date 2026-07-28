package com.interview.prep.patterns.visitor;

import java.math.BigDecimal;

public record MenuAnalyticsResult(
		BigDecimal tax,
		int calories,
		String taxReport,
		String nutritionReport) {
}
