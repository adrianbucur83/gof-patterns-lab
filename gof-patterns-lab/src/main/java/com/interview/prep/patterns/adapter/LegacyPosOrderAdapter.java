package com.interview.prep.patterns.adapter;

import java.util.ArrayList;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import com.interview.prep.patterns.abstractfactory.ServiceStyle;
import com.interview.prep.patterns.web.CreateOrderRequest;
import com.interview.prep.patterns.web.OrderItemRequest;

/**
 * Adapter: converts {@link LegacyPosTicket} into our {@link CreateOrderRequest}.
 */
@Component
public class LegacyPosOrderAdapter {

	public CreateOrderRequest toCreateOrderRequest(LegacyPosTicket ticket) {
		if (ticket == null || ticket.cust() == null || ticket.skuQty() == null) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid legacy POS ticket");
		}

		Long customerId;
		try {
			customerId = Long.valueOf(ticket.cust().trim());
		}
		catch (NumberFormatException ex) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid cust: " + ticket.cust());
		}

		List<OrderItemRequest> items = new ArrayList<>();
		for (String pair : ticket.skuQty().split(",")) {
			String[] parts = pair.trim().split(":");
			if (parts.length != 2) {
				throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid skuQty pair: " + pair);
			}
			try {
				items.add(new OrderItemRequest(Long.valueOf(parts[0].trim()), Integer.parseInt(parts[1].trim())));
			}
			catch (NumberFormatException ex) {
				throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid skuQty pair: " + pair);
			}
		}

		ServiceStyle style = "DINE".equalsIgnoreCase(ticket.mode())
				? ServiceStyle.DINE_IN
				: ServiceStyle.TAKEAWAY;

		return new CreateOrderRequest(customerId, items, style);
	}
}
