package net.salma.exam.orderservice.queries.handlers;

import net.salma.exam.commonapi.ResourceNotFoundException;
import net.salma.exam.commonapi.order.GetAllOrdersQuery;
import net.salma.exam.commonapi.order.GetOrderByIdQuery;
import net.salma.exam.commonapi.order.GetOrdersByCustomerQuery;
import net.salma.exam.commonapi.order.OrderDTO;
import net.salma.exam.orderservice.queries.entities.Order;
import net.salma.exam.orderservice.queries.repositories.OrderRepository;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
@Transactional(readOnly = true)
public class OrderQueryHandler {

    private final OrderRepository orderRepository;

    public OrderQueryHandler(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @QueryHandler
    public List<OrderDTO> on(GetAllOrdersQuery query) {
        return orderRepository.findAll(Sort.by(Sort.Direction.DESC, "orderDate")).stream()
                .map(Order::toDTO).toList();
    }

    @QueryHandler
    public OrderDTO on(GetOrderByIdQuery query) {
        return orderRepository.findById(query.id()).map(Order::toDTO)
                .orElseThrow(() -> new ResourceNotFoundException("Commande introuvable : " + query.id()));
    }

    @QueryHandler
    public List<OrderDTO> on(GetOrdersByCustomerQuery query) {
        return orderRepository.findByCustomerIdOrderByOrderDateDesc(query.customerId()).stream()
                .map(Order::toDTO).toList();
    }
}
