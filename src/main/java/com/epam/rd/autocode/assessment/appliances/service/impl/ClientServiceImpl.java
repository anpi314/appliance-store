package com.epam.rd.autocode.assessment.appliances.service.impl;

import com.epam.rd.autocode.assessment.appliances.dto.ClientDTO;
import com.epam.rd.autocode.assessment.appliances.dto.ClientRegistrationDTO;
import com.epam.rd.autocode.assessment.appliances.entity.Client;
import com.epam.rd.autocode.assessment.appliances.exception.InvalidCredentialsException;
import com.epam.rd.autocode.assessment.appliances.exception.ResourceAlreadyExistsException;
import com.epam.rd.autocode.assessment.appliances.exception.ResourceNotFoundException;
import com.epam.rd.autocode.assessment.appliances.mapper.ClientMapper;
import com.epam.rd.autocode.assessment.appliances.repository.ClientRepository;
import com.epam.rd.autocode.assessment.appliances.service.ClientService;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class ClientServiceImpl implements ClientService {
    private final ClientRepository clientRepository;
    private final PasswordEncoder passwordEncoder;
    private final ClientMapper clientMapper;

    @Autowired
    public ClientServiceImpl(ClientRepository clientRepository, PasswordEncoder passwordEncoder, ClientMapper clientMapper) {
        this.clientRepository = clientRepository;
        this.passwordEncoder = passwordEncoder;
        this.clientMapper = clientMapper;
    }

    @Override
    public ClientDTO registerClient(ClientRegistrationDTO registrationDTO) {

        if (clientRepository.findByEmail(registrationDTO.getEmail()).isPresent()) {
            throw new ResourceAlreadyExistsException("Email already registered");
        }

        String encodedPassword = passwordEncoder.encode(registrationDTO.getPassword());
        Client client = clientMapper.toEntity(registrationDTO, encodedPassword);
        Client savedClient = clientRepository.save(client);
        return clientMapper.toDTO(savedClient);
    }

    public Client findByEmail(String email) {
        return clientRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Client not found"));
    }

    @Override
    @Transactional
    public ClientDTO getClientById(Long id) {
        Client client = clientRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Client not found with id: " + id));
        return clientMapper.toDTO(client);
    }

    @Override
    @Transactional
    public List<ClientDTO> getAllClients() {
        return clientRepository.findAll().stream()
                .map(clientMapper::toDTO)
                .collect(Collectors.toList());
    }


    public Client authenticate(String email, String password) {
        Client client = clientRepository.findByEmail(email)
                .orElseThrow(() ->  new InvalidCredentialsException("Invalid email or password"));

        if (!passwordEncoder.matches(password, client.getPassword())) {
          throw  new InvalidCredentialsException("Invalid email or password");
        }

        return client;
    }

    @Override
    public ClientDTO updateClient(Long id, ClientDTO clientDTO) {
        Client client = clientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Client not found with id: " + id));

        client.setName(clientDTO.getName());
        client.setEmail(clientDTO.getEmail());
        client.setCard(clientDTO.getCard());

        Client updatedClient = clientRepository.save(client);
        return clientMapper.toDTO(updatedClient);
    }

    @Override
    public void deleteClient(Long id) {
        if (!clientRepository.existsById(id)) {
            throw new ResourceNotFoundException("Client not found with id: " + id);
        }
        clientRepository.deleteById(id);
    }
}
