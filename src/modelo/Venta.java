package modelo;

import enums.TipoVenta;

import java.time.LocalDate;

public abstract class Venta {
	protected LocalDate fecha;
    protected double montoTotal;

    public Venta() {
        setFecha(LocalDate.now());
        setMontoTotal(0.0);
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
    	if (fecha == null) {
    		throw new IllegalArgumentException("La fecha de la venta no puede estar vacía");
    	}
        this.fecha = fecha;
    }

    public double getMontoTotal() {
        return montoTotal;
    }

    public void setMontoTotal(double montoTotal) {
    	if (montoTotal < 0 || Double.isNaN(montoTotal) || Double.isInfinite(montoTotal)) {
    		throw new IllegalArgumentException("El monto total de la venta no es válido");
    	}
        this.montoTotal = montoTotal;
    }

    // Métodos abstractos que las hijas deben implementar
    public abstract double calcularMonto();

    public abstract boolean validarVenta();

    /** Tipo de venta, usado para el reporte de ventas del mes. */
    public abstract TipoVenta getTipoVenta();

    @Override
    public String toString() {
        return "Venta{" + "fecha=" + fecha + ", montoTotal=" + montoTotal + '}';
    }

}
