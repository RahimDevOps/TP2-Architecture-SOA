package com.example.esb_service.routes;

import com.example.esb_service.dto.OrderDto;
import com.example.esb_service.processors.OrderProcessor;
import com.example.esb_service.processors.ValidationException;
import org.apache.camel.Exchange;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.model.dataformat.JsonLibrary;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class OrderRoute extends RouteBuilder {

    private final OrderProcessor orderProcessor;

    public OrderRoute(OrderProcessor orderProcessor) {
        this.orderProcessor = orderProcessor;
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

        from("platform-http:/api/v1/orders?httpMethodRestrict=GET")
                .removeHeaders("CamelHttp*")
                .setHeader(Exchange.HTTP_METHOD, constant("GET"))
                .to("{{services.order.url}}/api/v1/orders?bridgeEndpoint=true");

        from("platform-http:/api/v1/orders?httpMethodRestrict=POST")
                .unmarshal().json(JsonLibrary.Jackson, OrderDto.class)
                .process(orderProcessor)
                .marshal().json(JsonLibrary.Jackson)
                .removeHeaders("CamelHttp*")
                .setHeader(Exchange.HTTP_METHOD, constant("POST"))
                .setHeader(Exchange.CONTENT_TYPE, constant("application/json"))
                .to("{{services.order.url}}/api/v1/orders?bridgeEndpoint=true");
    }
}