
package pe.ferreteria.backendweb.servicio;

import java.time.Clock;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * Limita cuantas cuentas nuevas se pueden crear por hora desde una misma IP.
 * Los contadores viven en memoria y se reinician al reiniciar el backend.
 */
@Service
public class LimiteRegistroService {

    static final int SEGUNDOS_VENTANA = 3600;
    private static final int MAX_IPS = 10_000;

    private final Clock reloj;
    private final int maxPorHora;

    private final Map<String, Deque<Instant>> creaciones =
            new ConcurrentHashMap<>();

    @Autowired
    public LimiteRegistroService(
            @Value("${app.limite.registros-por-hora:5}") int maxPorHora) {
        this(Clock.systemUTC(), maxPorHora);
    }

    // Constructor para pruebas.
    LimiteRegistroService(Clock reloj, int maxPorHora) {
        this.reloj = reloj;
        this.maxPorHora = maxPorHora;
    }

    public boolean estaBloqueada(String ip) {

        Deque<Instant> cola = creaciones.get(normalizar(ip));

        if (cola == null) {
            return false;
        }

        synchronized (cola) {
            depurar(cola);
            return cola.size() >= maxPorHora;
        }
    }

    public void registrarCreacion(String ip) {

        if (creaciones.size() > MAX_IPS) {
            creaciones.clear();
        }

        Deque<Instant> cola = creaciones.computeIfAbsent(
                normalizar(ip), k -> new ArrayDeque<>());

        synchronized (cola) {
            depurar(cola);
            cola.addLast(reloj.instant());
        }
    }

    private void depurar(Deque<Instant> cola) {

        Instant limite = reloj.instant()
                .minusSeconds(SEGUNDOS_VENTANA);

        while (!cola.isEmpty()
                && cola.peekFirst().isBefore(limite)) {
            cola.removeFirst();
        }
    }

    private static String normalizar(String ip) {
        return ip == null ? "" : ip.trim();
    }
}
