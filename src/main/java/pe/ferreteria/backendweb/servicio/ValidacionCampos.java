
package pe.ferreteria.backendweb.servicio;

/**
 * Validaciones de largo para los textos que llegan desde el navegador.
 * Los limites coinciden con el tamano de las columnas de la base de datos;
 * asi un texto demasiado largo se rechaza con 400 en lugar de provocar
 * un error 500 al guardarlo.
 */
public final class ValidacionCampos {

    private ValidacionCampos() {
    }

    /** true si el texto (sin espacios al inicio y al final) supera el maximo. */
    public static boolean excede(String valor, int maximo) {
        return valor != null && valor.trim().length() > maximo;
    }
}
