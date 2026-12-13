package com.manoamano.mano_a_mano.chat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ModeracionServiceTest {

    private final ModeracionService moderacion = new ModeracionService();

    @Test
    void enmascaraTelefonoConEspacios() {
        assertEquals("Llamame al ************", moderacion.enmascarar("Llamame al 300 123 4567"));
    }

    @Test
    void enmascaraTelefonoPegado() {
        assertEquals("Mi cel **********", moderacion.enmascarar("Mi cel 3001234567"));
    }

    @Test
    void enmascaraGroseriaSinImportarMayusculas() {
        assertEquals("Eres un ******", moderacion.enmascarar("Eres un IDIOTA"));
    }

    @Test
    void noTocaPalabrasNormales() {
        assertEquals("Mi computador funciona. Llego a las 3 y 30.",
                moderacion.enmascarar("Mi computador funciona. Llego a las 3 y 30."));
    }

    @Test
    void sigueBloqueandoCorreosEnlacesYRedes() {
        assertTrue(moderacion.evaluar("escribeme a juan@correo.com").isPresent());
        assertTrue(moderacion.evaluar("entra a https://sitio.com").isPresent());
        assertTrue(moderacion.evaluar("hablame por WhatsApp").isPresent());
    }

    @Test
    void telefonoYGroseriaYaNoBloqueanElMensaje() {
        assertTrue(moderacion.evaluar("llamame al 3001234567 idiota").isEmpty());
    }
}