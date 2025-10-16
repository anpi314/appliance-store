package com.epam.rd.autocode.assessment.appliances.service.impl;

import com.epam.rd.autocode.assessment.appliances.entity.Appliance;
import com.epam.rd.autocode.assessment.appliances.entity.CartItem;
import com.epam.rd.autocode.assessment.appliances.entity.Client;
import com.epam.rd.autocode.assessment.appliances.exception.InsufficientStockException;
import com.epam.rd.autocode.assessment.appliances.exception.ResourceNotFoundException;
import com.epam.rd.autocode.assessment.appliances.repository.ApplianceRepository;
import com.epam.rd.autocode.assessment.appliances.repository.CartItemRepository;
import com.epam.rd.autocode.assessment.appliances.repository.ClientRepository;
import com.epam.rd.autocode.assessment.appliances.repository.OrderRepository;
import com.epam.rd.autocode.assessment.appliances.service.CartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class CartServiceImpl implements CartService {
    private final CartItemRepository cartItemRepository;

    private final ApplianceRepository applianceRepository;

    private final ClientRepository clientRepository;



    @Autowired
    public CartServiceImpl(CartItemRepository cartItemRepository, ApplianceRepository applianceRepository, ClientRepository clientRepository) {
        this.cartItemRepository = cartItemRepository;
        this.applianceRepository = applianceRepository;
        this.clientRepository = clientRepository;

    }

    @Override
    public int addToCart(Long clientId, Long applianceId) {
        Client client = clientRepository.findById(clientId)
                .orElseThrow(() -> new ResourceNotFoundException("Client not found"));

        Appliance appliance = applianceRepository.findById(applianceId)
                .orElseThrow(() -> new ResourceNotFoundException("Appliance not found with id: " + applianceId));

        if (appliance.getStockQuantity() <= 0) {
            throw new InsufficientStockException("Sorry, this item is currently out of stock.");
        }

        Optional<CartItem> existingItem = cartItemRepository
                .findByClientIdAndApplianceId(clientId, applianceId);

        if (existingItem.isPresent()) {
            CartItem item = existingItem.get();

            if (item.getQuantity() + 1 > appliance.getStockQuantity()) {
                throw new InsufficientStockException("Appliance is out of stock");
            }

            item.setQuantity(item.getQuantity() + 1);
            cartItemRepository.save(item);
        } else {
            CartItem newItem = new CartItem();
            newItem.setClient(client);
            newItem.setAppliance(appliance);
            newItem.setQuantity(1);
            cartItemRepository.save(newItem);
        }

        return getTotalItems(clientId);
    }

    @Override
    public void removeFromCart(Long clientId, Long applianceId) {
        cartItemRepository.deleteByClientIdAndApplianceId(clientId, applianceId);
    }

    @Override
    public void updateQuantity(Long clientId, Long applianceId, String action) {
        CartItem cartItem = cartItemRepository
                .findByClientIdAndApplianceId(clientId, applianceId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart item not found"));

        Appliance appliance = cartItem.getAppliance();

        if ("increase".equals(action)) {
            if (cartItem.getQuantity() + 1 > appliance.getStockQuantity()) {
                throw new InsufficientStockException("Not enough stock available");
            }
            cartItem.setQuantity(cartItem.getQuantity() + 1);
        } else if ("decrease".equals(action)) {
            if (cartItem.getQuantity() > 1) {
                cartItem.setQuantity(cartItem.getQuantity() - 1);
            } else {
                cartItemRepository.delete(cartItem);
                return;
            }
        }

        cartItemRepository.save(cartItem);
    }

    @Override
    @Transactional(readOnly = true)
    public BigDecimal calculateTotal(Long clientId) {
        List<CartItem> cartItems = cartItemRepository.findByClientId(clientId);
        return cartItems.stream()
                .map(item -> item.getAppliance().getPrice()
                        .multiply(BigDecimal.valueOf(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }



    public void clearCart(Long clientId) {
        cartItemRepository.deleteByClientId(clientId);
    }

    @Transactional(readOnly = true)
    public List<CartItem> getCartItems(Long clientId) {
        return cartItemRepository.findByClientId(clientId);
    }

    @Transactional(readOnly = true)
    public int getTotalItems(Long clientId) {
        Integer total = cartItemRepository.getTotalQuantityByClientId(clientId);
        return total != null ? total : 0;
    }
}
