package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.model.CartItem;
import com.epam.rd.autocode.assessment.appliances.service.CartService;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Controller
public class CartController {
    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @GetMapping("/cart")
    public String viewCart(@RequestParam(defaultValue = "1") Long clientId, Model model) {
        List<CartItem> cartItems = cartService.getCartItems(clientId);
        BigDecimal totalAmount = BigDecimal.valueOf(cartService.getTotalItems(clientId));

        model.addAttribute("cartItems", cartItems);
        model.addAttribute("totalAmount", totalAmount);

        return "cart/cart";
    }

    @PostMapping("/cart/add")
    public String addToCart(@RequestParam Long applianceId, @RequestParam Long clientId) {


        cartService.addToCart(clientId, applianceId);

        return "redirect:/cart?clientId=" + clientId;

    }
}
