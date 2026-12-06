/** Define la autenticación JWT o las reglas de autorización de este servicio. */
package com.example.gateway.security;

import io.jsonwebtoken.Claims;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.*;

/** Define la autenticación JWT o las reglas de autorización de este servicio. */
public class JwtVerificationFilter extends OncePerRequestFilter {
    public static final String HEADER_USER_ID = "X-Auth-User-Id";
    public static final String HEADER_USER_EMAIL = "X-Auth-User-Email";
    public static final String HEADER_ROLES = "X-Auth-Roles";
    public static final String CLAIMS_ATTRIBUTE = "com.example.gateway.security.verifiedClaims";
    private final JwtVerifier verifier;

    /** Inicializa el objeto con las dependencias o los valores recibidos. */
    public JwtVerificationFilter(JwtVerifier verifier) { this.verifier = verifier; }

    /** Valida el JWT y los permisos antes de continuar con la solicitud. */
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        String path = request.getRequestURI().substring(request.getContextPath().length());
        String rutaMinuscula = path.toLowerCase(Locale.ROOT);
        if (path.contains(";") || path.contains("\\") || path.contains("//")
                || path.contains("/../") || path.contains("/./")
                || rutaMinuscula.matches(".*%(?:2f|5c|2e|3b|25).*")) {
            responder(response, 400, "Ruta no valida");
            return;
        }
        if (path.length() > 1 && path.endsWith("/")) path = path.substring(0, path.length() - 1);
        String metodo = request.getMethod().toUpperCase(Locale.ROOT);
        String authorization = request.getHeader("Authorization");
        boolean publico = JwtPolicy.esPublico(metodo, path);
        // Preflight CORS no tiene credenciales. Las rutas públicas aceptan ausencia de JWT,
        // pero rechazan un JWT enviado explícitamente si no es auténtico.
        if ("OPTIONS".equals(metodo) || (publico && authorization == null)) {
            chain.doFilter(new IdentityRequest(request, Map.of()), response);
            return;
        }
        if (authorization == null || !authorization.startsWith("Bearer ") || authorization.substring(7).isBlank()) {
            responder(response, 401, "Se requiere un token JWT valido");
            return;
        }
        Claims claims;
        try { claims = verifier.validar(authorization.substring(7).trim()); }
        catch (RuntimeException e) {
            responder(response, 401, "Token JWT invalido o expirado");
            return;
        }
        List<String> roles = verifier.extraerRoles(claims);
        if (JwtPolicy.esTokenServicio(claims)) {
            if (!JwtPolicy.permiteServicio(claims, metodo, path)) {
                responder(response, 403, "Token de servicio no autorizado para esta operacion");
                return;
            }
        } else if (!publico && JwtPolicy.requiereAdmin(metodo, path) && !verifier.esAdmin(roles)) {
            responder(response, 403, "Acceso denegado: se requiere rol ADMIN");
            return;
        }
        Map<String, String> identidad = new LinkedHashMap<>();
        Long id = verifier.extraerUserId(claims);
        if (id != null) identidad.put(HEADER_USER_ID.toLowerCase(Locale.ROOT), id.toString());
        identidad.put(HEADER_USER_EMAIL.toLowerCase(Locale.ROOT), verifier.extraerCorreo(claims));
        identidad.put(HEADER_ROLES.toLowerCase(Locale.ROOT), String.join(",", roles));
        request.setAttribute(CLAIMS_ATTRIBUTE, claims);
        chain.doFilter(new IdentityRequest(request, identidad), response);
    }

    /** Devuelve la respuesta correspondiente a la operación recibida. */
    private void responder(HttpServletResponse response, int status, String mensaje) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json;charset=UTF-8");
        if (status == 401) response.setHeader("WWW-Authenticate", "Bearer");
        response.getWriter().write("{\"status\":" + status + ",\"error\":\"" + mensaje + "\"}");
    }

    /** Ningún servicio confía en identidad o roles declarados en cabeceras por el cliente. */
    private static final class IdentityRequest extends HttpServletRequestWrapper {
        private final Map<String, String> identidad;
        /** Inicializa el objeto con las dependencias o los valores recibidos. */
        IdentityRequest(HttpServletRequest request, Map<String, String> identidad) {
            super(request);
            this.identidad = identidad;
        }
        /** Devuelve el valor de header. */
        @Override public String getHeader(String name) {
            if (name != null && name.toLowerCase(Locale.ROOT).startsWith("x-auth-")) {
                return identidad.get(name.toLowerCase(Locale.ROOT));
            }
            return super.getHeader(name);
        }
        /** Devuelve el valor de headers. */
        @Override public Enumeration<String> getHeaders(String name) {
            if (name != null && name.toLowerCase(Locale.ROOT).startsWith("x-auth-")) {
                String valor = getHeader(name);
                return Collections.enumeration(valor == null ? List.of() : List.of(valor));
            }
            return super.getHeaders(name);
        }
        /** Devuelve el valor de header names. */
        @Override public Enumeration<String> getHeaderNames() {
            Set<String> nombres = new LinkedHashSet<>();
            Collections.list(super.getHeaderNames()).stream()
                    .filter(n -> !n.toLowerCase(Locale.ROOT).startsWith("x-auth-"))
                    .forEach(nombres::add);
            nombres.addAll(identidad.keySet());
            return Collections.enumeration(nombres);
        }
    }
}
