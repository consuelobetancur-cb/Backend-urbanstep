/** Comprueba el comportamiento esperado mediante pruebas automatizadas. */
package com.example.carrito.service;

import com.example.carrito.client.CatalogoClient;
import com.example.carrito.client.InventarioClient;
import com.example.carrito.client.UsuarioClient;
import com.example.carrito.model.Carrito;
import com.example.carrito.repository.CarritoRepository;
import com.example.carrito.repository.ItemCarritoRepository;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

// Comprueba consultas iniciales sin crear registros ni ocultar errores de usuarios.
/** Comprueba el comportamiento esperado mediante pruebas automatizadas. */
class ConsultarCarritoTest {
    private final CarritoRepository repository = mock(CarritoRepository.class);
    private final UsuarioClient usuarios = mock(UsuarioClient.class);
    private final CarritoServiceImpl service = new CarritoServiceImpl(repository,
            mock(ItemCarritoRepository.class), mock(CatalogoClient.class), mock(InventarioClient.class), usuarios);

    // Un usuario nuevo recibe productos vacíos y totales cero, sin escrituras.
    /** Verifica el escenario: devuelve carrito vacio para usuario nuevo. */
    @Test
    void devuelveCarritoVacioParaUsuarioNuevo() {
        when(usuarios.obtenerUsuario(7L)).thenReturn(new Object());
        when(repository.findByClienteId(7L)).thenReturn(Optional.empty());
        var respuesta = service.obtenerCarrito(7L);
        assertNull(respuesta.getId());
        assertEquals(7L, respuesta.getClienteId());
        assertTrue(respuesta.getItems().isEmpty());
        assertEquals(BigDecimal.ZERO, respuesta.getSubtotal());
        assertEquals(BigDecimal.ZERO, respuesta.getTotal());
        assertNotNull(respuesta.getFechaCreacion());
        verify(repository, never()).save(any());
    }

    // Los carritos existentes mantienen su identidad y no se reemplazan.
    /** Verifica el escenario: conserva carrito existente. */
    @Test
    void conservaCarritoExistente() {
        Carrito carrito = new Carrito();
        carrito.setId(12L);
        carrito.setClienteId(7L);
        when(usuarios.obtenerUsuario(7L)).thenReturn(new Object());
        when(repository.findByClienteId(7L)).thenReturn(Optional.of(carrito));
        assertEquals(12L, service.obtenerCarrito(7L).getId());
        verify(repository, never()).save(any());
    }

    // Un identificador inválido se rechaza antes de consultar dependencias.
    /** Verifica el escenario: rechaza identificador invalido. */
    @Test
    void rechazaIdentificadorInvalido() {
        assertThrows(IllegalArgumentException.class, () -> service.obtenerCarrito(0L));
        verifyNoInteractions(repository, usuarios);
    }

    // Un fallo de usuarios sigue siendo un error, no un carrito vacío.
    /** Verifica el escenario: no oculta fallo de usuarios. */
    @Test
    void noOcultaFalloDeUsuarios() {
        when(usuarios.obtenerUsuario(7L)).thenThrow(new IllegalStateException("Servicio no disponible"));
        assertThrows(IllegalStateException.class, () -> service.obtenerCarrito(7L));
        verifyNoInteractions(repository);
    }
}
