package com.microservico.matheus.security;

import java.util.ArrayList;
import java.util.List;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.microservico.matheus.repositories.AdministradorRepository;
import com.microservico.matheus.model.PermissaoEquipe;

@Configuration
@Profile({"admin", "internal"})
public class AdminAuthenticationConfiguration {
    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }

    @Bean
    UserDetailsService userDetailsService(AdministradorRepository repository) {
        return username -> repository.findByUsuarioIgnoreCase(username)
                .filter(administrator -> administrator.isAtivo())
                .map(administrator -> {
                    List<SimpleGrantedAuthority> authorities = new ArrayList<>();
                    authorities.add(new SimpleGrantedAuthority(
                            administrator.isAdministradorPrincipal() ? "ROLE_ADMIN" : "ROLE_STAFF"));
                    if (administrator.isAdministradorPrincipal()) {
                        for (PermissaoEquipe permission : PermissaoEquipe.values()) {
                            authorities.add(new SimpleGrantedAuthority(permission.name()));
                        }
                        authorities.add(new SimpleGrantedAuthority("USUARIOS_GERENCIAR"));
                    } else {
                        administrator.getPermissoes().stream()
                                .map(SimpleGrantedAuthority::new)
                                .forEach(authorities::add);
                    }
                    return User.withUsername(administrator.getUsuario())
                            .password(administrator.getSenhaHash())
                            .authorities(authorities)
                            .build();
                })
                .orElseThrow(() -> new UsernameNotFoundException("Usuário ou senha inválidos."));
    }

    @Bean
    AuthenticationProvider authenticationProvider(
            UserDetailsService userDetailsService,
            PasswordEncoder passwordEncoder) {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder);
        return provider;
    }

    @Bean
    FilterRegistrationBean<LoginThrottleFilter> loginThrottleServletRegistration(LoginThrottleFilter filter) {
        FilterRegistrationBean<LoginThrottleFilter> registration = new FilterRegistrationBean<>(filter);
        registration.setEnabled(false);
        return registration;
    }
}
