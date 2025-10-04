package com.epam.rd.autocode.assessment.appliances.service.impl;

import com.epam.rd.autocode.assessment.appliances.model.Appliance;
import com.epam.rd.autocode.assessment.appliances.model.CartItem;
import com.epam.rd.autocode.assessment.appliances.model.Client;
import com.epam.rd.autocode.assessment.appliances.repository.ApplianceRepository;
import com.epam.rd.autocode.assessment.appliances.repository.CartItemRepository;
import com.epam.rd.autocode.assessment.appliances.repository.ClientRepository;
import com.epam.rd.autocode.assessment.appliances.service.CartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

    public int addToCart(Long clientId, Long applianceId) {
        Client client = clientRepository.findById(clientId)
                .orElseThrow(() -> new RuntimeException("Client not found"));

        Appliance appliance = applianceRepository.findById(applianceId)
                .orElseThrow(() -> new RuntimeException("Appliance not found with id:" + applianceId));

        if (appliance.getStockQuantity() <= 0) {
            throw new RuntimeException("Appliance is out of stock");
        }

        Optional<CartItem> existingItem = cartItemRepository
                .findByClientIdAndApplianceId(clientId, applianceId);

        if (existingItem.isPresent()) {
            CartItem item = existingItem.get();

            if (item.getQuantity() + 1 > appliance.getStockQuantity()) {
                throw new RuntimeException("Not enough stock available");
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
