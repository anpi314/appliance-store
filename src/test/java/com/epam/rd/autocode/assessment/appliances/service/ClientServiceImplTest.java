package com.epam.rd.autocode.assessment.appliances.service;

import com.epam.rd.autocode.assessment.appliances.dto.ClientDTO;
import com.epam.rd.autocode.assessment.appliances.dto.ClientRegistrationDTO;
import com.epam.rd.autocode.assessment.appliances.entity.Client;
import com.epam.rd.autocode.assessment.appliances.exception.ResourceAlreadyExistsException;
import com.epam.rd.autocode.assessment.appliances.mapper.ClientMapper;
import com.epam.rd.autocode.assessment.appliances.repository.ClientRepository;
import com.epam.rd.autocode.assessment.appliances.service.impl.ClientServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ClientServiceImplTest {

    @Mock
    private ClientRepository clientRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private ClientMapper clientMapper;

    @InjectMocks
    private ClientServiceImpl clientService;

    private Client client;
    private ClientDTO clientDTO;
    private ClientRegistrationDTO registrationDTO;

    @BeforeEach
    void setUp() {
        client = new Client();
        client.setId(1L);
        client.setName("John Doe");
        client.setEmail("john@example.com");
        client.setPassword("encodedPassword");
        client.setCard("1234567890123456");

        clientDTO = new ClientDTO();
        clientDTO.setId(1L);
        clientDTO.setName("John Doe");
        clientDTO.setEmail("john@example.com");
        clientDTO.setCard("1234567890123456");

        registrationDTO = new ClientRegistrationDTO();
        registrationDTO.setName("John Doe");
        registrationDTO.setEmail("john@example.com");
        registrationDTO.setPassword("password123");
        registrationDTO.setCard("1234567890123456");
    }

    @Test
    void registerClient_ShouldRegisterNewClient() {
        when(clientRepository.findByEmail("john@example.com")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("password123")).thenReturn("encodedPassword");
        when(clientMapper.toEntity(registrationDTO, "encodedPassword")).thenReturn(client);
        when(clientRepository.save(client)).thenReturn(client);
        when(clientMapper.toDTO(client)).thenReturn(clientDTO);
        ClientDTO result = clientService.registerClient(registrationDTO);

        assertNotNull(result);
        assertEquals(clientDTO.getId(), result.getId());
        verify(clientRepository, times(1)).findByEmail("john@example.com");
        verify(clientRepository, times(1)).save(client);
    }

    @Test
    void registerClient_WithExistingEmail_ShouldThrowException() {
        when(clientRepository.findByEmail("john@example.com")).thenReturn(Optional.of(client));

        assertThrows(ResourceAlreadyExistsException.class,
                () -> clientService.registerClient(registrationDTO));
    }

    @Test
    void findByEmail_WhenExists_ShouldReturnClient() {
        when(clientRepository.findByEmail("john@example.com")).thenReturn(Optional.of(client));

        Client result = clientService.findByEmail("john@example.com");

        assertNotNull(result);
        assertEquals(client.getEmail(), result.getEmail());
    }

    @Test
    void findByEmail_WhenNotExists_ShouldThrowException() {
        when(clientRepository.findByEmail("nonexistent@example.com")).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class,
                () -> clientService.findByEmail("nonexistent@example.com"));
    }

    @Test
    void getClientById_WhenExists_ShouldReturnClientDTO() {
        when(clientRepository.findById(1L)).thenReturn(Optional.of(client));
        when(clientMapper.toDTO(client)).thenReturn(clientDTO);

        ClientDTO result = clientService.getClientById(1L);

        assertNotNull(result);
        assertEquals(clientDTO.getId(), result.getId());
        verify(clientRepository, times(1)).findById(1L);
    }

    @Test
    void getClientById_WhenNotExists_ShouldThrowException() {
        when(clientRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> clientService.getClientById(99L));
    }
}
