package com.epam.rd.autocode.assessment.appliances.service;

import com.epam.rd.autocode.assessment.appliances.entity.OrderStatus;
import com.epam.rd.autocode.assessment.appliances.entity.Orders;

import java.util.List;
import java.util.Map;


public interface OrderService {
    public List<Orders> getOrdersByClientId(Long clientId);

    public Map<String, Object> getOrderStatistics();
    public Orders createOrderFromCart(Long clientId);

    public Orders getOrderById(Long orderId);

    public void cancelOrder(Long orderId);

    List<Orders> getAllOrders();

    List<Orders> getOrdersByStatus(OrderStatus status);

    Orders confirmOrder(Long orderId);

    Orders cancelOrderByEmployee(Long orderId);
}
