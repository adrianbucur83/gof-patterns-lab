package com.interview.prep.patterns.iterator;

import org.springframework.stereotype.Component;

import com.interview.prep.patterns.domain.Order;
import com.interview.prep.patterns.domain.OrderLineItem;

@Component
public class ReceiptPrinter {

	public String print(Order order) {
		StringBuilder sb = new StringBuilder();
		sb.append("Order #").append(order.getId()).append('\n');
		OrderItemIterator iterator = new OrderItemIterator(order);
		while (iterator.hasNext()) {
			OrderLineItem item = iterator.next();
			sb.append("  ")
					.append(item.coffeeName())
					.append(" x")
					.append(item.quantity())
					.append("  ")
					.append(item.lineTotal())
					.append('\n');
		}
		sb.append("Total: ").append(order.getTotal());
		return sb.toString();
	}
}
