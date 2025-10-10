package com.epam.rd.autocode.assessment.appliances.service;

import com.epam.rd.autocode.assessment.appliances.entity.Client;

public interface ClientService {

    public Client findByEmail(String email);
    public Client registerClient(String email, String name, String password, String card);
    public Client authenticate(String email, String password);
}
