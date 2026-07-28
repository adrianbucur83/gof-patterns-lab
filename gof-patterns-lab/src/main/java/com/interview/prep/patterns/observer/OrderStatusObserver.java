package com.interview.prep.patterns.observer;

import com.interview.prep.patterns.domain.Order;
import com.interview.prep.patterns.domain.OrderStatus;

public interface OrderStatusObserver {

	void onStatusChanged(Order order, OrderStatus previous, OrderStatus next);
}
