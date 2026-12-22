package com.microservico.matheus.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;

@Configuration
@Profile("admin")
public class AdminSecurityConfig {
    @Bean
    SecurityFilterChain adminSecurityFilterChain(
            HttpSecurity http,
            AuthenticationProvider authenticationProvider,
            LoginThrottleFilter loginThrottleFilter,
            LoginAttemptGuard loginAttemptGuard) throws Exception {
        CookieCsrfTokenRepository csrfTokens = CookieCsrfTokenRepository.withHttpOnlyFalse();
        csrfTokens.setHeaderName("X-XSRF-TOKEN");

        http
                .authenticationProvider(authenticationProvider)
                .addFilterBefore(loginThrottleFilter, UsernamePasswordAuthenticationFilter.class)
                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers("/login", "/login.html", "/assets/**", "/api/csrf", "/api/site-profile", "/media/**")
                        .permitAll()
                        .requestMatchers("/", "/gestao.html", "/api/admin/**")
                        .hasRole("ADMIN")
                        .anyRequest()
                        .denyAll())
                .formLogin(form -> form
                        .loginPage("/login")
                        .loginProcessingUrl("/login")
                        .successHandler((request, response, authentication) -> {
                            loginAttemptGuard.clear(request.getRemoteAddr());
                            response.sendRedirect("/gestao.html");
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
                        new AntPathRequestMatcher("/api/admin/**")))
                .sessionManagement(session -> session.sessionFixation(fixation -> fixation.changeSessionId()))
                .headers(headers -> headers.frameOptions(frame -> frame.deny()));

        return http.build();
    }
}
