package com.proyecto.usuarios.config;

import com.proyecto.usuarios.entity.Rol;
import com.proyecto.usuarios.entity.Usuario;
import com.proyecto.usuarios.repository.UsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class SeguridadConfig {

    private static final Logger log = LoggerFactory.getLogger(SeguridadConfig.class);

    // BCrypt: cada contraseña se guarda como un hash irreversible.
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // Al arrancar, crea el usuario ADMIN si todavía no existe.
    // Así el administrador puede gestionar plantillas y estilos desde el primer momento.
    @Bean
    public CommandLineRunner crearAdmin(UsuarioRepository usuarios, PasswordEncoder encoder,
                                        @Value("${admin.email}") String email,
                                        @Value("${admin.password}") String password) {
        return args -> {
            if (!usuarios.existsByEmailIgnoreCase(email)) {
                usuarios.save(new Usuario("Administrador", email.toLowerCase(),
                        encoder.encode(password), Rol.ADMIN));
                log.info("Usuario administrador creado: {}", email);
            }
        };
    }
}
