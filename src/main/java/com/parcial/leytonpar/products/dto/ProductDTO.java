package com.parcial.leytonpar.products.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.math.BigDecimal;

public class ProductDTO {
    @Data
    public static class Request {
        @NotBlank(message = "Name is required")
        private String name;

        @NotBlank(message = "Description is required")
        private String description;

        @Positive(message = "Price must be positive")
        private BigDecimal price;

        @Positive(message = "Stock must be positive")
        private Integer stock;

        @NotBlank(message = "Category is required")
        private String category;
    }

    @Data
    public static class Response {
        private Long id;
        private String name;
        private String description;
        private BigDecimal price;
        private Integer stock;
        private String category;
        private boolean active;
        private Integer availableQuantity;
    }
}
