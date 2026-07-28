package com.interview.prep.patterns.visitor;

public interface MenuElement {

	void accept(MenuVisitor visitor);
}
