/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package luisaaran.sistema_experto.prolog;

import java.util.ArrayList;
import java.util.List;

import luisaaran.sistema_experto.db.EnfermedadDAO;
import luisaaran.sistema_experto.entidades.Categoria;
import luisaaran.sistema_experto.entidades.Enfermedad;
import luisaaran.sistema_experto.entidades.Recomendacion;
import luisaaran.sistema_experto.entidades.Sintoma;
import luisaaran.sistema_experto.utilidades.UtilidadesTexto;

/**
 *
 * @author luisaAran
 */
public class Experto {
    public static List<Enfermedad> diagnosticarEnfermedad(List<Sintoma> sintomas) throws IllegalArgumentException{
        List<Enfermedad> enfermedades = new ArrayList<>();
        StringBuilder regla = new StringBuilder();
        regla.append("diagnostico(")
       .append(formatearSintomasParaProlog(sintomas)).append(",")
       .append("Nom").append(",")
        .append("Id").append(",")
        .append("Cat").append(",")
        .append("Recs").append(").");
         enfermedades = deduplicarEnfermedades(PrologQueryExecutor.obtenerEnfermedades(regla.toString()));
         if(enfermedades.isEmpty()){
        throw new IllegalArgumentException("No se pudo diagnosticar ninguna enfermedad con los síntomas proporcionados.");
       } 
       return enfermedades;
    }
    public List<Enfermedad> obtenerEnfermedadesPorCategoria(Categoria categoria){
        List<Enfermedad> enfermedades = new ArrayList<>();
        StringBuilder regla = new StringBuilder();
        regla.append("diagnostico_categoria(")
        .append(UtilidadesTexto.normalizarParaProlog(categoria.getNombre())).append(",")
        .append("Nom").append(",")
        .append("Id").append(",")
        .append("Cat").append(",")
        .append("Recs").append(").");
        enfermedades = deduplicarEnfermedades(PrologQueryExecutor.obtenerEnfermedades(regla.toString()));
        if(enfermedades.isEmpty()){
            throw new IllegalArgumentException("No se encontraron enfermedades para la categoría proporcionada.");
           }
        return enfermedades;
    }

        public List<String> obtenerRecomendacionesPorNombre(String nombreEnfermedad) {
            String nom = UtilidadesTexto.normalizarParaProlog(nombreEnfermedad);
              StringBuilder regla = new StringBuilder();
              regla.append("recomendacion(")
                 .append(nom)
                 .append(", Id, Recs).");
              return PrologQueryExecutor.obtenerRecomendaciones(regla.toString());
        }

        public List<Enfermedad> obtenerEnfermedadesPorSintoma(String sintoma) {
            String sintomaNormalizado = UtilidadesTexto.normalizarParaProlog(sintoma);
            StringBuilder regla = new StringBuilder();
            regla.append("enfermedades_por_sintoma(")
                .append(sintomaNormalizado).append(",")
                .append("Nom,Id,Cat,Recs").append(").");
            return deduplicarEnfermedades(PrologQueryExecutor.obtenerEnfermedades(regla.toString()));
        }

        public List<Enfermedad> obtenerEnfermedadesCronicasDetallado() {
            StringBuilder regla = new StringBuilder();
            regla.append("enfermedades_cronicas(Nom, Id, Sints, Cat, Recs).");
            return deduplicarEnfermedades(PrologQueryExecutor.obtenerEnfermedades(regla.toString()));
        }
    public List<Enfermedad> obtenerEnfermedadesCronicas(){
        List<Enfermedad> enfermedades = new ArrayList<>();
        StringBuilder regla = new StringBuilder();
        regla.append("enfermedades_cronicas(")
       .append("Id").append(",")
       .append("Nom").append(").");
       enfermedades = deduplicarEnfermedades(PrologQueryExecutor.obtenerEnfermedades(regla.toString()));
       return enfermedades;
    }

    public static int inicializarHechosDinamicosDesdeBd() {
        EnfermedadDAO enfermedadDAO = new EnfermedadDAO();
        List<Enfermedad> enfermedades = enfermedadDAO.obtenerEnfermedades();
        List<String> hechos = formatearListaEnfermedades(enfermedades);
        int total = 0;
        for (String hecho : hechos) {
            PrologQueryExecutor.createDynamicFact("assertz(" + hecho + ").");
            total++;
        }
        return total;
    }

    public static void agregarEnfermedadProlog(Enfermedad enfermedad) {
        if (enfermedad == null) {
            return;
        }
        String hecho = formatearEnfermedad(enfermedad);
        PrologQueryExecutor.createDynamicFact("assertz(" + hecho + ").");
    }

    private static List<String> formatearListaEnfermedades(List<Enfermedad> enfermedades) {
        List<String> hechos = new ArrayList<>();
        if (enfermedades == null) {
            return hechos;
        }
        for (Enfermedad enfermedad : enfermedades) {
            hechos.add(formatearEnfermedad(enfermedad));
        }
        return hechos;
    }

    private static String formatearEnfermedad(Enfermedad enfermedad) {
        StringBuilder sb = new StringBuilder();
        sb.append("enfermedad(");
        sb.append(enfermedad.getId()).append(", ");
        sb.append(UtilidadesTexto.normalizarParaProlog(enfermedad.getNombre())).append(", ");
        sb.append(formatearListaSintomas(enfermedad.getSintoma())).append(", ");
        Categoria categoria = enfermedad.getCategoria();
        String nombreCategoria = categoria != null ? categoria.getNombre() : "";
        sb.append(UtilidadesTexto.normalizarParaProlog(nombreCategoria)).append(", ");
        sb.append(formatearListaRecomendaciones(enfermedad.getRecomendaciones()));
        sb.append(")");
        return sb.toString();
    }

    private static String formatearListaSintomas(List<Sintoma> sintomas) {
        StringBuilder sb = new StringBuilder();
        sb.append('[');
        if (sintomas != null) {
            boolean primero = true;
            for (Sintoma sintoma : sintomas) {
                String nombre = sintoma != null ? UtilidadesTexto.normalizarParaProlog(sintoma.getNombre()) : "";
                if (nombre.isEmpty()) {
                    continue;
                }
                if (!primero) {
                    sb.append(", ");
                }
                sb.append(nombre);
                primero = false;
            }
        }
        sb.append(']');
        return sb.toString();
    }

    private static String formatearListaRecomendaciones(List<Recomendacion> recomendaciones) {
        StringBuilder sb = new StringBuilder();
        sb.append('[');
        if (recomendaciones != null) {
            boolean primero = true;
            for (Recomendacion recomendacion : recomendaciones) {
                String descripcion = recomendacion != null ? UtilidadesTexto.normalizarParaProlog(recomendacion.getDescripcion()) : "";
                if (descripcion.isEmpty()) {
                    continue;
                }
                if (!primero) {
                    sb.append(", ");
                }
                sb.append(descripcion);
                primero = false;
            }
        }
        sb.append(']');
        return sb.toString();
    }
    public static String formatearSintomasParaProlog(List<Sintoma> sintomas){
        StringBuilder sb = new StringBuilder();
        sb.append('[');
        if (sintomas != null) {
            for (int i = 0; i < sintomas.size(); i++) {
                Sintoma sintoma = sintomas.get(i);
                String nombre = sintoma != null ? UtilidadesTexto.normalizarParaProlog(sintoma.getNombre()) : "";
                if (nombre.isEmpty()) {
                    continue;
                }
                if (sb.length() > 1) {
                    sb.append(',');
                }
                sb.append(nombre);
            }
        }
        sb.append(']');
        return sb.toString();
    }

    private static List<Enfermedad> deduplicarEnfermedades(List<Enfermedad> enfermedades) {
        List<Enfermedad> unicas = new ArrayList<>();
        for (Enfermedad e : enfermedades) {
            if (e == null) {
                continue;
            }
            boolean repetida = false;
            for (Enfermedad u : unicas) {
                if (u.getId() == e.getId()) {
                    repetida = true;
                    break;
                }
            }
            if (!repetida) {
                unicas.add(e);
            }
        }
        return unicas;
    }

    // Normalización movida a TextUtils.normalizeForProlog
}
