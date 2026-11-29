
package pe.ferreteria.backendweb.servicio;

import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;

import org.openpdf.text.Chunk;
import org.openpdf.text.Document;
import org.openpdf.text.DocumentException;
import org.openpdf.text.Element;
import org.openpdf.text.Font;
import org.openpdf.text.FontFactory;
import org.openpdf.text.PageSize;
import org.openpdf.text.Paragraph;
import org.openpdf.text.Phrase;
import org.openpdf.text.Rectangle;
import org.openpdf.text.pdf.PdfPCell;
import org.openpdf.text.pdf.PdfPTable;
import org.openpdf.text.pdf.PdfWriter;

/** Genera el comprobante PDF de un pedido web en formato A5 vertical. */
public final class ComprobantePdfGenerador {

    private ComprobantePdfGenerador() {
    }

    public static byte[] generar(DatosComprobante d) {

        ByteArrayOutputStream salida = new ByteArrayOutputStream();

        Document documento = new Document(
                PageSize.A5, 28, 28, 24, 24);

        try {
            PdfWriter.getInstance(documento, salida);
            documento.open();

            Font normal = FontFactory.getFont(
                    FontFactory.HELVETICA, 8.5f, Font.NORMAL);

            Font negrita = FontFactory.getFont(
                    FontFactory.HELVETICA, 8.5f, Font.BOLD);

            Font empresa = FontFactory.getFont(
                    FontFactory.HELVETICA, 14f, Font.BOLD);

            Font titulo = FontFactory.getFont(
                    FontFactory.HELVETICA, 11f, Font.BOLD);

            Font pequeno = FontFactory.getFont(
                    FontFactory.HELVETICA, 7f, Font.NORMAL);

            Font tablaNegrita = FontFactory.getFont(
                    FontFactory.HELVETICA, 7.5f, Font.BOLD);

            // ENCABEZADO DE LA EMPRESA

            centrado(documento, "R O COLORÍN S.R.L.", empresa);
            centrado(documento, "FERRETERÍA COLORÍN", titulo);
            centrado(documento, "RUC: 20214649374", normal);

            centrado(documento,
                    "Av. los Guindos Mza. C Lote. 2 Coo. Coop.",
                    pequeno);

            centrado(documento,
                    "de Vivienda la Flore", pequeno);

            centrado(documento,
                    "Chaclacayo - Lima - Perú", pequeno);

            centrado(documento,
                    "Tel.: 994 263 899", normal);

            centrado(documento,
                    "Atención: 8:00 a. m. - 6:00 p. m.", pequeno);

            espacio(documento, normal);

            // TIPO Y NÚMERO DE COMPROBANTE

            String tipo = "FACTURA".equalsIgnoreCase(d.tipo())
                    ? "FACTURA ELECTRÓNICA"
                    : "BOLETA DE VENTA ELECTRÓNICA";

            centrado(documento, tipo, titulo);
            centrado(documento, d.numero(), titulo);

            espacio(documento, normal);

            linea(documento,
                    "N.º de pedido web: ",
                    d.numeroPedido(), negrita, normal);

            espacio(documento, normal);

            // DATOS DE LA OPERACIÓN

            centrado(documento, "DATOS DE LA OPERACIÓN", negrita);

            linea(documento,
                    "Fecha de emisión: ",
                    d.fecha(), negrita, normal);

            linea(documento,
                    "Cliente: ",
                    d.clienteNombre(), negrita, normal);

            linea(documento,
                    "Documento: ",
                    d.clienteDocumento(), negrita, normal);

            linea(documento,
                    "Método de pago: ",
                    d.metodoPago(), negrita, normal);

            espacio(documento, normal);

            // DETALLE DE PRODUCTOS

            centrado(documento, "DETALLE DE PRODUCTOS", negrita);

            PdfPTable tabla = new PdfPTable(5);
            tabla.setWidthPercentage(100);

            tabla.setWidths(new float[] {
                4.5f, 0.9f, 1.5f, 1.4f, 1.7f
            });

            tabla.setHeaderRows(1);

            tabla.addCell(celda(
                    "Producto", tablaNegrita, Element.ALIGN_LEFT));

            tabla.addCell(celda(
                    "Cant.", tablaNegrita, Element.ALIGN_RIGHT));

            tabla.addCell(celda(
                    "P. unit.", tablaNegrita, Element.ALIGN_RIGHT));

            tabla.addCell(celda(
                    "Desc.", tablaNegrita, Element.ALIGN_RIGHT));

            tabla.addCell(celda(
                    "Importe", tablaNegrita, Element.ALIGN_RIGHT));

            for (DatosComprobante.Linea l : d.lineas()) {

                tabla.addCell(celdaProducto(
                        l, normal, pequeno));

                tabla.addCell(celda(
                        String.valueOf(l.cantidad()),
                        normal, Element.ALIGN_RIGHT));

                tabla.addCell(celda(
                        monto(l.precioUnitario()),
                        normal, Element.ALIGN_RIGHT));

                tabla.addCell(celda(
                        monto(l.descuento()),
                        normal, Element.ALIGN_RIGHT));

                tabla.addCell(celda(
                        monto(l.importe()),
                        normal, Element.ALIGN_RIGHT));
            }

            documento.add(tabla);

            espacio(documento, normal);

            // RESUMEN DE IMPORTES

            centrado(documento, "RESUMEN DE IMPORTES", negrita);

            PdfPTable totales = new PdfPTable(2);
            totales.setWidthPercentage(100);
            totales.setWidths(new float[] {3f, 2f});

            fila(totales,
                    "Operaciones gravadas",
                    d.opGravada(), normal);

            fila(totales,
                    "IGV (18%)",
                    d.igv(), normal);

            if (d.costoEnvio().signum() > 0) {
                fila(totales,
                        "Costo de envío",
                        d.costoEnvio(), normal);
            }

            fila(totales,
                    "TOTAL A PAGAR",
                    d.total(), negrita);

            documento.add(totales);

            espacio(documento, normal);

            // TOTAL EN LETRAS

            Paragraph letras = new Paragraph(
                    "SON: " + montoEnLetras(d.total()),
                    negrita);

            letras.setAlignment(Element.ALIGN_LEFT);
            documento.add(letras);

            espacio(documento, normal);

            // PIE DEL COMPROBANTE

            centrado(documento,
                    "¡Gracias por tu compra!",
                    negrita);

            centrado(documento,
                    "FERRETERÍA COLORÍN",
                    normal);

            centrado(documento,
                    "Tel.: 994 263 899",
                    pequeno);

            centrado(documento,
                    "Chaclacayo - Lima - Perú",
                    pequeno);

            documento.close();

        } catch (DocumentException e) {
            throw new IllegalStateException(
                    "No se pudo generar el comprobante.", e);
        }

        return salida.toByteArray();
    }

    private static void centrado(
            Document doc, String texto, Font fuente)
            throws DocumentException {

        Paragraph p = new Paragraph(texto, fuente);
        p.setAlignment(Element.ALIGN_CENTER);
        doc.add(p);
    }

    private static void linea(
            Document doc,
            String etiqueta,
            String valor,
            Font fEtiqueta,
            Font fValor) throws DocumentException {

        Phrase frase = new Phrase();
        frase.add(new Phrase(etiqueta, fEtiqueta));
        frase.add(new Phrase(valor == null ? "-" : valor, fValor));

        doc.add(new Paragraph(frase));
    }

    private static void espacio(
            Document doc, Font fuente)
            throws DocumentException {

        doc.add(new Paragraph(" ", fuente));
    }

    private static PdfPCell celda(
            String texto, Font fuente, int alineacion) {

        PdfPCell celda = new PdfPCell(
                new Phrase(texto == null ? "-" : texto, fuente));

        celda.setBorder(Rectangle.BOTTOM);
        celda.setHorizontalAlignment(alineacion);
        celda.setVerticalAlignment(Element.ALIGN_MIDDLE);
        celda.setPadding(4);

        return celda;
    }

    private static PdfPCell celdaProducto(
            DatosComprobante.Linea l,
            Font normal,
            Font pequeno) {

        Paragraph contenido = new Paragraph();

        contenido.add(new Phrase(
                l.descripcion(), normal));

        contenido.add(Chunk.NEWLINE);

        contenido.add(new Phrase(
                "Código: " + l.codigo()
                + " | Lote: " + l.lote()
                + " | Unidad: " + l.unidad(),
                pequeno));

        PdfPCell celda = new PdfPCell(contenido);

        celda.setBorder(Rectangle.BOTTOM);
        celda.setHorizontalAlignment(Element.ALIGN_LEFT);
        celda.setVerticalAlignment(Element.ALIGN_MIDDLE);
        celda.setPadding(4);

        return celda;
    }

    private static void fila(
            PdfPTable tabla,
            String etiqueta,
            BigDecimal valor,
            Font fuente) {

        tabla.addCell(celda(
                etiqueta, fuente, Element.ALIGN_LEFT));

        tabla.addCell(celda(
                "S/ " + monto(valor),
                fuente, Element.ALIGN_RIGHT));
    }

    private static String monto(BigDecimal valor) {
        return valor.setScale(
                2, RoundingMode.HALF_UP).toPlainString();
    }

    // CONVERSIÓN DEL TOTAL A LETRAS

    private static String montoEnLetras(BigDecimal valor) {

        BigDecimal importe = valor.setScale(
                2, RoundingMode.HALF_UP);

        long entero = importe.longValue();

        int centavos = importe.remainder(BigDecimal.ONE)
                .movePointRight(2)
                .abs()
                .intValue();

        return apocoparUno(numeroEnLetras(entero)).toUpperCase()
                + " SOLES CON "
                + String.format("%02d", centavos)
                + "/100";
    }

    private static String numeroEnLetras(long numero) {

        if (numero == 0) {
            return "cero";
        }

        if (numero < 0 || numero > 999999999) {
            return String.valueOf(numero);
        }

        String resultado = "";

        long millones = numero / 1000000;
        long resto = numero % 1000000;

        if (millones > 0) {
            resultado += millones == 1
                    ? "un millón"
                    : apocoparUno(numeroEnLetras(millones))
                            + " millones";
        }

        long miles = resto / 1000;
        resto %= 1000;

        if (miles > 0) {

            if (!resultado.isEmpty()) {
                resultado += " ";
            }

            resultado += miles == 1
                    ? "mil"
                    : apocoparUno(numeroEnLetras(miles))
                            + " mil";
        }

        if (resto > 0) {

            if (!resultado.isEmpty()) {
                resultado += " ";
            }

            resultado += centenas((int) resto);
        }

        return resultado;
    }

    private static String apocoparUno(String texto) {

        if (texto.endsWith("veintiuno")) {
            return texto.substring(0, texto.length() - 9)
                    + "veintiún";
        }

        if (texto.endsWith(" y uno")) {
            return texto.substring(0, texto.length() - 6)
                    + " y un";
        }

        if (texto.endsWith("uno")) {
            return texto.substring(0, texto.length() - 3) + "un";
        }

        return texto;
    }

    private static String centenas(int numero) {

        String[] unidades = {
            "", "uno", "dos", "tres", "cuatro",
            "cinco", "seis", "siete", "ocho", "nueve"
        };

        String[] especiales = {
            "diez", "once", "doce", "trece", "catorce",
            "quince", "dieciséis", "diecisiete",
            "dieciocho", "diecinueve", "veinte",
            "veintiuno", "veintidós", "veintitrés",
            "veinticuatro", "veinticinco", "veintiséis",
            "veintisiete", "veintiocho", "veintinueve"
        };

        String[] decenas = {
            "", "", "", "treinta", "cuarenta",
            "cincuenta", "sesenta", "setenta",
            "ochenta", "noventa"
        };

        String[] centenas = {
            "", "ciento", "doscientos", "trescientos",
            "cuatrocientos", "quinientos", "seiscientos",
            "setecientos", "ochocientos", "novecientos"
        };

        if (numero == 100) {
            return "cien";
        }

        String resultado = "";

        int c = numero / 100;
        int resto = numero % 100;

        if (c > 0) {
            resultado = centenas[c];
        }

        if (resto > 0) {

            if (!resultado.isEmpty()) {
                resultado += " ";
            }

            if (resto < 10) {
                resultado += unidades[resto];

            } else if (resto < 30) {
                resultado += especiales[resto - 10];

            } else {
                int d = resto / 10;
                int u = resto % 10;

                resultado += decenas[d];

                if (u > 0) {
                    resultado += " y " + unidades[u];
                }
            }
        }

        return resultado;
    }
}
