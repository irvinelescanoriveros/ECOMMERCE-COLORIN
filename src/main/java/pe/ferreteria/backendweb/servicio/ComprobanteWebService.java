package pe.ferreteria.backendweb.servicio;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.stereotype.Service;

import pe.ferreteria.backendweb.dao.ComprobanteWebDAO;

@Service
public class ComprobanteWebService {

    private final ComprobanteWebDAO comprobanteWebDAO;

    public ComprobanteWebService(ComprobanteWebDAO comprobanteWebDAO) {
        this.comprobanteWebDAO = comprobanteWebDAO;
    }

    /**
     * Arma los datos del comprobante. Devuelve vacio si el pedido no existe, no
     * es del cliente o todavia no tiene el pago aprobado.
     */
    public Optional<DatosComprobante> buscarDatos(
            int idPedido, int idClienteWeb) {

        Map<String, Object> cab;

        try {
            cab = comprobanteWebDAO.buscarCabecera(idPedido, idClienteWeb);
        } catch (EmptyResultDataAccessException e) {
            return Optional.empty();
        }

        boolean esFactura = "Factura".equals(cab.get("tipo_comprobante"));

        String nombre;
        String documento;

        if (esFactura) {
            nombre = texto(cab.get("razon_social"), "-");
            documento = "RUC: " + texto(cab.get("ruc_factura"), "-");
        } else {
            String completo = (texto(cab.get("nombres"), "") + " "
                    + texto(cab.get("apellidos"), "")).trim();
            nombre = completo.isEmpty() ? "Cliente web" : completo;
            documento = "DNI: " + texto(cab.get("dni"), "-");
        }

        List<DatosComprobante.Linea> lineas = new ArrayList<>();

        for (Map<String, Object> fila
                : comprobanteWebDAO.listarDetalle(idPedido)) {

            lineas.add(new DatosComprobante.Linea(
                    texto(fila.get("codigo_producto"), ""),
                    texto(fila.get("lote"), "-"),
                    texto(fila.get("nombre_producto"), ""),
                    texto(fila.get("unidad"), "-"),
                    ((Number) fila.get("cantidad")).intValue(),
                    decimal(fila.get("precio_unitario")),
                    decimal(fila.get("descuento")),
                    decimal(fila.get("importe"))));
        }

        return Optional.of(new DatosComprobante(
                esFactura ? "FACTURA" : "BOLETA",
                texto(cab.get("nro_comprobante"), ""),
                texto(cab.get("numero_pedido"), ""),
                texto(cab.get("fecha"), ""),
                nombre,
                documento,
                texto(cab.get("metodo_pago"), "-"),
                lineas,
                decimal(cab.get("subtotal")),
                decimal(cab.get("igv")),
                decimal(cab.get("costo_envio")),
                decimal(cab.get("total"))));
    }

    private static String texto(Object valor, String porDefecto) {
        if (valor == null || valor.toString().isBlank()) {
            return porDefecto;
        }
        return valor.toString().trim();
    }

    private static BigDecimal decimal(Object valor) {
        return valor == null
                ? BigDecimal.ZERO
                : new BigDecimal(valor.toString());
    }
}
