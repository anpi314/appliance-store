package com.epam.rd.autocode.assessment.appliances.service.impl;

import com.epam.rd.autocode.assessment.appliances.entity.Client;
import com.epam.rd.autocode.assessment.appliances.repository.ClientRepository;
import com.epam.rd.autocode.assessment.appliances.service.ClientService;
import jakarta.transaction.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@Transactional
public class ClientServiceImpl  implements ClientService {
    private final ClientRepository clientRepository;

    private final PasswordEncoder passwordEncoder;

    public ClientServiceImpl(ClientRepository clientRepository, PasswordEncoder passwordEncoder) {
        this.clientRepository = clientRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public Client registerClient(String email, String name, String password, String card) {
        if (clientRepository.existsByEmail(email)) {
            throw new RuntimeException("Email already exists");
        }

        Client client = new Client();
        client.setEmail(email);
        client.setName(name);
        client.setPassword(passwordEncoder.encode(password));

        return clientRepository.save(client);
    }

    public Client findByEmail(String email) {
        return clientRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Client not found"));
    }

    public Client authenticate(String email, String password) {
        Client client = clientRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Client not found"));

        if (!passwordEncoder.matches(password, client.getPassword())) {
            throw new RuntimeException("Invalid password");
        }

        return client;
    }
}
