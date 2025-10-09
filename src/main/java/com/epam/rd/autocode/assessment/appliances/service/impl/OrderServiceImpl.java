package com.epam.rd.autocode.assessment.appliances.service.impl;

import com.epam.rd.autocode.assessment.appliances.entity.*;
import com.epam.rd.autocode.assessment.appliances.repository.CartItemRepository;
import com.epam.rd.autocode.assessment.appliances.repository.ClientRepository;
import com.epam.rd.autocode.assessment.appliances.repository.OrderRepository;
import com.epam.rd.autocode.assessment.appliances.service.OrderService;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
public class OrderServiceImpl implements OrderService {
    private final OrderRepository orderRepository;

    private final CartItemRepository cartRepository;

    private final ClientRepository clientRepository;

    public OrderServiceImpl(OrderRepository orderRepository, CartItemRepository cartRepository, ClientRepository clientRepository) {
        this.orderRepository = orderRepository;
        this.cartRepository = cartRepository;
        this.clientRepository = clientRepository;
    }

    public Orders createOrderFromCart(Long clientId) {
        Client client = clientRepository.findById(clientId)
                .orElseThrow(() -> new RuntimeException("Client not found"));

        List<CartItem> cartItems = cartRepository.findByClientId(clientId);

        if (cartItems.isEmpty()) {
            throw new RuntimeException("Cart is empty");
        }

        Orders order = new Orders();
        order.setClient(client);
        order.setStatus(OrderStatus.PROCESSING);

        List<OrderRow> orderRows = new ArrayList<>();
        for (CartItem cartItem : cartItems) {
            OrderRow orderRow = new OrderRow();
            orderRow.setAppliance(cartItem.getAppliance());
            orderRow.setQuantity(Long.valueOf(cartItem.getQuantity()));
            orderRow.setUnitPrice(cartItem.getAppliance().getPrice());
            orderRows.add(orderRow);
        }

        order.setOrderRows(orderRows);

        Orders savedOrder = orderRepository.save(order);

        cartRepository.deleteAll(cartItems);

        return savedOrder;
    }

    public void cancelOrder(Long orderId) {
        Orders order = getOrderById(orderId);

        if (order.getStatus() == OrderStatus.CANCELLED) {
            throw new RuntimeException("Order is already cancelled");
        }

        if (order.getStatus() == OrderStatus.CONFIRMED) {
            throw new RuntimeException("Cannot cancel confirmed order");
        }

        order.setStatus(OrderStatus.CANCELLED);
        orderRepository.save(order);
    }

    public List<Orders> getOrdersByClientId(Long clientId) {
        return orderRepository.findByClientIdOrderByIdDesc(clientId);
    }

    public Orders getOrderById(Long orderId) {
        return orderRepository.findByIdWithRows(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));
    }


}
