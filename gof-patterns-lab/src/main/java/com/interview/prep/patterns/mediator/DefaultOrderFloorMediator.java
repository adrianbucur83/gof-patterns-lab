package com.interview.prep.patterns.mediator;

import java.util.ArrayList;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import com.interview.prep.patterns.domain.Order;
import com.interview.prep.patterns.domain.OrderStatus;
import com.interview.prep.patterns.repository.InMemoryStore;

@Component
public class DefaultOrderFloorMediator implements OrderFloorMediator {

	private final InMemoryStore store;
	private final List<String> events = new ArrayList<>();

	public DefaultOrderFloorMediator(InMemoryStore store) {
		this.store = store;
	}

	@Override
	public void markPaid(Long orderId) {
		Order order = load(orderId);
		if (order.getStatus() != OrderStatus.NEW) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
					"Order " + orderId + " must be NEW to pay (was " + order.getStatus() + ")");
		}
		order.setStatus(OrderStatus.PAID);
		store.saveOrder(order);
		log("Cashier: order " + orderId + " paid");
	}

	@Override
	public void markPreparing(Long orderId) {
		Order order = load(orderId);
		if (order.getStatus() != OrderStatus.PAID) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
					"Order " + orderId + " must be PAID to prepare (was " + order.getStatus() + ")");
		}
		order.setStatus(OrderStatus.PREPARING);
		store.saveOrder(order);
		log("Barista: order " + orderId + " preparing");
	}

	@Override
	public void markReady(Long orderId) {
		Order order = load(orderId);
		if (order.getStatus() != OrderStatus.PREPARING) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
					"Order " + orderId + " must be PREPARING to mark ready (was " + order.getStatus() + ")");
		}
		order.setStatus(OrderStatus.READY);
		store.saveOrder(order);
		log("Barista: order " + orderId + " ready");
	}

	@Override
	public List<String> lastEvents() {
		return List.copyOf(events);
	}

	private Order load(Long orderId) {
		return store.findOrderById(orderId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found: " + orderId));
	}

	private void log(String message) {
		events.add(message);
	}
}
