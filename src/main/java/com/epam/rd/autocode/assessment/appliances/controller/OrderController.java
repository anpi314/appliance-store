package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.entity.Orders;
import com.epam.rd.autocode.assessment.appliances.service.CartService;
import com.epam.rd.autocode.assessment.appliances.service.OrderService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/orders")
public class OrderController {

    private final CartService cartService;
    private final OrderService orderService;
    public OrderController(CartService cartService, OrderService orderService) {
        this.cartService = cartService;
        this.orderService = orderService;
    }

    @GetMapping
    public String viewOrders(@RequestParam(defaultValue = "1") Long clientId, Model model) {
        List<Orders> orders = orderService.getOrdersByClientId(clientId);
        model.addAttribute("orders", orders);
        return "order/orders";
    }

    @PostMapping("/checkout")
    public String checkout(@RequestParam Long clientId, RedirectAttributes redirectAttributes) {
        try {
            Orders order = orderService.createOrderFromCart(clientId);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Order #" + order.getId() + " has been placed successfully!");
            return "redirect:/orders?clientId=" + clientId;
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Failed to create order: " + e.getMessage());
            return "redirect:/cart?clientId=" + clientId;
        }
    }

    @GetMapping("/{orderId}")
    public String viewOrderDetails(@PathVariable Long orderId,
                                   @RequestParam(defaultValue = "1") Long clientId,
                                   Model model) {
        Orders order = orderService.getOrderById(orderId);

        if (!order.getClient().getId().equals(clientId)) {
            throw new RuntimeException("Access denied");
        }

        model.addAttribute("order", order);
        return "order/orderDetail";}
    @PostMapping("/{orderId}/cancel")
    public String cancelOrder(@PathVariable Long orderId,
                              @RequestParam Long clientId,
                              RedirectAttributes redirectAttributes) {
        try {
            orderService.cancelOrder(orderId);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Order #" + orderId + " has been cancelled");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Failed to cancel order: " + e.getMessage());
        }
        return "redirect:/orders?clientId=" + clientId;
    }
}
