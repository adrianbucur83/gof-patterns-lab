package com.interview.prep.patterns.visitor;

public class NutritionVisitor implements MenuVisitor {

	private int calorieTotal;

	@Override
	public void visitDrink(VisitableDrink drink) {
		calorieTotal += drink.calories();
	}

	public int calories() {
		return calorieTotal;
	}

	public String report() {
		return "Calories: %d kcal".formatted(calorieTotal);
	}
}
