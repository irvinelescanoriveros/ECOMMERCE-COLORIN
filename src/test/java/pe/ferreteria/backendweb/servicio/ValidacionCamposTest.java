
package pe.ferreteria.backendweb.servicio;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ValidacionCamposTest {

    @Test
    void textoNuloNoExcede() {
        assertFalse(ValidacionCampos.excede(null, 10));
    }

    @Test
    void textoEnElLimiteNoExcede() {
        assertFalse(ValidacionCampos.excede("a".repeat(10), 10));
    }

    @Test
    void textoUnCaracterMasExcede() {
        assertTrue(ValidacionCampos.excede("a".repeat(11), 10));
    }

    @Test
    void losEspaciosDeLosExtremosNoCuentan() {
        assertFalse(ValidacionCampos.excede("  " + "a".repeat(10) + "  ", 10));
    }
}
