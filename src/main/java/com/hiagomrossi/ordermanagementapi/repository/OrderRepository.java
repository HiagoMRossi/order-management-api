package com.hiagomrossi.ordermanagementapi.repository;

import com.hiagomrossi.ordermanagementapi.entity.Order;
import com.hiagomrossi.ordermanagementapi.enums.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<Order, Long> {

    Page<Order> findByStatus(OrderStatus status, Pageable pageable);
}
