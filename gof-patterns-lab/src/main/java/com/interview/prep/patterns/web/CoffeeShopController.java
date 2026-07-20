package com.interview.prep.patterns.web;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.interview.prep.patterns.adapter.LegacyPosOrderAdapter;
import com.interview.prep.patterns.adapter.LegacyPosTicket;
import com.interview.prep.patterns.bridge.BrewService;
import com.interview.prep.patterns.command.DraftOrderService;
import com.interview.prep.patterns.command.DraftOrderService.DraftOrderView;
import com.interview.prep.patterns.domain.Coffee;
import com.interview.prep.patterns.domain.Customer;
import com.interview.prep.patterns.domain.Order;
import com.interview.prep.patterns.facade.CoffeeShopFacade;
import com.interview.prep.patterns.flyweight.DrinkAttributePool;
import com.interview.prep.patterns.proxy.LazyCoffeeMenuProxy;
import com.interview.prep.patterns.service.OrderService;
import com.interview.prep.patterns.service.OrderService.ComboSummary;

@RestController
@RequestMapping("/api")
public class CoffeeShopController {

	private final OrderService orderService;
	private final LegacyPosOrderAdapter legacyPosOrderAdapter;
	private final BrewService brewService;
	private final CoffeeShopFacade coffeeShopFacade;
	private final DrinkAttributePool drinkAttributes;
	private final LazyCoffeeMenuProxy coffeeMenu;
	private final DraftOrderService draftOrderService;

	public CoffeeShopController(OrderService orderService, LegacyPosOrderAdapter legacyPosOrderAdapter,
			BrewService brewService, CoffeeShopFacade coffeeShopFacade, DrinkAttributePool drinkAttributes,
			LazyCoffeeMenuProxy coffeeMenu, DraftOrderService draftOrderService) {
		this.orderService = orderService;
		this.legacyPosOrderAdapter = legacyPosOrderAdapter;
		this.brewService = brewService;
		this.coffeeShopFacade = coffeeShopFacade;
		this.drinkAttributes = drinkAttributes;
		this.coffeeMenu = coffeeMenu;
		this.draftOrderService = draftOrderService;
	}

	@GetMapping("/health")
	public String health() {
		return "ok";
	}

	@GetMapping("/customers")
	public List<Customer> customers() {
		return orderService.listCustomers();
	}

	@GetMapping("/customers/{id}")
	public Customer customer(@PathVariable Long id) {
		return orderService.getCustomer(id);
	}

	@GetMapping("/coffees")
	public List<Coffee> coffees() {
		return coffeeMenu.list();
	}

	@GetMapping("/menu/status")
	public MenuProxyStatus menuStatus() {
		return new MenuProxyStatus(coffeeMenu.isLoaded(), coffeeMenu.isLoaded() ? coffeeMenu.list().size() : 0);
	}

	@GetMapping("/coffees/{id}")
	public Coffee coffee(@PathVariable Long id) {
		return orderService.getCoffee(id);
	}

	@GetMapping("/combos")
	public List<ComboSummary> combos() {
		return orderService.listCombos();
	}

	@GetMapping("/flyweight/stats")
	public FlyweightStats flyweightStats() {
		return new FlyweightStats(drinkAttributes.cachedSizes(), drinkAttributes.cachedMilks());
	}

	@GetMapping("/orders")
	public List<Order> orders() {
		return orderService.listOrders();
	}

	@GetMapping("/orders/{id}")
	public Order order(@PathVariable Long id) {
		return orderService.getOrder(id);
	}

	@PostMapping("/orders")
	public Order placeOrder(@RequestBody CreateOrderRequest request) {
		return orderService.placeOrder(request);
	}

	@PostMapping("/orders/quick")
	public Order quickOrder(@RequestBody QuickOrderRequest request) {
		int qty = request.quantity() == null ? 1 : request.quantity();
		return coffeeShopFacade.quickOrder(request.customerId(), request.coffeeId(), qty, request.serviceStyle());
	}

	@PostMapping("/orders/legacy")
	public Order placeLegacyOrder(@RequestBody LegacyPosTicket ticket) {
		return orderService.placeOrder(legacyPosOrderAdapter.toCreateOrderRequest(ticket));
	}

	@PostMapping("/orders/custom")
	public Order placeCustomDrink(@RequestBody CustomDrinkOrderRequest request) {
		return orderService.placeCustomDrink(request);
	}

	@PostMapping("/orders/combo")
	public Order placeCombo(@RequestBody ComboOrderRequest request) {
		return orderService.placeCombo(request);
	}

	@PostMapping("/orders/decorated")
	public Order placeDecoratedDrink(@RequestBody DecoratedDrinkOrderRequest request) {
		return orderService.placeDecoratedDrink(request);
	}

	@PostMapping("/orders/{id}/reorder")
	public Order reorder(@PathVariable Long id) {
		return orderService.reorder(id);
	}

	@PostMapping("/orders/draft")
	public DraftOrderView startDraft(@RequestBody DraftStartRequest request) {
		return draftOrderService.startDraft(request.customerId());
	}

	@GetMapping("/orders/draft")
	public DraftOrderView currentDraft() {
		return draftOrderService.currentDraft();
	}

	@PostMapping("/orders/draft/items")
	public DraftOrderView addDraftItem(@RequestBody DraftAddItemRequest request) {
		int qty = request.quantity() == null ? 1 : request.quantity();
		return draftOrderService.addItem(request.coffeeId(), qty);
	}

	@PostMapping("/orders/draft/undo")
	public DraftOrderView undoDraftItem() {
		return draftOrderService.undoLast();
	}

	@PostMapping("/orders/draft/commit")
	public Order commitDraft(@RequestBody DraftCommitRequest request) {
		return draftOrderService.commit(request.serviceStyle());
	}

	@PostMapping("/brew")
	public String brew(@RequestBody BrewRequest request) {
		return brewService.prepare(request.drinkName(), request.serving(), request.machine());
	}
}
