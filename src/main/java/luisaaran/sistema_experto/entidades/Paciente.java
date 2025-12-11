
package luisaaran.sistema_experto.entidades;

/**
 * @author luisaAran
 */
public class Paciente {
	private int id;
	private String nombre;
	private int edad;

	public Paciente() {}

	public Paciente(int id, String nombre, int edad) {
		this.id = id;
		this.nombre = nombre;
		this.edad = edad;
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

	public int getEdad() {
		return edad;
	}

	public void setEdad(int edad) {
		this.edad = edad;
	}
}
