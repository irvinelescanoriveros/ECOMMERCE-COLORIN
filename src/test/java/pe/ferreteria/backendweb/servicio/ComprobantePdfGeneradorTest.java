package pe.ferreteria.backendweb.servicio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.List;

import org.junit.jupiter.api.Test;

class ComprobantePdfGeneradorTest {

    @Test
    void generaUnPdfValido() {
        DatosComprobante datos = new DatosComprobante(
                "BOLETA", "B001-00000005", "28/11/2026 15:37",
                "Ana Pérez", "DNI: 12345678", "Tarjeta",
                List.of(new DatosComprobante.Linea(
                        "Martillo", 2,
                        new BigDecimal("59.00"), new BigDecimal("118.00"))),
                new BigDecimal("100.00"), new BigDecimal("18.00"),
                new BigDecimal("0.00"), new BigDecimal("118.00"));

        byte[] pdf = ComprobantePdfGenerador.generar(datos);

        assertTrue(pdf.length > 500);
        assertEquals("%PDF",
                new String(pdf, 0, 4, StandardCharsets.US_ASCII));
    }
}