package com.microservico.matheus.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.intercept.AuthorizationFilter;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;

@Configuration
@Profile("internal")
public class InternalSecurityConfig {
    @Bean
    SecurityFilterChain internalSecurityFilterChain(
            HttpSecurity http,
            AuthenticationProvider authenticationProvider,
            UserDetailsService userDetailsService,
            LoginThrottleFilter loginThrottleFilter,
            LoginAttemptGuard loginAttemptGuard) throws Exception {
        CookieCsrfTokenRepository csrfTokens = CookieCsrfTokenRepository.withHttpOnlyFalse();
        csrfTokens.setHeaderName("X-XSRF-TOKEN");

        http
                .authenticationProvider(authenticationProvider)
                .addFilterBefore(loginThrottleFilter, UsernamePasswordAuthenticationFilter.class)
                .addFilterBefore(new PermissoesAtuaisFilter(userDetailsService), AuthorizationFilter.class)
                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers("/login", "/login.html", "/assets/**", "/api/csrf", "/api/menu", "/api/site-profile", "/media/**")
                        .permitAll()
                        .requestMatchers("/", "/operacao.html")
                        .hasAnyRole("ADMIN", "STAFF")
                        .requestMatchers(HttpMethod.GET, "/api/internal/account")
                        .authenticated()
                        .requestMatchers(HttpMethod.PUT, "/api/internal/account/password")
                        .authenticated()
                        .requestMatchers(HttpMethod.GET, "/api/internal/events")
                        .hasAnyAuthority("ROLE_ADMIN", "SALAO_VISUALIZAR", "COMANDA_ABRIR", "PEDIDO_ENVIAR_COZINHA", "COMANDA_FECHAR", "COZINHA_VISUALIZAR", "COZINHA_ATUALIZAR")
                        .requestMatchers(HttpMethod.GET, "/api/internal/tables")
                        .hasAnyAuthority("ROLE_ADMIN", "SALAO_VISUALIZAR", "COMANDA_ABRIR", "PEDIDO_ENVIAR_COZINHA", "COMANDA_FECHAR")
                        .requestMatchers(HttpMethod.GET, "/api/internal/commands")
                        .hasAnyAuthority("ROLE_ADMIN", "SALAO_VISUALIZAR", "COMANDA_ABRIR", "PEDIDO_ENVIAR_COZINHA", "COMANDA_FECHAR")
                        .requestMatchers(HttpMethod.POST, "/api/internal/commands")
                        .hasAnyAuthority("ROLE_ADMIN", "COMANDA_ABRIR")
                        .requestMatchers(HttpMethod.POST, "/api/internal/commands/*/orders")
                        .hasAnyAuthority("ROLE_ADMIN", "PEDIDO_ENVIAR_COZINHA")
                        .requestMatchers(HttpMethod.POST, "/api/internal/commands/*/close")
                        .hasAnyAuthority("ROLE_ADMIN", "COMANDA_FECHAR")
                        .requestMatchers(HttpMethod.GET, "/api/internal/payment-methods")
                        .hasAnyAuthority("ROLE_ADMIN", "COMANDA_FECHAR")
                        .requestMatchers(HttpMethod.GET, "/api/internal/kitchen/orders")
                        .hasAnyAuthority("ROLE_ADMIN", "COZINHA_VISUALIZAR", "COZINHA_ATUALIZAR")
                        .requestMatchers(HttpMethod.PATCH, "/api/internal/kitchen/orders/*/status")
                        .hasAnyAuthority("ROLE_ADMIN", "COZINHA_ATUALIZAR")
                        .anyRequest()
                        .denyAll())
                .formLogin(form -> form
                        .loginPage("/login")
                        .loginProcessingUrl("/login")
                        .successHandler((request, response, authentication) -> {
                            loginAttemptGuard.clear(request.getRemoteAddr());
                            response.sendRedirect("/operacao.html");
                        })
                        .failureHandler((request, response, exception) -> {
                            loginAttemptGuard.recordFailure(request.getRemoteAddr());
                            response.sendRedirect("/login?error");
                        }))
                .logout(logout -> logout.logoutSuccessUrl("/login?logout"))
                .csrf(csrf -> csrf
                        .csrfTokenRepository(csrfTokens)
                        .csrfTokenRequestHandler(new CsrfTokenRequestAttributeHandler()))
                .exceptionHandling(exceptions -> exceptions.defaultAuthenticationEntryPointFor(
                        new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED),
                        new AntPathRequestMatcher("/api/internal/**")))
                .sessionManagement(session -> session.sessionFixation(fixation -> fixation.changeSessionId()))
                .headers(headers -> headers.frameOptions(frame -> frame.deny()));

        return http.build();
    }
}
