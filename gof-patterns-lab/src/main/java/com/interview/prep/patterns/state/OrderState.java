package com.interview.prep.patterns.state;

import com.interview.prep.patterns.domain.OrderStatus;

public interface OrderState {

	void pay(OrderContext ctx);

	void prepare(OrderContext ctx);

	void ready(OrderContext ctx);

	void complete(OrderContext ctx);

	OrderStatus status();
}
