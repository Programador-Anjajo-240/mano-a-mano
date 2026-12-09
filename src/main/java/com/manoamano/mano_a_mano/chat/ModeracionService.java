package com.manoamano.mano_a_mano.chat;

import org.springframework.stereotype.Service;
import java.text.Normalizer;
import java.util.Optional;
import java.util.regex.Pattern;

@Service
public class ModeracionService {

    private static final Pattern CORREO = Pattern.compile("[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+");
    private static final Pattern ENLACE = Pattern.compile("(https?://|www\\.|wa\\.me)");
    private static final Pattern TELEFONO = Pattern.compile("(\\d[\\s.\\-()]*){7,}");
    private static final Pattern REDES = Pattern.compile("\\b(whatsapp|wasap|telegram|instagram|facebook)\\b");
    private static final Pattern INSULTOS = Pattern.compile(
            "\\b(hijueputa|hijo de puta|malparido|gonorrea|idiota|imbecil|estupido|pendejo)\\b");

    // Devuelve el motivo si el mensaje debe bloquearse; vacio si es valido
    public Optional<String> evaluar(String texto) {
        String t = Normalizer.normalize(texto, Normalizer.Form.NFD).replaceAll("\\p{M}", "").toLowerCase();
        if (CORREO.matcher(t).find()) return Optional.of("Contiene un correo electronico");
        if (ENLACE.matcher(t).find()) return Optional.of("Contiene un enlace");
        if (TELEFONO.matcher(t).find()) return Optional.of("Contiene un numero de telefono");
        if (REDES.matcher(t).find()) return Optional.of("Menciona una red externa de contacto");
        if (INSULTOS.matcher(t).find()) return Optional.of("Lenguaje ofensivo");
        return Optional.empty();
    }
}