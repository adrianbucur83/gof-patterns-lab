package com.interview.prep.patterns.adapter;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import com.interview.prep.patterns.abstractfactory.ServiceStyle;
import com.interview.prep.patterns.web.CreateOrderRequest;

class LegacyPosOrderAdapterTest {

	private final LegacyPosOrderAdapter adapter = new LegacyPosOrderAdapter();

	@Test
	void adaptsLegacyTicketToCreateOrderRequest() {
		LegacyPosTicket ticket = new LegacyPosTicket("1", "2:1,5:2", "TOGO");

		CreateOrderRequest request = adapter.toCreateOrderRequest(ticket);

		assertThat(request.customerId()).isEqualTo(1L);
		assertThat(request.serviceStyle()).isEqualTo(ServiceStyle.TAKEAWAY);
		assertThat(request.items()).hasSize(2);
		assertThat(request.items().get(0).coffeeId()).isEqualTo(2L);
		assertThat(request.items().get(0).quantity()).isEqualTo(1);
		assertThat(request.items().get(1).coffeeId()).isEqualTo(5L);
		assertThat(request.items().get(1).quantity()).isEqualTo(2);
	}

	@Test
	void mapsDineModeToDineIn() {
		CreateOrderRequest request = adapter.toCreateOrderRequest(
				new LegacyPosTicket("3", "1:1", "DINE"));

		assertThat(request.serviceStyle()).isEqualTo(ServiceStyle.DINE_IN);
	}
}
