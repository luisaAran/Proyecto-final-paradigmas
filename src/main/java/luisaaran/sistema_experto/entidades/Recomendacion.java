package luisaaran.sistema_experto.entidades;
/**
 * @author luisaAran
 */
public class Recomendacion {
	private int id;
	private String descripcion;

	public Recomendacion() {}

	public Recomendacion(int id, String descripcion) {
		this.id = id;
		this.descripcion = descripcion;
	}

	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public String getDescripcion() {
		return descripcion;
	}

	public void setDescripcion(String descripcion) {
		this.descripcion = descripcion;
	}
}
