package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.entity.CartItem;
import com.epam.rd.autocode.assessment.appliances.entity.Client;
import com.epam.rd.autocode.assessment.appliances.service.CartService;
import com.epam.rd.autocode.assessment.appliances.service.ClientService;
import com.epam.rd.autocode.assessment.appliances.util.SecurityUtils;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;


@Controller
public class CartController {
    private final CartService cartService;
    private final SecurityUtils securityUtils;

    public CartController(CartService cartService, SecurityUtils securityUtils) {
        this.cartService = cartService;
        this.securityUtils = securityUtils;
    }

    @GetMapping("/cart")
    public String viewCart(Model model, RedirectAttributes redirectAttributes) {

        Long clientId = securityUtils.getCurrentClientId();
        List<CartItem> cartItems = cartService.getCartItems(clientId);

        boolean hasInsufficientStock = cartItems.stream()
                .anyMatch(item -> item.getQuantity() > item.getAppliance().getStockQuantity());

        model.addAttribute("cartItems", cartItems);
        model.addAttribute("totalAmount", cartService.calculateTotal(clientId));
        model.addAttribute("hasInsufficientStock", hasInsufficientStock);

        return "cart/cart";
    }

    @PostMapping("/cart/update")
    public String updateCart(@RequestParam Long applianceId,
                             @RequestParam String action,
                             RedirectAttributes redirectAttributes) {
        try {
            Long clientId = securityUtils.getCurrentClientId();
            cartService.updateQuantity(clientId, applianceId, action);
            return "redirect:/cart";
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/cart";
        }
    }

    @PostMapping("/cart/remove")
    public String removeFromCart(@RequestParam Long applianceId,
                                 RedirectAttributes redirectAttributes) {
        try {
            Long clientId = securityUtils.getCurrentClientId();
            cartService.removeFromCart(clientId, applianceId);
            return "redirect:/cart";
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/cart";
        }
    }

    @PostMapping("/cart/clear")
    public String clearCart(RedirectAttributes redirectAttributes) {
        try {
            Long clientId = securityUtils.getCurrentClientId();
            cartService.clearCart(clientId);
            redirectAttributes.addFlashAttribute("successMessage", "Cart cleared successfully");
            return "redirect:/cart";
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/cart";
        }
    }

    @PostMapping("/cart/add")
    public String addToCart(@RequestParam Long applianceId,
                            RedirectAttributes redirectAttributes) {
        try {
            Long clientId = securityUtils.getCurrentClientId();
            cartService.addToCart(clientId, applianceId);
            redirectAttributes.addFlashAttribute("successMessage", "Item added to cart");
            return "redirect:/cart";
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/appliances";
        }
    }
}

