package com.interview.prep.patterns.flyweight;

import java.math.BigDecimal;

/** Flyweight: shared intrinsic state for milk type. */
public record MilkType(String name, BigDecimal surcharge) {
}
