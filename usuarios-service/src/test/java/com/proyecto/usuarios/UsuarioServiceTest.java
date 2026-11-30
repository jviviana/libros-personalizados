package com.proyecto.usuarios;

import com.proyecto.usuarios.dto.AuthResponse;
import com.proyecto.usuarios.dto.LoginRequest;
import com.proyecto.usuarios.dto.RegistroRequest;
import com.proyecto.usuarios.entity.Rol;
import com.proyecto.usuarios.entity.Usuario;
import com.proyecto.usuarios.exception.AccesoDenegadoException;
import com.proyecto.usuarios.exception.CorreoDuplicadoException;
import com.proyecto.usuarios.exception.CredencialesInvalidasException;
import com.proyecto.usuarios.repository.UsuarioRepository;
import com.proyecto.usuarios.service.JwtService;
import com.proyecto.usuarios.service.UsuarioService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.nio.charset.StandardCharsets;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class UsuarioServiceTest {

    private static final String SECRETO = "clave-de-prueba-con-mas-de-32-caracteres!!";

    private UsuarioRepository repo;
    private final PasswordEncoder encoder = new BCryptPasswordEncoder();
    private UsuarioService service;

    @BeforeEach
    void preparar() {
        repo = mock(UsuarioRepository.class);
        service = new UsuarioService(repo, encoder, new JwtService(SECRETO, 60));
    }

    @Test
    void registrarDevuelveTokenConIdYRol() {
        when(repo.existsByEmailIgnoreCase("ana@correo.com")).thenReturn(false);
        when(repo.save(any(Usuario.class))).thenAnswer(inv -> {
            Usuario u = inv.getArgument(0);
            u.setId(7L);
            return u;
        });

        AuthResponse resp = service.registrar(new RegistroRequest("Ana", " Ana@Correo.com ", "secreta1"));

        assertThat(resp.usuario().email()).isEqualTo("ana@correo.com");
        assertThat(resp.usuario().rol()).isEqualTo("USER");
        Claims claims = Jwts.parser()
                .verifyWith(Keys.hmacShaKeyFor(SECRETO.getBytes(StandardCharsets.UTF_8)))
                .build().parseSignedClaims(resp.token()).getPayload();
        assertThat(claims.getSubject()).isEqualTo("7");
        assertThat(claims.get("rol")).isEqualTo("USER");
    }

    @Test
    void registrarConCorreoRepetidoLanza409() {
        when(repo.existsByEmailIgnoreCase("ana@correo.com")).thenReturn(true);
        assertThatThrownBy(() -> service.registrar(new RegistroRequest("Ana", "ana@correo.com", "secreta1")))
                .isInstanceOf(CorreoDuplicadoException.class);
        verify(repo, never()).save(any());
    }

    @Test
    void loginConContrasenaIncorrectaLanza401() {
        Usuario u = new Usuario("Ana", "ana@correo.com", encoder.encode("secreta1"), Rol.USER);
        when(repo.findByEmailIgnoreCase("ana@correo.com")).thenReturn(Optional.of(u));
        assertThatThrownBy(() -> service.login(new LoginRequest("ana@correo.com", "otra")))
                .isInstanceOf(CredencialesInvalidasException.class);
    }

    @Test
    void usuarioNormalNoPuedeListarUsuarios() {
        assertThatThrownBy(() -> service.listar("USER"))
                .isInstanceOf(AccesoDenegadoException.class);
    }
}
