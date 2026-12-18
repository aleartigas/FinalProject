package modelo;

import util.Validaciones;

public class JefeNucleo {
    private String nombre;
    private String carnetIdentidad;
    private String direccion;

    public JefeNucleo(String nombre, String carnetIdentidad, String direccion) {
        setNombre(nombre);
        setCarnetIdentidad(carnetIdentidad);
        setDireccion(direccion);
    }

    public String getNombre() {
    	return nombre;
    }
    public void setNombre(String nombre) {
    	this.nombre = Validaciones.nombre(nombre, "El nombre del jefe de núcleo");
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
    	this.direccion = Validaciones.direccion(direccion, "La dirección del jefe de núcleo");
    }

    @Override
    public String toString() {
        return "JefeNucleo{" + "nombre='" + nombre + '\'' +", carnetIdentidad='" + carnetIdentidad + '\'' +'}';
    }
}
