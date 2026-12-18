package modelo;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;

public class Receta {
    private LocalDate fechaCompra;
    private LocalDate fechaExpedicionReceta;
    private Medico medico;
    private ArrayList<DetalleReceta> medicamentos;
    private double importeTotal = 0.0;

    public Receta(LocalDate fechaCompra, LocalDate fechaExpedicionReceta, Medico medico) {
        setFechaCompra(fechaCompra);
        setFechaExpedicionReceta(fechaExpedicionReceta);
        setMedico(medico);
        medicamentos = new ArrayList<DetalleReceta>();
        setImporteTotal(importeTotal);
    }

    public LocalDate getFechaCompra() { return fechaCompra; }
    public void setFechaCompra(LocalDate fechaCompra) {
    	if (fechaCompra == null) {
    		throw new IllegalArgumentException("La fecha de compra de la receta no puede estar vacía");
    	}
    	if (fechaExpedicionReceta != null && fechaExpedicionReceta.isAfter(fechaCompra)) {
    		throw new IllegalArgumentException("La fecha de expedición no puede ser posterior a la compra");
    	}
    	this.fechaCompra = fechaCompra;
    }

    public LocalDate getFechaExpedicionReceta() {
    	return fechaExpedicionReceta;
    }
    public void setFechaExpedicionReceta(LocalDate f) {
    	if (f == null) {
    		throw new IllegalArgumentException("La fecha de expedición de la receta no puede estar vacía");
    	}
    	if (fechaCompra != null && f.isAfter(fechaCompra)) {
    		throw new IllegalArgumentException("La fecha de expedición no puede ser posterior a la compra");
    	}
    	this.fechaExpedicionReceta = f;
    }

    public Medico getMedico() {
    	return medico;
    }
    public void setMedico(Medico medico) {
    	if (medico == null) {
    		throw new IllegalArgumentException("El médico de la receta no puede ser nulo");
    	}
    	this.medico = medico;
    }

    public ArrayList<DetalleReceta> getMedicamentos() {
    	return medicamentos;
    }

    public double getImporteTotal() {
    	return importeTotal;
    }
    public void setImporteTotal(double importeTotal) {
    	if (importeTotal < 0 || Double.isNaN(importeTotal) || Double.isInfinite(importeTotal)) {
    		throw new IllegalArgumentException("El importe total de la receta no es válido");
    	}
    	this.importeTotal = importeTotal;
    }

    public void agregarMedicamento(DetalleReceta d) {
        if (d == null) {
            throw new IllegalArgumentException("El detalle no puede ser nulo");
        }
        medicamentos.add(d);
    }

    //Válida si la receta no excede 30 días de diferencia con la fecha de dispensación.
    public boolean esValida(LocalDate fechaActual) {
        boolean valida = false;
        if (fechaExpedicionReceta != null && fechaActual != null) {
            long dias = ChronoUnit.DAYS.between(fechaExpedicionReceta, fechaActual);
            valida = dias >= 0 && dias <= 30;
        }
        return valida;
    }

    //Calcula el importe total de la receta.
    public double calcularImporteTotal() {
        double total = 0;
        for (DetalleReceta d : medicamentos) {
            total += d.getMedicamento().getPrecio() * d.getCantidad();
        }
        this.importeTotal = total;
        return total;
    }

    @Override
    public String toString() {
        return "Receta{" + "medico=" + medico + ", fechaExpedicion=" + fechaExpedicionReceta +", medicamentos=" + medicamentos.size() +
                ", importeTotal=" + importeTotal + '}';
    }
}
