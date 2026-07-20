package com.interview.prep.patterns.command;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.springframework.stereotype.Component;

import com.interview.prep.patterns.domain.Customer;
import com.interview.prep.patterns.domain.Order;
import com.interview.prep.patterns.domain.OrderLineItem;
import com.interview.prep.patterns.domain.OrderStatus;

/** Receiver: mutable draft order that commands operate on. */
@Component
class DraftOrderEditor {

	private Order draft;

	void start(Customer customer) {
		draft = new Order();
		draft.setCustomerId(customer.id());
		draft.setCustomerName(customer.name());
		draft.setStatus(OrderStatus.NEW);
		draft.setCreatedAt(LocalDateTime.now());
		draft.setTotal(BigDecimal.ZERO);
	}

	void addItem(OrderLineItem item) {
		requireDraft();
		draft.addItem(item);
		recalculateTotal();
	}

	void removeLastItem() {
		requireDraft();
		if (!draft.getItems().isEmpty()) {
			draft.removeLastItem();
			recalculateTotal();
		}
	}

	Order current() {
		requireDraft();
		return draft;
	}

	boolean hasDraft() {
		return draft != null;
	}

	void clear() {
		draft = null;
	}

	private void requireDraft() {
		if (draft == null) {
			throw new IllegalStateException("No draft order — call startDraft first");
		}
	}

	private void recalculateTotal() {
		BigDecimal total = draft.getItems().stream()
				.map(OrderLineItem::lineTotal)
				.reduce(BigDecimal.ZERO, BigDecimal::add);
		draft.setTotal(total);
	}
}
