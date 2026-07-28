package com.interview.prep.patterns.memento;

import java.math.BigDecimal;
import java.util.List;

import com.interview.prep.patterns.domain.OrderLineItem;

/** Immutable snapshot of draft order items and total. */
public record OrderMemento(List<OrderLineItem> items, BigDecimal total) {

	public OrderMemento {
		items = List.copyOf(items);
	}
}
