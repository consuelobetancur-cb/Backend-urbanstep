/** Configura la comunicación HTTP con otros servicios y la autorización cuando corresponde. */
package com.example.carrito.client;

import com.example.carrito.dto.ProductoDTO;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/** Configura la comunicación HTTP con otros servicios y la autorización cuando corresponde. */
@FeignClient(
    name = "ms-catalogo",
    url = "${catalogo.url}"
)
public interface CatalogoClient {

    // Consultar una zapatilla por su ID en el microservicio de Productos
    /** Consulta los datos de la zapatilla en el servicio de catálogo. */
    @GetMapping("/api/zapatillas/{id}")
    ProductoDTO obtenerProducto(@PathVariable("id") Long id);

}
