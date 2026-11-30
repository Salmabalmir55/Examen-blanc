package net.salma.exam.customerservice.queries.handlers;

import net.salma.exam.commonapi.ResourceNotFoundException;
import net.salma.exam.commonapi.customer.CustomerDTO;
import net.salma.exam.commonapi.customer.GetAllCustomersQuery;
import net.salma.exam.commonapi.customer.GetCustomerByIdQuery;
import net.salma.exam.customerservice.queries.entities.Customer;
import net.salma.exam.customerservice.queries.repositories.CustomerRepository;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Gestionnaire de requêtes : répond aussi aux autres micro-services (Order-Service) via Axon Server.
 */
@Component
public class CustomerQueryHandler {

    private final CustomerRepository customerRepository;

    public CustomerQueryHandler(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    @QueryHandler
    public List<CustomerDTO> on(GetAllCustomersQuery query) {
        return customerRepository.findAll().stream().map(Customer::toDTO).toList();
    }

    @QueryHandler
    public CustomerDTO on(GetCustomerByIdQuery query) {
        return customerRepository.findById(query.id()).map(Customer::toDTO)
                .orElseThrow(() -> new ResourceNotFoundException("Client introuvable : " + query.id()));
    }
}
