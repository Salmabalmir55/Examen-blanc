package net.salma.exam.orderservice.queries.repositories;

import net.salma.exam.orderservice.queries.entities.Order;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderRepository extends JpaRepository<Order, String> {

    List<Order> findByCustomerIdOrderByOrderDateDesc(String customerId);
}
