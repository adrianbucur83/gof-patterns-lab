package com.interview.prep.patterns.visitor;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;

import com.interview.prep.patterns.domain.Coffee;
import com.interview.prep.patterns.domain.Order;
import com.interview.prep.patterns.domain.OrderLineItem;
import com.interview.prep.patterns.repository.InMemoryStore;

@Component
public class MenuAnalytics {

	private final InMemoryStore store;

	public MenuAnalytics(InMemoryStore store) {
		this.store = store;
	}

	public MenuAnalyticsResult analyzeMenu() {
		List<VisitableDrink> drinks = store.findAllCoffees().stream()
				.map(c -> VisitableDrinkFactory.fromCoffee(c.name(), c.basePrice()))
				.toList();
		return analyze(drinks);
	}

	public MenuAnalyticsResult analyzeOrder(Order order) {
		List<VisitableDrink> drinks = order.getItems().stream()
				.map(VisitableDrinkFactory::fromLineItem)
				.toList();
		return analyze(drinks);
	}

	public MenuAnalyticsResult analyze(List<VisitableDrink> drinks) {
		TaxVisitor taxVisitor = new TaxVisitor();
		NutritionVisitor nutritionVisitor = new NutritionVisitor();

		for (VisitableDrink drink : drinks) {
			drink.accept(taxVisitor);
			drink.accept(nutritionVisitor);
		}

		return new MenuAnalyticsResult(
				taxVisitor.tax(),
				nutritionVisitor.calories(),
				taxVisitor.report(),
				nutritionVisitor.report());
	}
}
