/** Comprueba el comportamiento esperado mediante pruebas automatizadas. */
package com.tiendazapatillas.productos.service;

import com.tiendazapatillas.productos.model.*;
import com.tiendazapatillas.productos.repository.*;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;

/** Solo utiliza H2 en memoria; nunca borra productos de catalogo_db. */
@DataJpaTest(properties = "spring.jpa.hibernate.ddl-auto=create-drop")
@Import(ZapatillaService.class)
class EliminarZapatillaTest {
    @Autowired private ZapatillaService service;
    @Autowired private ZapatillaRepository zapatillas;
    @Autowired private InventarioRepository inventario;
    @Autowired private MovimientoInventarioRepository movimientos;
    @Autowired private EntityManager entityManager;

    /** Verifica el escenario: elimina solo el modelo elegido con todas sus tallas ymovimientos. */
    @Test
    void eliminaSoloElModeloElegidoConTodasSusTallasYMovimientos() {
        Zapatillas elegida = producto("Elegida");
        Zapatillas otra = producto("Otra");
        registro(elegida.getId(), "40", "Bodega Central");
        registro(elegida.getId(), "41", "Bodega Central");
        registro(elegida.getId(), "40", "Sucursal Norte");
        Inventario conservado = registro(otra.getId(), "40", "Bodega Central");
        entityManager.flush();

        service.eliminar(elegida.getId());
        entityManager.flush();
        entityManager.clear();

        assertFalse(zapatillas.existsById(elegida.getId()));
        assertTrue(inventario.findByZapatillaId(elegida.getId()).isEmpty());
        assertTrue(zapatillas.existsById(otra.getId()));
        assertTrue(inventario.existsById(conservado.getId()));
        assertEquals(1, movimientos.count());
        assertEquals(1, movimientos.findByInventarioIdOrderByFechaMovimientoDesc(conservado.getId()).size());
    }

    /** Verifica el escenario: permite limpiar tallas antiguas de un modelo ya borrado. */
    @Test
    void permiteLimpiarTallasAntiguasDeUnModeloYaBorrado() {
        Zapatillas producto = producto("Eliminada anteriormente");
        Long id = producto.getId();
        registro(id, "40", "Bodega Central");
        entityManager.flush();
        zapatillas.deleteById(id);
        entityManager.flush();
        entityManager.clear();
        assertTrue(service.tieneInventario(id));

        service.eliminar(id);
        entityManager.flush();
        assertFalse(service.tieneInventario(id));
        assertEquals(0, movimientos.count());
    }

    /** Prepara un producto de prueba sin utilizar la base de datos. */
    private Zapatillas producto(String nombre) {
        Categoria categoria = new Categoria();
        categoria.setNombre("Categoria " + nombre);
        entityManager.persist(categoria);
        Zapatillas producto = new Zapatillas();
        producto.setNombre(nombre);
        producto.setMarca("Pruebas");
        producto.setPrecio(new BigDecimal("10000"));
        producto.setStock(5);
        producto.setTalla("40");
        producto.setImagenUrl("/imagenes/prueba.jpg");
        producto.setCategoria(categoria);
        return zapatillas.saveAndFlush(producto);
    }

    /** Prepara un registro de inventario para las pruebas. */
    private Inventario registro(Long zapatillaId, String talla, String sucursal) {
        Inventario registro = new Inventario();
        registro.setZapatillaId(zapatillaId);
        registro.setTalla(talla);
        registro.setSucursal(sucursal);
        registro.setCantidadDisponible(5);
        registro = inventario.saveAndFlush(registro);
        MovimientoInventario movimiento = new MovimientoInventario();
        movimiento.setInventario(registro);
        movimiento.setTipoMovimiento("ENTRADA");
        movimiento.setCantidad(5);
        movimientos.saveAndFlush(movimiento);
        return registro;
    }
}
