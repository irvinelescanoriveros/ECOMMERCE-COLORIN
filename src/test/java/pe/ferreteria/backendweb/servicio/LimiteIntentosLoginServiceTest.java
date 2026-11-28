package pe.ferreteria.backendweb.servicio;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pe.ferreteria.backendweb.servicio.LimiteIntentosLoginService;

class LimiteIntentosLoginServiceTest {

    private static final String CORREO = "cliente@correo.com";

    private RelojFalso reloj;
    private LimiteIntentosLoginService limite;

    @BeforeEach
    void preparar() {
        reloj = new RelojFalso();
        limite = new LimiteIntentosLoginService(reloj);
    }

    private void fallar(int veces) {
        for (int i = 0; i < veces; i++) {
            limite.registrarFallo(CORREO);
        }
    }

    @Test
    void cuatroFallosNoBloquean() {
        fallar(4);

        assertFalse(limite.estaBloqueado(CORREO));
    }

    @Test
    void cincoFallosBloquean() {
        fallar(5);

        assertTrue(limite.estaBloqueado(CORREO));
    }

    @Test
    void elBloqueoSeLevantaAlPasarQuinceMinutos() {
        fallar(5);
        reloj.avanzar(Duration.ofMinutes(16));

        assertFalse(limite.estaBloqueado(CORREO));
    }

    @Test
    void unLoginCorrectoReiniciaElContador() {
        fallar(4);
        limite.limpiar(CORREO);
        fallar(4);

        assertFalse(limite.estaBloqueado(CORREO));
    }

    @Test
    void elBloqueoEsPorCorreoYNoAfectaAOtros() {
        fallar(5);

        assertFalse(limite.estaBloqueado("otro@correo.com"));
    }

    @Test
    void ignoraMayusculasYEspaciosEnElCorreo() {
        fallar(5);

        assertTrue(limite.estaBloqueado("  CLIENTE@Correo.com "));
    }

    private static class RelojFalso extends Clock {

        private Instant ahora = Instant.parse("2026-12-02T15:00:00Z");

        void avanzar(Duration d) {
            ahora = ahora.plus(d);
        }

        @Override
        public Instant instant() {
            return ahora;
        }

        @Override
        public ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return this;
        }
    }
}