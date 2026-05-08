package com.parcial.leytonpar.orders.repository;

import com.parcial.leytonpar.orders.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByUserId(Long userId);

    @Query("select coalesce(sum(o.total), 0) from Order o")
    BigDecimal sumTotalSales();
}
