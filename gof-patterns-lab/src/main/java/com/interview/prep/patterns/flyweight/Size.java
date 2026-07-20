package com.interview.prep.patterns.flyweight;

import java.math.BigDecimal;

/** Flyweight: shared intrinsic state for drink size. */
public record Size(String name, BigDecimal surcharge) {
}
