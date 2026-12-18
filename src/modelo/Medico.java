package modelo;

import util.Validaciones;

public class Medico {
	private String nombre;
	private String identificacion;

	public Medico(String nombre, String identificacion) {
		setNombre(nombre);
		setIdentificacion(identificacion);
	}

	public String getNombre() {
		return nombre;
	}
	public void setNombre(String nombre) {
		this.nombre = Validaciones.nombre(nombre, "El nombre del médico");
	}

	public String getIdentificacion() {
		return identificacion;
	}
	public void setIdentificacion(String identificacion) {
		this.identificacion = Validaciones.codigo(identificacion, "MED", "La identificación del médico");
	}

    @Override
    public String toString() {
        return "Medico{" + "nombre='" + nombre + '\'' + ", identificacion='" + identificacion + '\'' + '}';
    }
}
