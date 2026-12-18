package modelo;

import enums.TipoMedicamento;

import java.time.LocalDate;
import java.util.Objects;

import util.Validaciones;

public class Medicamento {
	private String nombreComun;
    private String nombreCientifico;
    private String presentacion;
    private double precio;
    private TipoMedicamento tipoMedicamento;
    private double fortaleza;
    private double temperaturaAlmacenamiento;
    private int cantidadExistencia;
    private LocalDate fechaProduccion;
    private LocalDate fechaVencimiento;

    public Medicamento(String nombreComun, String nombreCientifico, String presentacion, double precio, 
    		           TipoMedicamento tipoMedicamento, double fortaleza, double temperaturaAlmacenamiento,
    		           int cantidadExistencia, LocalDate fechaProduccion, LocalDate fechaVencimiento) {
    	setNombreComun(nombreComun);
    	setNombreCientifico(nombreCientifico);
    	setPresentacion(presentacion);
    	setPrecio(precio);
    	setTipoMedicamento(tipoMedicamento);
    	setFortaleza(fortaleza);
    	setTemperaturaAlmacenamiento(temperaturaAlmacenamiento);
    	setCantidadExistencia(cantidadExistencia);
    	setFechaProduccion(fechaProduccion);
    	setFechaVencimiento(fechaVencimiento);
    }

    public String getNombreComun() {
        return nombreComun;
    }

    public void setNombreComun(String nombreComun) {
        this.nombreComun = Validaciones.nombreMedicamento(nombreComun, "El nombre común del medicamento");
    }

    public String getNombreCientifico() {
        return nombreCientifico;
    }

    public void setNombreCientifico(String nombreCientifico) {
        this.nombreCientifico = Validaciones.nombreMedicamento(nombreCientifico, "El nombre científico del medicamento");
    }

    public String getPresentacion() {
        return presentacion;
    }

    public void setPresentacion(String presentacion) {
        this.presentacion = Validaciones.presentacion(presentacion);
    }

    public double getPrecio() {
        return precio;
    }

    public void setPrecio(double precio) {
        this.precio = Validaciones.decimalPositivo(String.valueOf(precio), "El precio");
    }

    public TipoMedicamento getTipoMedicamento() {
        return tipoMedicamento;
    }

    public void setTipoMedicamento(TipoMedicamento tipoMedicamento) {
    	if (tipoMedicamento == null) {
    		throw new IllegalArgumentException("El tipo de medicamento no puede estar vacío");
    	}
        this.tipoMedicamento = tipoMedicamento;
    }

    public double getFortaleza() {
        return fortaleza;
    }

    public void setFortaleza(double fortaleza) {
        this.fortaleza = Validaciones.decimalPositivo(String.valueOf(fortaleza), "La fortaleza");
    }

    public double getTemperaturaAlmacenamiento() {
        return temperaturaAlmacenamiento;
    }

    public void setTemperaturaAlmacenamiento(double temperaturaAlmacenamiento) {
        this.temperaturaAlmacenamiento = Validaciones.decimal(String.valueOf(temperaturaAlmacenamiento), "La temperatura de almacenamiento");
    }

    public int getCantidadExistencia() {
        return cantidadExistencia;
    }

    public void setCantidadExistencia(int cantidadExistencia) {
        this.cantidadExistencia = Validaciones.entero(String.valueOf(cantidadExistencia), "La cantidad en existencia");
    }

    public LocalDate getFechaProduccion() {
        return fechaProduccion;
    }

    public void setFechaProduccion(LocalDate fechaProduccion) {
    	if (fechaProduccion == null) {
    		throw new IllegalArgumentException("La fecha de producción no puede estar vacía");
    	}
    	if (fechaVencimiento != null && fechaProduccion.isAfter(fechaVencimiento)) {
    		throw new IllegalArgumentException("La fecha de producción no puede ser posterior al vencimiento");
    	}
        this.fechaProduccion = fechaProduccion;
    }

    public LocalDate getFechaVencimiento() {
        return fechaVencimiento;
    }

    public void setFechaVencimiento(LocalDate fechaVencimiento) {
    	if (fechaVencimiento == null) {
    		throw new IllegalArgumentException("La fecha de vencimiento no puede estar vacía");
    	}
    	if (fechaProduccion != null && fechaVencimiento.isBefore(fechaProduccion)) {
    		throw new IllegalArgumentException("La fecha de vencimiento no puede ser anterior a la producción");
    	}
        this.fechaVencimiento = fechaVencimiento;
    }

    public boolean estaVencido() {
        return fechaVencimiento != null && fechaVencimiento.isBefore(LocalDate.now());
    }
    
    public boolean hayExistencia(int cant) {
        return cantidadExistencia >= cant;
    }

    public void reducirExistencia(int cant) {
        if (!hayExistencia(cant)) {
            throw new IllegalStateException("No hay existencia suficiente de " + nombreComun);
        }
        this.cantidadExistencia -= cant;
    }

    // Metodo que Evita duplicados con diferente presentación.
     
    @Override
    public boolean equals(Object obj) {
        boolean iguales = false;
        if (this == obj) {
            iguales = true;
        } else if (obj instanceof Medicamento) {
            Medicamento otro = (Medicamento) obj;
            iguales = Objects.equals(nombreComun, otro.nombreComun) && Objects.equals(presentacion, otro.presentacion);
        }
        return iguales;
    }

    @Override
    public int hashCode() {
        return Objects.hash(nombreComun, presentacion);
    }

    @Override
    public String toString() {
        return "Medicamento{" + "nombreComun='" + nombreComun + '\'' + ", presentacion='" + presentacion + '\'' + ", precio=" + precio +
                ", tipo=" + tipoMedicamento + ", existencia=" + cantidadExistencia + ", vencimiento=" + fechaVencimiento +'}';
    }

}
