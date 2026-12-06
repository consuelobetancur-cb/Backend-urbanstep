/** Define la autenticación JWT o las reglas de autorización de este servicio. */
package com.example.gateway.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.*;

/** Verifica firma, caducidad y emisor de forma independiente en cada proceso. */
public class JwtVerifier {
    @Value("${jwt.secret:${JWT_SECRET}}")
    private String secret;
    @Value("${jwt.issuer:${JWT_ISSUER:urbanstep}}")
    private String issuer;

    /** Construye la clave de firma a partir del secreto configurado. */
    protected SecretKey getKey() {
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    /** Rechaza una configuración JWT incompleta o insegura. */
    public void comprobarConfiguracion() {
        getKey(); // Falla al arrancar si la clave es vacía o tiene menos de 256 bits.
        if (issuer == null || issuer.isBlank()) throw new IllegalStateException("JWT_ISSUER no puede estar vacío");
    }

    /** Comprueba la autenticidad y las condiciones exigidas al token. */
    public Claims validar(String token) {
        Claims claims = Jwts.parser().verifyWith(getKey()).requireIssuer(issuer)
                .build().parseSignedClaims(token).getPayload();
        if (claims.getExpiration() == null || !claims.getExpiration().after(new Date())) {
            throw new IllegalArgumentException("El token no tiene caducidad válida");
        }
        if (claims.getSubject() == null || claims.getSubject().isBlank()) {
            throw new IllegalArgumentException("El token no identifica al usuario o servicio");
        }
        return claims;
    }

    /** Obtiene el correo incluido en el token verificado. */
    public String extraerCorreo(Claims claims) { return claims.getSubject(); }

    /** Obtiene el identificador del usuario incluido en el token. */
    public Long extraerUserId(Claims claims) {
        Object valor = claims.getOrDefault("userId", claims.get("id"));
        try { return valor == null ? null : Long.valueOf(valor.toString()); }
        catch (NumberFormatException e) { return null; }
    }

    /** Obtiene los roles reconocidos del token verificado. */
    public List<String> extraerRoles(Claims claims) {
        Set<String> roles = new LinkedHashSet<>();
        for (String nombre : List.of("roles", "authorities", "rol")) {
            Object valor = claims.get(nombre);
            if (valor == null) continue;
            Collection<?> valores = valor instanceof Collection<?> lista ? lista : List.of(valor);
            for (Object item : valores) {
                if (item == null) continue;
                String rol = item.toString().trim().toUpperCase(Locale.ROOT);
                if (rol.startsWith("ROLE_")) rol = rol.substring(5);
                if (!rol.isBlank()) roles.add(rol);
            }
        }
        return new ArrayList<>(roles);
    }

    /** Comprueba si los roles incluyen permisos de administrador. */
    public boolean esAdmin(List<String> roles) {
        return roles.contains("ADMIN") || roles.contains("ADMINISTRADOR");
    }

    /** Credencial de 60 segundos, sin rol ADMIN y exclusiva para descontar inventario. */
    public String crearTokenDescuentoInventario() {
        long ahora = System.currentTimeMillis();
        return Jwts.builder().subject("servicio:pagos").issuer(issuer)
                .claim("service", "pagos").claim("scope", "inventario:descontar")
                .audience().add("productos").and()
                .issuedAt(new Date(ahora)).expiration(new Date(ahora + 60_000))
                .signWith(getKey()).compact();
    }
}
