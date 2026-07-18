package com.interview.prep.patterns.web;

import com.interview.prep.patterns.abstractfactory.ServiceStyle;

public record ComboOrderRequest(Long customerId, String combo, ServiceStyle serviceStyle) {
}
