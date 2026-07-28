package com.interview.prep.patterns.memento;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Optional;

import org.springframework.stereotype.Component;

/** Caretaker: stack of draft checkpoints for undo. */
@Component
public class DraftCaretaker {

	private final Deque<OrderMemento> history = new ArrayDeque<>();

	public void save(OrderMemento memento) {
		history.push(memento);
	}

	public Optional<OrderMemento> undo() {
		return history.isEmpty() ? Optional.empty() : Optional.of(history.pop());
	}

	public void clear() {
		history.clear();
	}

	public boolean canUndo() {
		return !history.isEmpty();
	}
}
