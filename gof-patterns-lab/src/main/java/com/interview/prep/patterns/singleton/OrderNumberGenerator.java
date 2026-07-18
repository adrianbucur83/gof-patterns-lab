package com.interview.prep.patterns.singleton;

import java.util.concurrent.atomic.AtomicLong;

/**
 * Classic Singleton: one shared order-number sequence for the whole JVM.
 * In Spring you’d usually just use a {@code @Component} (singleton scope) —
 * this form is for interview fluency and for state that lives outside DI.
 */
public final class OrderNumberGenerator {

	private static final OrderNumberGenerator INSTANCE = new OrderNumberGenerator();

	private final AtomicLong sequence = new AtomicLong(100);

	private OrderNumberGenerator() {
	}

	public static OrderNumberGenerator getInstance() {
		return INSTANCE;
	}

	public long next() {
		return sequence.incrementAndGet();
	}

	/** Visible for tests — do not use in production code. */
	void resetForTests(long value) {
		sequence.set(value);
	}
}
