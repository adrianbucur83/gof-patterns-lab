package com.interview.prep.patterns.domain;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Order {

	private Long id;
	private Long customerId;
	private String customerName;
	private final List<OrderLineItem> items = new ArrayList<>();
	private OrderStatus status;
	private BigDecimal total;
	private LocalDateTime createdAt;
	private String cup;
	private String loyaltyPerk;
	private String discountApplied;
	private String paymentMethod;

	public Order() {
	}

	public Order(Long id, Long customerId, String customerName, OrderStatus status, BigDecimal total,
			LocalDateTime createdAt) {
		this.id = id;
		this.customerId = customerId;
		this.customerName = customerName;
		this.status = status;
		this.total = total;
		this.createdAt = createdAt;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public Long getCustomerId() {
		return customerId;
	}

	public void setCustomerId(Long customerId) {
		this.customerId = customerId;
	}

	public String getCustomerName() {
		return customerName;
	}

	public void setCustomerName(String customerName) {
		this.customerName = customerName;
	}

	public List<OrderLineItem> getItems() {
		return List.copyOf(items);
	}

	public void addItem(OrderLineItem item) {
		items.add(item);
	}

	public void removeLastItem() {
		if (!items.isEmpty()) {
			items.remove(items.size() - 1);
		}
	}

	public void replaceItems(List<OrderLineItem> newItems) {
		items.clear();
		items.addAll(newItems);
	}

	public OrderStatus getStatus() {
		return status;
	}

	public void setStatus(OrderStatus status) {
		this.status = status;
	}

	public BigDecimal getTotal() {
		return total;
	}

	public void setTotal(BigDecimal total) {
		this.total = total;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(LocalDateTime createdAt) {
		this.createdAt = createdAt;
	}

	public String getCup() {
		return cup;
	}

	public void setCup(String cup) {
		this.cup = cup;
	}

	public String getLoyaltyPerk() {
		return loyaltyPerk;
	}

	public void setLoyaltyPerk(String loyaltyPerk) {
		this.loyaltyPerk = loyaltyPerk;
	}

	public String getDiscountApplied() {
		return discountApplied;
	}

	public void setDiscountApplied(String discountApplied) {
		this.discountApplied = discountApplied;
	}

	public String getPaymentMethod() {
		return paymentMethod;
	}

	public void setPaymentMethod(String paymentMethod) {
		this.paymentMethod = paymentMethod;
	}

	/**
	 * Prototype: clone this order as a fresh NEW order (no id — store assigns one).
	 * Line items are copied; mutable list is not shared with the original.
	 */
	public Order copyAsNew() {
		Order copy = new Order();
		copy.setCustomerId(customerId);
		copy.setCustomerName(customerName);
		copy.setStatus(OrderStatus.NEW);
		copy.setCreatedAt(LocalDateTime.now());
		copy.setTotal(total);
		copy.setCup(cup);
		copy.setLoyaltyPerk(loyaltyPerk);
		for (OrderLineItem item : items) {
			copy.addItem(item);
		}
		return copy;
	}
}
