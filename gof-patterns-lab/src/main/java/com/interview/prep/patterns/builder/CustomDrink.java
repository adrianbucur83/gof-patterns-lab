package com.interview.prep.patterns.builder;

import java.math.BigDecimal;

/** Product of the Builder — a made-to-order drink assembled step by step. */
public record CustomDrink(String name, String size, String milk, int shots, boolean syrup, BigDecimal price) {
}
