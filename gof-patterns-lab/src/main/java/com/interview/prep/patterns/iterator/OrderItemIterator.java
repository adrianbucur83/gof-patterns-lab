package com.interview.prep.patterns.iterator;

import java.util.Iterator;
import java.util.List;

import com.interview.prep.patterns.domain.Order;
import com.interview.prep.patterns.domain.OrderLineItem;

/** Iterator over an order's line items in insertion order. */
public class OrderItemIterator implements Iterator<OrderLineItem> {

	private final List<OrderLineItem> items;
	private int index;

	public OrderItemIterator(Order order) {
		this.items = order.getItems();
	}

	@Override
	public boolean hasNext() {
		return index < items.size();
	}

	@Override
	public OrderLineItem next() {
		return items.get(index++);
	}
}
