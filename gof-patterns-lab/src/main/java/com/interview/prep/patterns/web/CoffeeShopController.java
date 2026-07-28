package com.interview.prep.patterns.web;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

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
import com.interview.prep.patterns.interpreter.DrinkSpec;
import com.interview.prep.patterns.interpreter.DrinkSpecInterpreter;
import com.interview.prep.patterns.iterator.ReceiptPrinter;
import com.interview.prep.patterns.mediator.BaristaStation;
import com.interview.prep.patterns.mediator.CashierStation;
import com.interview.prep.patterns.mediator.OrderFloorMediator;
import com.interview.prep.patterns.memento.MementoDraftService;
import com.interview.prep.patterns.observer.OrderStatusPublisher;
import com.interview.prep.patterns.proxy.LazyCoffeeMenuProxy;
import com.interview.prep.patterns.service.OrderService;
import com.interview.prep.patterns.service.OrderService.ComboSummary;
import com.interview.prep.patterns.state.OrderStateMachine;
import com.interview.prep.patterns.strategy.PaymentResult;
import com.interview.prep.patterns.strategy.PaymentService;
import com.interview.prep.patterns.templatemethod.BrewRecipeService;
import com.interview.prep.patterns.visitor.MenuAnalytics;
import com.interview.prep.patterns.visitor.MenuAnalyticsResult;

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
	private final DrinkSpecInterpreter drinkSpecInterpreter;
	private final ReceiptPrinter receiptPrinter;
	private final CashierStation cashierStation;
	private final BaristaStation baristaStation;
	private final OrderFloorMediator orderFloorMediator;
	private final MementoDraftService mementoDraftService;
	private final OrderStatusPublisher orderStatusPublisher;
	private final OrderStateMachine orderStateMachine;
	private final PaymentService paymentService;
	private final BrewRecipeService brewRecipeService;
	private final MenuAnalytics menuAnalytics;

	public CoffeeShopController(OrderService orderService, LegacyPosOrderAdapter legacyPosOrderAdapter,
			BrewService brewService, CoffeeShopFacade coffeeShopFacade, DrinkAttributePool drinkAttributes,
			LazyCoffeeMenuProxy coffeeMenu, DraftOrderService draftOrderService,
			DrinkSpecInterpreter drinkSpecInterpreter, ReceiptPrinter receiptPrinter,
			CashierStation cashierStation, BaristaStation baristaStation, OrderFloorMediator orderFloorMediator,
			MementoDraftService mementoDraftService, OrderStatusPublisher orderStatusPublisher,
			OrderStateMachine orderStateMachine, PaymentService paymentService,
			BrewRecipeService brewRecipeService, MenuAnalytics menuAnalytics) {
		this.orderService = orderService;
		this.legacyPosOrderAdapter = legacyPosOrderAdapter;
		this.brewService = brewService;
		this.coffeeShopFacade = coffeeShopFacade;
		this.drinkAttributes = drinkAttributes;
		this.coffeeMenu = coffeeMenu;
		this.draftOrderService = draftOrderService;
		this.drinkSpecInterpreter = drinkSpecInterpreter;
		this.receiptPrinter = receiptPrinter;
		this.cashierStation = cashierStation;
		this.baristaStation = baristaStation;
		this.orderFloorMediator = orderFloorMediator;
		this.mementoDraftService = mementoDraftService;
		this.orderStatusPublisher = orderStatusPublisher;
		this.orderStateMachine = orderStateMachine;
		this.paymentService = paymentService;
		this.brewRecipeService = brewRecipeService;
		this.menuAnalytics = menuAnalytics;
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

	@PostMapping("/orders/interpreted")
	public Order placeInterpretedDrink(@RequestBody InterpretedDrinkRequest request) {
		try {
			DrinkSpec spec = drinkSpecInterpreter.interpret(request.spec());
			return orderService.placeCustomDrink(new CustomDrinkOrderRequest(
					request.customerId(),
					spec.size(),
					request.milk(),
					spec.shots(),
					request.syrup(),
					request.serviceStyle()));
		} catch (IllegalArgumentException ex) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, ex.getMessage());
		}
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

	@GetMapping("/orders/{id}/receipt")
	public Map<String, String> receipt(@PathVariable Long id) {
		return Map.of("receipt", receiptPrinter.print(orderService.getOrder(id)));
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

	@PostMapping("/orders/memento-draft")
	public MementoDraftService.DraftOrderView startMementoDraft(@RequestBody DraftStartRequest request) {
		return mementoDraftService.startDraft(request.customerId());
	}

	@GetMapping("/orders/memento-draft")
	public MementoDraftService.DraftOrderView currentMementoDraft() {
		return mementoDraftService.current();
	}

	@PostMapping("/orders/memento-draft/items")
	public MementoDraftService.DraftOrderView addMementoDraftItem(@RequestBody DraftAddItemRequest request) {
		int qty = request.quantity() == null ? 1 : request.quantity();
		return mementoDraftService.addItem(request.coffeeId(), qty);
	}

	@PostMapping("/orders/memento-draft/undo")
	public MementoDraftService.DraftOrderView undoMementoDraft() {
		return mementoDraftService.undoToCheckpoint();
	}

	@PostMapping("/orders/memento-draft/commit")
	public Order commitMementoDraft(@RequestBody DraftCommitRequest request) {
		return mementoDraftService.commit(request.serviceStyle());
	}

	@PostMapping("/floor/cashier/{orderId}/pay")
	public List<String> cashierPay(@PathVariable Long orderId) {
		cashierStation.acceptPayment(orderId);
		return orderFloorMediator.lastEvents();
	}

	@PostMapping("/floor/barista/{orderId}/prepare")
	public List<String> baristaPrepare(@PathVariable Long orderId) {
		baristaStation.startPreparing(orderId);
		return orderFloorMediator.lastEvents();
	}

	@PostMapping("/floor/barista/{orderId}/ready")
	public List<String> baristaReady(@PathVariable Long orderId) {
		baristaStation.markReady(orderId);
		return orderFloorMediator.lastEvents();
	}

	@PostMapping("/orders/{id}/pay")
	public PaymentResult pay(@PathVariable Long id, @RequestBody PaymentRequest request) {
		try {
			return paymentService.pay(id, request.method());
		} catch (IllegalArgumentException | IllegalStateException ex) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, ex.getMessage());
		}
	}

	@PostMapping("/orders/{id}/advance")
	public Order advance(@PathVariable Long id, @RequestBody AdvanceRequest request) {
		try {
			return orderStateMachine.advance(orderService.getOrder(id), request.action());
		} catch (IllegalArgumentException | IllegalStateException ex) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, ex.getMessage());
		}
	}

	@GetMapping("/notifications")
	public List<String> notifications() {
		return orderStatusPublisher.drainEvents();
	}

	@PostMapping("/brew")
	public String brew(@RequestBody BrewRequest request) {
		return brewService.prepare(request.drinkName(), request.serving(), request.machine());
	}

	@PostMapping("/brew/recipe")
	public String brewRecipe(@RequestBody RecipeBrewRequest request) {
		try {
			return brewRecipeService.brew(request.drinkName(), request.style());
		} catch (IllegalArgumentException ex) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, ex.getMessage());
		}
	}

	@GetMapping("/analytics/menu")
	public MenuAnalyticsResult menuAnalytics() {
		return menuAnalytics.analyzeMenu();
	}

	@GetMapping("/analytics/orders/{id}")
	public MenuAnalyticsResult orderAnalytics(@PathVariable Long id) {
		return menuAnalytics.analyzeOrder(orderService.getOrder(id));
	}
}
