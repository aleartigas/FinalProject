package modelo;

import java.time.LocalDate;

import util.Validaciones;

public class CompraMensual {
    private LocalDate fecha;
    private int cantidadDispensada;

    public CompraMensual(LocalDate fecha, int cantidadDispensada) {
        setFecha(fecha);
        setCantidadDispensada(cantidadDispensada);
    }

    public LocalDate getFecha() { return fecha; }
    public void setFecha(LocalDate fecha) {
    	if (fecha == null) {
    		throw new IllegalArgumentException("La fecha de la compra no puede estar vacía");
    	}
    	this.fecha = fecha;
    }

    public int getCantidadDispensada() { return cantidadDispensada; }
    public void setCantidadDispensada(int c) {
    	this.cantidadDispensada = Validaciones.enteroPositivo(String.valueOf(c), "La cantidad dispensada");
    }

    @Override
    public String toString() {
        return "CompraMensual{" + "fecha=" + fecha + ", cantidadDispensada=" + cantidadDispensada +'}';
    }
}
