package modelo;

import util.Validaciones;

public class DetalleReceta {
	private Medicamento medicamento;
	private int cantidad;

	public DetalleReceta(Medicamento medicamento, int cantidad) {
		setMedicamento(medicamento);
		setCantidad(cantidad);
	}

	public Medicamento getMedicamento() {
		return medicamento;
	}
	public void setMedicamento(Medicamento medicamento) {
		if (medicamento == null) {
			throw new IllegalArgumentException("El medicamento de la receta no puede ser nulo");
		}
		this.medicamento = medicamento;
	}

	public int getCantidad() {
		return cantidad;
	}
	public void setCantidad(int cantidad) {
		this.cantidad = Validaciones.enteroPositivo(String.valueOf(cantidad), "La cantidad prescrita");
	}

	@Override
	public String toString() {
		return "DetalleReceta{" +"medicamento='" + medicamento.getNombreComun() + '\'' +", cantidad=" + cantidad +'}';
	}
}
