package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.aspect.EventType;
import com.epam.rd.autocode.assessment.appliances.aspect.LogEvent;
import com.epam.rd.autocode.assessment.appliances.entity.OrderStatus;
import com.epam.rd.autocode.assessment.appliances.entity.Orders;
import com.epam.rd.autocode.assessment.appliances.service.CartService;
import com.epam.rd.autocode.assessment.appliances.service.OrderService;
import com.epam.rd.autocode.assessment.appliances.util.SecurityUtils;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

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
    public String viewOrders(Model model, Locale locale) {
        Long clientId = securityUtils.getCurrentClientId();
        List<Orders> orders = orderService.getOrdersByClientId(clientId);
        model.addAttribute("orders", orders);
        model.addAttribute("isEmployeeView", false);
        model.addAttribute("currentLocale", locale);
        return "order/orders";
    }


    @PostMapping("/checkout")
    @LogEvent(value = EventType.ORDER_CREATED, description = "Create order from cart")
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
    @LogEvent(value = EventType.ORDER_CANCELLED, description = "Cancel order")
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

    @GetMapping("/all")
    @PreAuthorize("hasRole('EMPLOYEE')")
    public String viewAllOrders(Model model, Locale locale) {
        List<Orders> orders = orderService.getAllOrders();
        Map<String, Object> statistics = orderService.getOrderStatistics();
        List<Long> processingOrderIds = orders.stream()
                .filter(order -> order.getStatus() == OrderStatus.PROCESSING)
                .map(Orders::getId)
                .collect(Collectors.toList());

        model.addAttribute("orders", orders);
        model.addAttribute("statistics", statistics);
        model.addAttribute("processingOrderIds", processingOrderIds);
        model.addAttribute("hasProcessingOrders", !processingOrderIds.isEmpty());
        model.addAttribute("statuses", OrderStatus.values());
        model.addAttribute("isEmployeeView", true);
        model.addAttribute("currentLocale", locale);
        return "order/employeeOrder";
    }

    @GetMapping("/all/status/{status}")
    @PreAuthorize("hasRole('EMPLOYEE')")
    public String viewOrdersByStatus(@PathVariable OrderStatus status, Model model, Locale locale) {
        List<Orders> orders = orderService.getOrdersByStatus(status);
        List<Orders> allOrders = orderService.getAllOrders();
        Map<String, Object> statistics = orderService.getOrderStatistics();
        model.addAttribute("orders", orders);
        model.addAttribute("currentStatus", status);
        model.addAttribute("statuses", OrderStatus.values());
        model.addAttribute("isEmployeeView", true);
        model.addAttribute("currentLocale", locale);
        return "order/employeeOrder";
    }


    @PostMapping("/{orderId}/confirm")
    @PreAuthorize("hasRole('EMPLOYEE')")
    @LogEvent(value = EventType.ORDER_CONFIRMED, description = "Confirm order")
    public String confirmOrder(@PathVariable Long orderId,
                               @RequestParam(required = false) String returnUrl,
                               RedirectAttributes redirectAttributes) {
        try {
            Orders order = orderService.confirmOrder(orderId);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Order #" + orderId + " has been confirmed successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Failed to confirm order: " + e.getMessage());
        }

        return determineRedirectUrl(returnUrl);
    }

    @PostMapping("/{orderId}/cancel-by-employee")
    @PreAuthorize("hasRole('EMPLOYEE')")
    public String cancelOrderByEmployee(@PathVariable Long orderId,
                                        @RequestParam(required = false) String returnUrl,
                                        RedirectAttributes redirectAttributes) {
        try {
            Orders order = orderService.cancelOrderByEmployee(orderId);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Order #" + orderId + " has been cancelled");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Failed to cancel order: " + e.getMessage());
        }

        return determineRedirectUrl(returnUrl);
    }

    private String determineRedirectUrl(String returnUrl) {
        if (returnUrl != null && !returnUrl.isEmpty()) {
            return "redirect:" + returnUrl;
        }
        return "redirect:/orders/all";
    }

    @PostMapping("/batch-confirm")
    @PreAuthorize("hasRole('EMPLOYEE')")
    public String confirmBatchOrders(@RequestParam String orderIds,
                                     @RequestParam(required = false) String returnUrl,
                                     RedirectAttributes redirectAttributes) {
        try {
            String[] ids = orderIds.split(",");
            int confirmedCount = 0;

            for (String idStr : ids) {
                try {
                    Long orderId = Long.parseLong(idStr.trim());
                    orderService.confirmOrder(orderId);
                    confirmedCount++;
                } catch (NumberFormatException e) {
                }
            }

            redirectAttributes.addFlashAttribute("successMessage",
                    "Successfully confirmed " + confirmedCount + " order(s)");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Failed to confirm orders: " + e.getMessage());
        }

        return determineRedirectUrl(returnUrl);
    }
}
