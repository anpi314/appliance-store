package com.epam.rd.autocode.assessment.appliances.mapper;

import com.epam.rd.autocode.assessment.appliances.dto.ClientDTO;
import com.epam.rd.autocode.assessment.appliances.dto.ClientRegistrationDTO;
import com.epam.rd.autocode.assessment.appliances.entity.Client;
import org.springframework.stereotype.Component;

@Component
public class ClientMapper {

    public ClientDTO toDTO(Client client) {
        if (client == null) {
            return null;
        }
        return ClientDTO.builder()
                .id(client.getId())
                .name(client.getName())
                .email(client.getEmail())
                .card(client.getCard())
                .build();
    }


    public Client toEntity(ClientRegistrationDTO dto, String encodedPassword) {
        if (dto == null) {
            return null;
        }
        return new Client(
                dto.getName(),
                dto.getEmail(),
                encodedPassword,
                dto.getCard()
        );
    }
}
