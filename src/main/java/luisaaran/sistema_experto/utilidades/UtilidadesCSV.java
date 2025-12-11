package luisaaran.sistema_experto.utilidades;

/**
 * Utilidades para escape/exportación CSV.
 * @author luisaAran
 */
public final class UtilidadesCSV {
    private UtilidadesCSV() {}
    public static String escapar(String valor) {
        String v = valor == null ? "" : valor;
        boolean requiere = v.contains(",") || v.contains("\n") || v.contains("\"");
        v = v.replace("\"", "\"\"");
        return requiere ? "\"" + v + "\"" : v;
    }
}
