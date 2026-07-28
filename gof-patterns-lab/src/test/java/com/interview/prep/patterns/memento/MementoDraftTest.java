package com.interview.prep.patterns.memento;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.interview.prep.patterns.domain.Customer;
import com.interview.prep.patterns.domain.OrderLineItem;

class MementoDraftTest {

	private DraftOrderOriginator originator;
	private DraftCaretaker caretaker;

	@BeforeEach
	void setUp() {
		originator = new DraftOrderOriginator();
		caretaker = new DraftCaretaker();
		originator.start(new Customer(1L, "Ana", "ana@example.com"));
	}

	@Test
	void undoRestoresCheckpointNotJustLastAction() {
		OrderLineItem latte = new OrderLineItem(2L, "Latte", 1, new BigDecimal("14.00"));
		OrderLineItem mocha = new OrderLineItem(5L, "Mocha", 1, new BigDecimal("16.00"));

		caretaker.save(originator.createMemento());
		originator.addItem(latte);

		caretaker.save(originator.createMemento());
		originator.addItem(mocha);
		assertThat(originator.getOrder().getItems()).hasSize(2);
		assertThat(originator.getOrder().getTotal()).isEqualByComparingTo("30.00");

		originator.restore(caretaker.undo().orElseThrow());
		assertThat(originator.getOrder().getItems()).hasSize(1);
		assertThat(originator.getOrder().getItems().get(0).coffeeName()).isEqualTo("Latte");

		originator.restore(caretaker.undo().orElseThrow());
		assertThat(originator.getOrder().getItems()).isEmpty();
		assertThat(originator.getOrder().getTotal()).isEqualByComparingTo("0.00");
	}

	@Test
	void mementoCopiesItemsIndependently() {
		OrderLineItem latte = new OrderLineItem(2L, "Latte", 1, new BigDecimal("14.00"));
		originator.addItem(latte);

		OrderMemento snapshot = originator.createMemento();
		originator.addItem(new OrderLineItem(5L, "Mocha", 1, new BigDecimal("16.00")));

		originator.restore(snapshot);
		assertThat(originator.getOrder().getItems()).hasSize(1);
		assertThat(originator.getOrder().getTotal()).isEqualByComparingTo("14.00");
	}
}
