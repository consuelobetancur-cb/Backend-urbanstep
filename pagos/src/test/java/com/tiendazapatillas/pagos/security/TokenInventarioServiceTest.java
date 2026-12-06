/** Comprueba el comportamiento esperado mediante pruebas automatizadas. */
package com.tiendazapatillas.pagos.security;

import com.nimbusds.jose.crypto.MACVerifier;
import com.nimbusds.jwt.SignedJWT;
import org.junit.jupiter.api.Test;
import java.util.Date;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

/** Comprueba el comportamiento esperado mediante pruebas automatizadas. */
class TokenInventarioServiceTest {
    /** Verifica el escenario: firma credencial limitada de un minuto sin rol administrador. */
    @Test
    void firmaCredencialLimitadaDeUnMinutoSinRolAdministrador() throws Exception {
        for (int longitud : List.of(32, 48, 64, 88)) {
            String secret = "x".repeat(longitud);
            var servicio = new TokenInventarioService(secret, "urbanstep");
            SignedJWT jwt = SignedJWT.parse(servicio.crearTokenDescuentoInventario());
            assertTrue(jwt.verify(new MACVerifier(secret)));
            var claims = jwt.getJWTClaimsSet();
            assertEquals("servicio:pagos", claims.getSubject());
            assertEquals("urbanstep", claims.getIssuer());
            assertEquals("pagos", claims.getStringClaim("service"));
            assertEquals("inventario:descontar", claims.getStringClaim("scope"));
            assertEquals(List.of("productos"), claims.getAudience());
            assertNull(claims.getClaim("roles"));
            assertTrue(claims.getExpirationTime().after(new Date()));
            assertTrue(claims.getExpirationTime().getTime() - System.currentTimeMillis() <= 60_000);
        }
    }
}
