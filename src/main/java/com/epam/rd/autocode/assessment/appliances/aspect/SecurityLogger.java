package com.epam.rd.autocode.assessment.appliances.aspect;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.security.authentication.event.AbstractAuthenticationFailureEvent;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.security.authentication.event.LogoutSuccessEvent;
import org.springframework.security.authorization.event.AuthorizationDeniedEvent;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class SecurityLogger {
    @EventListener
    public void onLoginSuccess(AuthenticationSuccessEvent event) {
        log.info(" [LOGIN_SUCCESS] User: {}", event.getAuthentication().getName());
    }

    @EventListener
    public void onLoginFailure(AbstractAuthenticationFailureEvent event) {
        log.warn(" [LOGIN_FAILED] User: {} - Reason: {}",
                event.getAuthentication().getName(), event.getException().getMessage());
    }

    @EventListener
    public void onLogoutSuccess(LogoutSuccessEvent event) {
        log.info(" [LOGOUT] User: {}", event.getAuthentication().getName());
    }

}
