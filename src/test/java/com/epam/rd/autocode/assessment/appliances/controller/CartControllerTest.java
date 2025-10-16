package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.entity.Appliance;
import com.epam.rd.autocode.assessment.appliances.entity.CartItem;
import com.epam.rd.autocode.assessment.appliances.entity.Client;
import com.epam.rd.autocode.assessment.appliances.exception.InsufficientStockException;
import com.epam.rd.autocode.assessment.appliances.service.CartService;
import com.epam.rd.autocode.assessment.appliances.util.SecurityUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ui.Model;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class CartControllerTest {

    @Mock
    private CartService cartService;

    @Mock
    private SecurityUtils securityUtils;

    @Mock
    private Model model;

    @Mock
    private RedirectAttributes redirectAttributes;

    @InjectMocks
    private CartController cartController;

    private Client client;
    private Appliance appliance;
    private CartItem cartItem;

    @BeforeEach
    void setUp() {
        client = new Client();
        client.setId(1L);
        client.setName("John Doe");

        appliance = new Appliance();
        appliance.setId(1L);
        appliance.setName("Test Appliance");
        appliance.setPrice(new BigDecimal("999.99"));
        appliance.setStockQuantity(10);

        cartItem = new CartItem();
        cartItem.setId(1L);
        cartItem.setClient(client);
        cartItem.setAppliance(appliance);
        cartItem.setQuantity(2);
    }

    @Test
    void viewCart_ShouldReturnCartView() {
        List<CartItem> cartItems = Arrays.asList(cartItem);
        when(securityUtils.getCurrentClientId()).thenReturn(1L);
        when(cartService.getCartItems(1L)).thenReturn(cartItems);
        when(cartService.calculateTotal(1L)).thenReturn(new BigDecimal("1999.98"));

        String viewName = cartController.viewCart(model, redirectAttributes);

        assertEquals("cart/cart", viewName);
        verify(model).addAttribute("cartItems", cartItems);
        verify(model).addAttribute("totalAmount", new BigDecimal("1999.98"));
        verify(model).addAttribute("hasInsufficientStock", false);
        verify(model).addAttribute("isEmployeeView", false);
    }

    @Test
    void viewCart_WithInsufficientStock_ShouldSetHasInsufficientStock() {
        cartItem.setQuantity(15); // More than stock quantity
        List<CartItem> cartItems = Arrays.asList(cartItem);

        when(securityUtils.getCurrentClientId()).thenReturn(1L);
        when(cartService.getCartItems(1L)).thenReturn(cartItems);
        when(cartService.calculateTotal(1L)).thenReturn(new BigDecimal("14999.85"));


        String viewName = cartController.viewCart(model, redirectAttributes);

        assertEquals("cart/cart", viewName);
        verify(model).addAttribute("hasInsufficientStock", true);
    }

    @Test
    void addToCart_ShouldRedirectToCart() {
        when(securityUtils.getCurrentClientId()).thenReturn(1L);
        when(cartService.addToCart(1L, 1L)).thenReturn(1);

        String viewName = cartController.addToCart(1L, redirectAttributes);

        assertEquals("redirect:/cart", viewName);
        verify(redirectAttributes).addFlashAttribute("successMessage", "Item added to cart");
        verify(cartService).addToCart(1L, 1L);
    }

    @Test
    void addToCart_WithException_ShouldRedirectToAppliances() {
        when(securityUtils.getCurrentClientId()).thenReturn(1L);
        when(cartService.addToCart(1L, 1L))
                .thenThrow(new InsufficientStockException("Out of stock"));

        String viewName = cartController.addToCart(1L, redirectAttributes);

        assertEquals("redirect:/appliances", viewName);
        verify(redirectAttributes).addFlashAttribute("errorMessage", "Out of stock");
    }

    @Test
    void updateCart_ShouldRedirectToCart() {
        when(securityUtils.getCurrentClientId()).thenReturn(1L);

        String viewName = cartController.updateCart(1L, "increase", redirectAttributes);

        assertEquals("redirect:/cart", viewName);
        verify(cartService).updateQuantity(1L, 1L, "increase");
    }

    @Test
    void updateCart_WithException_ShouldRedirectToCartWithError() {
        when(securityUtils.getCurrentClientId()).thenReturn(1L);
        doThrow(new InsufficientStockException("Not enough stock"))
                .when(cartService).updateQuantity(1L, 1L, "increase");

        String viewName = cartController.updateCart(1L, "increase", redirectAttributes);

        assertEquals("redirect:/cart", viewName);
        verify(redirectAttributes).addFlashAttribute("errorMessage", "Not enough stock");
    }

}
