package com.interview.prep.patterns.state;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.interview.prep.patterns.domain.Order;
import com.interview.prep.patterns.domain.OrderStatus;
import com.interview.prep.patterns.observer.CustomerNotifier;
import com.interview.prep.patterns.observer.KitchenDisplay;
import com.interview.prep.patterns.observer.OrderStatusPublisher;
import com.interview.prep.patterns.repository.InMemoryStore;

class OrderStateMachineTest {

	private InMemoryStore store;
	private OrderStatusPublisher publisher;
	private OrderStateMachine machine;

	@BeforeEach
	void setUp() {
		store = new InMemoryStore();
		CustomerNotifier customerNotifier = new CustomerNotifier();
		KitchenDisplay kitchenDisplay = new KitchenDisplay();
		publisher = new OrderStatusPublisher(customerNotifier, kitchenDisplay);
		machine = new OrderStateMachine(store, publisher);
	}

	@Test
	void advancesThroughFullLifecycle() {
		Order order = new Order(null, 1L, "Ana Popescu", OrderStatus.NEW, new BigDecimal("10.00"), null);
		store.saveOrder(order);

		machine.advance(order, "pay");
		assertThat(order.getStatus()).isEqualTo(OrderStatus.PAID);

		machine.advance(order, "prepare");
		assertThat(order.getStatus()).isEqualTo(OrderStatus.PREPARING);

		machine.advance(order, "ready");
		assertThat(order.getStatus()).isEqualTo(OrderStatus.READY);

		machine.advance(order, "complete");
		assertThat(order.getStatus()).isEqualTo(OrderStatus.COMPLETED);
	}

	@Test
	void rejectsInvalidTransition() {
		Order order = new Order(1L, 1L, "Ana Popescu", OrderStatus.READY, new BigDecimal("22.00"), null);
		store.saveOrder(order);

		assertThatThrownBy(() -> machine.advance(order, "pay"))
				.isInstanceOf(IllegalStateException.class)
				.hasMessageContaining("Cannot pay order in READY");
	}

	@Test
	void notifiesObserversOnTransition() {
		Order order = new Order(null, 1L, "Ana Popescu", OrderStatus.NEW, new BigDecimal("10.00"), null);
		store.saveOrder(order);
		long orderId = order.getId();

		machine.advance(order, "pay");
		machine.advance(order, "prepare");

		assertThat(publisher.drainEvents())
				.anyMatch(e -> e.contains("Notify Ana"))
				.anyMatch(e -> e.contains("Kitchen: order #" + orderId + " PREPARING"));
	}
}
