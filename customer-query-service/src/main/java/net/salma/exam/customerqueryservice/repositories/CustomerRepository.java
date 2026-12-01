package net.salma.exam.customerqueryservice.repositories;

import net.salma.exam.customerqueryservice.entities.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerRepository extends JpaRepository<Customer, String> {
}
