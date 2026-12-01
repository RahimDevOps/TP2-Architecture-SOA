package com.example.esb_service.routes;

import com.example.esb_service.dto.ProductDto;
import com.example.esb_service.processors.ProductProcessor;
import com.example.esb_service.processors.ValidationException;
import org.apache.camel.Exchange;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.model.dataformat.JsonLibrary;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class ProductRoute extends RouteBuilder {

    private final ProductProcessor productProcessor;

    public ProductRoute(ProductProcessor productProcessor) {
        this.productProcessor = productProcessor;
    }

    @Override
    public void configure() {
        onException(ValidationException.class)
                .handled(true)
                .setHeader(Exchange.HTTP_RESPONSE_CODE, constant(400))
                .setHeader(Exchange.CONTENT_TYPE, constant("application/json"))
                .process(exchange -> {
                    Exception ex = exchange.getProperty(Exchange.EXCEPTION_CAUGHT, Exception.class);
                    String msg = ex != null && ex.getMessage() != null ? ex.getMessage() : "Invalid request";
                    exchange.getIn().setBody(Map.of("error", msg));
                })
                .marshal().json(JsonLibrary.Jackson);

        from("platform-http:/api/v1/products?httpMethodRestrict=GET")
                .removeHeaders("CamelHttp*")
                .setHeader(Exchange.HTTP_METHOD, constant("GET"))
                .to("{{services.product.url}}/api/v1/products?bridgeEndpoint=true");

        from("platform-http:/api/v1/products?httpMethodRestrict=POST")
                .unmarshal().json(JsonLibrary.Jackson, ProductDto.class)
                .process(productProcessor)
                .marshal().json(JsonLibrary.Jackson)
                .removeHeaders("CamelHttp*")
                .setHeader(Exchange.HTTP_METHOD, constant("POST"))
                .setHeader(Exchange.CONTENT_TYPE, constant("application/json"))
                .to("{{services.product.url}}/api/v1/products?bridgeEndpoint=true");
    }
}