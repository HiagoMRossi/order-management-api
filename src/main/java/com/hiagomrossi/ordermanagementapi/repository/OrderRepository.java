package com.hiagomrossi.ordermanagementapi.repository;

import com.hiagomrossi.ordermanagementapi.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<Order, Long> {
}
