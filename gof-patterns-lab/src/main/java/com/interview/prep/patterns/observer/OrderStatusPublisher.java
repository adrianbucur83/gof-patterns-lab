package com.interview.prep.patterns.observer;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;

import com.interview.prep.patterns.domain.Order;
import com.interview.prep.patterns.domain.OrderStatus;

@Component
public class OrderStatusPublisher {

	private final List<OrderStatusObserver> observers;

	public OrderStatusPublisher(CustomerNotifier customerNotifier, KitchenDisplay kitchenDisplay) {
		this.observers = List.of(customerNotifier, kitchenDisplay);
		this.customerNotifier = customerNotifier;
		this.kitchenDisplay = kitchenDisplay;
	}

	private final CustomerNotifier customerNotifier;
	private final KitchenDisplay kitchenDisplay;

	public void notify(Order order, OrderStatus previous, OrderStatus next) {
		if (previous == next) {
			return;
		}
		for (OrderStatusObserver observer : observers) {
			observer.onStatusChanged(order, previous, next);
		}
	}

	public List<String> drainEvents() {
		List<String> combined = new ArrayList<>();
		combined.addAll(customerNotifier.drainEvents());
		combined.addAll(kitchenDisplay.drainEvents());
		return combined;
	}
}
