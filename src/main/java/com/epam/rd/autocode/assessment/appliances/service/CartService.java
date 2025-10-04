package com.epam.rd.autocode.assessment.appliances.service;

import com.epam.rd.autocode.assessment.appliances.model.CartItem;

import java.util.List;

public interface CartService {
    public int addToCart(Long clientId, Long applianceId);
    public int getTotalItems(Long clientId);
    public List<CartItem> getCartItems(Long clientId);
}
