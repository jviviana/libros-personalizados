package com.proyecto.gateway.filter;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.crypto.SecretKey;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.*;

// Se ejecuta en cada petición ANTES de enviarla al microservicio:
// 1. /api/auth/** (registro y login) pasa sin token.
// 2. El resto necesita "Authorization: Bearer <token>" válido; si no, responde 401.
// 3. Con el token válido agrega X-User-Id y X-User-Role. Las que mande el cliente
//    se descartan, para que nadie pueda hacerse pasar por otro usuario o por ADMIN.
@Component
public class JwtFiltro extends OncePerRequestFilter {

    private final SecretKey clave;

    public JwtFiltro(@Value("${jwt.secret}") String secreto) {
        this.clave = Keys.hmacShaKeyFor(secreto.getBytes(StandardCharsets.UTF_8));
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        Map<String, String> delToken = new HashMap<>();

        if (!request.getServletPath().startsWith("/api/auth/")) {
            String autorizacion = request.getHeader("Authorization");
            if (autorizacion == null || !autorizacion.startsWith("Bearer ")) {
                noAutorizado(response, "Falta el token");
                return;
            }
            try {
                Claims claims = Jwts.parser().verifyWith(clave).build()
                        .parseSignedClaims(autorizacion.substring(7))
                        .getPayload();
                delToken.put("x-user-id", claims.getSubject());
                delToken.put("x-user-role", claims.get("rol", String.class));
            } catch (JwtException | IllegalArgumentException e) {
                noAutorizado(response, "Token inválido o vencido");
                return;
            }
        }

        chain.doFilter(new PeticionConUsuario(request, delToken), response);
    }

    private void noAutorizado(HttpServletResponse response, String mensaje) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(
                "{\"status\":401,\"error\":\"Unauthorized\",\"mensaje\":\"" + mensaje + "\"}");
    }

    // Las cabeceras de una petición no se pueden modificar; por eso se envuelve:
    // las X-User-* salen solo del token y las demás se copian igual.
    private static class PeticionConUsuario extends HttpServletRequestWrapper {

        private final Map<String, String> delToken;

        PeticionConUsuario(HttpServletRequest request, Map<String, String> delToken) {
            super(request);
            this.delToken = delToken;
        }

        private static boolean esDeUsuario(String nombre) {
            return nombre.toLowerCase(Locale.ROOT).startsWith("x-user-");
        }

        @Override
        public String getHeader(String nombre) {
            return esDeUsuario(nombre) ? delToken.get(nombre.toLowerCase(Locale.ROOT)) : super.getHeader(nombre);
        }

        @Override
        public Enumeration<String> getHeaders(String nombre) {
            if (!esDeUsuario(nombre)) {
                return super.getHeaders(nombre);
            }
            String valor = getHeader(nombre);
            return Collections.enumeration(valor == null ? List.of() : List.of(valor));
        }

        @Override
        public Enumeration<String> getHeaderNames() {
            List<String> nombres = new ArrayList<>(Collections.list(super.getHeaderNames()));
            nombres.removeIf(PeticionConUsuario::esDeUsuario);
            nombres.addAll(delToken.keySet());
            return Collections.enumeration(nombres);
        }
    }
}
