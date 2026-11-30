package net.salma.exam.customerservice.queries.repositories;

import net.salma.exam.customerservice.queries.entities.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerRepository extends JpaRepository<Customer, String> {
}
