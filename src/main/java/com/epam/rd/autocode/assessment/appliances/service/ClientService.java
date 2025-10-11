package com.epam.rd.autocode.assessment.appliances.service;

import com.epam.rd.autocode.assessment.appliances.dto.ClientDTO;
import com.epam.rd.autocode.assessment.appliances.dto.ClientRegistrationDTO;
import com.epam.rd.autocode.assessment.appliances.entity.Client;
import jakarta.transaction.Transactional;

import java.util.List;

public interface ClientService {

    ClientDTO registerClient(ClientRegistrationDTO registrationDTO);

    public Client findByEmail(String email);

    @Transactional
    ClientDTO getClientById(Long id);

    @Transactional
    List<ClientDTO> getAllClients();

    public Client authenticate(String email, String password);

    ClientDTO updateClient(Long id, ClientDTO clientDTO);

    void deleteClient(Long id);
}
