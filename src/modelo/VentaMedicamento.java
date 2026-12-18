package modelo;

import enums.TipoVenta;

import java.time.LocalDate;
import java.util.ArrayList;

public class VentaMedicamento extends Venta {
    private Paciente paciente;
    private ArrayList<DetalleVenta> detalles;
    private Receta receta;          
    private TipoVenta tipoVenta;
    private Tarjeton tarjeton;      

    public VentaMedicamento(Paciente paciente, TipoVenta tipoVenta) {
        super();
        setTipoVenta(tipoVenta);
        setPaciente(paciente);
        detalles = new ArrayList<DetalleVenta>();
    }

    public Paciente getPaciente() {
    	return paciente; 
    }

    public void setPaciente(Paciente paciente) {
    	// El paciente es opcional en venta liberada; obligatorio en prescripción/tarjetón
    	if (paciente == null && tipoVenta != TipoVenta.LIBERADA) {
    		throw new IllegalArgumentException("El paciente es obligatorio para ventas con prescripción o por tarjetón");
    	}
    	this.paciente = paciente;
    }

    public ArrayList<DetalleVenta> getDetalles() { 
    	return detalles; 
    }
    public void setDetalles(ArrayList<DetalleVenta> detalles) {
    	if (detalles == null) {
    		throw new IllegalArgumentException("La lista de detalles no puede ser nula");
    	}
    	this.detalles = detalles;
    }

    public void agregarDetalle(DetalleVenta d) {
        if (d == null) {
            throw new IllegalArgumentException("El detalle no puede ser nulo");
        }
        detalles.add(d);
    }

    public Receta getReceta() { 
    	return receta; 
    }
    public void setReceta(Receta receta) { 
    	this.receta = receta;
    }

    @Override
    public TipoVenta getTipoVenta() {
    	return tipoVenta; 
    }
    public void setTipoVenta(TipoVenta tipoVenta) {
    	if (tipoVenta == null) {
    		throw new IllegalArgumentException("El tipo de venta no puede estar vacío");
    	}
    	this.tipoVenta = tipoVenta;
    }

    public Tarjeton getTarjeton() { 
    	return tarjeton; 
    }
    public void setTarjeton(Tarjeton tarjeton) { 
    	this.tarjeton = tarjeton; 
    }

    @Override
    public double calcularMonto() {
        double total = 0;
        for (DetalleVenta d : detalles) {
            total += d.getSubtotal();
        }
        this.montoTotal = total;
        return total;
    }

    @Override
    public boolean validarVenta() {
        boolean valida = false;
        if (tipoVenta == TipoVenta.LIBERADA) {
            valida = validarLiberada();
        } else if (tipoVenta == TipoVenta.PRESCRIPCION) {
            valida = validarPrescripcion();
        } else if (tipoVenta == TipoVenta.TARJETON) {
            valida = validarTarjeton();
        }
        return valida;
    }

    private boolean validarLiberada() {
        // Solo basta con saber qué medicamento quiere el paciente, verificamos existencia y que no esté vencido.
        return verificarExistencia();
    }

    private boolean validarPrescripcion() {
        boolean valida = false;
        if (receta != null && receta.esValida(LocalDate.now())) {
            valida = verificarExistencia();
        }
        return valida;
    }

    private boolean validarTarjeton() {
    	boolean valida = tarjeton != null && tarjeton.isActivo() && tarjeton.estaVigente();

    	if (valida) {
    		for (int i = 0; i < detalles.size() && valida; i++) {
    			DetalleVenta dv = detalles.get(i);
    			boolean autorizado = false;
    			for (DetalleTarjeton dt : tarjeton.getMedicamentos()) {
    				if (dt.getMedicamento().getNombreComun().equalsIgnoreCase(dv.getMedicamento().getNombreComun())) {                      
    					if (!dt.getMedicamento().getPresentacion().equalsIgnoreCase(dv.getMedicamento().getPresentacion())) {
    						valida = false;
    					} else {
    						autorizado = true;                         
    						if (!dt.puedeComprarEsteMes()|| dv.getCantidad() > dt.getCantidadCorrespondiente()) {
    							valida = false;
    						}
    					}
    				}
    			}
                if (!autorizado) {
                    valida = false;
                }
            }
            if (valida) {
                valida = verificarExistencia();
            }
        }
        return valida;
    }

    // Verifica que haya existencia suficiente para todos los detalles. 
    public boolean verificarExistencia() {
        boolean existe = true;
        for (int i = 0; i < detalles.size() && existe; i++) {
            DetalleVenta d = detalles.get(i);
            if (!d.getMedicamento().hayExistencia(d.getCantidad()) || d.getMedicamento().estaVencido()) {
                existe = false;
            }
        }
        return existe;
    }

    @Override
    public String toString() {
        return "VentaMedicamento{" + "tipoVenta=" + tipoVenta + ", paciente=" + (paciente != null ? paciente.getNombre() : "N/A") +
                ", fecha=" + fecha +  ", montoTotal=" + montoTotal + ", detalles=" + detalles.size() + '}';
    }
    
    
}
