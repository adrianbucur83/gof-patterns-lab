package com.interview.prep.patterns.command;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.interview.prep.patterns.domain.Customer;
import com.interview.prep.patterns.domain.OrderLineItem;

class OrderCommandInvokerTest {

	private DraftOrderEditor editor;
	private OrderCommandInvoker invoker;

	@BeforeEach
	void setUp() {
		editor = new DraftOrderEditor();
		invoker = new OrderCommandInvoker();
		editor.start(new Customer(1L, "Ana", "ana@example.com"));
	}

	@Test
	void undoReversesLastAddItem() {
		OrderLineItem latte = new OrderLineItem(2L, "Latte", 1, new BigDecimal("14.00"));
		OrderLineItem mocha = new OrderLineItem(5L, "Mocha", 1, new BigDecimal("16.00"));

		invoker.execute(new AddItemCommand(editor, latte));
		invoker.execute(new AddItemCommand(editor, mocha));
		assertThat(editor.current().getItems()).hasSize(2);
		assertThat(editor.current().getTotal()).isEqualByComparingTo("30.00");

		assertThat(invoker.undo()).isTrue();
		assertThat(editor.current().getItems()).hasSize(1);
		assertThat(editor.current().getItems().get(0).coffeeName()).isEqualTo("Latte");
		assertThat(editor.current().getTotal()).isEqualByComparingTo("14.00");

		assertThat(invoker.undo()).isTrue();
		assertThat(editor.current().getItems()).isEmpty();
		assertThat(invoker.undo()).isFalse();
	}
}
