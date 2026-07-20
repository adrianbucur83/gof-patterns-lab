package com.interview.prep.patterns.proxy;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.interview.prep.patterns.domain.Coffee;

class LazyCoffeeMenuProxyTest {

	@Test
	void loadsMenuOnlyOnFirstAccess() {
		RealCoffeeMenu real = mock(RealCoffeeMenu.class);
		when(real.loadAll()).thenReturn(List.of(new Coffee(1L, "Espresso", "single", "none", new BigDecimal("8"))));

		LazyCoffeeMenuProxy proxy = new LazyCoffeeMenuProxy(real);

		assertThat(proxy.isLoaded()).isFalse();
		assertThat(proxy.list()).hasSize(1);
		assertThat(proxy.isLoaded()).isTrue();

		proxy.list();
		verify(real, times(1)).loadAll();
	}
}
