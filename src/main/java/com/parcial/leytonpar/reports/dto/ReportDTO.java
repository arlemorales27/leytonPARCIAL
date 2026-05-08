package com.parcial.leytonpar.reports.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class ReportDTO {
    private BigDecimal totalSales;
    private long totalProducts;
    private long totalUsers;
}
