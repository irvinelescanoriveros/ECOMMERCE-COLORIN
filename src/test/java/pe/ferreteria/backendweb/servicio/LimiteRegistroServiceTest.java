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

class LimiteRegistroServiceTest {

    private static final String IP = "190.10.20.30";

    private RelojFalso reloj;
    private LimiteRegistroService limite;

    @BeforeEach
    void preparar() {
        reloj = new RelojFalso();
        limite = new LimiteRegistroService(reloj, 5);
    }

    private void crear(String ip, int veces) {
        for (int i = 0; i < veces; i++) {
            limite.registrarCreacion(ip);
        }
    }

    @Test
    void cuatroCuentasNoBloquean() {
        crear(IP, 4);
        assertFalse(limite.estaBloqueada(IP));
    }

    @Test
    void cincoCuentasBloqueanLaSexta() {
        crear(IP, 5);
        assertTrue(limite.estaBloqueada(IP));
    }

    @Test
    void otraIpNoSeAfecta() {
        crear(IP, 5);
        assertFalse(limite.estaBloqueada("181.50.60.70"));
    }

    @Test
    void despuesDeUnaHoraSeLibera() {
        crear(IP, 5);
        reloj.avanzar(Duration.ofMinutes(61));
        assertFalse(limite.estaBloqueada(IP));
    }

    @Test
    void antesDeUnaHoraSigueBloqueada() {
        crear(IP, 5);
        reloj.avanzar(Duration.ofMinutes(59));
        assertTrue(limite.estaBloqueada(IP));
    }

    @Test
    void ipNulaNoRompe() {
        assertFalse(limite.estaBloqueada(null));
        limite.registrarCreacion(null);
    }

    private static final class RelojFalso extends Clock {

        private Instant ahora = Instant.parse("2026-12-02T10:00:00Z");

        void avanzar(Duration duracion) {
            ahora = ahora.plus(duracion);
        }

        @Override
        public ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(ZoneId zona) {
            return this;
        }

        @Override
        public Instant instant() {
            return ahora;
        }
    }
}
