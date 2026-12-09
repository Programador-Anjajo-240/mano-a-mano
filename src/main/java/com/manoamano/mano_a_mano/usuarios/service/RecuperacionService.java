package com.manoamano.mano_a_mano.usuarios.service;

import com.manoamano.mano_a_mano.usuarios.exception.ReglaNegocioException;
import com.manoamano.mano_a_mano.usuarios.model.TokenConfirmacion;
import com.manoamano.mano_a_mano.usuarios.model.Usuario;
import com.manoamano.mano_a_mano.usuarios.repository.TokenConfirmacionRepository;
import com.manoamano.mano_a_mano.usuarios.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class RecuperacionService {

    private final UsuarioRepository usuarios;
    private final TokenConfirmacionRepository tokens;
    private final CorreoService correoService;
    private final PasswordEncoder passwordEncoder;

    public RecuperacionService(UsuarioRepository usuarios,
                               TokenConfirmacionRepository tokens,
                               CorreoService correoService,
                               PasswordEncoder passwordEncoder) {
        this.usuarios = usuarios;
        this.tokens = tokens;
        this.correoService = correoService;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public void solicitar(String correo) {
        usuarios.findByCorreo(correo.trim().toLowerCase()).ifPresent(u -> {
            TokenConfirmacion t = new TokenConfirmacion();
            t.setToken(UUID.randomUUID().toString());
            t.setUsuario(u);
            t.setExpiraEn(LocalDateTime.now().plusHours(1));
            tokens.save(t);
            correoService.enviarRecuperacion(u.getCorreo(), u.getNombre(), t.getToken());
        });
        // No lanzamos error si el correo no existe: la respuesta es siempre la misma
    }

    public void validarToken(String token) {
        TokenConfirmacion t = tokens.findByToken(token)
                .orElseThrow(() -> new ReglaNegocioException("Enlace inválido"));
        if (t.getExpiraEn().isBefore(LocalDateTime.now())) {
            throw new ReglaNegocioException("El enlace venció. Solicita uno nuevo");
        }
    }

    @Transactional
    public void restablecer(String token, String clave, String confirmar) {
        if (clave == null || clave.length() < 8) {
            throw new ReglaNegocioException("La contraseña debe tener mínimo 8 caracteres");
        }
        if (!clave.equals(confirmar)) {
            throw new ReglaNegocioException("Las contraseñas no coinciden");
        }
        validarToken(token);
        TokenConfirmacion t = tokens.findByToken(token).get();
        Usuario u = t.getUsuario();
        u.setContrasena(passwordEncoder.encode(clave));
        u.setIntentosFallidos(0);
        u.setBloqueadoHasta(null);
        usuarios.save(u);
        tokens.delete(t);
    }
}