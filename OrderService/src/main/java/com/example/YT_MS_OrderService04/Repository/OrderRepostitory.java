package com.example.YT_MS_OrderService04.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.YT_MS_OrderService04.Model.Order;

@Repository
public interface OrderRepostitory extends JpaRepository<Order, Long>{

}
