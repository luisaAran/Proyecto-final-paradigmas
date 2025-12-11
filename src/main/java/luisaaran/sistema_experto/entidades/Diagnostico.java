/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package luisaaran.sistema_experto.entidades;

import java.util.ArrayList;
import java.util.List;

/**
 * @author luisaAran
 * Representa un diagnóstico realizado a un paciente.
 */
public class Diagnostico {
	private int id; // identificador de BD
	private List<Sintoma> sintomasIngresados;
	private List<Enfermedad> enfermedadesDiagnostico;

	public Diagnostico() {
		this.sintomasIngresados = new ArrayList<>();
		this.enfermedadesDiagnostico = new ArrayList<>();
	}

	public Diagnostico(int id, List<Sintoma> sintomasIngresados, List<Enfermedad> enfermedadesDiagnostico) {
		this.id = id;
		this.sintomasIngresados = sintomasIngresados != null ? sintomasIngresados : new ArrayList<>();
		this.enfermedadesDiagnostico = enfermedadesDiagnostico != null ? enfermedadesDiagnostico : new ArrayList<>();
	}

	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public List<Sintoma> getSintomasIngresados() {
		return sintomasIngresados;
	}

	public void setSintomasIngresados(List<Sintoma> sintomasIngresados) {
		this.sintomasIngresados = sintomasIngresados != null ? sintomasIngresados : new ArrayList<>();
	}

	public List<Enfermedad> getEnfermedadesDiagnostico() {
		return enfermedadesDiagnostico;
	}

	public void setEnfermedadesDiagnostico(List<Enfermedad> enfermedadesDiagnostico) {
		this.enfermedadesDiagnostico = enfermedadesDiagnostico != null ? enfermedadesDiagnostico : new ArrayList<>();
	}
}
