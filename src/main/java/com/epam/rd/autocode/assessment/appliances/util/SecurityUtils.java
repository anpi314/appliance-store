package com.epam.rd.autocode.assessment.appliances.util;

import com.epam.rd.autocode.assessment.appliances.entity.Client;
import com.epam.rd.autocode.assessment.appliances.repository.ClientRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.security.core.userdetails.User;

@Component
public class SecurityUtils {

    private final ClientRepository clientRepository;

    public SecurityUtils(ClientRepository clientRepository) {
        this.clientRepository = clientRepository;
    }

    public Client getCurrentClient() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated() &&
                authentication.getPrincipal() instanceof User user) {

            boolean isClient = user.getAuthorities().stream()
                    .anyMatch(auth -> auth.getAuthority().equals("ROLE_CLIENT"));

            if (isClient) {
                return clientRepository.findByEmail(user.getUsername())
                        .orElse(null);
            }
        }
        return null;
    }

    public Long getCurrentClientId() {
        Client client = getCurrentClient();
        return client != null ? client.getId() : null;
    }

    public String getCurrentClientName() {
        Client client = getCurrentClient();
        return client != null ? client.getName() : null;
    }

    public boolean isClient() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated() &&
                authentication.getPrincipal() instanceof User user) {
            return user.getAuthorities().stream()
                    .anyMatch(auth -> auth.getAuthority().equals("ROLE_CLIENT"));
        }
        return false;
    }

    public boolean isEmployee() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated() &&
                authentication.getPrincipal() instanceof User user) {
            return user.getAuthorities().stream()
                    .anyMatch(auth -> auth.getAuthority().equals("ROLE_EMPLOYEE"));
        }
        return false;
    }
}
