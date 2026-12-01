package net.salma.exam.orderqueryservice.controllers;

import net.salma.exam.commonapi.order.GetAllOrdersQuery;
import net.salma.exam.commonapi.order.GetOrderByIdQuery;
import net.salma.exam.commonapi.order.GetOrdersByCustomerQuery;
import net.salma.exam.commonapi.order.OrderDTO;
import net.salma.exam.commonapi.order.Orders;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/queries/orders")
public class OrderQueryController {

    private final QueryGateway queryGateway;

    public OrderQueryController(QueryGateway queryGateway) {
        this.queryGateway = queryGateway;
    }

    @GetMapping
    public CompletableFuture<List<OrderDTO>> all() {
        return queryGateway.query(new GetAllOrdersQuery(), ResponseTypes.instanceOf(Orders.class))
                .thenApply(Orders::items);
    }

    @GetMapping("/{id}")
    public CompletableFuture<OrderDTO> byId(@PathVariable String id) {
        return queryGateway.query(new GetOrderByIdQuery(id), ResponseTypes.instanceOf(OrderDTO.class));
    }

    @GetMapping("/customer/{customerId}")
    public CompletableFuture<List<OrderDTO>> byCustomer(@PathVariable String customerId) {
        return queryGateway.query(new GetOrdersByCustomerQuery(customerId), ResponseTypes.instanceOf(Orders.class))
                .thenApply(Orders::items);
    }
}
