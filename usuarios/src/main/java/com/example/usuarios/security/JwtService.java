/** Define la autenticación JWT o las reglas de autorización de este servicio. */
package com.example.usuarios.security;

import com.example.usuarios.model.Rol;
import com.example.usuarios.model.Usuario;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Define la autenticación JWT o las reglas de autorización de este servicio. */
@Service
public class JwtService {

    @Value("${jwt.secret:${JWT_SECRET}}")
    private String secret;

    @Value("${jwt.expiration-ms:${JWT_EXPIRATION_MS:86400000}}")
    private long expirationMs;

    @Value("${jwt.issuer:${JWT_ISSUER:urbanstep}}")
    private String issuer;

    /** Construye la clave de firma a partir del secreto configurado. */
    private SecretKey getKey() {
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    /** Firma un JWT con la identidad, los roles y el vencimiento del usuario. */
    public String generarToken(Usuario usuario) {
        String rol = usuario.getRol() != null ? usuario.getRol().name() : Rol.CLIENTE.name();

        Map<String, Object> claims = new LinkedHashMap<>();
        claims.put("userId", usuario.getId());
        claims.put("id", usuario.getId());           // compatibilidad con clientes existentes
        claims.put("rol", rol);                      // compatibilidad con clientes existentes
        claims.put("roles", List.of(rol));
        claims.put("authorities", List.of("ROLE_" + rol));

        long ahora = System.currentTimeMillis();

        return Jwts.builder()
                .subject(usuario.getCorreo())
                .issuer(issuer)
                .claims(claims)
                .issuedAt(new Date(ahora))
                .expiration(new Date(ahora + expirationMs))
                .signWith(getKey())
                .compact();
    }

    /** Verifica el JWT y devuelve sus datos. */
    public Claims extraerClaims(String token) {
        return Jwts.parser()
                .verifyWith(getKey())
                .requireIssuer(issuer)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    /** Comprueba que el JWT sea auténtico y no haya vencido. */
    public boolean esTokenValido(String token) {
        try {
            Claims claims = extraerClaims(token);
            return claims.getExpiration() != null && claims.getExpiration().after(new Date());
        } catch (Exception e) {
            return false;
        }
    }

    /** Obtiene el correo incluido en el token verificado. */
    public String extraerCorreo(String token) {
        return extraerClaims(token).getSubject();
    }

    /** Obtiene el rol incluido en el token verificado. */
    public String extraerRol(String token) {
        Object rol = extraerClaims(token).get("rol");
        return rol != null ? rol.toString() : "";
    }
}
