package com.interview.prep.patterns.singleton;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class OrderNumberGeneratorTest {

	@BeforeEach
	void reset() {
		OrderNumberGenerator.getInstance().resetForTests(100);
	}

	@Test
	void getInstanceAlwaysReturnsSameObject() {
		assertThat(OrderNumberGenerator.getInstance())
				.isSameAs(OrderNumberGenerator.getInstance());
	}

	@Test
	void nextIncrementsSharedSequence() {
		OrderNumberGenerator gen = OrderNumberGenerator.getInstance();
		assertThat(gen.next()).isEqualTo(101);
		assertThat(gen.next()).isEqualTo(102);
	}
}
