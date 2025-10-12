package com.epam.rd.autocode.assessment.appliances.controller;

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

    @GetMapping("/all")
    @PreAuthorize("hasRole('EMPLOYEE')")
    public String viewAllOrders(Model model) {
        List<Orders> orders = orderService.getAllOrders();
        addOrderStatisticsToModel(model, orders);
        model.addAttribute("orders", orders);
        model.addAttribute("statuses", OrderStatus.values());
        model.addAttribute("isEmployeeView", true);
        return "order/employeeOrder";
    }

    @GetMapping("/all/status/{status}")
    @PreAuthorize("hasRole('EMPLOYEE')")
    public String viewOrdersByStatus(@PathVariable OrderStatus status, Model model) {
        List<Orders> orders = orderService.getOrdersByStatus(status);
        List<Orders> allOrders = orderService.getAllOrders();
        addOrderStatisticsToModel(model, allOrders);
        model.addAttribute("orders", orders);
        model.addAttribute("currentStatus", status);
        model.addAttribute("statuses", OrderStatus.values());
        model.addAttribute("isEmployeeView", true);
        return "order/employeeOrder";
    }


    @PostMapping("/{orderId}/confirm")
    @PreAuthorize("hasRole('EMPLOYEE')")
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
    private void addOrderStatisticsToModel(Model model, List<Orders> orders) {
        Map<OrderStatus, Long> statusCounts = orders.stream()
                .collect(Collectors.groupingBy(Orders::getStatus, Collectors.counting()));

        OrderStatistics statistics = new OrderStatistics();
        statistics.setTotal(orders.size());
        statistics.setProcessing(statusCounts.getOrDefault(OrderStatus.PROCESSING, 0L).intValue());
        statistics.setConfirmed(statusCounts.getOrDefault(OrderStatus.CONFIRMED, 0L).intValue());
        statistics.setCancelled(statusCounts.getOrDefault(OrderStatus.CANCELLED, 0L).intValue());

        model.addAttribute("statistics", statistics);

        List<Long> processingOrderIds = orders.stream()
                .filter(order -> order.getStatus() == OrderStatus.PROCESSING)
                .map(Orders::getId)
                .collect(Collectors.toList());

        model.addAttribute("hasProcessingOrders", !processingOrderIds.isEmpty());
        model.addAttribute("processingOrderIds", processingOrderIds);
    }

    public static class OrderStatistics {
        private int total;
        private int processing;
        private int confirmed;
        private int cancelled;


        public int getTotal() { return total; }
        public void setTotal(int total) { this.total = total; }
        public int getProcessing() { return processing; }
        public void setProcessing(int processing) { this.processing = processing; }
        public int getConfirmed() { return confirmed; }
        public void setConfirmed(int confirmed) { this.confirmed = confirmed; }
        public int getCancelled() { return cancelled; }
        public void setCancelled(int cancelled) { this.cancelled = cancelled; }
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
                    // Пропускаем некорректные ID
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
