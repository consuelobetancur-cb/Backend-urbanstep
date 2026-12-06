/** Define la autenticación JWT o las reglas de autorización de este servicio. */
package com.example.gateway.security;

import io.jsonwebtoken.Claims;
import java.util.List;

/** Rutas públicas y permisos del Gateway. Los microservicios verifican su propio JWT. */
public final class JwtPolicy {
    /** Inicializa el objeto con las dependencias o los valores recibidos. */
    private JwtPolicy() {}

    /** Identifica las rutas que pueden consultarse sin autenticación. */
    public static boolean esPublico(String metodo, String path) {
        if ("OPTIONS".equals(metodo)) return true;
        if ("GET".equals(metodo)) {
            return coincide(path, List.of("/api/zapatillas", "/api/categoria", "/api/inventario/zapatilla",
                    "/api/promociones/activas", "/api/promociones/validar", "/api/resenas/zapatilla",
                    "/api/soporte/faq", "/api/envios/cotizar", "/v3/api-docs", "/swagger-ui"))
                    || path.equals("/api/inventario")
                    || path.equals("/swagger-ui.html") || path.equals("/actuator/health");
        }
        return "POST".equals(metodo) && List.of("/api/usuarios/login", "/api/usuarios/registro",
                "/api/soporte/solicitudes", "/api/suscripciones").contains(path);
    }

    /** Identifica las operaciones reservadas para administradores. */
    public static boolean requiereAdmin(String metodo, String path) {
        if (path.matches("/api/usuarios/[^/]+/password")) return true;
        if (path.equals("/api/usuarios") && "GET".equals(metodo)) return true;
        if (path.equals("/api/inventario/critico") || path.matches("/api/inventario/[^/]+/historial")) return true;
        if (coincide(path, List.of("/api/reportes", "/api/soporte/admin"))) return true;
        if (path.equals("/api/pedidos/admin") || path.equals("/api/resenas/pendientes")
                || path.endsWith("/moderar")) return true;
        if (path.startsWith("/api/envios") && (path.endsWith("/etiqueta")
                || (!"GET".equals(metodo) && !("POST".equals(metodo) && path.equals("/api/envios"))))) return true;
        return !"GET".equals(metodo) && coincide(path,
                List.of("/api/zapatillas", "/api/categoria", "/api/inventario", "/api/promociones"));
    }

    /** Distingue los tokens internos de los tokens de usuarios. */
    public static boolean esTokenServicio(Claims claims) { return claims.containsKey("service"); }

    /** Limita el token interno a la operación autorizada. */
    public static boolean permiteServicio(Claims claims, String metodo, String path) {
        return "pagos".equals(claims.get("service"))
                && "servicio:pagos".equals(claims.getSubject())
                && "inventario:descontar".equals(claims.get("scope"))
                && claims.getAudience() != null && claims.getAudience().contains("productos")
                && "POST".equals(metodo) && "/api/inventario/descontar".equals(path);
    }

    /** Comprueba si una ruta pertenece a los prefijos indicados. */
    private static boolean coincide(String path, List<String> prefijos) {
        return prefijos.stream().anyMatch(p -> path.equals(p) || path.startsWith(p + "/"));
    }
}
