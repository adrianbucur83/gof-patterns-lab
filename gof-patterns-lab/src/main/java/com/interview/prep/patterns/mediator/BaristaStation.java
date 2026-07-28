package com.interview.prep.patterns.mediator;

import org.springframework.stereotype.Component;

@Component
public class BaristaStation {

	private final OrderFloorMediator mediator;

	public BaristaStation(OrderFloorMediator mediator) {
		this.mediator = mediator;
	}

	public void startPreparing(Long orderId) {
		mediator.markPreparing(orderId);
	}

	public void markReady(Long orderId) {
		mediator.markReady(orderId);
	}
}
