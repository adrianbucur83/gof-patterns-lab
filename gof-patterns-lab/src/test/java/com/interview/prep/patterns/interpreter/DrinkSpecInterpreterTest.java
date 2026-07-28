package com.interview.prep.patterns.interpreter;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class DrinkSpecInterpreterTest {

	private final DrinkSpecInterpreter interpreter = new DrinkSpecInterpreter();

	@Test
	void parsesCompactCodes() {
		assertThat(interpreter.interpret("L2")).isEqualTo(new DrinkSpec("large", 2));
		assertThat(interpreter.interpret("M1")).isEqualTo(new DrinkSpec("medium", 1));
		assertThat(interpreter.interpret("S3")).isEqualTo(new DrinkSpec("small", 3));
	}

	@Test
	void parsesVerbosePlusSyntax() {
		assertThat(interpreter.interpret("large+2")).isEqualTo(new DrinkSpec("large", 2));
		assertThat(interpreter.interpret("medium+1")).isEqualTo(new DrinkSpec("medium", 1));
		assertThat(interpreter.interpret("small+3")).isEqualTo(new DrinkSpec("small", 3));
	}

	@Test
	void rejectsInvalidInput() {
		assertThatThrownBy(() -> interpreter.interpret(""))
				.isInstanceOf(IllegalArgumentException.class);
		assertThatThrownBy(() -> interpreter.interpret("X9"))
				.isInstanceOf(IllegalArgumentException.class);
		assertThatThrownBy(() -> interpreter.interpret("large"))
				.isInstanceOf(IllegalArgumentException.class);
	}
}
