package com.epam.rd.autocode.assessment.appliances.service;

import com.epam.rd.autocode.assessment.appliances.entity.Appliance;
import com.epam.rd.autocode.assessment.appliances.entity.CartItem;
import com.epam.rd.autocode.assessment.appliances.entity.Client;
import com.epam.rd.autocode.assessment.appliances.exception.InsufficientStockException;
import com.epam.rd.autocode.assessment.appliances.exception.ResourceNotFoundException;
import com.epam.rd.autocode.assessment.appliances.repository.ApplianceRepository;
import com.epam.rd.autocode.assessment.appliances.repository.CartItemRepository;
import com.epam.rd.autocode.assessment.appliances.repository.ClientRepository;
import com.epam.rd.autocode.assessment.appliances.service.impl.CartServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.hamcrest.Matchers.any;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class CartServiceImplTest {

    @Mock
    private CartItemRepository cartItemRepository;

    @Mock
    private ApplianceRepository applianceRepository;

    @Mock
    private ClientRepository clientRepository;

    @InjectMocks
    private CartServiceImpl cartService;

    private Client client;
    private Appliance appliance;
    private CartItem cartItem;

    @BeforeEach
    void setUp() {
        client = new Client();
        client.setId(1L);
        client.setName("John Doe");
        client.setEmail("john@example.com");

        appliance = new Appliance();
        appliance.setId(1L);
        appliance.setName("Refrigerator");
        appliance.setPrice(new BigDecimal("999.99"));
        appliance.setStockQuantity(10);

        cartItem = new CartItem();
        cartItem.setId(1L);
        cartItem.setClient(client);
        cartItem.setAppliance(appliance);
        cartItem.setQuantity(2);
    }


    @Test
    void addToCart_OutOfStock_ShouldThrowException() {
        appliance.setStockQuantity(0);
        when(clientRepository.findById(1L)).thenReturn(Optional.of(client));
        when(applianceRepository.findById(1L)).thenReturn(Optional.of(appliance));

        assertThrows(InsufficientStockException.class, () -> cartService.addToCart(1L, 1L));
    }

    @Test
    void addToCart_ClientNotFound_ShouldThrowException() {
        when(clientRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> cartService.addToCart(1L, 1L));
    }

    @Test
    void calculateTotal_ShouldReturnCorrectTotal() {
        List<CartItem> cartItems = Arrays.asList(cartItem);
        when(cartItemRepository.findByClientId(1L)).thenReturn(cartItems);

        BigDecimal result = cartService.calculateTotal(1L);

        assertEquals(new BigDecimal("1999.98"), result);
    }


}
