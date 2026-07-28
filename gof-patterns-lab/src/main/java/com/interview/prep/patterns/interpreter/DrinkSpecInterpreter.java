package com.interview.prep.patterns.interpreter;

import org.springframework.stereotype.Component;

/** Interpreter: parse mini drink specs (e.g. {@code L2}, {@code medium+1}) into builder inputs. */
@Component
public class DrinkSpecInterpreter {

	public DrinkSpec interpret(String expression) {
		if (expression == null || expression.isBlank()) {
			throw new IllegalArgumentException("Empty drink spec");
		}
		String trimmed = expression.trim();

		if (trimmed.length() >= 2 && Character.isLetter(trimmed.charAt(0))) {
			char code = Character.toUpperCase(trimmed.charAt(0));
			String shotsPart = trimmed.substring(1);
			if (shotsPart.matches("\\d+")) {
				String size = switch (code) {
					case 'L' -> "large";
					case 'M' -> "medium";
					case 'S' -> "small";
					default -> throw new IllegalArgumentException("Unknown size code: " + code);
				};
				return new DrinkSpec(size, parseShots(shotsPart));
			}
		}

		if (trimmed.contains("+")) {
			String[] parts = trimmed.split("\\+", 2);
			if (parts.length == 2 && !parts[0].isBlank() && !parts[1].isBlank()) {
				return new DrinkSpec(normalizeSize(parts[0].trim()), parseShots(parts[1].trim()));
			}
		}

		throw new IllegalArgumentException("Invalid drink spec: " + expression);
	}

	private String normalizeSize(String raw) {
		return switch (raw.toLowerCase()) {
			case "large", "l" -> "large";
			case "medium", "m" -> "medium";
			case "small", "s" -> "small";
			default -> throw new IllegalArgumentException("Unknown size: " + raw);
		};
	}

	private int parseShots(String raw) {
		try {
			int shots = Integer.parseInt(raw);
			if (shots < 1) {
				throw new IllegalArgumentException("Shots must be at least 1: " + raw);
			}
			return shots;
		} catch (NumberFormatException ex) {
			throw new IllegalArgumentException("Invalid shots: " + raw);
		}
	}
}
