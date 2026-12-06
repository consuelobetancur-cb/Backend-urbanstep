/** Recibe solicitudes HTTP y delega las operaciones en el servicio correspondiente. */
package com.tiendazapatillas.productos.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.tiendazapatillas.productos.model.Zapatillas;
import com.tiendazapatillas.productos.service.ZapatillaService;

import jakarta.validation.Valid;

/** Recibe solicitudes HTTP y delega las operaciones en el servicio correspondiente. */
@RestController
@RequestMapping("/api/zapatillas")
public class ZapatillaController {

    private final ZapatillaService zapatillaService;

    /** Inicializa el objeto con las dependencias o los valores recibidos. */
    public ZapatillaController(ZapatillaService zapatillaService) {
        this.zapatillaService = zapatillaService;
    }

    // ==========================================
    // OBTENER TODAS LAS ZAPATILLAS
    // ==========================================
    /** Consulta todos los registros disponibles. */
    @GetMapping
    public ResponseEntity<List<Zapatillas>> obtenerTodas() {
        return ResponseEntity.ok(zapatillaService.obtenerTodas());
    }

    // ==========================================
    // OBTENER ZAPATILLA POR ID
    // ==========================================
    /** Busca el registro correspondiente al identificador recibido. */
    @GetMapping("/{id}")
    public ResponseEntity<Zapatillas> obtenerPorId(@PathVariable Long id) {

        return zapatillaService.obtenerPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // ==========================================
    // BUSCAR ZAPATILLAS CON FILTROS
    // ==========================================
    /** Busca zapatillas aplicando los filtros recibidos. */
    @GetMapping("/buscar")
    public ResponseEntity<List<Zapatillas>> buscarZapatillas(
            @RequestParam(required = false) String nombre,
            @RequestParam(required = false) String marca,
            @RequestParam(required = false) String talla,
            @RequestParam(required = false) String color,
            @RequestParam(required = false) java.math.BigDecimal precioMin,
            @RequestParam(required = false) java.math.BigDecimal precioMax) {

        List<Zapatillas> resultados =
                zapatillaService.buscarConFiltros(
                        nombre,
                        marca,
                        talla,
                        color,
                        precioMin,
                        precioMax
                );

        return ResponseEntity.ok(resultados);
    }

    // ==========================================
    // CREAR ZAPATILLA
    // ==========================================
    /** Registra un nuevo elemento con los datos recibidos. */
    @PostMapping
    public ResponseEntity<?> crear(
            @Valid @RequestBody Zapatillas zapatilla,
            BindingResult resultado) {

        // ------------------------------------------
        // VALIDAR CAMPOS
        // ------------------------------------------
        if (resultado.hasErrors()) {

            Map<String, String> errores = new HashMap<>();

            resultado.getFieldErrors().forEach(error -> {
                errores.put(
                        error.getField(),
                        error.getDefaultMessage()
                );
            });

            return ResponseEntity
                    .badRequest()
                    .body(errores);
        }

        // ------------------------------------------
        // GUARDAR ZAPATILLA
        // ------------------------------------------
        try {

            Zapatillas nuevaZapatilla =
                    zapatillaService.guardar(zapatilla);

            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(nuevaZapatilla);

        } catch (Exception e) {

            e.printStackTrace();

            Map<String, String> error = new HashMap<>();

            error.put(
                    "error",
                    String.valueOf(e.getMessage())
            );

            return ResponseEntity
                    .badRequest()
                    .body(error);
        }
    }

    // ==========================================
    // ACTUALIZAR ZAPATILLA
    // ==========================================
    /** Guarda los cambios del elemento indicado. */
    @PutMapping("/{id}")
    public ResponseEntity<Zapatillas> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody Zapatillas detalles) {

        Zapatillas actualizada =
                zapatillaService.actualizar(id, detalles);

        return ResponseEntity.ok(actualizada);
    }

    // ==========================================
    // ELIMINAR ZAPATILLA
    // ==========================================
    /** Elimina el elemento indicado. */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(
            @PathVariable Long id) {

        // Permitir también limpiar inventario antiguo cuyo modelo ya fue eliminado.
        if (zapatillaService.obtenerPorId(id).isEmpty() && !zapatillaService.tieneInventario(id)) {
            return ResponseEntity.notFound().build();
        }

        zapatillaService.eliminar(id);

        return ResponseEntity.noContent().build();
    }
}
