package com.interview.prep.patterns.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

class OrderPrototypeTest {

	@Test
	void copyAsNewClonesItemsButResetsIdentity() {
		Order original = new Order(1L, 1L, "Ana Popescu", OrderStatus.READY, new BigDecimal("22.00"),
				LocalDateTime.now().minusHours(1));
		original.addItem(new OrderLineItem(1L, "Espresso", 1, new BigDecimal("8.00")));
		original.addItem(new OrderLineItem(2L, "Latte", 1, new BigDecimal("14.00")));
		original.setCup("paper + lid");

		Order copy = original.copyAsNew();

		assertThat(copy.getId()).isNull();
		assertThat(copy.getStatus()).isEqualTo(OrderStatus.NEW);
		assertThat(copy.getCustomerId()).isEqualTo(1L);
		assertThat(copy.getItems()).hasSize(2);
		assertThat(copy.getTotal()).isEqualByComparingTo("22.00");
		assertThat(copy.getCup()).isEqualTo("paper + lid");

		original.addItem(new OrderLineItem(3L, "Mocha", 1, new BigDecimal("16.00")));
		assertThat(copy.getItems()).hasSize(2);
	}
}
