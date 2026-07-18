package com.interview.prep.patterns.composite;

import java.math.BigDecimal;

/** Leaf: one sellable item. */
public record MenuItem(String name, BigDecimal price) implements MenuComponent {
}
