package com.interview.prep.patterns.memento;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.springframework.stereotype.Component;

import com.interview.prep.patterns.domain.Customer;
import com.interview.prep.patterns.domain.Order;
import com.interview.prep.patterns.domain.OrderLineItem;
import com.interview.prep.patterns.domain.OrderStatus;

/** Originator: editable draft order that can save/restore mementos. */
@Component
public class DraftOrderOriginator {

	private Order draft;

	public void start(Customer customer) {
		draft = new Order();
		draft.setCustomerId(customer.id());
		draft.setCustomerName(customer.name());
		draft.setStatus(OrderStatus.NEW);
		draft.setCreatedAt(LocalDateTime.now());
		draft.setTotal(BigDecimal.ZERO);
	}

	public void addItem(OrderLineItem item) {
		requireDraft();
		draft.addItem(item);
		recalculateTotal();
	}

	public OrderMemento createMemento() {
		requireDraft();
		return new OrderMemento(draft.getItems(), draft.getTotal());
	}

	public void restore(OrderMemento memento) {
		requireDraft();
		draft.replaceItems(memento.items());
		draft.setTotal(memento.total());
	}

	public Order getOrder() {
		requireDraft();
		return draft;
	}

	public boolean hasDraft() {
		return draft != null;
	}

	public void clear() {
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
