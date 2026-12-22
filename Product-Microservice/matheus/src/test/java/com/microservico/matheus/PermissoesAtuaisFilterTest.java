package com.microservico.matheus;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.util.concurrent.atomic.AtomicBoolean;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.CredentialsContainer;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;

import com.microservico.matheus.security.PermissoesAtuaisFilter;

import jakarta.servlet.ServletException;

@ExtendWith(MockitoExtension.class)
class PermissoesAtuaisFilterTest {
    @Mock
    private UserDetailsService userDetailsService;

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void refreshesPermissionsWhenAuthenticatedPrincipalPasswordWasErased() throws ServletException, IOException {
        UserDetails previousUser = User.withUsername("salao")
                .password("encoded-password")
                .authorities("ROLE_STAFF", "COMANDA_ABRIR")
                .build();
        ((CredentialsContainer) previousUser).eraseCredentials();
        UserDetails currentUser = User.withUsername("salao")
                .password("encoded-password")
                .authorities("ROLE_STAFF", "COMANDA_ABRIR", "COZINHA_VISUALIZAR")
                .build();
        when(userDetailsService.loadUserByUsername("salao")).thenReturn(currentUser);
        SecurityContextHolder.getContext().setAuthentication(
                UsernamePasswordAuthenticationToken.authenticated(previousUser, null, previousUser.getAuthorities()));

        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/internal/account");
        request.setServletPath("/api/internal/account");
        MockHttpServletResponse response = new MockHttpServletResponse();
        AtomicBoolean chainInvoked = new AtomicBoolean();
        new PermissoesAtuaisFilter(userDetailsService).doFilter(
                request, response, (servletRequest, servletResponse) -> chainInvoked.set(true));

        assertTrue(chainInvoked.get());
        assertTrue(SecurityContextHolder.getContext().getAuthentication().getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("COZINHA_VISUALIZAR")));
    }
}
