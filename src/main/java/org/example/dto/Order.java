package org.example.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public class Order {
    private final String id = UUID.randomUUID().toString();
    private String customerId;
    private String sku;
    private int quantity;
    private BigDecimal unitPrice;
    private String status = "CREATED";
    private final Instant createdAt = Instant.now();

    public Order(String customerId, String sku, int quantity, BigDecimal unitPrice) {
        this.customerId = customerId;
        this.sku = sku;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
    }

    public String getId() { return id; }
    public String getCustomerId() { return customerId; }
    public String getSku() { return sku; }
    public int getQuantity() { return quantity; }
    public BigDecimal getUnitPrice() { return unitPrice; }
    public String getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
    public void setStatus(String status) { this.status = status; }
}
