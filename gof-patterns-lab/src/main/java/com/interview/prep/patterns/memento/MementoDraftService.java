package com.interview.prep.patterns.memento;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.interview.prep.patterns.abstractfactory.Cup;
import com.interview.prep.patterns.abstractfactory.LoyaltyPerk;
import com.interview.prep.patterns.abstractfactory.ServiceStyle;
import com.interview.prep.patterns.abstractfactory.ServingKitFactory;
import com.interview.prep.patterns.abstractfactory.ServingKitFactoryProvider;
import com.interview.prep.patterns.chain.DiscountChain;
import com.interview.prep.patterns.domain.Coffee;
import com.interview.prep.patterns.domain.Customer;
import com.interview.prep.patterns.domain.Order;
import com.interview.prep.patterns.domain.OrderLineItem;
import com.interview.prep.patterns.factory.Drink;
import com.interview.prep.patterns.factory.DrinkFactory;
import com.interview.prep.patterns.repository.InMemoryStore;

@Service
public class MementoDraftService {

	private final InMemoryStore store;
	private final DrinkFactory drinkFactory;
	private final ServingKitFactoryProvider servingKits;
	private final DiscountChain discountChain;
	private final DraftOrderOriginator originator;
	private final DraftCaretaker caretaker;

	public MementoDraftService(InMemoryStore store, DrinkFactory drinkFactory,
			ServingKitFactoryProvider servingKits, DiscountChain discountChain,
			DraftOrderOriginator originator, DraftCaretaker caretaker) {
		this.store = store;
		this.drinkFactory = drinkFactory;
		this.servingKits = servingKits;
		this.discountChain = discountChain;
		this.originator = originator;
		this.caretaker = caretaker;
	}

	public DraftOrderView startDraft(Long customerId) {
		Customer customer = store.findCustomerById(customerId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Customer not found: " + customerId));
		originator.start(customer);
		caretaker.clear();
		return view();
	}

	public DraftOrderView addItem(Long coffeeId, int quantity) {
		requireDraft();
		caretaker.save(originator.createMemento());
		Coffee coffee = store.findCoffeeById(coffeeId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Coffee not found: " + coffeeId));
		Drink drink = drinkFactory.create(coffee);
		OrderLineItem line = new OrderLineItem(coffee.id(), drink.name(), quantity, drink.price());
		originator.addItem(line);
		return view();
	}

	public DraftOrderView undoToCheckpoint() {
		requireDraft();
		OrderMemento memento = caretaker.undo()
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nothing to undo"));
		originator.restore(memento);
		return view();
	}

	public DraftOrderView current() {
		requireDraft();
		return view();
	}

	public Order commit(ServiceStyle serviceStyle) {
		requireDraft();
		Order order = originator.getOrder();
		ServingKitFactory kit = servingKits.get(serviceStyle);
		Cup cup = kit.createCup();
		LoyaltyPerk perk = kit.createLoyaltyPerk();
		order.setCup(cup.material() + (cup.hasLid() ? " + lid" : ""));
		order.setLoyaltyPerk(perk.channel() + " +" + perk.points() + " pts");
		discountChain.apply(order);
		Order saved = store.saveOrder(order);
		originator.clear();
		caretaker.clear();
		return saved;
	}

	private DraftOrderView view() {
		return new DraftOrderView(originator.getOrder(), caretaker.canUndo());
	}

	private void requireDraft() {
		if (!originator.hasDraft()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
					"No memento draft — POST /api/orders/memento-draft first");
		}
	}

	public record DraftOrderView(Order order, boolean canUndo) {
	}
}
