package com.aromastore.api.config;

import com.aromastore.api.domain.model.Usuario;
import com.aromastore.api.domain.model.PerfilUsuario;
import com.aromastore.api.infrastructure.repository.UsuarioRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

@Configuration
public class AdminConfig {

    @Bean
    public CommandLineRunner criarAdministrador(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder,
            @Value("${ADMIN_EMAIL:}") String email,
            @Value("${ADMIN_PASSWORD:}") String senha,
            @Value("${ADMIN_RESET_PASSWORD:false}") boolean redefinirSenha) {

        return args -> {

            if (email.isBlank() || senha.isBlank()) {
                return;
            }

            String emailNormalizado = email.trim()
                    .toLowerCase(Locale.ROOT);

            if (senha.length() < 8 ||
                    senha.getBytes(StandardCharsets.UTF_8).length > 72) {

                throw new IllegalArgumentException(
                        "Senha administrativa invalida."
                );
            }

            var usuarioExistente =
                    usuarioRepository.findByEmail(emailNormalizado);

            if (usuarioExistente.isPresent()) {

                Usuario admin = usuarioExistente.get();

                if (admin.getPerfil() != PerfilUsuario.ADMIN) {
                    throw new IllegalStateException(
                            "O e-mail informado pertence a um usuario nao administrativo."
                    );
                }

                if (redefinirSenha) {

                    admin.setSenha(passwordEncoder.encode(senha));

                    usuarioRepository.save(admin);

                    System.out.println(
                            "Senha administrativa atualizada com sucesso!"
                    );

                } else {

                    System.out.println(
                            "Administrador AromaStore ja cadastrado."
                    );
                }

                return;
            }

            Usuario admin = new Usuario();

            admin.setNome("Administrador AromaStore");
            admin.setEmail(emailNormalizado);
            admin.setSenha(passwordEncoder.encode(senha));
            admin.setPerfil(PerfilUsuario.ADMIN);
            admin.setAtivo(true);

            usuarioRepository.save(admin);

            System.out.println(
                    "Administrador AromaStore criado com sucesso!"
            );
        };
    }
}