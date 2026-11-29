
package pe.ferreteria.backendweb.controlador;

import java.util.Optional;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import pe.ferreteria.backendweb.servicio.ComprobantePdfGenerador;
import pe.ferreteria.backendweb.servicio.ComprobanteWebService;
import pe.ferreteria.backendweb.servicio.DatosComprobante;

@RestController
@RequestMapping("/api/pedidos-web")
public class ComprobanteWebController {

    private final ComprobanteWebService comprobanteWebService;

    public ComprobanteWebController(
            ComprobanteWebService comprobanteWebService) {
        this.comprobanteWebService = comprobanteWebService;
    }

    // Boleta o factura del pedido (solo del cliente con sesion y pago aprobado)
    @GetMapping("/{id}/comprobante")
    public ResponseEntity<byte[]> obtener(
            @PathVariable int id,
            @RequestParam(defaultValue = "false") boolean descargar,
            HttpSession sesion,
            HttpServletResponse respuesta) {

        Object idSesion = sesion.getAttribute("idClienteWeb");

        if (!(idSesion instanceof Number)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        Optional<DatosComprobante> datos =
                comprobanteWebService.buscarDatos(
                        id, ((Number) idSesion).intValue());

        // Pedido ajeno, inexistente o sin pago aprobado: misma respuesta
        if (datos.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        byte[] pdf = ComprobantePdfGenerador.generar(datos.get());

        String nombre = datos.get().numero()
                .replaceAll("[^A-Za-z0-9_-]", "") + ".pdf";

        // El visor de PDF del navegador no funciona con object-src 'none';
        // para este PDF se deja solo la proteccion anti-clickjacking.
        respuesta.setHeader("Content-Security-Policy",
                "frame-ancestors 'none'");

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        (descargar ? "attachment" : "inline")
                        + "; filename=\"" + nombre + "\"")
                .header(HttpHeaders.CACHE_CONTROL, "no-store")
                .body(pdf);
    }
}
