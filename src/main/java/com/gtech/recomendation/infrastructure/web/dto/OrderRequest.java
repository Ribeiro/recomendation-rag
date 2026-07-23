package com.gtech.recomendation.infrastructure.web.dto;

import com.gtech.recomendation.domain.model.Order;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.UUID;

public record OrderRequest(
        @NotNull UUID orderId,

        @NotNull UUID customerId,

        @NotBlank
        @Size(max = 200)
        String itemName,

        @Size(max = 100)
        String itemCategory,

        @Size(max = 200)
        String itemLocation
) {
    public Order toDomain() {
        return new Order(orderId, customerId, itemName, itemCategory, itemLocation);
    }
}