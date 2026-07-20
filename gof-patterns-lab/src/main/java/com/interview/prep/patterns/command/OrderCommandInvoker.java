package com.interview.prep.patterns.command;

import java.util.ArrayDeque;
import java.util.Deque;

import org.springframework.stereotype.Component;

/** Invoker: runs commands and keeps an undo stack. */
@Component
public class OrderCommandInvoker {

	private final Deque<OrderCommand> history = new ArrayDeque<>();

	public void execute(OrderCommand command) {
		command.execute();
		history.push(command);
	}

	public boolean undo() {
		if (history.isEmpty()) {
			return false;
		}
		history.pop().undo();
		return true;
	}

	public boolean canUndo() {
		return !history.isEmpty();
	}

	public void clearHistory() {
		history.clear();
	}
}
