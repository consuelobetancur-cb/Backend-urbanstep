/** Comprueba el comportamiento esperado mediante pruebas automatizadas. */
package com.example.usuarios.service;

import com.example.usuarios.dto.ActualizarPerfilDTO;
import com.example.usuarios.dto.RegistroUsuarioDTO;
import com.example.usuarios.model.Usuario;
import com.example.usuarios.repository.UsuarioRepository;
import jakarta.validation.Validation;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

// Verifica apellidos separados, validaciones y compatibilidad con perfiles antiguos.
/** Comprueba el comportamiento esperado mediante pruebas automatizadas. */
class RegistroApellidosTest {
    // Prepara un registro válido sin conectarse a la base de datos.
    /** Prepara datos válidos para comprobar el registro sin acceder a la base de datos. */
    private RegistroUsuarioDTO datos() {
        var dto = new RegistroUsuarioDTO();
        dto.setNombre(" Ana ");
        dto.setApellidoPaterno(" Perez ");
        dto.setApellidoMaterno(" Soto ");
        dto.setCorreo(" ANA@EJEMPLO.COM ");
        dto.setRut("12345678-5");
        dto.setPassword("NuevaClave123");
        return dto;
    }

    // Cada parte del nombre se guarda limpia y en su propio campo.
    /** Verifica el escenario: guarda nombre yapellidos separados. */
    @Test
    void guardaNombreYApellidosSeparados() {
        var repository = mock(UsuarioRepository.class);
        when(repository.save(any())).thenAnswer(invocacion -> invocacion.getArgument(0));
        var encoder = new BCryptPasswordEncoder();
        var usuario = new UsuarioService(repository, encoder).registrar(datos());
        assertEquals("Ana", usuario.getNombre());
        assertEquals("Perez", usuario.getApellidoPaterno());
        assertEquals("Soto", usuario.getApellidoMaterno());
        assertTrue(encoder.matches("NuevaClave123", usuario.getPassword()));
    }

    // La validación HTTP exige ambos apellidos y limita su longitud.
    /** Verifica el escenario: exige ambos apellidos. */
    @Test
    void exigeAmbosApellidos() {
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            var dto = datos();
            dto.setCorreo("ana@ejemplo.com");
            assertTrue(factory.getValidator().validate(dto).isEmpty());
            dto.setApellidoPaterno(" ");
            dto.setApellidoMaterno(null);
            var errores = factory.getValidator().validate(dto);
            assertTrue(errores.stream().anyMatch(error -> error.getPropertyPath().toString().equals("apellidoPaterno")));
            assertTrue(errores.stream().anyMatch(error -> error.getPropertyPath().toString().equals("apellidoMaterno")));
            dto.setApellidoPaterno("x".repeat(101));
            dto.setApellidoMaterno("Soto");
            assertFalse(factory.getValidator().validate(dto).isEmpty());
        }
    }

    // Actualizar desde un cliente antiguo no borra los apellidos existentes.
    /** Verifica el escenario: conserva apellidos si el perfil los omite. */
    @Test
    void conservaApellidosSiElPerfilLosOmite() {
        var repository = mock(UsuarioRepository.class);
        var usuario = new Usuario();
        usuario.setCorreo("ana@ejemplo.com");
        usuario.setRut("12345678-5");
        usuario.setApellidoPaterno("Perez");
        usuario.setApellidoMaterno("Soto");
        when(repository.findById(7L)).thenReturn(Optional.of(usuario));
        var dto = new ActualizarPerfilDTO();
        dto.setNombre("Ana");
        dto.setCorreo("ana@ejemplo.com");
        dto.setRut("12345678-5");
        new UsuarioService(repository, new BCryptPasswordEncoder()).actualizarPerfil(7L, dto);
        assertEquals("Perez", usuario.getApellidoPaterno());
        assertEquals("Soto", usuario.getApellidoMaterno());
    }
}
