package net.salma.exam.orderqueryservice.repositories;

import net.salma.exam.orderqueryservice.entities.Order;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderRepository extends JpaRepository<Order, String> {

    List<Order> findByCustomerIdOrderByOrderDateDesc(String customerId);
}
