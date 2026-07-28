package com.interview.prep.patterns.visitor;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.interview.prep.patterns.domain.OrderLineItem;

class TaxVisitorTest {

	@Test
	void accumulatesNinePercentTax() {
		List<VisitableDrink> drinks = List.of(
				new VisitableDrink("Espresso", new BigDecimal("10.00"), 5),
				new VisitableDrink("Latte", new BigDecimal("20.00"), 150));

		TaxVisitor visitor = new TaxVisitor();
		drinks.forEach(d -> d.accept(visitor));

		assertThat(visitor.tax()).isEqualByComparingTo("2.70");
		assertThat(visitor.report()).isEqualTo("Tax (9%): 2.70");
	}

	@Test
	void analyzesOrderLineItems() {
		OrderLineItem espresso = new OrderLineItem(1L, "Espresso", 2, new BigDecimal("8.00"));
		OrderLineItem latte = new OrderLineItem(2L, "Latte", 1, new BigDecimal("14.00"));

		List<VisitableDrink> drinks = List.of(
				VisitableDrinkFactory.fromLineItem(espresso),
				VisitableDrinkFactory.fromLineItem(latte));

		TaxVisitor taxVisitor = new TaxVisitor();
		NutritionVisitor nutritionVisitor = new NutritionVisitor();
		drinks.forEach(d -> {
			d.accept(taxVisitor);
			d.accept(nutritionVisitor);
		});

		assertThat(taxVisitor.tax()).isEqualByComparingTo("2.70");
		assertThat(nutritionVisitor.calories()).isEqualTo(160);
	}
}
