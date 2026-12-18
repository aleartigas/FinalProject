package modelo;

import util.Validaciones;

public class Paciente {
	private String nombre;
    private String carnetIdentidad;
    private String direccion;

    public Paciente(String nombre, String carnetIdentidad, String direccion) {
        setNombre(nombre);
        setCarnetIdentidad(carnetIdentidad);
        setDireccion(direccion);
    }

    public Paciente() {
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = Validaciones.nombre(nombre, "El nombre del paciente");
    }

    public String getCarnetIdentidad() {
        return carnetIdentidad;
    }

    public void setCarnetIdentidad(String carnetIdentidad) {
        this.carnetIdentidad = Validaciones.carnet(carnetIdentidad);
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = Validaciones.direccion(direccion, "La dirección del paciente");
    }

    @Override
    public String toString() {
        return "Paciente{" + "nombre='" + nombre + '\'' + ", carnetIdentidad='" + carnetIdentidad + '\'' + ", direccion='" + direccion + '\'' + '}';
    }

}
