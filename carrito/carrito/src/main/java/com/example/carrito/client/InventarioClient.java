/** Configura la comunicación HTTP con otros servicios y la autorización cuando corresponde. */

package com.example.carrito.client;

import com.example.carrito.dto.InventarioDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/** Configura la comunicación HTTP con otros servicios y la autorización cuando corresponde. */
@FeignClient(
    name = "ms-inventario",
    url = "${catalogo.url}"
)
public interface InventarioClient {

    /** Consulta las existencias asociadas a la zapatilla. */
    @GetMapping(
        "/api/inventario/zapatilla/{zapatillaId}/talla/{talla}"
    )
    InventarioDTO consultarStock(
        @PathVariable("zapatillaId") Long zapatillaId,
        @PathVariable("talla") String talla
    );
}
