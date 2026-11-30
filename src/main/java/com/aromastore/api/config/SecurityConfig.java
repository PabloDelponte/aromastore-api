package com.aromastore.api.config;

import jakarta.servlet.DispatcherType;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.oauth2.server.resource.web.BearerTokenAuthenticationEntryPoint;
import org.springframework.security.oauth2.server.resource.web.access.BearerTokenAccessDeniedHandler;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;

import java.io.IOException;
import java.time.Instant;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {

        http
            .csrf(csrf -> csrf.disable())

            .sessionManagement(session -> session
                .sessionCreationPolicy(
                    SessionCreationPolicy.STATELESS
                )
            )

            .authorizeHttpRequests(auth -> auth

                .dispatcherTypeMatchers(
                    DispatcherType.ERROR
                ).permitAll()

                .requestMatchers(
                    "/api/health",
                    "/swagger-ui/**",
                    "/swagger-ui.html",
                    "/v3/api-docs/**"
                ).permitAll()

                .requestMatchers(
                    HttpMethod.POST,
                    "/api/auth/cadastro",
                    "/api/auth/login"
                ).permitAll()

                .requestMatchers(
                    HttpMethod.GET,
                    "/api/produtos",
                    "/api/produtos/**",
                    "/api/unidades",
                    "/api/unidades/**"
                ).hasAnyRole("ADMIN", "CLIENTE")

                .requestMatchers(
                    HttpMethod.GET,
                    "/api/auditorias",
                    "/api/auditorias/**"
                ).hasRole("ADMIN")

                .requestMatchers(
                    "/api/produtos",
                    "/api/produtos/**",
                    "/api/unidades",
                    "/api/unidades/**",
                    "/api/estoques",
                    "/api/estoques/**",
                    "/api/pedidos",
                    "/api/pedidos/**",
                    "/api/pagamentos",
                    "/api/pagamentos/**"
                ).hasRole("ADMIN")

                .anyRequest().denyAll()
            )

            .exceptionHandling(exception -> exception
                .authenticationEntryPoint(authenticationEntryPoint())
                .accessDeniedHandler(accessDeniedHandler())
            )

            .oauth2ResourceServer(oauth2 -> oauth2

                .authenticationEntryPoint(authenticationEntryPoint())
                .accessDeniedHandler(accessDeniedHandler())

                .jwt(jwt -> jwt
                    .jwtAuthenticationConverter(
                        jwtAuthenticationConverter()
                    )
                )
            )

            .formLogin(form -> form.disable())
            .httpBasic(basic -> basic.disable());

        return http.build();
    }

    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {

        JwtGrantedAuthoritiesConverter authoritiesConverter =
                new JwtGrantedAuthoritiesConverter();

        authoritiesConverter.setAuthoritiesClaimName("perfil");
        authoritiesConverter.setAuthorityPrefix("ROLE_");

        JwtAuthenticationConverter authenticationConverter =
                new JwtAuthenticationConverter();

        authenticationConverter.setJwtGrantedAuthoritiesConverter(
                authoritiesConverter
        );

        return authenticationConverter;
    }

    @Bean
    public AuthenticationEntryPoint authenticationEntryPoint() {

        BearerTokenAuthenticationEntryPoint padrao =
                new BearerTokenAuthenticationEntryPoint();

        return (request, response, exception) -> {

            padrao.commence(request, response, exception);

            escreverErro(
                    response,
                    response.getStatus(),
                    "NAO_AUTENTICADO",
                    "Token ausente, inválido ou expirado."
            );
        };
    }

    @Bean
    public AccessDeniedHandler accessDeniedHandler() {

        BearerTokenAccessDeniedHandler padrao =
                new BearerTokenAccessDeniedHandler();

        return (request, response, exception) -> {

            padrao.handle(request, response, exception);

            escreverErro(
                    response,
                    403,
                    "ACESSO_NEGADO",
                    "Você não possui permissão para acessar este recurso."
            );
        };
    }

    private void escreverErro(
            HttpServletResponse response,
            int status,
            String codigo,
            String mensagem) throws IOException {

        response.setStatus(status);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        String json = """
                {
                  "timestamp": "%s",
                  "status": %d,
                  "codigo": "%s",
                  "mensagem": "%s"
                }
                """.formatted(
                    Instant.now(),
                    status,
                    codigo,
                    mensagem
                );

        response.getWriter().write(json);
    }
}