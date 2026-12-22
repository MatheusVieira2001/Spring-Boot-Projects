package com.microservico.matheus.security;

import java.io.IOException;

import org.springframework.context.annotation.Profile;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
@Profile({"admin", "internal"})
public class LoginThrottleFilter extends OncePerRequestFilter {
    private final LoginAttemptGuard guard;
    private final AntPathRequestMatcher loginPost = new AntPathRequestMatcher("/login", "POST");

    public LoginThrottleFilter(LoginAttemptGuard guard) {
        this.guard = guard;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {
        if (loginPost.matches(request) && guard.isBlocked(request.getRemoteAddr())) {
            response.sendError(429, "Muitas tentativas. Aguarde 15 minutos.");
            return;
        }
        filterChain.doFilter(request, response);
    }
}
