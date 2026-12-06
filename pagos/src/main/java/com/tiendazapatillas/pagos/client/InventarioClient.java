/** Configura la comunicación HTTP con otros servicios y la autorización cuando corresponde. */

package com.tiendazapatillas.pagos.client;

import com.tiendazapatillas.pagos.dto.ProductoCompraDTO;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.List;
import com.tiendazapatillas.pagos.security.TokenInventarioService;

/** Configura la comunicación HTTP con otros servicios y la autorización cuando corresponde. */
@Component
public class InventarioClient {

    private final RestClient restClient;
    private final TokenInventarioService jwtVerifier;

    /** Inicializa el objeto con las dependencias o los valores recibidos. */
    public InventarioClient(
            @Value("${inventario.url}") String inventarioUrl,
            TokenInventarioService jwtVerifier) {

        this.jwtVerifier = jwtVerifier;

        this.restClient = RestClient.builder()
                .baseUrl(inventarioUrl)
                .build();
    }

    /** Descuenta las cantidades solicitadas del inventario. */
    public void descontarProductos(List<ProductoCompraDTO> productos) {

        if (productos == null || productos.isEmpty()) {
            throw new IllegalArgumentException(
                    "No existen productos para descontar");
        }

        try {

            System.out.println("================================");
            System.out.println("ENVIANDO DESCUENTO A INVENTARIO");
            System.out.println("Productos: " + productos.size());

            productos.forEach(producto -> {
                System.out.println(
                        "Zapatilla ID: " + producto.getZapatillaId()
                );
                System.out.println(
                        "Talla: " + producto.getTalla()
                );
                System.out.println(
                        "Cantidad: " + producto.getCantidad()
                );
            });

            restClient.post()
                    .uri("/api/inventario/descontar")
                    .headers(headers -> headers.setBearerAuth(jwtVerifier.crearTokenDescuentoInventario()))
                    .contentType(MediaType.APPLICATION_JSON)
                    .accept(MediaType.APPLICATION_JSON)
                    .body(productos)
                    .retrieve()
                    .toBodilessEntity();

            System.out.println("DESCUENTO ENVIADO CORRECTAMENTE");
            System.out.println("================================");

        } catch (RestClientException e) {

            System.err.println("ERROR DE COMUNICACIÓN CON INVENTARIO");
            System.err.println(e.getMessage());

            throw new RuntimeException(
                    "No fue posible descontar el inventario", e);
        }
    }
}
