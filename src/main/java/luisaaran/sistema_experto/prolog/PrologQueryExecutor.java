/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package luisaaran.sistema_experto.prolog;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.jpl7.Query;
import org.jpl7.Term;

import luisaaran.sistema_experto.entidades.Categoria;
import luisaaran.sistema_experto.entidades.Enfermedad;
import luisaaran.sistema_experto.entidades.Recomendacion;
import luisaaran.sistema_experto.entidades.Sintoma;

/**
 *
 * @author luisaAran
 */
public class PrologQueryExecutor {
    public static void createDynamicFact(String fact){
        Query q = new Query(fact);
        if(q.hasSolution()){
            System.out.println("Hecho agregado: " + fact);
        }else{
            System.out.println("Error al agregar el hecho: " + fact);
        }
    }
    public static List<Enfermedad> obtenerEnfermedades(String fact){
        List<Enfermedad> enfermedades = new ArrayList<>();
        Query q = new Query(fact);
        while(q.hasMoreSolutions()){
            Map<String, Term> sol = q.nextSolution();
            enfermedades.add(mapearEnfermedad(sol));
        }
        return enfermedades;
    }
    public static List<Enfermedad> obtenerEnfermedadesPorCategoria(String rule){
        List<Enfermedad> enfermedades = new ArrayList<>();
        Query q = new Query(rule);
        while(q.hasMoreSolutions()){
            Map<String, Term> sol = q.nextSolution();
            enfermedades.add(mapearEnfermedad(sol));
        }
        return enfermedades;
    }

    public static List<String> obtenerRecomendaciones(String rule) {
        List<String> recs = new ArrayList<>();
        Query q = new Query(rule);
        while (q.hasMoreSolutions()) {
            Map<String, Term> sol = q.nextSolution();
            Term lista = sol.get("Recs");
            if (lista != null && lista.isList()) {
                Term[] elems = lista.listToTermArray();
                for (Term rec : elems) {
                    String texto = terminoATexto(rec);
                    if (texto == null || texto.isEmpty()) {
                        continue;
                    }
                    boolean duplicado = false;
                    for (String r : recs) {
                        if (r.equals(texto)) {
                            duplicado = true;
                            break;
                        }
                    }
                    if (!duplicado) {
                        recs.add(texto);
                    }
                }
            }
        }
        return recs;
    }

    private static Enfermedad mapearEnfermedad(Map<String, Term> sol) {
        Enfermedad enfermedad = new Enfermedad();

        Integer id = parsearEntero(sol.get("Id"));
        if (id != null) {
            enfermedad.setId(id);
        }

        String nombre = terminoATexto(sol.get("Nom"));
        enfermedad.setNombre(nombre);

        Categoria categoria = construirCategoria(sol.get("Cat"));
        if (categoria != null) {
            enfermedad.setCategoria(categoria);
        }

        List<Sintoma> sintomas = construirSintomas(sol.get("Sints"));
        if (!sintomas.isEmpty()) {
            enfermedad.setSintoma(sintomas);
        }

        List<Recomendacion> recomendaciones = construirRecomendaciones(sol.get("Recs"));
        if (!recomendaciones.isEmpty()) {
            enfermedad.setRecomendaciones(recomendaciones);
        }

        return enfermedad;
    }

    private static Integer parsearEntero(Term term) {
        if (term == null) {
            return null;
        }
        try {
            return Integer.parseInt(term.toString());
        } catch (NumberFormatException e) {
            e.printStackTrace();
            return null;
        }
    }

    private static Categoria construirCategoria(Term term) {
        String nombre = terminoATexto(term);
        if (nombre == null || nombre.isEmpty()) {
            return null;
        }
        Categoria categoria = new Categoria();
        categoria.setNombre(nombre);
        return categoria;
    }

    private static List<Recomendacion> construirRecomendaciones(Term term) {
        List<Recomendacion> lista = new ArrayList<>();
        if (term == null || !term.isList()) {
            return lista;
        }
        Term[] recs = term.listToTermArray();
        List<String> vistos = new ArrayList<>();
        for (Term rec : recs) {
            String desc = terminoATexto(rec);
            if (desc == null || desc.isEmpty()) {
                continue;
            }
            boolean duplicado = false;
            for (String v : vistos) {
                if (v.equals(desc)) {
                    duplicado = true;
                    break;
                }
            }
            if (duplicado) {
                continue;
            }
            vistos.add(desc);
            Recomendacion r = new Recomendacion();
            r.setDescripcion(desc);
            lista.add(r);
        }
        return lista;
    }

    private static List<Sintoma> construirSintomas(Term term) {
        List<Sintoma> lista = new ArrayList<>();
        if (term == null || !term.isList()) {
            return lista;
        }
        Term[] sints = term.listToTermArray();
        for (Term s : sints) {
            String nombre = terminoATexto(s);
            if (nombre == null || nombre.isEmpty()) {
                continue;
            }
            Sintoma sin = new Sintoma();
            sin.setNombre(nombre);
            lista.add(sin);
        }
        return lista;
    }

    private static String terminoATexto(Term term) {
        if (term == null) {
            return null;
        }
        // Convierten átomos con guiones bajos en texto legible.
        return term.toString().replace('_', ' ');
    }
}
