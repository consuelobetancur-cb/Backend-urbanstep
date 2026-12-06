/** Agrupa las reglas de negocio y coordina las consultas o cambios necesarios. */
package com.example.usuarios.service;

import com.example.usuarios.dto.*;
import com.example.usuarios.model.Rol;
import com.example.usuarios.model.Usuario;
import com.example.usuarios.repository.UsuarioRepository;

import java.util.List;
import java.nio.charset.StandardCharsets;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Agrupa las reglas de negocio y coordina las consultas o cambios necesarios. */
@Service
public class UsuarioService {

    private final UsuarioRepository repository;
    private final PasswordEncoder encoder;

    /** Inicializa el objeto con las dependencias o los valores recibidos. */
    public UsuarioService(UsuarioRepository repository, PasswordEncoder encoder) {
        this.repository = repository;
        this.encoder = encoder;
    }

    /** Comprueba el dígito verificador y devuelve el RUT normalizado. */
    private String formatearYValidarRut(String rut) {
        if (rut == null || rut.trim().isEmpty()) {
            throw new IllegalArgumentException("El RUT es obligatorio");
        }

        String rutLimpio = rut.replace(".", "").replace("-", "").toUpperCase();
        if (rutLimpio.length() < 2) {
            throw new IllegalArgumentException("El formato del RUT no es válido");
        }

        String cuerpoStr = rutLimpio.substring(0, rutLimpio.length() - 1);
        String dv = rutLimpio.substring(rutLimpio.length() - 1);

        try {
            int cuerpo = Integer.parseInt(cuerpoStr);

            if (cuerpo > 88888888) {
                throw new IllegalArgumentException("El RUT no puede ser mayor a 88888888-8");
            }

            int suma = 0;
            int multiplo = 2;

            for (int i = cuerpoStr.length() - 1; i >= 0; i--) {
                suma += Character.getNumericValue(cuerpoStr.charAt(i)) * multiplo;
                multiplo = (multiplo == 7) ? 2 : multiplo + 1;
            }

            int resto = suma % 11;
            int dvEsperado = 11 - resto;

            String dvCalculado;
            if (dvEsperado == 11) {
                dvCalculado = "0";
            } else if (dvEsperado == 10) {
                dvCalculado = "K";
            } else {
                dvCalculado = String.valueOf(dvEsperado);
            }

            if (!dvCalculado.equals(dv)) {
                throw new IllegalArgumentException("El dígito verificador del RUT es incorrecto");
            }

            return cuerpo + "-" + dv;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("El cuerpo del RUT debe ser numérico");
        }
    }

    /** Convierte valores ausentes en texto vacío y elimina espacios exteriores. */
    private String limpiarOpcional(String valor) {
        return valor == null ? "" : valor.trim();
    }

    /** Guarda el nombre y apellidos separados, comprueba duplicados y protege la contraseña con BCrypt. */
    @Transactional
    public Usuario registrar(RegistroUsuarioDTO dto) {
        if (dto.getPassword().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException("La contraseña no puede superar los 72 bytes");
        }
        String correo = dto.getCorreo().trim().toLowerCase();
        String rutValidado = formatearYValidarRut(dto.getRut());

        if (repository.existsByCorreo(correo)) {
            throw new IllegalArgumentException("El correo ya está registrado");
        }

        if (repository.existsByRut(rutValidado)) {
            throw new IllegalArgumentException("El RUT ya está registrado");
        }

        Usuario usuario = new Usuario();
        usuario.setRut(rutValidado);
        usuario.setNombre(dto.getNombre().trim());
        usuario.setApellidoPaterno(dto.getApellidoPaterno().trim());
        usuario.setApellidoMaterno(dto.getApellidoMaterno().trim());
        usuario.setCorreo(correo);
        usuario.setPassword(encoder.encode(dto.getPassword()));
        usuario.setRol(Rol.CLIENTE);
        usuario.setRegion("");
        usuario.setComuna("");
        usuario.setDireccion("");
        usuario.setReferencias("");

        return repository.save(usuario);
    }

    /** Devuelve los usuarios registrados. */
    public List<Usuario> listarUsuarios() {
        return repository.findAll();
    }

    /** Busca el correo y comprueba la contraseña contra su hash antes de devolver el usuario. */
    public Usuario iniciarSesion(LoginDTO dto) {
        String correo = dto.getCorreo().trim().toLowerCase();

        Usuario usuario = repository.findByCorreo(correo)
                .orElseThrow(() -> new IllegalArgumentException("Correo o contraseña incorrectos"));

        if (!encoder.matches(dto.getPassword(), usuario.getPassword())) {
            throw new IllegalArgumentException("Correo o contraseña incorrectos");
        }

        return usuario;
    }

    /** Valida y guarda los datos personales y de dirección del usuario. */
    @Transactional
    public Usuario actualizarPerfil(Long id, ActualizarPerfilDTO dto) {
        Usuario usuario = buscarPorId(id);
        String correo = dto.getCorreo().trim().toLowerCase();
        String rutValidado = formatearYValidarRut(dto.getRut());

        if (!usuario.getCorreo().equalsIgnoreCase(correo) && repository.existsByCorreo(correo)) {
            throw new IllegalArgumentException("El correo ya está registrado");
        }

        boolean rutCambio = usuario.getRut() == null || !usuario.getRut().equalsIgnoreCase(rutValidado);
        if (rutCambio && repository.existsByRut(rutValidado)) {
            throw new IllegalArgumentException("El RUT ya está registrado por otro usuario");
        }

        usuario.setRut(rutValidado);
        usuario.setNombre(dto.getNombre().trim());
        usuario.setCorreo(correo);
        usuario.setRegion(limpiarOpcional(dto.getRegion()));
        // Omitir apellidos conserva los valores guardados para clientes antiguos.
        if (dto.getApellidoPaterno() != null) usuario.setApellidoPaterno(dto.getApellidoPaterno().trim());
        if (dto.getApellidoMaterno() != null) usuario.setApellidoMaterno(dto.getApellidoMaterno().trim());
        usuario.setComuna(limpiarOpcional(dto.getComuna()));
        usuario.setDireccion(limpiarOpcional(dto.getDireccion()));
        usuario.setReferencias(limpiarOpcional(dto.getReferencias()));

        return repository.save(usuario);
    }

    /** Valida la nueva contraseña y sustituye únicamente su hash BCrypt. */
    @Transactional
    public void cambiarPassword(Long id, CambiarPasswordDTO dto) {
        String password = dto.getPassword();
        if (password == null || password.isBlank() || password.length() < 8) {
            throw new IllegalArgumentException("La contraseña debe tener al menos 8 caracteres");
        }
        // BCrypt limita la entrada a 72 bytes, no a 72 caracteres Unicode.
        if (password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException("La contraseña no puede superar los 72 bytes");
        }
        Usuario usuario = buscarPorId(id);
        usuario.setPassword(encoder.encode(password));
        repository.save(usuario);
    }

    /** Busca el usuario indicado y avisa si no existe. */
    public Usuario buscarPorId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));
    }
}
