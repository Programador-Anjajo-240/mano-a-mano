package com.manoamano.mano_a_mano.chat;

import com.manoamano.mano_a_mano.model.MensajeChat;
import com.manoamano.mano_a_mano.repository.MensajeChatRepository;
import com.manoamano.mano_a_mano.usuarios.model.Usuario;
import com.manoamano.mano_a_mano.usuarios.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class ChatService {

    private static final String TEXTO_BLOQUEADO = "Mensaje bloqueado por moderacion";
    private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm");

    private final MensajeChatRepository mensajes;
    private final UsuarioRepository usuarios;
    private final ModeracionService moderacion;

    public ChatService(MensajeChatRepository mensajes, UsuarioRepository usuarios, ModeracionService moderacion) {
        this.mensajes = mensajes;
        this.usuarios = usuarios;
        this.moderacion = moderacion;
    }

    @Transactional
    public MensajeSalida enviar(Long servicioId, String correo, String contenido) {
        if (contenido == null || contenido.isBlank()) {
            return null;
        }
        String texto = contenido.trim();
        if (texto.length() > 1000) {
            texto = texto.substring(0, 1000);
        }
        Usuario usuario = usuarios.findByCorreo(correo)
                .orElseThrow(() -> new IllegalStateException("Usuario no encontrado"));

        MensajeChat m = new MensajeChat();
        m.setServicioId(servicioId);
        m.setRemitenteId(usuario.getId());
        m.setContenido(texto);
        Optional<String> motivo = moderacion.evaluar(texto);
        if (motivo.isEmpty()) {
            m.setContenido(moderacion.enmascarar(texto));
        }
        m.setModerado(motivo.isPresent());
        m.setMotivoModeracion(motivo.orElse(null));
        mensajes.save(m);

        return aSalida(m, usuario.getNombre());
    }

    @Transactional(readOnly = true)
    public List<MensajeSalida> historial(Long servicioId) {
        List<MensajeChat> lista = mensajes.findByServicioIdOrderByFechaEnvioAsc(servicioId);
        Set<Long> ids = lista.stream().map(MensajeChat::getRemitenteId).collect(Collectors.toSet());
        Map<Long, String> nombres = usuarios.findAllById(ids).stream()
                .collect(Collectors.toMap(Usuario::getId, Usuario::getNombre));
        return lista.stream()
                .map(m -> aSalida(m, nombres.getOrDefault(m.getRemitenteId(), "Usuario")))
                .toList();
    }

    // Si el mensaje fue moderado, el texto original se guarda en BD pero nunca se envia a los usuarios
    private MensajeSalida aSalida(MensajeChat m, String nombre) {
        String texto = m.isModerado() ? TEXTO_BLOQUEADO : m.getContenido();
        return new MensajeSalida(m.getId(), m.getRemitenteId(), nombre, texto, m.isModerado(),
                m.getFechaEnvio().format(HORA));
    }
}