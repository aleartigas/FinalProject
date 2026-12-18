package modelo;

import util.Validaciones;

public class DetalleVenta {
    private Medicamento medicamento;
    private int cantidad;
    private double precioUnitario;
    private double subtotal;

    public DetalleVenta(Medicamento medicamento, int cantidad) {
        setMedicamento(medicamento);
        setCantidad(cantidad);
        setPrecioUnitario(medicamento.getPrecio());
        calcularSubtotal();
    }

    public Medicamento getMedicamento() {
    	return medicamento;
    }
    public void setMedicamento(Medicamento medicamento) {
    	if (medicamento == null) {
    		throw new IllegalArgumentException("El medicamento de la venta no puede ser nulo");
    	}
    	this.medicamento = medicamento;
    }

    public int getCantidad() {
    	return cantidad;
    }
    public void setCantidad(int cantidad) {
    	this.cantidad = Validaciones.enteroPositivo(String.valueOf(cantidad), "La cantidad de la venta");
    }

    public double getPrecioUnitario() {
    	return precioUnitario;
    }
    public void setPrecioUnitario(double precioUnitario) {
    	this.precioUnitario = Validaciones.decimalPositivo(String.valueOf(precioUnitario), "El precio unitario");
    }

    public double getSubtotal() {
    	return subtotal;
    }

    public double calcularSubtotal() {
        this.subtotal = precioUnitario * cantidad;
        return subtotal;
    }

    @Override
    public String toString() {
        return "DetalleVenta{" +"medicamento='" + medicamento.getNombreComun() + '\'' + ", cantidad=" + cantidad +", " + "subtotal=" + subtotal + '}';
    }
}
