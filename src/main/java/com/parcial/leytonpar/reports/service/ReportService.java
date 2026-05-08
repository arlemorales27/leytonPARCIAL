package com.parcial.leytonpar.reports.service;

import com.parcial.leytonpar.orders.repository.OrderRepository;
import com.parcial.leytonpar.products.repository.ProductRepository;
import com.parcial.leytonpar.reports.dto.ReportDTO;
import com.parcial.leytonpar.users.repository.UserRepository;
import org.springframework.stereotype.Service;

@Service
public class ReportService {
    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    public ReportService(OrderRepository orderRepository, ProductRepository productRepository, UserRepository userRepository) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
    }

    public ReportDTO getSummary() {
        ReportDTO report = new ReportDTO();
        report.setTotalSales(orderRepository.sumTotalSales());
        report.setTotalUsers(userRepository.count());
        report.setTotalProducts(productRepository.countByActiveTrue());
        return report;
    }
}
