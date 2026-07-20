package com.interview.prep.patterns.flyweight;

import java.math.BigDecimal;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Component;

/**
 * Caches shared {@link Size} / {@link MilkType} flyweights (name + surcharge).
 * Not for string dedup — Java's string pool / enums cover that.
 * Point: bundle intrinsic pricing rules once instead of repeating if/else per drink.
 */
@Component
public class DrinkAttributePool {

	private final Map<String, Size> sizes = new ConcurrentHashMap<>();
	private final Map<String, MilkType> milks = new ConcurrentHashMap<>();

	public Size size(String raw) {
		String key = normalize(raw);
		return sizes.computeIfAbsent(key, this::createSize);
	}

	public MilkType milk(String raw) {
		String key = normalize(raw);
		return milks.computeIfAbsent(key, this::createMilk);
	}

	public int cachedSizes() {
		return sizes.size();
	}

	public int cachedMilks() {
		return milks.size();
	}

	private Size createSize(String key) {
		BigDecimal surcharge = switch (key) {
			case "large" -> new BigDecimal("2.00");
			case "small" -> new BigDecimal("-1.00");
			default -> BigDecimal.ZERO;
		};
		return new Size(key, surcharge);
	}

	private MilkType createMilk(String key) {
		BigDecimal surcharge = "oat".equals(key) || "almond".equals(key)
				? new BigDecimal("2.00")
				: BigDecimal.ZERO;
		return new MilkType(key, surcharge);
	}

	private String normalize(String raw) {
		return raw == null || raw.isBlank() ? "whole" : raw.trim().toLowerCase();
	}
}
