package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.entity.CartItem;
import com.epam.rd.autocode.assessment.appliances.service.CartService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;
import java.util.List;


@Controller
public class CartController {
    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @GetMapping("/cart")
    public String viewCart(@RequestParam(defaultValue = "1") Long clientId, Model model) {
        List<CartItem> cartItems = cartService.getCartItems(clientId);
        BigDecimal totalAmount = cartService.calculateTotal(clientId);

        model.addAttribute("cartItems", cartItems);
        model.addAttribute("totalAmount", totalAmount);

        return "cart/cart";
    }

    @PostMapping("/cart/update")
    public String updateCart(@RequestParam Long applianceId,
                             @RequestParam Long clientId,
                             @RequestParam String action) {
        try {
            cartService.updateQuantity(clientId, applianceId, action);
        } catch (RuntimeException e) {
            return "redirect:/cart?clientId=" + clientId + "&error=" + e.getMessage();
        }
        return "redirect:/cart?clientId=" + clientId;
    }

    @PostMapping("/cart/remove")
    public String removeFromCart(@RequestParam Long applianceId,
                                 @RequestParam Long clientId) {
        cartService.removeFromCart(clientId, applianceId);
        return "redirect:/cart?clientId=" + clientId;
    }

    @PostMapping("/cart/clear")
    public String clearCart(@RequestParam Long clientId) {
        cartService.clearCart(clientId);
        return "redirect:/cart?clientId=" + clientId;
    }

    @PostMapping("/cart/add")
    public String addToCart(@RequestParam Long applianceId, @RequestParam Long clientId) {

        cartService.addToCart(clientId, applianceId);

        return "redirect:/cart?clientId=" + clientId;

    }
}
