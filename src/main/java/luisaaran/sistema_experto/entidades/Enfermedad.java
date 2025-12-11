package luisaaran.sistema_experto.entidades;

import java.util.List;
/**
 * @author luisaAran
 */
public class Enfermedad {
    private int id;
    private String nombre;
    private List<Recomendacion> recomendaciones;
    private Categoria categoria;
    private List<Sintoma> sintoma;
    public Enfermedad(){}
    public Enfermedad(int id, String nombre, List<Recomendacion> recomendaciones, Categoria categoria, List<Sintoma> sintoma) {
        this.id = id;
        this.nombre = nombre;
        this.recomendaciones = recomendaciones;
        this.categoria = categoria;
        this.sintoma = sintoma;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public List<Recomendacion> getRecomendaciones() {
        return recomendaciones;
    }

    public void setRecomendaciones(List<Recomendacion> recomendaciones) {
        this.recomendaciones = recomendaciones;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public void setCategoria(Categoria categoria) {
        this.categoria = categoria;
    }

    public List<Sintoma> getSintoma() {
        return sintoma;
    }

    public void setSintoma(List<Sintoma> sintoma) {
        this.sintoma = sintoma;
    }

    // Devuelve las descripciones de recomendaciones separadas por coma.
    public String recomendacionesComoTexto() {
        if (recomendaciones == null || recomendaciones.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < recomendaciones.size(); i++) {
            Recomendacion r = recomendaciones.get(i);
            if (r == null || r.getDescripcion() == null) {
                continue;
            }
            if (sb.length() > 0) {
                sb.append(", ");
            }
            sb.append(r.getDescripcion());
        }
        return sb.toString();
    }
    
}
