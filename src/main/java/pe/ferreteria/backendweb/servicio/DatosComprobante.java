package pe.ferreteria.backendweb.servicio;

import java.math.BigDecimal;
import java.util.List;

/** Datos ya listos para imprimir un comprobante de un pedido web. */
public record DatosComprobante(
        String tipo,
        String numero,
        String numeroPedido,
        String fecha,
        String clienteNombre,
        String clienteDocumento,
        String metodoPago,
        List<Linea> lineas,
        BigDecimal opGravada,
        BigDecimal igv,
        BigDecimal costoEnvio,
        BigDecimal total) {

    public record Linea(
            String codigo,
            String lote,
            String descripcion,
            String unidad,
            int cantidad,
            BigDecimal precioUnitario,
            BigDecimal descuento,
            BigDecimal importe) {

        // Mantiene compatibilidad con las pruebas anteriores.
        public Linea(
                String descripcion,
                int cantidad,
                BigDecimal precioUnitario,
                BigDecimal importe) {

            this("", "", descripcion, "", cantidad,
                    precioUnitario, BigDecimal.ZERO, importe);
        }
    }

    // Mantiene compatibilidad con los constructores anteriores.
    public DatosComprobante(
            String tipo,
            String numero,
            String fecha,
            String clienteNombre,
            String clienteDocumento,
            String metodoPago,
            List<Linea> lineas,
            BigDecimal opGravada,
            BigDecimal igv,
            BigDecimal costoEnvio,
            BigDecimal total) {

        this(tipo, numero, "", fecha, clienteNombre,
                clienteDocumento, metodoPago, lineas,
                opGravada, igv, costoEnvio, total);
    }
}