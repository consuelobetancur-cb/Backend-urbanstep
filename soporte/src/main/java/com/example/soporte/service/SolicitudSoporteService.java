/** Agrupa las reglas de negocio y coordina las consultas o cambios necesarios. */
package com.example.soporte.service;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.soporte.dto.ActualizarCategoriaDTO;
import com.example.soporte.dto.ActualizarEstadoDTO;
import com.example.soporte.dto.RespuestaSoporteDTO;
import com.example.soporte.dto.SolicitudSoporteRequestDTO;
import com.example.soporte.model.RespuestaSoporte;
import com.example.soporte.model.SolicitudSoporte;
import com.example.soporte.repository.RespuestaSoporteRepository;
import com.example.soporte.repository.SolicitudSoporteRepository;

import java.util.List;

/** Agrupa las reglas de negocio y coordina las consultas o cambios necesarios. */
@Service
public class SolicitudSoporteService {

    private final SolicitudSoporteRepository solicitudRepository;
    private final RespuestaSoporteRepository respuestaRepository;

    /** Inicializa el objeto con las dependencias o los valores recibidos. */
    public SolicitudSoporteService(
            SolicitudSoporteRepository solicitudRepository,
            RespuestaSoporteRepository respuestaRepository) {
        this.solicitudRepository = solicitudRepository;
        this.respuestaRepository = respuestaRepository;
    }

    /** Registra un nuevo elemento con los datos recibidos. */
    public SolicitudSoporte crear(SolicitudSoporteRequestDTO dto) {
        SolicitudSoporte solicitud = new SolicitudSoporte();

        solicitud.setClienteId(dto.getClienteId());
        solicitud.setNombre(dto.getNombre());
        solicitud.setCorreo(dto.getCorreo());
        solicitud.setAsunto(dto.getAsunto());
        solicitud.setMensaje(dto.getMensaje());
        solicitud.setCategoria(
                dto.getCategoria() == null ||
                dto.getCategoria().isBlank()
                ? "General" : dto.getCategoria());

        solicitud.setEstado("PENDIENTE");

        return solicitudRepository.save(solicitud);
    }

    /** Consulta todos los registros disponibles para administración. */
    public List<SolicitudSoporte> listarTodas() {
        return solicitudRepository.findAll();
    }

    /** Consulta los registros del cliente indicado. */
    public List<SolicitudSoporte> listarPorCliente(Long clienteId) {
        return solicitudRepository.findByClienteId(clienteId);
    }

    /** Recupera tickets de la cuenta y consultas antiguas asociadas al correo autenticado. */
    public List<SolicitudSoporte> listarDelUsuario(Long clienteId, String correo) {
        return solicitudRepository.findByClienteIdOrClienteIdIsNullAndCorreoIgnoreCase(clienteId, correo.trim());
    }

    /** Busca los registros que coinciden con el criterio recibido. */
    public SolicitudSoporte buscar(Long id) {
        return solicitudRepository.findById(id)
                .orElseThrow(() ->
                    new IllegalArgumentException(
                        "No existe la solicitud con ID " + id));
    }

    /** Consulta las respuestas asociadas a la solicitud de soporte. */
    public List<RespuestaSoporte> listarRespuestas(Long id) {
        buscar(id);
        return respuestaRepository.findBySolicitudId(id);
    }

    /** Registra una respuesta administrativa en la solicitud de soporte. */
    @Transactional
    public RespuestaSoporte responder(
            Long id, RespuestaSoporteDTO dto) {
        SolicitudSoporte solicitud = buscar(id);

        if (dto.getMensaje() == null ||
                dto.getMensaje().isBlank()) {
            throw new IllegalArgumentException(
                    "La respuesta no puede estar vacía");
        }

        if (dto.getMensaje().length() > 10000) {
            throw new IllegalArgumentException("La respuesta admite hasta 10000 caracteres");
        }

        if ("CERRADA".equals(solicitud.getEstado())) {
            throw new IllegalArgumentException(
                    "No se puede responder una solicitud cerrada");
        }

        RespuestaSoporte respuesta = new RespuestaSoporte();
        respuesta.setSolicitud(solicitud);
        respuesta.setAdministradorId(dto.getAdministradorId());
        respuesta.setMensaje(dto.getMensaje().trim());

        RespuestaSoporte guardada =
                respuestaRepository.save(respuesta);

        solicitud.setEstado("RESPONDIDA");
        solicitudRepository.save(solicitud);

        return guardada;
    }

    /** Guarda el nuevo estado del registro indicado. */
    public SolicitudSoporte actualizarEstado(
            Long id, ActualizarEstadoDTO dto) {
        SolicitudSoporte solicitud = buscar(id);

        if (dto.getEstado() == null) {
            throw new IllegalArgumentException(
                    "El estado es obligatorio");
        }

        String estado = dto.getEstado()
                .trim().toUpperCase();

        if (!List.of("PENDIENTE", "EN_REVISION",
                "RESPONDIDA", "CERRADA").contains(estado)) {
            throw new IllegalArgumentException(
                    "Estado no válido");
        }

        solicitud.setEstado(estado);
        return solicitudRepository.save(solicitud);
    }

    /** Guarda la categoría asignada a la solicitud de soporte. */
    public SolicitudSoporte actualizarCategoria(
            Long id, ActualizarCategoriaDTO dto) {
        SolicitudSoporte solicitud = buscar(id);

        if (dto.getCategoria() == null ||
                dto.getCategoria().isBlank()) {
            throw new IllegalArgumentException(
                    "La categoría es obligatoria");
        }

        solicitud.setCategoria(dto.getCategoria());
        return solicitudRepository.save(solicitud);
    }
}
