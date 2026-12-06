/** Comprueba el comportamiento esperado mediante pruebas automatizadas. */
package com.example.usuarios.service;

import com.example.usuarios.dto.CambiarPasswordDTO;
import com.example.usuarios.model.Rol;
import com.example.usuarios.model.Usuario;
import com.example.usuarios.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/** Comprueba el comportamiento esperado mediante pruebas automatizadas. */
class CambiarPasswordTest {
    /** Verifica el escenario: cambia solo la password yla guarda con hash. */
    @Test
    void cambiaSoloLaPasswordYLaGuardaConHash() {
        UsuarioRepository repository = mock(UsuarioRepository.class);
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        Usuario usuario = new Usuario();
        usuario.setId(7L);
        usuario.setNombre("Usuario de prueba");
        usuario.setCorreo("prueba@ejemplo.com");
        usuario.setRol(Rol.CLIENTE);
        usuario.setPassword(encoder.encode("Anterior123"));
        when(repository.findById(7L)).thenReturn(Optional.of(usuario));

        CambiarPasswordDTO dto = new CambiarPasswordDTO();
        dto.setPassword("NuevaClave123");
        new UsuarioService(repository, encoder).cambiarPassword(7L, dto);

        assertNotEquals("NuevaClave123", usuario.getPassword());
        assertTrue(encoder.matches("NuevaClave123", usuario.getPassword()));
        assertFalse(encoder.matches("Anterior123", usuario.getPassword()));
        assertEquals("Usuario de prueba", usuario.getNombre());
        assertEquals("prueba@ejemplo.com", usuario.getCorreo());
        assertEquals(Rol.CLIENTE, usuario.getRol());
        verify(repository).save(usuario);
    }

    /** Verifica el escenario: rechaza password vacia corta ydemasiado larga sin escribir. */
    @Test
    void rechazaPasswordVaciaCortaYDemasiadoLargaSinEscribir() {
        UsuarioRepository repository = mock(UsuarioRepository.class);
        UsuarioService service = new UsuarioService(repository, new BCryptPasswordEncoder());
        for (String password : new String[]{null, "", "        ", "corta", "x".repeat(73), "á".repeat(40)}) {
            CambiarPasswordDTO dto = new CambiarPasswordDTO();
            dto.setPassword(password);
            assertThrows(IllegalArgumentException.class, () -> service.cambiarPassword(7L, dto));
        }
        verifyNoInteractions(repository);
    }

    /** Verifica el escenario: rechaza usuario inexistente sin escribir. */
    @Test
    void rechazaUsuarioInexistenteSinEscribir() {
        UsuarioRepository repository = mock(UsuarioRepository.class);
        when(repository.findById(99L)).thenReturn(Optional.empty());
        CambiarPasswordDTO dto = new CambiarPasswordDTO();
        dto.setPassword("NuevaClave123");
        assertThrows(IllegalArgumentException.class,
                () -> new UsuarioService(repository, new BCryptPasswordEncoder()).cambiarPassword(99L, dto));
        verify(repository, never()).save(any());
    }
}
