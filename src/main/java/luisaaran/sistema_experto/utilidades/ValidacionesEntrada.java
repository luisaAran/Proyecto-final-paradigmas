package luisaaran.sistema_experto.utilidades;

/**
 * Validaciones reutilizables para entradas de texto orientadas a Prolog/BD.
 * @author luisaAran
 */
public final class ValidacionesEntrada {
    private ValidacionesEntrada() {}

    private static final int MAX_LONGITUD_NOMBRE_ENFERMEDAD = 60;

    /**
     * Valida texto obligatorio, solo letras/espacios y compatible con Prolog.
     * @param valor texto a validar
     * @param nombreCampo nombre legible del campo para mensajes
      * @return mensaje de error o null si es válido
     */
    public static String validarTextoPrologBasico(String valor, String nombreCampo) {
        String limpio = valor == null ? "" : valor.trim();
        if (limpio.isEmpty()) {
            return "El campo " + nombreCampo + " es obligatorio.";
        }
        if (!esSoloTexto(limpio)) {
            return "El campo " + nombreCampo + " solo puede contener letras y espacios.";
        }
        if (contieneEspaciosConsecutivos(limpio)) {
            return "El campo " + nombreCampo + " no debe contener espacios múltiples.";
        }
        if (UtilidadesTexto.normalizarParaProlog(limpio).isEmpty()) {
            return "El campo " + nombreCampo + " no es válido para Prolog.";
        }
        return null;
    }

        /**
         * Valida texto (ej. nombre de enfermedad) permitiendo letras, números y espacios, sin
         * caracteres especiales, sin espacios múltiples, con longitud máxima.
         */
        public static String validarTextoPrologConNumeros(String valor, String nombreCampo) {
            String limpio = valor == null ? "" : valor.trim();
            if (limpio.isEmpty()) {
                return "El campo " + nombreCampo + " es obligatorio.";
            }
            if (limpio.length() > MAX_LONGITUD_NOMBRE_ENFERMEDAD) {
                return "El campo " + nombreCampo + " no debe exceder " + MAX_LONGITUD_NOMBRE_ENFERMEDAD + " caracteres.";
            }
            if (contieneEspaciosConsecutivos(limpio)) {
                return "El campo " + nombreCampo + " no debe contener espacios múltiples.";
            }
            if (!esTextoConNumeros(limpio)) {
                return "El campo " + nombreCampo + " solo puede contener letras, números y espacios.";
            }
            if (UtilidadesTexto.normalizarParaProlog(limpio).isEmpty()) {
                return "El campo " + nombreCampo + " no es válido para Prolog.";
            }
            return null;
        }

    /** Validación específica para categorías. */
    public static String validarCategoriaBasica(String categoria) {
        return validarTextoPrologBasico(categoria, "categoría");
    }

    /**
     * Permite letras (incluyendo acentos) y espacios.
     */
    public static boolean esSoloTexto(String valor) {
        return valor != null && valor.matches("[A-Za-zÁÉÍÓÚáéíóúÑñ ]+");
    }

    /** Permite letras, números y espacios (sin caracteres especiales). */
    public static boolean esTextoConNumeros(String valor) {
        return valor != null && valor.matches("[A-Za-zÁÉÍÓÚáéíóúÑñ0-9 ]+");
    }

    private static boolean contieneEspaciosConsecutivos(String valor) {
        return valor != null && valor.matches(".*\\s{2,}.*");
    }
}
