package com.interview.prep.patterns.mediator;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.interview.prep.patterns.domain.Order;
import com.interview.prep.patterns.domain.OrderLineItem;
import com.interview.prep.patterns.domain.OrderStatus;
import com.interview.prep.patterns.repository.InMemoryStore;

class OrderFloorMediatorTest {

	private InMemoryStore store;
	private DefaultOrderFloorMediator mediator;
	private CashierStation cashier;
	private BaristaStation barista;

	@BeforeEach
	void setUp() {
		store = new InMemoryStore();
		mediator = new DefaultOrderFloorMediator(store);
		cashier = new CashierStation(mediator);
		barista = new BaristaStation(mediator);

		Order order = new Order(99L, 1L, "Ana", OrderStatus.NEW, new BigDecimal("14.00"), LocalDateTime.now());
		order.addItem(new OrderLineItem(2L, "Latte", 1, new BigDecimal("14.00")));
		store.saveOrder(order);
	}

	@Test
	void stationsCoordinateThroughMediator() {
		cashier.acceptPayment(99L);
		barista.startPreparing(99L);
		barista.markReady(99L);

		Order updated = store.findOrderById(99L).orElseThrow();
		assertThat(updated.getStatus()).isEqualTo(OrderStatus.READY);
		assertThat(mediator.lastEvents()).containsExactly(
				"Cashier: order 99 paid",
				"Barista: order 99 preparing",
				"Barista: order 99 ready");
	}
}
