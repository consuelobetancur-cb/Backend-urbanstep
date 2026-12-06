package com.example.soporte.service;

import com.example.soporte.model.SolicitudSoporte;
import com.example.soporte.repository.RespuestaSoporteRepository;
import com.example.soporte.repository.SolicitudSoporteRepository;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

/** Comprueba la consulta personal sin ejecutar SQL ni modificar tickets antiguos. */
class MisTicketsTest {
    /** Utiliza el usuario y correo autenticados para incluir consultas anteriores sin propietario. */
    @Test
    void consultaTicketsPropiosYAntiguosPorCorreo() {
        var solicitudes = mock(SolicitudSoporteRepository.class);
        var respuestas = mock(RespuestaSoporteRepository.class);
        var servicio = new SolicitudSoporteService(solicitudes, respuestas);
        var ticket = new SolicitudSoporte();
        ticket.setId(12L);
        when(solicitudes.findByClienteIdOrClienteIdIsNullAndCorreoIgnoreCase(7L, "cliente@ejemplo.com"))
                .thenReturn(List.of(ticket));
        assertEquals(12L, servicio.listarDelUsuario(7L, " cliente@ejemplo.com ").getFirst().getId());
        verify(solicitudes).findByClienteIdOrClienteIdIsNullAndCorreoIgnoreCase(7L, "cliente@ejemplo.com");
        verify(solicitudes, never()).findAll();
        verify(solicitudes, never()).save(any());
        verifyNoInteractions(respuestas);
    }
}
