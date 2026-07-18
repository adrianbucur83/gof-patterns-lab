package com.interview.prep.patterns.adapter;

/**
 * Adaptee: legacy POS payload we cannot change.
 * cust = customer id as string, skuQty = "coffeeId:qty,coffeeId:qty", mode = TOGO|DINE.
 */
public record LegacyPosTicket(String cust, String skuQty, String mode) {
}
