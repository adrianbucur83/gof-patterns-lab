package com.interview.prep.patterns.observer;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;

import com.interview.prep.patterns.domain.Order;
import com.interview.prep.patterns.domain.OrderStatus;

@Component
public class KitchenDisplay implements OrderStatusObserver {

	private final List<String> events = new ArrayList<>();

	@Override
	public void onStatusChanged(Order order, OrderStatus previous, OrderStatus next) {
		if (next == OrderStatus.PREPARING || next == OrderStatus.READY) {
			events.add("Kitchen: order #%d %s".formatted(order.getId(), next));
		}
	}

	List<String> drainEvents() {
		List<String> copy = List.copyOf(events);
		events.clear();
		return copy;
	}
}
