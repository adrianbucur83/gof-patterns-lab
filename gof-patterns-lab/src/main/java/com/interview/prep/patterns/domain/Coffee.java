package com.interview.prep.patterns.domain;

import java.math.BigDecimal;

public record Coffee(Long id, String name, String size, String milk, BigDecimal basePrice) {
}
