
package pe.ferreteria.backendweb.dao;

import java.util.List;
import java.util.Map;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class ComprobanteWebDAO {

    private final JdbcTemplate jdbcTemplate;

    public ComprobanteWebDAO(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * Datos de la venta de un pedido. Solo devuelve algo si el pedido es de
     * ese cliente y su pago fue aprobado (tiene venta).
     */
    public Map<String, Object> buscarCabecera(
            int idPedido, int idClienteWeb) {

        return jdbcTemplate.queryForMap("""
            SELECT p.numero_pedido,
                   p.tipo_comprobante,
                   p.ruc_factura,
                   p.razon_social,
                   p.metodo_entrega,
                   v.nro_comprobante,
                   DATE_FORMAT(v.fecha_venta, '%d/%m/%Y %H:%i') AS fecha,
                   v.subtotal,
                   v.igv,
                   v.costo_envio,
                   v.total,
                   v.metodo_pago,
                   c.nombres,
                   c.apellidos,
                   c.dni
            FROM Pedido_Web p
            JOIN Venta v ON v.id_venta = p.id_venta
            JOIN Cliente_Web c ON c.id_cliente_web = p.id_cliente_web
            WHERE p.id_pedido_web = ?
              AND p.id_cliente_web = ?
              AND p.estado_pago = 'Confirmado'
            """, idPedido, idClienteWeb);
    }

    public List<Map<String, Object>> listarDetalle(int idPedido) {
    return jdbcTemplate.queryForList("""
        SELECT
            dp.codigo_producto,
            i.lote,
            dp.nombre_producto,
            pr.unidad,
            dv.cantidad,
            dv.precio_unitario,
            dv.descuento,
            dv.importe_total AS importe
        FROM Pedido_Web p
        JOIN Detalle_Pedido_Web dp
            ON dp.id_pedido_web = p.id_pedido_web
        JOIN Detalle_Venta dv
            ON dv.id_venta = p.id_venta
        JOIN Inventario i
            ON i.id_inventario = dv.id_inventario
           AND i.id_producto = dp.id_producto
        JOIN Producto pr
            ON pr.id_producto = dp.id_producto
        WHERE p.id_pedido_web = ?
        ORDER BY dp.id_detalle_pedido_web, dv.id_detalle
        """, idPedido);
}
}
