package com.manoamano.mano_a_mano.chat;

import org.springframework.stereotype.Service;

import java.text.Normalizer;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class ModeracionService {

    // BLOQUEAN el mensaje completo (no se muestra el contenido)
    private static final Pattern CORREO = Pattern.compile("[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+");
    private static final Pattern ENLACE = Pattern.compile("(https?://|www\\.|wa\\.me)");
    private static final Pattern REDES = Pattern.compile("\\b(whatsapp|wasap|telegram|instagram|facebook)\\b");

    // SE ENMASCARAN con asteriscos (el resto del mensaje se ve normal)
    private static final Pattern TELEFONO = Pattern.compile("\\+?\\d(?:[\\s.\\-()]*\\d){6,}");

    // Sin tildes y en minuscula. Agrega aqui las que quieras ocultar.
    private static final List<String> GROSERIAS = List.of(
            "hijo de puta", "hijueputa", "hijueputas", "hpta", "hdp", "malparido", "malparida",
            "gonorrea", "mierda", "puta", "puto", "marica", "pendejo", "pendeja", "cabron",
            "cabrona", "carajo", "verga", "joder", "imbecil", "idiota", "estupido", "estupida",
            "gilipollas", "zorra");

    private static final Pattern PATRON_GROSERIAS = Pattern.compile(
            "(?<![\\p{L}\\p{N}])(?:" + String.join("|", GROSERIAS) + ")s?(?![\\p{L}\\p{N}])");

    // Devuelve el motivo si el mensaje debe bloquearse; vacio si se puede mostrar
    public Optional<String> evaluar(String texto) {
        String t = normalizar(texto);
        if (CORREO.matcher(t).find()) return Optional.of("Contiene un correo electronico");
        if (ENLACE.matcher(t).find()) return Optional.of("Contiene un enlace");
        if (REDES.matcher(t).find()) return Optional.of("Menciona una red externa de contacto");
        return Optional.empty();
    }

    // Reemplaza telefonos y groserias por asteriscos, letra por letra
    public String enmascarar(String texto) {
        if (texto == null) return "";
        StringBuilder salida = new StringBuilder(texto);
        pintar(TELEFONO.matcher(texto), salida);
        pintar(PATRON_GROSERIAS.matcher(normalizar(texto)), salida);
        return salida.toString();
    }

    private static void pintar(Matcher m, StringBuilder salida) {
        while (m.find()) {
            for (int i = m.start(); i < m.end(); i++) {
                salida.setCharAt(i, '*');
            }
        }
    }

    // Minusculas y sin tildes, manteniendo el mismo largo del texto original
    private static String normalizar(String texto) {
        StringBuilder sb = new StringBuilder(texto.length());
        for (char c : texto.toCharArray()) {
            String d = Normalizer.normalize(String.valueOf(c), Normalizer.Form.NFD);
            sb.append(Character.toLowerCase(d.charAt(0)));
        }
        return sb.toString();
    }
}