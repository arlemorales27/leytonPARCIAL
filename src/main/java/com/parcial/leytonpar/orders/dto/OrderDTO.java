package com.parcial.leytonpar.orders.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class OrderDTO {
    @Data
    public static class Request {
        @NotNull(message = "User id is required")
        private Long userId;

        @NotNull(message = "Product id is required")
        private Long productId;

        @NotNull(message = "Quantity is required")
        @Positive(message = "Quantity must be positive")
        private Integer quantity;
    }

    @Data
    public static class Response {
        private Long id;
        private Long userId;
        private Long productId;
        private Integer quantity;
        private BigDecimal unitPrice;
        private BigDecimal total;
        private LocalDateTime createdAt;
    }
}
