/** Define la autenticación JWT o las reglas de autorización de este servicio. */
package com.tiendazapatillas.pagos.security;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;

/** Token interno de pagos, sin rol ADMIN y válido solo para descontar inventario. */
@Service
public class TokenInventarioService {
    private final JwtEncoder encoder;
    private final MacAlgorithm algorithm;
    private final String issuer;

    /** Inicializa el objeto con las dependencias o los valores recibidos. */
    public TokenInventarioService(@Value("${jwt.secret:${JWT_SECRET}}") String secret,
                                   @Value("${jwt.issuer:${JWT_ISSUER:urbanstep}}") String issuer) {
        byte[] key = secret.getBytes(StandardCharsets.UTF_8);
        if (key.length < 32) throw new IllegalStateException("JWT_SECRET necesita al menos 32 bytes");
        this.encoder = new NimbusJwtEncoder(new ImmutableSecret<>(key));
        this.algorithm = key.length >= 64 ? MacAlgorithm.HS512 : key.length >= 48 ? MacAlgorithm.HS384 : MacAlgorithm.HS256;
        this.issuer = issuer;
    }

    /** Emite un token interno limitado al descuento de inventario. */
    public String crearTokenDescuentoInventario() {
        Instant ahora = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder().subject("servicio:pagos").issuer(issuer)
                .claim("service", "pagos").claim("scope", "inventario:descontar")
                .audience(List.of("productos")).issuedAt(ahora).expiresAt(ahora.plusSeconds(60)).build();
        return encoder.encode(JwtEncoderParameters.from(JwsHeader.with(algorithm).build(), claims)).getTokenValue();
    }
}
