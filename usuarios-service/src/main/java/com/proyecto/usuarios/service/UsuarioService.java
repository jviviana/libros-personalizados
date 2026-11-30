package com.proyecto.usuarios.service;

import com.proyecto.usuarios.dto.*;
import com.proyecto.usuarios.entity.Rol;
import com.proyecto.usuarios.entity.Usuario;
import com.proyecto.usuarios.exception.AccesoDenegadoException;
import com.proyecto.usuarios.exception.CorreoDuplicadoException;
import com.proyecto.usuarios.exception.CredencialesInvalidasException;
import com.proyecto.usuarios.exception.RecursoNoEncontradoException;
import com.proyecto.usuarios.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

// SERVICE: aquí vive la lógica de negocio. El controller solo recibe y devuelve DTO.
@Service
public class UsuarioService {

    private final UsuarioRepository usuarios;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public UsuarioService(UsuarioRepository usuarios, PasswordEncoder passwordEncoder,
                          JwtService jwtService) {
        this.usuarios = usuarios;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    // ---------- Autenticación ----------

    @Transactional
    public AuthResponse registrar(RegistroRequest req) {
        String email = normalizar(req.email());
        if (usuarios.existsByEmailIgnoreCase(email)) {
            throw new CorreoDuplicadoException(email);
        }
        Usuario nuevo = usuarios.save(new Usuario(req.nombre().trim(), email,
                passwordEncoder.encode(req.password()), Rol.USER));
        return new AuthResponse(jwtService.generarToken(nuevo), UsuarioResponse.de(nuevo));
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest req) {
        Usuario usuario = usuarios.findByEmailIgnoreCase(normalizar(req.email()))
                .filter(u -> passwordEncoder.matches(req.password(), u.getPasswordHash()))
                .orElseThrow(CredencialesInvalidasException::new);
        return new AuthResponse(jwtService.generarToken(usuario), UsuarioResponse.de(usuario));
    }

    // ---------- CRUD ----------
    // solicitanteId y rolSolicitante vienen de las cabeceras X-User-Id y X-User-Role
    // que agrega el gateway después de validar el JWT.

    @Transactional(readOnly = true)
    public List<UsuarioResponse> listar(String rolSolicitante) {
        exigirAdmin(rolSolicitante);
        return usuarios.findAll().stream().map(UsuarioResponse::de).toList();
    }

    @Transactional(readOnly = true)
    public UsuarioResponse obtener(Long id, Long solicitanteId, String rolSolicitante) {
        exigirAdminOPropio(id, solicitanteId, rolSolicitante);
        return UsuarioResponse.de(buscar(id));
    }

    @Transactional
    public UsuarioResponse actualizar(Long id, Long solicitanteId, UsuarioUpdateRequest req) {
        if (!id.equals(solicitanteId)) {
            throw new AccesoDenegadoException("Solo puedes modificar tus propios datos");
        }
        Usuario usuario = buscar(id);
        String email = normalizar(req.email());
        if (!email.equalsIgnoreCase(usuario.getEmail()) && usuarios.existsByEmailIgnoreCase(email)) {
            throw new CorreoDuplicadoException(email);
        }
        usuario.setNombre(req.nombre().trim());
        usuario.setEmail(email);
        if (req.password() != null && !req.password().isBlank()) {
            usuario.setPasswordHash(passwordEncoder.encode(req.password()));
        }
        return UsuarioResponse.de(usuario);   // @Transactional guarda los cambios al terminar
    }

    @Transactional
    public void eliminar(Long id, String rolSolicitante) {
        exigirAdmin(rolSolicitante);
        usuarios.delete(buscar(id));
    }

    // ---------- Auxiliares ----------

    private Usuario buscar(Long id) {
        return usuarios.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario", id));
    }

    private void exigirAdmin(String rol) {
        if (!Rol.ADMIN.name().equals(rol)) {
            throw new AccesoDenegadoException("Solo un administrador puede hacer esta operación");
        }
    }

    private void exigirAdminOPropio(Long id, Long solicitanteId, String rol) {
        if (!Rol.ADMIN.name().equals(rol) && !id.equals(solicitanteId)) {
            throw new AccesoDenegadoException("No puedes consultar los datos de otro usuario");
        }
    }

    private String normalizar(String email) {
        return email.trim().toLowerCase();
    }
}
