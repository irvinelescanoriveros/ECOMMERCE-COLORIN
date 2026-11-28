package pe.ferreteria.backendweb.servicio;

import java.time.Clock;
import java.time.Instant;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Limita los intentos fallidos de inicio de sesion por correo.
 * Tras 5 fallos seguidos el correo queda bloqueado 15 minutos.
 * Los contadores viven en memoria (se pierden si se reinicia el backend).
 */
@Service
public class LimiteIntentosLoginService {

    static final int MAX_FALLOS = 5;
    static final int MINUTOS_BLOQUEO = 15;
    private static final int MAX_REGISTROS = 10_000;

    private final Clock reloj;
    private final Map<String, Registro> registros = new ConcurrentHashMap<>();

    @Autowired
    public LimiteIntentosLoginService() {
        this(Clock.systemUTC());
    }

    // Constructor para pruebas (reloj controlado)
    LimiteIntentosLoginService(Clock reloj) {
        this.reloj = reloj;
    }

    public boolean estaBloqueado(String correo) {

        Registro registro = registros.get(normalizar(correo));

        if (registro == null || registro.bloqueadoHasta == null) {
            return false;
        }

        if (reloj.instant().isAfter(registro.bloqueadoHasta)) {
            registros.remove(normalizar(correo));
            return false;
        }

        return true;
    }

    public void registrarFallo(String correo) {

        if (registros.size() > MAX_REGISTROS) {
            registros.clear();
        }

        Registro registro = registros.computeIfAbsent(
                normalizar(correo), k -> new Registro());

        synchronized (registro) {
            registro.fallos++;

            if (registro.fallos >= MAX_FALLOS) {
                registro.bloqueadoHasta =
                        reloj.instant().plusSeconds(MINUTOS_BLOQUEO * 60L);
            }
        }
    }

    public void limpiar(String correo) {
        registros.remove(normalizar(correo));
    }

    private static String normalizar(String correo) {
        return correo == null ? "" : correo.trim().toLowerCase(Locale.ROOT);
    }

    private static final class Registro {

        int fallos;
        Instant bloqueadoHasta;
    }
}