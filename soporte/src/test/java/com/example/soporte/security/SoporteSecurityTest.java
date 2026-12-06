package com.example.soporte.security;

import com.example.soporte.controller.SolicitudSoporteController;
import com.example.soporte.dto.SolicitudSoporteRequestDTO;
import com.example.soporte.dto.RespuestaSoporteDTO;
import com.example.soporte.model.RespuestaSoporte;
import com.example.soporte.model.SolicitudSoporte;
import com.example.soporte.service.SolicitudSoporteService;
import jakarta.servlet.Filter;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.boot.test.context.runner.WebApplicationContextRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Verifica los permisos de soporte sin iniciar servicios ni conectarse a MySQL. */
class SoporteSecurityTest {
    private static final String SECRET = "01234567890123456789012345678901";

    /** Prepara los controladores reales y sustituye únicamente las operaciones del servicio. */
    @Configuration
    @EnableWebMvc
    @Import({SecurityConfig.class, SolicitudSoporteController.class})
    static class TestWeb {
        /** Simula mensajes persistidos sin acceder a repositorios ni bases de datos. */
        @Bean
        SolicitudSoporteService servicio() {
            var service = mock(SolicitudSoporteService.class);
            var solicitud = new SolicitudSoporte();
            solicitud.setId(7L);
            solicitud.setClienteId(7L);
            solicitud.setNombre("Ana Perez Soto");
            solicitud.setCorreo("ana@ejemplo.com");
            solicitud.setAsunto("Pedidos");
            solicitud.setMensaje("Necesito información de mi pedido");
            solicitud.setEstado("PENDIENTE");
            when(service.listarTodas()).thenReturn(List.of(solicitud));
            when(service.buscar(7L)).thenReturn(solicitud);
            var antigua = new SolicitudSoporte();
            antigua.setId(8L);
            antigua.setCorreo("prueba@ejemplo.com");
            antigua.setAsunto("Consulta antigua");
            antigua.setMensaje("Enviada sin sesión");
            when(service.buscar(8L)).thenReturn(antigua);
            var ajena = new SolicitudSoporte();
            ajena.setId(9L);
            ajena.setClienteId(99L);
            ajena.setCorreo("prueba@ejemplo.com");
            when(service.buscar(9L)).thenReturn(ajena);
            var visitante = new SolicitudSoporte();
            visitante.setId(10L);
            visitante.setCorreo("otra@ejemplo.com");
            when(service.buscar(10L)).thenReturn(visitante);
            when(service.listarDelUsuario(7L, "prueba@ejemplo.com")).thenReturn(List.of(solicitud, antigua));
            var respuestaAnterior = new RespuestaSoporte();
            respuestaAnterior.setId(20L);
            respuestaAnterior.setMensaje("Respuesta del equipo");
            respuestaAnterior.setSolicitud(solicitud);
            when(service.listarRespuestas(7L)).thenReturn(List.of(respuestaAnterior));
            when(service.listarRespuestas(8L)).thenReturn(List.of());
            when(service.crear(any(SolicitudSoporteRequestDTO.class))).thenReturn(solicitud);
            when(service.responder(eq(7L), any(RespuestaSoporteDTO.class))).thenAnswer(invocacion -> {
                RespuestaSoporteDTO dto = invocacion.getArgument(1);
                var respuesta = new RespuestaSoporte();
                respuesta.setId(9L);
                respuesta.setAdministradorId(dto.getAdministradorId());
                respuesta.setMensaje(dto.getMensaje());
                solicitud.setEstado("RESPONDIDA");
                respuesta.setSolicitud(solicitud);
                return respuesta;
            });
            return service;
        }
    }

    /** Rechaza clientes y credenciales ausentes; permite consultar a ambos roles administrativos. */
    @Test
    void bandejaSoloDisponibleParaAdministradores() {
        new WebApplicationContextRunner().withUserConfiguration(TestWeb.class)
                .withPropertyValues("jwt.secret=" + SECRET, "jwt.issuer=urbanstep").run(context -> {
                    var mvc = MockMvcBuilders.webAppContextSetup(context)
                            .addFilters(context.getBean("springSecurityFilterChain", Filter.class)).build();
                    String ruta = "/api/soporte/admin/solicitudes";
                    mvc.perform(get(ruta)).andExpect(status().isUnauthorized());
                    mvc.perform(get(ruta).header("X-Auth-Roles", "ADMIN")).andExpect(status().isUnauthorized());
                    mvc.perform(get(ruta).header("Authorization", "Bearer inventado")).andExpect(status().isUnauthorized());
                    mvc.perform(get(ruta).header("Authorization", "Bearer " + token("ADMIN", -60)))
                            .andExpect(status().isUnauthorized());
                    mvc.perform(get(ruta).header("Authorization", "Bearer " + token("CLIENTE", 60)))
                            .andExpect(status().isForbidden());
                    for (String rol : List.of("ADMIN", "ADMINISTRADOR")) {
                        mvc.perform(get(ruta).header("Authorization", "Bearer " + token(rol, 60)))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$[0].id").value(7))
                                .andExpect(jsonPath("$[0].mensaje").value("Necesito información de mi pedido"));
                    }
                    verify(context.getBean(SolicitudSoporteService.class), times(2)).listarTodas();
                });
    }

    /** Conserva el envío público de consultas y valida los campos antes de registrarlas. */
    @Test
    void formularioPublicoSigueDisponible() {
        new WebApplicationContextRunner().withUserConfiguration(TestWeb.class)
                .withPropertyValues("jwt.secret=" + SECRET, "jwt.issuer=urbanstep").run(context -> {
                    var mvc = MockMvcBuilders.webAppContextSetup(context)
                            .addFilters(context.getBean("springSecurityFilterChain", Filter.class)).build();
                    mvc.perform(post("/api/soporte/solicitudes").contentType(MediaType.APPLICATION_JSON)
                            .content("{\"clienteId\":999,\"nombre\":\"Ana\",\"correo\":\"ana@ejemplo.com\",\"asunto\":\"Pedidos\",\"mensaje\":\"Ayuda con mi pedido\",\"categoria\":\"Pedidos\"}"))
                            .andExpect(status().isCreated()).andExpect(jsonPath("$.id").value(7));
                    mvc.perform(post("/api/soporte/solicitudes").contentType(MediaType.APPLICATION_JSON).content("{}"))
                            .andExpect(status().isBadRequest());
                    verify(context.getBean(SolicitudSoporteService.class), times(1)).crear(any(SolicitudSoporteRequestDTO.class));
                    var recibido = ArgumentCaptor.forClass(SolicitudSoporteRequestDTO.class);
                    verify(context.getBean(SolicitudSoporteService.class)).crear(recibido.capture());
                    assertNull(recibido.getValue().getClienteId());
                });
    }

    /** Solo el propietario y los administradores pueden consultar un ticket y sus respuestas. */
    @Test
    void clienteConsultaSuConversacionSinAccederATicketsAjenos() {
        new WebApplicationContextRunner().withUserConfiguration(TestWeb.class)
                .withPropertyValues("jwt.secret=" + SECRET, "jwt.issuer=urbanstep").run(context -> {
                    var mvc = MockMvcBuilders.webAppContextSetup(context)
                            .addFilters(context.getBean("springSecurityFilterChain", Filter.class)).build();
                    String cliente = "Bearer " + token("CLIENTE", 60);
                    mvc.perform(get("/api/soporte/mis-solicitudes")).andExpect(status().isUnauthorized());
                    mvc.perform(get("/api/soporte/solicitudes/7")).andExpect(status().isUnauthorized());
                    mvc.perform(get("/api/soporte/solicitudes/7/respuestas")).andExpect(status().isUnauthorized());
                    mvc.perform(get("/api/soporte/mis-solicitudes").header("Authorization", cliente))
                            .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(2));
                    mvc.perform(get("/api/soporte/solicitudes/7").header("Authorization", cliente))
                            .andExpect(status().isOk()).andExpect(jsonPath("$.id").value(7));
                    mvc.perform(get("/api/soporte/solicitudes/7/respuestas").header("Authorization", cliente))
                            .andExpect(status().isOk()).andExpect(jsonPath("$[0].mensaje").value("Respuesta del equipo"));
                    mvc.perform(get("/api/soporte/solicitudes/8").header("Authorization", cliente))
                            .andExpect(status().isOk());
                    for (long id : List.of(9L, 10L)) {
                        mvc.perform(get("/api/soporte/solicitudes/" + id).header("Authorization", cliente))
                                .andExpect(status().isForbidden());
                        mvc.perform(get("/api/soporte/solicitudes/" + id + "/respuestas")
                                .header("Authorization", cliente).header("X-Auth-User-Id", "99").header("X-Auth-Roles", "ADMIN"))
                                .andExpect(status().isForbidden());
                    }
                    mvc.perform(get("/api/soporte/clientes/99/solicitudes").header("Authorization", cliente))
                            .andExpect(status().isForbidden());
                    mvc.perform(get("/api/soporte/solicitudes/9").header("Authorization", "Bearer " + token("ADMIN", 60)))
                            .andExpect(status().isOk());
                    verify(context.getBean(SolicitudSoporteService.class), never()).listarRespuestas(9L);
                    verify(context.getBean(SolicitudSoporteService.class), never()).listarRespuestas(10L);
                });
    }

    /** Vincula tickets nuevos al usuario del JWT aunque el cuerpo intente indicar otra cuenta. */
    @Test
    void crearConSesionUsaLaIdentidadAutenticada() {
        new WebApplicationContextRunner().withUserConfiguration(TestWeb.class)
                .withPropertyValues("jwt.secret=" + SECRET, "jwt.issuer=urbanstep").run(context -> {
                    var mvc = MockMvcBuilders.webAppContextSetup(context)
                            .addFilters(context.getBean("springSecurityFilterChain", Filter.class)).build();
                    mvc.perform(post("/api/soporte/solicitudes").header("Authorization", "Bearer " + token("CLIENTE", 60))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"clienteId\":999,\"nombre\":\"Ana\",\"correo\":\"contacto@ejemplo.com\",\"asunto\":\"Pedidos\",\"mensaje\":\"Consulta\"}"))
                            .andExpect(status().isCreated());
                    var recibido = ArgumentCaptor.forClass(SolicitudSoporteRequestDTO.class);
                    verify(context.getBean(SolicitudSoporteService.class)).crear(recibido.capture());
                    assertEquals(7L, recibido.getValue().getClienteId());
                });
    }

    /** Comprueba los permisos de respuesta e impide atribuir mensajes a otro administrador desde el cuerpo. */
    @Test
    void respuestaUsaLaIdentidadDelJwt() {
        new WebApplicationContextRunner().withUserConfiguration(TestWeb.class)
                .withPropertyValues("jwt.secret=" + SECRET, "jwt.issuer=urbanstep").run(context -> {
                    var mvc = MockMvcBuilders.webAppContextSetup(context)
                            .addFilters(context.getBean("springSecurityFilterChain", Filter.class)).build();
                    String ruta = "/api/soporte/admin/solicitudes/7/respuestas";
                    String cuerpo = "{\"mensaje\":\"Estamos revisando tu pedido\",\"administradorId\":999}";
                    mvc.perform(post(ruta).contentType(MediaType.APPLICATION_JSON).content(cuerpo))
                            .andExpect(status().isUnauthorized());
                    mvc.perform(post(ruta).header("Authorization", "Bearer " + token("CLIENTE", 60))
                            .contentType(MediaType.APPLICATION_JSON).content(cuerpo)).andExpect(status().isForbidden());
                    mvc.perform(post(ruta).header("Authorization", "Bearer " + token("ADMIN", 60, false))
                            .contentType(MediaType.APPLICATION_JSON).content(cuerpo)).andExpect(status().isForbidden());
                    mvc.perform(post(ruta).header("Authorization", "Bearer " + token("ADMIN", 60))
                            .contentType(MediaType.APPLICATION_JSON).content("{\"mensaje\":\"   \"}"))
                            .andExpect(status().isBadRequest());
                    for (String rol : List.of("ADMIN", "ADMINISTRADOR")) {
                        mvc.perform(post(ruta).header("Authorization", "Bearer " + token(rol, 60))
                                .contentType(MediaType.APPLICATION_JSON).content(cuerpo))
                                .andExpect(status().isCreated())
                                .andExpect(jsonPath("$.administradorId").value(7))
                                .andExpect(jsonPath("$.solicitud.estado").value("RESPONDIDA"));
                    }
                    var argumento = ArgumentCaptor.forClass(RespuestaSoporteDTO.class);
                    verify(context.getBean(SolicitudSoporteService.class), times(2)).responder(eq(7L), argumento.capture());
                    argumento.getAllValues().forEach(dto -> assertEquals(7L, dto.getAdministradorId()));
                });
    }

    /** Firma un JWT exclusivo de prueba con identidad administrativa. */
    private String token(String rol, long segundos) throws Exception {
        return token(rol, segundos, true);
    }

    /** Permite probar tokens con identidad ausente sin modificar las credenciales reales. */
    private String token(String rol, long segundos, boolean incluirIdentidad) throws Exception {
        var encoder = Base64.getUrlEncoder().withoutPadding();
        String cabecera = encoder.encodeToString("{\"alg\":\"HS256\",\"typ\":\"JWT\"}".getBytes(StandardCharsets.UTF_8));
        String datos = "{" + (incluirIdentidad ? "\"userId\":7," : "")
                + "\"sub\":\"prueba@ejemplo.com\",\"iss\":\"urbanstep\",\"roles\":[\"" + rol
                + "\"],\"exp\":" + (System.currentTimeMillis() / 1000 + segundos) + "}";
        String contenido = cabecera + "." + encoder.encodeToString(datos.getBytes(StandardCharsets.UTF_8));
        var mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(SECRET.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
        return contenido + "." + encoder.encodeToString(mac.doFinal(contenido.getBytes(StandardCharsets.UTF_8)));
    }
}
