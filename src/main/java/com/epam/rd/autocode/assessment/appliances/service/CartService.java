package com.epam.rd.autocode.assessment.appliances.service;

import com.epam.rd.autocode.assessment.appliances.entity.CartItem;

import java.math.BigDecimal;
import java.util.List;

public interface CartService {
    public int addToCart(Long clientId, Long applianceId);

    public int getTotalItems(Long clientId);

    public List<CartItem> getCartItems(Long clientId);

    public void clearCart(Long clientId);

    void removeFromCart(Long clientId, Long applianceId);

    void updateQuantity(Long clientId, Long applianceId, String action);

    BigDecimal calculateTotal(Long clientId);

}
