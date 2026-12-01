package com.example.esb_service.processors;

import com.example.esb_service.dto.OrderDto;
import org.apache.camel.Exchange;
import org.apache.camel.Processor;
import org.springframework.stereotype.Component;

@Component
public class OrderProcessor implements Processor {

    @Override
    public void process(Exchange exchange) {
        OrderDto order = exchange.getIn().getBody(OrderDto.class);
        if (order == null) {
            throw new ValidationException("Order body is required");
        }
        if (order.getClientId() == null || order.getClientId().isBlank()) {
            throw new ValidationException("clientId is required");
        }
        if (order.getProductIds() == null || order.getProductIds().isEmpty()) {
            throw new ValidationException("productIds must not be empty");
        }
        for (String productId : order.getProductIds()) {
            if (productId == null || productId.isBlank()) {
                throw new ValidationException("productIds must not contain blank values");
            }
        }
        exchange.getIn().setBody(order);
    }
}