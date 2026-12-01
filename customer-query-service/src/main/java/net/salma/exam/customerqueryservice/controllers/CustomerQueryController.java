package net.salma.exam.customerqueryservice.controllers;

import net.salma.exam.commonapi.customer.CustomerDTO;
import net.salma.exam.commonapi.customer.Customers;
import net.salma.exam.commonapi.customer.GetAllCustomersQuery;
import net.salma.exam.commonapi.customer.GetCustomerByIdQuery;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * Partie requête : les lectures passent par le bus de requêtes.
 */
@RestController
@RequestMapping("/queries/customers")
public class CustomerQueryController {

    private final QueryGateway queryGateway;

    public CustomerQueryController(QueryGateway queryGateway) {
        this.queryGateway = queryGateway;
    }

    @GetMapping
    public CompletableFuture<List<CustomerDTO>> all() {
        return queryGateway.query(new GetAllCustomersQuery(), ResponseTypes.instanceOf(Customers.class))
                .thenApply(Customers::items);
    }

    @GetMapping("/{id}")
    public CompletableFuture<CustomerDTO> byId(@PathVariable String id) {
        return queryGateway.query(new GetCustomerByIdQuery(id), ResponseTypes.instanceOf(CustomerDTO.class));
    }
}
