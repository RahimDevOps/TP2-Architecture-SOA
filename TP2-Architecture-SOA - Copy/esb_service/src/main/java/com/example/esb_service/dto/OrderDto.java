package com.example.esb_service.dto;

import java.util.List;

public class OrderDto {
    private String id;
    private String clientId;
    private List<String> productIds;
    private Double total;

    public OrderDto() {
    }

    public OrderDto(String id, String clientId, List<String> productIds, Double total) {
        this.id = id;
        this.clientId = clientId;
        this.productIds = productIds;
        this.total = total;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getClientId() {
        return clientId;
    }

    public void setClientId(String clientId) {
        this.clientId = clientId;
    }

    public List<String> getProductIds() {
        return productIds;
    }

    public void setProductIds(List<String> productIds) {
        this.productIds = productIds;
    }

    public Double getTotal() {
        return total;
    }

    public void setTotal(Double total) {
        this.total = total;
    }
}