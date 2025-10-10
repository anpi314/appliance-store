package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.entity.Orders;
import com.epam.rd.autocode.assessment.appliances.service.CartService;
import com.epam.rd.autocode.assessment.appliances.service.OrderService;
import com.epam.rd.autocode.assessment.appliances.util.SecurityUtils;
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
    private final SecurityUtils securityUtils;
    public OrderController(CartService cartService, OrderService orderService, SecurityUtils securityUtils) {
        this.cartService = cartService;
        this.orderService = orderService;
        this.securityUtils = securityUtils;
    }

    @GetMapping
    public String viewOrders(Model model) {
        Long clientId = securityUtils.getCurrentClientId();
        List<Orders> orders = orderService.getOrdersByClientId(clientId);
        model.addAttribute("orders", orders);
        return "order/orders";
    }


    @PostMapping("/checkout")
    public String checkout(RedirectAttributes redirectAttributes) {
        try {
            Long clientId = securityUtils.getCurrentClientId();
            Orders order = orderService.createOrderFromCart(clientId);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Order #" + order.getId() + " has been placed successfully!");
            return "redirect:/orders";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Failed to create order: " + e.getMessage());
            return "redirect:/cart";
        }
    }


    @PostMapping("/{orderId}/cancel")
    public String cancelOrder(@PathVariable Long orderId, RedirectAttributes redirectAttributes) {
        try {
            Long clientId = securityUtils.getCurrentClientId();
            Orders order = orderService.getOrderById(orderId);

            if (!order.getClient().getId().equals(clientId)) {
                throw new RuntimeException("Access denied");
            }

            orderService.cancelOrder(orderId);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Order #" + orderId + " has been cancelled");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Failed to cancel order: " + e.getMessage());
        }
        return "redirect:/orders";
    }
}
