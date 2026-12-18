package modelo;

import enums.TipoVenta;

import util.Validaciones;

public class VentaAlmohadilla extends Venta {
    private NucleoFamiliar nucleoFamiliar;
    private int cantidadMujeres;
    private double precioUnitario;

    public VentaAlmohadilla(NucleoFamiliar nucleoFamiliar, double precioUnitario) {
        super();
        setNucleoFamiliar(nucleoFamiliar);
        setPrecioUnitario(precioUnitario);
    }

    public NucleoFamiliar getNucleoFamiliar() {
    	return nucleoFamiliar;
    }
    public void setNucleoFamiliar(NucleoFamiliar nucleoFamiliar) {
    	if (nucleoFamiliar == null) {
    		throw new IllegalArgumentException("El núcleo familiar de la venta no puede ser nulo");
    	}
        this.nucleoFamiliar = nucleoFamiliar;
        this.cantidadMujeres = nucleoFamiliar.cantidadMujeresBeneficiadas();
    }

    public int getCantidadMujeres() {
    	return cantidadMujeres;
    }

    public double getPrecioUnitario() {
    	return precioUnitario;
    }
    public void setPrecioUnitario(double precioUnitario) {
    	this.precioUnitario = Validaciones.decimalPositivo(String.valueOf(precioUnitario), "El precio unitario de la almohadilla");
    }

    @Override
    public double calcularMonto() {
        this.montoTotal = precioUnitario * cantidadMujeres;
        return montoTotal;
    }

    @Override
    public boolean validarVenta() {
        return cantidadMujeres > 0;
    }

    @Override
    public TipoVenta getTipoVenta() {
        return TipoVenta.ALMOHADILLAS;
    }

    @Override
    public String toString() {
        return "VentaAlmohadilla{" + "nucleo=" + (nucleoFamiliar != null ? nucleoFamiliar.getIdentificador() : "N/A") +
                ", cantidadMujeres=" + cantidadMujeres + ", montoTotal=" + montoTotal + '}';
    }
}
