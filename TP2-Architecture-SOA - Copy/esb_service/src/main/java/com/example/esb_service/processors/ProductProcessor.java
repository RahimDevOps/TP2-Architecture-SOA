package com.example.esb_service.processors;

import com.example.esb_service.dto.ProductDto;
import org.apache.camel.Exchange;
import org.apache.camel.Processor;
import org.springframework.stereotype.Component;

@Component
public class ProductProcessor implements Processor {

    @Override
    public void process(Exchange exchange) {
        ProductDto product = exchange.getIn().getBody(ProductDto.class);
        if (product == null) {
            throw new ValidationException("Product body is required");
        }
        if (product.getName() == null || product.getName().isBlank()) {
            throw new ValidationException("Product name is required");
        }
        if (product.getPrice() == null || product.getPrice() <= 0) {
            throw new ValidationException("Product price must be greater than 0");
        }
        exchange.getIn().setBody(product);
    }
}