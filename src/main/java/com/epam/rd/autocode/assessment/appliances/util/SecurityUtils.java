package com.epam.rd.autocode.assessment.appliances.util;

import com.epam.rd.autocode.assessment.appliances.entity.Client;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class SecurityUtils {
    public Client getCurrentClient() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null &&
                authentication.isAuthenticated() &&
                !(authentication.getPrincipal() instanceof String) &&
                authentication.getPrincipal() instanceof Client) {
            return (Client) authentication.getPrincipal();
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
}
