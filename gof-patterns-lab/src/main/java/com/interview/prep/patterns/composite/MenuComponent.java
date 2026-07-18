package com.interview.prep.patterns.composite;

import java.math.BigDecimal;

/**
 * Component: anything you can sell — a single item or a combo of items.
 */
public interface MenuComponent {

	String name();

	BigDecimal price();
}
