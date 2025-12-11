package luisaaran.sistema_experto.utilidades;

import java.text.Normalizer;

/**
 * Utilidades de texto compartidas para normalización hacia BD y Prolog.
 * @author luisaAran
 */
public final class UtilidadesTexto {
    private UtilidadesTexto() {}

    /**
     * Normaliza cadenas para persistencia en BD: minúsculas, sin tildes,
     * espacios a guiones bajos, y solo [a-z0-9_].
     */
    public static String normalizarParaBd(String texto) {
        if (texto == null) {
            return "";
        }
        String limpio = Normalizer.normalize(texto, Normalizer.Form.NFD)
                .replaceAll("[\\p{InCombiningDiacriticalMarks}]+", "");
        limpio = limpio.trim().toLowerCase();
        limpio = limpio.replace('-', ' ');
        while (limpio.contains("  ")) {
            limpio = limpio.replace("  ", " ");
        }
        limpio = limpio.replace(' ', '_');
        limpio = limpio.replaceAll("[^a-z0-9_]", "");
        while (limpio.contains("__")) {
            limpio = limpio.replace("__", "_");
        }
        if (limpio.endsWith("_")) {
            limpio = limpio.substring(0, limpio.length() - 1);
        }
        return limpio;
    }

    /**
     * Normaliza para hechos Prolog: minúsculas, espacios a guiones bajos,
     * mantiene letras/dígitos/guión bajo.
     */
    public static String normalizarParaProlog(String texto) {
        if (texto == null) {
            return "";
        }
        String limpio = texto.trim().toLowerCase().replace('-', ' ');
        while (limpio.contains("  ")) {
            limpio = limpio.replace("  ", " ");
        }
        limpio = limpio.replace(' ', '_');
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < limpio.length(); i++) {
            char c = limpio.charAt(i);
            if (Character.isLetterOrDigit(c) || c == '_') {
                sb.append(c);
            }
        }
        int len = sb.length();
        if (len > 0 && sb.charAt(len - 1) == '_') {
            sb.deleteCharAt(len - 1);
        }
        return sb.toString();
    }
}
