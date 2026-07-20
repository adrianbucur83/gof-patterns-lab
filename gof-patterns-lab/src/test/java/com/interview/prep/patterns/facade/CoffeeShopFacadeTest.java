package com.interview.prep.patterns.facade;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.interview.prep.patterns.domain.Order;

@SpringBootTest
class CoffeeShopFacadeTest {

	@Autowired
	private CoffeeShopFacade facade;

	@Test
	void quickOrderHidesSubsystemComplexity() {
		Order order = facade.quickOrder(1L, 2L);

		assertThat(order.getCustomerName()).isEqualTo("Ana Popescu");
		assertThat(order.getItems()).hasSize(1);
		assertThat(order.getItems().get(0).coffeeName()).isEqualTo("Latte");
		assertThat(order.getCup()).contains("paper");
		assertThat(order.getId()).isNotNull();
	}
}
