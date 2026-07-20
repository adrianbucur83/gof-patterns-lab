package com.interview.prep.patterns.flyweight;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class DrinkAttributePoolTest {

	private final DrinkAttributePool pool = new DrinkAttributePool();

	@Test
	void returnsSameInstanceForSameSize() {
		Size a = pool.size("medium");
		Size b = pool.size("MEDIUM");

		assertThat(a).isSameAs(b);
		assertThat(pool.cachedSizes()).isEqualTo(1);
	}

	@Test
	void returnsSameInstanceForSameMilk() {
		MilkType a = pool.milk("oat");
		MilkType b = pool.milk("Oat");

		assertThat(a).isSameAs(b);
		assertThat(a.surcharge()).isEqualByComparingTo("2.00");
	}

	@Test
	void differentValuesCreateDifferentFlyweights() {
		pool.size("small");
		pool.size("medium");
		pool.size("large");
		pool.milk("whole");
		pool.milk("oat");

		assertThat(pool.cachedSizes()).isEqualTo(3);
		assertThat(pool.cachedMilks()).isEqualTo(2);
	}
}
