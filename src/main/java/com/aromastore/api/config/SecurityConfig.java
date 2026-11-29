
package com.aromastore.api.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

import jakarta.servlet.DispatcherType;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {

        http
            .csrf(csrf -> csrf.disable())

            .authorizeHttpRequests(auth -> auth

                .dispatcherTypeMatchers(
                    DispatcherType.ERROR).permitAll()

                .requestMatchers(
                    "/api/health").permitAll()

                .requestMatchers(
                    "/swagger-ui/**",
                    "/swagger-ui.html",
                    "/v3/api-docs/**").permitAll()

                .requestMatchers(
                    "/api/produtos",
                    "/api/produtos/**").permitAll()

                .requestMatchers(
                    "/api/unidades",
                    "/api/unidades/**").permitAll()

                .requestMatchers(
                    "/api/estoques",
                    "/api/estoques/**").permitAll()

                .requestMatchers(
                    "/api/pedidos",
                    "/api/pedidos/**").permitAll()

                .requestMatchers(
                    "/api/pagamentos",
                    "/api/pagamentos/**").permitAll()

                .anyRequest().authenticated()
            )

            .formLogin(form -> form.disable())
            .httpBasic(basic -> basic.disable());

        return http.build();
    }
}
