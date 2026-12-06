package com.example.soporte.service;

import com.example.soporte.dto.RespuestaSoporteDTO;
import com.example.soporte.model.RespuestaSoporte;
import com.example.soporte.model.SolicitudSoporte;
import com.example.soporte.repository.RespuestaSoporteRepository;
import com.example.soporte.repository.SolicitudSoporteRepository;
import org.junit.jupiter.api.Test;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/** Comprueba las respuestas de soporte sin utilizar MySQL ni enviar correos. */
class ResponderSoporteTest {
    private final SolicitudSoporteRepository solicitudes = mock(SolicitudSoporteRepository.class);
    private final RespuestaSoporteRepository respuestas = mock(RespuestaSoporteRepository.class);
    private final SolicitudSoporteService servicio = new SolicitudSoporteService(solicitudes, respuestas);

    /** Prepara una respuesta atribuida a un administrador autenticado. */
    private RespuestaSoporteDTO datos(String mensaje) {
        var dto = new RespuestaSoporteDTO();
        dto.setAdministradorId(7L);
        dto.setMensaje(mensaje);
        return dto;
    }

    /** Guarda el mensaje limpio, conserva la relación y cambia el estado a respondida. */
    @Test
    void guardaRespuestaYActualizaSolicitud() {
        var solicitud = new SolicitudSoporte();
        solicitud.setId(12L);
        solicitud.setEstado("PENDIENTE");
        when(solicitudes.findById(12L)).thenReturn(Optional.of(solicitud));
        when(respuestas.save(any(RespuestaSoporte.class))).thenAnswer(invocacion -> invocacion.getArgument(0));
        var guardada = servicio.responder(12L, datos("  Tu pedido está en revisión.  "));
        assertEquals("Tu pedido está en revisión.", guardada.getMensaje());
        assertEquals(7L, guardada.getAdministradorId());
        assertSame(solicitud, guardada.getSolicitud());
        assertEquals("RESPONDIDA", solicitud.getEstado());
        verify(respuestas).save(guardada);
        verify(solicitudes).save(solicitud);
    }

    /** Rechaza respuestas en consultas cerradas sin escribir datos. */
    @Test
    void rechazaConsultasCerradas() {
        var solicitud = new SolicitudSoporte();
        solicitud.setEstado("CERRADA");
        when(solicitudes.findById(12L)).thenReturn(Optional.of(solicitud));
        assertThrows(IllegalArgumentException.class, () -> servicio.responder(12L, datos("Nueva respuesta")));
        verifyNoInteractions(respuestas);
        verify(solicitudes, never()).save(any());
    }

    /** Rechaza mensajes vacíos o demasiado largos sin crear respuestas. */
    @Test
    void validaMensajeAntesDeGuardar() {
        when(solicitudes.findById(12L)).thenReturn(Optional.of(new SolicitudSoporte()));
        for (String mensaje : new String[]{null, "", "   ", "x".repeat(10001)}) {
            assertThrows(IllegalArgumentException.class, () -> servicio.responder(12L, datos(mensaje)));
        }
        verifyNoInteractions(respuestas);
        verify(solicitudes, never()).save(any());
    }

    /** No permite asociar respuestas a consultas inexistentes. */
    @Test
    void rechazaConsultaInexistente() {
        when(solicitudes.findById(99L)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> servicio.responder(99L, datos("Respuesta")));
        verifyNoInteractions(respuestas);
    }
}
