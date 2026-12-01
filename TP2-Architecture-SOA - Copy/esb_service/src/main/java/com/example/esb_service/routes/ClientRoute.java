package com.example.esb_service.routes;

import com.example.esb_service.dto.ClientDto;
import com.example.esb_service.processors.ClientProcessor;
import com.example.esb_service.processors.ValidationException;
import org.apache.camel.Exchange;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.model.dataformat.JsonLibrary;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class ClientRoute extends RouteBuilder {

    private final ClientProcessor clientProcessor;

    public ClientRoute(ClientProcessor clientProcessor) {
        this.clientProcessor = clientProcessor;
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

        from("platform-http:/api/v1/clients?httpMethodRestrict=GET")
                .removeHeaders("CamelHttp*")
                .setHeader(Exchange.HTTP_METHOD, constant("GET"))
                .to("{{services.client.url}}/api/v1/clients?bridgeEndpoint=true");

        from("platform-http:/api/v1/clients?httpMethodRestrict=POST")
                .unmarshal().json(JsonLibrary.Jackson, ClientDto.class)
                .process(clientProcessor)
                .marshal().json(JsonLibrary.Jackson)
                .removeHeaders("CamelHttp*")
                .setHeader(Exchange.HTTP_METHOD, constant("POST"))
                .setHeader(Exchange.CONTENT_TYPE, constant("application/json"))
                .to("{{services.client.url}}/api/v1/clients?bridgeEndpoint=true");
    }
}