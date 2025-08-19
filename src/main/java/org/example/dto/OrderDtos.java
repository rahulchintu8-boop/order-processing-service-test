package org.example.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.util.List;

public class OrderDtos {

    public record OrderRequest(
            @NotBlank String customerId,
            @NotBlank String sku,
            @Positive @NotNull Integer quantity,
            @Positive @NotNull BigDecimal unitPrice
    ) {}

    public record OrderResponse(
            @NotNull String orderId,
            @NotBlank String status
    ) {}

    public record BulkOrderRequest(
            @NotEmpty List<@Valid OrderRequest> orders
    ) {}
}
