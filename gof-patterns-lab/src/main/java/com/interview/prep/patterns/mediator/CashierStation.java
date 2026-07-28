package com.interview.prep.patterns.mediator;

import org.springframework.stereotype.Component;

@Component
public class CashierStation {

	private final OrderFloorMediator mediator;

	public CashierStation(OrderFloorMediator mediator) {
		this.mediator = mediator;
	}

	public void acceptPayment(Long orderId) {
		mediator.markPaid(orderId);
	}
}
