package com.interview.prep.patterns.chain;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.interview.prep.patterns.domain.Order;

class DiscountChainTest {

	private DiscountChain chain;

	@BeforeEach
	void setUp() {
		chain = new DiscountChain(new LargeOrderDiscountHandler(), new LoyaltyDiscountHandler());
	}

	@Test
	void stacksLargeOrderThenLoyaltyDiscounts() {
		Order order = new Order();
		order.setCustomerId(1L);
		order.setTotal(new BigDecimal("30.00"));

		chain.apply(order);

		assertThat(order.getDiscountApplied()).isEqualTo("Large order 10%, Loyalty 5%");
		assertThat(order.getTotal()).isEqualByComparingTo("25.65");
	}

	@Test
	void skipsWhenNoRulesMatch() {
		Order order = new Order();
		order.setCustomerId(2L);
		order.setTotal(new BigDecimal("14.00"));

		chain.apply(order);

		assertThat(order.getDiscountApplied()).isNull();
		assertThat(order.getTotal()).isEqualByComparingTo("14.00");
	}
}
