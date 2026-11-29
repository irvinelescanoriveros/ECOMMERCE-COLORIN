package pe.ferreteria.backendweb.servicio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.EmptyResultDataAccessException;

import pe.ferreteria.backendweb.dao.ComprobanteWebDAO;

class ComprobanteWebServiceTest {

    private DaoFalso dao;
    private ComprobanteWebService service;

    @BeforeEach
    void preparar() {
        dao = new DaoFalso();
        service = new ComprobanteWebService(dao);
    }

    @Test
    void boletaUsaNombreYDniDelCliente() {
        Optional<DatosComprobante> datos = service.buscarDatos(10, 7);

        assertTrue(datos.isPresent());
        assertEquals("BOLETA", datos.get().tipo());
        assertEquals("B001-00000005", datos.get().numero());
        assertEquals("Ana Pérez", datos.get().clienteNombre());
        assertEquals("DNI: 12345678", datos.get().clienteDocumento());
    }

    @Test
    void facturaUsaRazonSocialYRuc() {
        dao.cabecera.put("tipo_comprobante", "Factura");
        dao.cabecera.put("razon_social", "Constructora Lima SAC");
        dao.cabecera.put("ruc_factura", "20123456789");

        DatosComprobante datos = service.buscarDatos(10, 7).get();

        assertEquals("FACTURA", datos.tipo());
        assertEquals("Constructora Lima SAC", datos.clienteNombre());
        assertEquals("RUC: 20123456789", datos.clienteDocumento());
    }

    @Test
    void incluyeLasLineasYLosMontosDeLaVenta() {
        DatosComprobante datos = service.buscarDatos(10, 7).get();

        assertEquals(1, datos.lineas().size());
        assertEquals("Martillo", datos.lineas().get(0).descripcion());
        assertEquals(2, datos.lineas().get(0).cantidad());
        assertEquals(new BigDecimal("118.00"), datos.total());
        assertEquals(new BigDecimal("18.00"), datos.igv());
    }

    @Test
    void sinNombreNiDniUsaClienteWeb() {
        dao.cabecera.put("nombres", null);
        dao.cabecera.put("apellidos", null);
        dao.cabecera.put("dni", null);

        DatosComprobante datos = service.buscarDatos(10, 7).get();

        assertEquals("Cliente web", datos.clienteNombre());
        assertEquals("DNI: -", datos.clienteDocumento());
    }

    @Test
    void pedidoAjenoOSinPagoAprobadoNoDevuelveNada() {
        dao.existe = false;

        assertTrue(service.buscarDatos(10, 99).isEmpty());
    }

    private static class DaoFalso extends ComprobanteWebDAO {

        boolean existe = true;
        final Map<String, Object> cabecera = new HashMap<>();

        DaoFalso() {
            super(null);
            cabecera.put("tipo_comprobante", "Boleta");
            cabecera.put("nro_comprobante", "B001-00000005");
            cabecera.put("fecha", "28/11/2026 15:37");
            cabecera.put("nombres", "Ana");
            cabecera.put("apellidos", "Pérez");
            cabecera.put("dni", "12345678");
            cabecera.put("metodo_pago", "Tarjeta");
            cabecera.put("subtotal", new BigDecimal("100.00"));
            cabecera.put("igv", new BigDecimal("18.00"));
            cabecera.put("costo_envio", new BigDecimal("0.00"));
            cabecera.put("total", new BigDecimal("118.00"));
        }

        @Override
        public Map<String, Object> buscarCabecera(int idPedido,
                int idClienteWeb) {
            if (!existe) {
                throw new EmptyResultDataAccessException(1);
            }
            return cabecera;
        }

        @Override
        public List<Map<String, Object>> listarDetalle(int idPedido) {
            return List.of(Map.of(
                    "nombre_producto", "Martillo",
                    "cantidad", 2,
                    "precio_unitario", new BigDecimal("59.00"),
                    "subtotal", new BigDecimal("118.00")));
        }
    }
}