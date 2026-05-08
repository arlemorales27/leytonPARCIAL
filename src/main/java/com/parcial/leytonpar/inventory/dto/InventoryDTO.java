package com.parcial.leytonpar.inventory.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Data;

import java.time.LocalDateTime;

public class InventoryDTO {
    @Data
    public static class Request {
        @NotNull(message = "Product id is required")
        private Long productId;

        @NotNull(message = "Available quantity is required")
        @PositiveOrZero(message = "Available quantity must be zero or positive")
        private Integer availableQuantity;
    }

    @Data
    public static class MovementRequest {
        @NotNull(message = "Quantity change is required")
        private Integer quantityChange;
    }

    @Data
    public static class Response {
        private Long id;
        private Long productId;
        private String productName;
        private Integer availableQuantity;
        private LocalDateTime lastUpdated;
    }
}
