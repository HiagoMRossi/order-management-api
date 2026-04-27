package com.hiagomrossi.ordermanagementapi.repository;

import com.hiagomrossi.ordermanagementapi.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerRepository extends JpaRepository<Customer, Long> {

    boolean existsByEmail(String email);
}
