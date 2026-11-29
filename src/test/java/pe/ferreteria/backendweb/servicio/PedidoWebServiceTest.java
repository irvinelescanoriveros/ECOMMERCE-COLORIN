package pe.ferreteria.backendweb.servicio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import pe.ferreteria.backendweb.dao.PedidoWebDAO;
import pe.ferreteria.backendweb.servicio.PedidoWebService.ItemPedido;
import pe.ferreteria.backendweb.servicio.PedidoWebService.PedidoRequest;

class PedidoWebServiceTest {

    private static final class DaoFalso extends PedidoWebDAO {

        private final int pendientes;

        DaoFalso(int pendientes) {
            super(null);
            this.pendientes = pendientes;
        }

        @Override
        public int contarPedidosPendientes(int idClienteWeb) {
            return pendientes;
        }
    }

    private static PedidoRequest pedidoConUnProducto() {
        return new PedidoRequest(
                List.of(new ItemPedido(1, 1)),
                "metodo-invalido", null, null, null, null, null,
                null, null, null, null, null, null, null);
    }

    @Test
    void conCincoPendientesBloquea() {
        PedidoWebService servicio = new PedidoWebService(new DaoFalso(5), 5);

        ResponseEntity<?> respuesta =
                servicio.registrarPedido(pedidoConUnProducto(), 1);

        assertEquals(HttpStatus.TOO_MANY_REQUESTS, respuesta.getStatusCode());
    }

    @Test
    void conCuatroPendientesNoBloquea() {
        PedidoWebService servicio = new PedidoWebService(new DaoFalso(4), 5);

        ResponseEntity<?> respuesta =
                servicio.registrarPedido(pedidoConUnProducto(), 1);

        assertNotEquals(HttpStatus.TOO_MANY_REQUESTS, respuesta.getStatusCode());
    }

    @Test
    void carritoVacioSeRechazaAntesDelLimite() {
        PedidoWebService servicio = new PedidoWebService(new DaoFalso(9), 5);

        PedidoRequest vacio = new PedidoRequest(
                List.of(), null, null, null, null, null, null,
                null, null, null, null, null, null, null);

        assertEquals(HttpStatus.BAD_REQUEST,
                servicio.registrarPedido(vacio, 1).getStatusCode());
    }
    
private static PedidoRequest pedidoConDireccion(String direccion) {
    return new PedidoRequest(
            List.of(new ItemPedido(1, 1)),
            "interbank", "Domicilio", "Lima", "Lima", "Miraflores",
            direccion, null, null, null, null, "Boleta", null, null);
}

@Test
void direccionDemasiadoLargaSeRechaza() {
    PedidoWebService servicio = new PedidoWebService(new DaoFalso(0), 5);

    ResponseEntity<?> respuesta = servicio.registrarPedido(
            pedidoConDireccion("a".repeat(181)), 1);

    assertEquals(HttpStatus.BAD_REQUEST, respuesta.getStatusCode());
}

@Test
void referenciaDemasiadoLargaSeRechaza() {
    PedidoWebService servicio = new PedidoWebService(new DaoFalso(0), 5);

    PedidoRequest pedido = new PedidoRequest(
            List.of(new ItemPedido(1, 1)),
            "interbank", "Domicilio", "Lima", "Lima", "Miraflores",
            "Av. Test 123", null, "r".repeat(256), null, null,
            "Boleta", null, null);

    assertEquals(HttpStatus.BAD_REQUEST,
            servicio.registrarPedido(pedido, 1).getStatusCode());
}

}