package com.interview.prep.patterns.command;

import com.interview.prep.patterns.domain.OrderLineItem;

/** Concrete command: add one line item to the draft (undo removes it). */
public class AddItemCommand implements OrderCommand {

	private final DraftOrderEditor editor;
	private final OrderLineItem item;

	public AddItemCommand(DraftOrderEditor editor, OrderLineItem item) {
		this.editor = editor;
		this.item = item;
	}

	@Override
	public void execute() {
		editor.addItem(item);
	}

	@Override
	public void undo() {
		editor.removeLastItem();
	}

	@Override
	public String description() {
		return "Add " + item.quantity() + "x " + item.coffeeName();
	}
}
