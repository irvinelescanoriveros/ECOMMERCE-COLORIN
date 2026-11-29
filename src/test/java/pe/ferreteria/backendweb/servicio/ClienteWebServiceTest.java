
package pe.ferreteria.backendweb.servicio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.EmptyResultDataAccessException;

import pe.ferreteria.backendweb.dao.ClienteWebDAO;

class ClienteWebServiceTest {

    private static final String CORREO = "cliente@correo.com";

    private DaoFalso dao;
    private ClienteWebService service;

    @BeforeEach
    void preparar() throws Exception {
        dao = new DaoFalso();
        service = new ClienteWebService(dao);
        dao.hashActual = hashDe("ClaveActual1");
    }

    private String hashDe(String password) throws Exception {
        service.registrar("temporal@correo.com", password);
        return dao.ultimoHashRegistrado;
    }

    @Test
    void registrarGuardaHashPbkdf2YNormalizaElCorreo() throws Exception {
        service.registrar("  NUEVO@Correo.COM ", "MiClave123");

        assertEquals("nuevo@correo.com", dao.ultimoCorreoRegistrado);
        assertTrue(dao.ultimoHashRegistrado.startsWith("pbkdf2$210000$"));
        assertFalse(dao.ultimoHashRegistrado.contains("MiClave123"));
    }

    @Test
    void verificarPasswordAceptaLaCorrectaYRechazaLaIncorrecta()
            throws Exception {
        assertTrue(service.verificarPassword("ClaveActual1", dao.hashActual));
        assertFalse(service.verificarPassword("otra", dao.hashActual));
    }

    @Test
    void verificarPasswordRechazaHashMalFormadoONulo() throws Exception {
        assertFalse(service.verificarPassword("x", "texto-cualquiera"));
        assertFalse(service.verificarPassword("x", "pbkdf2$abc$!!$!!"));
        assertFalse(service.verificarPassword("x", null));
        assertFalse(service.verificarPassword(null, dao.hashActual));
    }

    @Test
    void dosHashesDeLaMismaPasswordSonDistintosPorLaSal() throws Exception {
        assertFalse(hashDe("MismaClave1").equals(hashDe("MismaClave1")));
    }

    @Test
    void cambiarConActualCorrectaGuardaHashNuevo() throws Exception {
        assertTrue(service.cambiarPasswordConActual(
                CORREO, "ClaveActual1", "ClaveNueva2"));

        assertEquals(7, dao.idActualizado);
        assertTrue(service.verificarPassword("ClaveNueva2", dao.hashActual));
    }

    @Test
    void cambiarConActualIncorrectaNoCambiaNada() throws Exception {
        assertFalse(service.cambiarPasswordConActual(
                CORREO, "incorrecta", "ClaveNueva2"));

        assertEquals(0, dao.cambios);
    }

    private static class DaoFalso extends ClienteWebDAO {

        String hashActual;
        String ultimoCorreoRegistrado;
        String ultimoHashRegistrado;
        int cambios;
        int idActualizado;

        DaoFalso() {
            super(null);
        }

        @Override
        public int registrar(String correo, String hash) {
            ultimoCorreoRegistrado = correo;
            ultimoHashRegistrado = hash;
            return 1;
        }

        @Override
        public Map<String, Object> buscarCuentaPorCorreo(String correo) {
            if (!CORREO.equals(correo)) {
                throw new EmptyResultDataAccessException(1);
            }
            return Map.of("id_cliente_web", 7, "password_hash", hashActual);
        }

        @Override
        public int actualizarPassword(int idClienteWeb, String hash) {
            cambios++;
            idActualizado = idClienteWeb;
            hashActual = hash;
            return 1;
        }
    }


}
