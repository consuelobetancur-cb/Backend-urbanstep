/** Configura la comunicación HTTP con otros servicios y la autorización cuando corresponde. */
package com.example.pedido.client;


import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.math.BigDecimal;

/** Configura la comunicación HTTP con otros servicios y la autorización cuando corresponde. */
@FeignClient(
    name = "catalogo-service",
    url = "${catalogo.service.url}"
)
public interface CatalogoClient {

    /** Busca los datos del producto asociado al registro de inventario. */
    @GetMapping("/api/zapatillas/{id}")
    ZapatillaDTO obtenerZapatilla(@PathVariable("id") Long id);

    /** Define los datos intercambiados por la operación y sus restricciones cuando corresponde. */
    record ZapatillaDTO(
        Long id,
        String nombre,
        BigDecimal precio,
        Integer stock
    ) {}
}
