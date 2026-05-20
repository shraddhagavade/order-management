package com.itk.orders.repository;

import com.itk.orders.entity.StoreOrder;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<StoreOrder, Long> {
}
