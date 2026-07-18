package com.interview.prep.patterns.abstractfactory;

import org.springframework.stereotype.Component;

@Component
public class ServingKitFactoryProvider {

	private final TakeawayKitFactory takeaway;
	private final DineInKitFactory dineIn;

	public ServingKitFactoryProvider(TakeawayKitFactory takeaway, DineInKitFactory dineIn) {
		this.takeaway = takeaway;
		this.dineIn = dineIn;
	}

	public ServingKitFactory get(ServiceStyle style) {
		return switch (style == null ? ServiceStyle.TAKEAWAY : style) {
			case TAKEAWAY -> takeaway;
			case DINE_IN -> dineIn;
		};
	}
}
