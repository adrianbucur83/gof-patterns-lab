package com.interview.prep.patterns.iterator;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.interview.prep.patterns.domain.Order;
import com.interview.prep.patterns.domain.OrderLineItem;
import com.interview.prep.patterns.domain.OrderStatus;

class OrderItemIteratorTest {

	@Test
	void iteratesItemsInInsertionOrder() {
		Order order = new Order(1L, 1L, "Ana", OrderStatus.READY, new BigDecimal("39.00"), null);
		order.addItem(new OrderLineItem(1L, "Espresso", 1, new BigDecimal("8.00")));
		order.addItem(new OrderLineItem(2L, "Latte", 1, new BigDecimal("14.00")));
		order.addItem(new OrderLineItem(5L, "Mocha", 1, new BigDecimal("16.00")));

		List<String> names = new ArrayList<>();
		OrderItemIterator iterator = new OrderItemIterator(order);
		while (iterator.hasNext()) {
			names.add(iterator.next().coffeeName());
		}

		assertThat(names).containsExactly("Espresso", "Latte", "Mocha");
	}

	@Test
	void receiptPrinterWalksSameOrder() {
		Order order = new Order(42L, 1L, "Ana", OrderStatus.READY, new BigDecimal("22.00"), null);
		order.addItem(new OrderLineItem(1L, "Espresso", 1, new BigDecimal("8.00")));
		order.addItem(new OrderLineItem(2L, "Latte", 1, new BigDecimal("14.00")));

		String receipt = new ReceiptPrinter().print(order);

		assertThat(receipt)
				.contains("Order #42")
				.contains("Espresso x1")
				.contains("Latte x1")
				.contains("Total: 22.00");
	}
}
