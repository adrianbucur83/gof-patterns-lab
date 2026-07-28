package com.interview.prep.patterns.strategy;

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
import com.interview.prep.patterns.state.OrderStateMachine;

class PaymentServiceTest {

	private PaymentService paymentService;
	private InMemoryStore store;

	@BeforeEach
	void setUp() {
		store = new InMemoryStore();
		PaymentProcessor processor = new PaymentProcessor(new CardPayment(), new CashPayment(), new WalletPayment());
		OrderStatusPublisher publisher = new OrderStatusPublisher(new CustomerNotifier(), new KitchenDisplay());
		OrderStateMachine stateMachine = new OrderStateMachine(store, publisher);
		paymentService = new PaymentService(store, processor, stateMachine);
	}

	@Test
	void selectsCardStrategyAndTransitionsToPaid() {
		Order order = new Order(null, 1L, "Ana Popescu", OrderStatus.NEW, new BigDecimal("12.00"), null);
		order = store.saveOrder(order);

		PaymentResult result = paymentService.pay(order.getId(), "CARD");

		assertThat(result.paymentNote()).contains("Card charged");
		assertThat(result.order().getStatus()).isEqualTo(OrderStatus.PAID);
		assertThat(result.order().getPaymentMethod()).isEqualTo("CARD");
	}

	@Test
	void selectsWalletStrategy() {
		Order order = new Order(null, 2L, "Mihai Ionescu", OrderStatus.NEW, new BigDecimal("15.00"), null);
		order = store.saveOrder(order);

		PaymentResult result = paymentService.pay(order.getId(), "WALLET");

		assertThat(result.paymentNote()).contains("Wallet debited");
		assertThat(result.order().getPaymentMethod()).isEqualTo("WALLET");
	}

	@Test
	void rejectsUnknownMethod() {
		Order order = new Order(1L, 1L, "Ana Popescu", OrderStatus.NEW, new BigDecimal("10.00"), null);
		store.saveOrder(order);

		assertThatThrownBy(() -> paymentService.pay(order.getId(), "BITCOIN"))
				.isInstanceOf(IllegalArgumentException.class)
				.hasMessageContaining("Unknown payment method");
	}
}
