package com.example.esb_service.processors;

import com.example.esb_service.dto.ClientDto;
import org.apache.camel.Exchange;
import org.apache.camel.Processor;
import org.springframework.stereotype.Component;

@Component
public class ClientProcessor implements Processor {

    @Override
    public void process(Exchange exchange) {
        ClientDto client = exchange.getIn().getBody(ClientDto.class);
        if (client == null) {
            throw new ValidationException("Client body is required");
        }
        if (client.getName() == null || client.getName().isBlank()) {
            throw new ValidationException("Client name is required");
        }
        if (client.getEmail() == null || !client.getEmail().contains("@")) {
            throw new ValidationException("Valid client email is required");
        }
        exchange.getIn().setBody(client);
    }
}