package com.interview.prep.patterns.mediator;

import java.util.List;

public interface OrderFloorMediator {

	void markPaid(Long orderId);

	void markPreparing(Long orderId);

	void markReady(Long orderId);

	List<String> lastEvents();
}
