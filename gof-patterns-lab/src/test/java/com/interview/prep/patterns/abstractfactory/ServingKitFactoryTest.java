package com.interview.prep.patterns.abstractfactory;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class ServingKitFactoryTest {

	private final ServingKitFactoryProvider provider =
			new ServingKitFactoryProvider(new TakeawayKitFactory(), new DineInKitFactory());

	@Test
	void takeawayFamilyStaysConsistent() {
		ServingKitFactory kit = provider.get(ServiceStyle.TAKEAWAY);

		assertThat(kit.createCup().material()).isEqualTo("paper");
		assertThat(kit.createCup().hasLid()).isTrue();
		assertThat(kit.createLoyaltyPerk().channel()).isEqualTo("stamp-card");
	}

	@Test
	void dineInFamilyStaysConsistent() {
		ServingKitFactory kit = provider.get(ServiceStyle.DINE_IN);

		assertThat(kit.createCup().material()).isEqualTo("ceramic");
		assertThat(kit.createCup().hasLid()).isFalse();
		assertThat(kit.createLoyaltyPerk().channel()).isEqualTo("table-qr");
	}

	@Test
	void nullStyleDefaultsToTakeaway() {
		assertThat(provider.get(null)).isInstanceOf(TakeawayKitFactory.class);
	}
}
