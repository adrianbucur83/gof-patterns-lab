package com.interview.prep.patterns.command;

/** Command: encapsulates an action with execute + undo. */
public interface OrderCommand {

	void execute();

	void undo();

	String description();
}
