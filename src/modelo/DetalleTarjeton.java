package modelo;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;

import util.Validaciones;

public class DetalleTarjeton {
    private Medicamento medicamento;
    private int cantidadCorrespondiente;
    private ArrayList<CompraMensual> compras;

    public DetalleTarjeton(Medicamento medicamento, int cantidadCorrespondiente) {
        setMedicamento(medicamento);
        setCantidadCorrespondiente(cantidadCorrespondiente);
        compras = new ArrayList<CompraMensual>();
    }

    public Medicamento getMedicamento() {
    	return medicamento;
    }
    public void setMedicamento(Medicamento medicamento) {
    	if (medicamento == null) {
    		throw new IllegalArgumentException("El medicamento del tarjetón no puede ser nulo");
    	}
    	this.medicamento = medicamento;
    }

    public int getCantidadCorrespondiente() {
    	return cantidadCorrespondiente;
    }
    public void setCantidadCorrespondiente(int c) {
    	this.cantidadCorrespondiente = Validaciones.enteroPositivo(String.valueOf(c), "La cantidad correspondiente del tarjetón");
    }

    public ArrayList<CompraMensual> getCompras() {
    	return compras;
    }

    public void registrarCompra(CompraMensual c) {
        if (c == null) {
            throw new IllegalArgumentException("La compra no puede ser nula");
        }
        if (!puedeComprarEsteMes()) {
            throw new IllegalStateException("Ya se compró este medicamento este mes");
        }
        compras.add(c);
    }

    //Solo se puede comprar una vez al mes
    public boolean puedeComprarEsteMes() {
        YearMonth mesActual = YearMonth.now();
        boolean puede = true;
        for (int i = 0; i < compras.size() && puede; i++) {
            CompraMensual c = compras.get(i);
            if (YearMonth.from(c.getFecha()).equals(mesActual)) {
                puede = false;
            }
        }
        return puede;
    }

    //Meses transcurridos desde la última compra (o desde la fecha de referencia si nunca compró)
    public int mesesSinComprar() {
        return mesesSinComprar(null);
    }

    public int mesesSinComprar(LocalDate fechaReferencia) {
        LocalDate base = fechaReferencia == null ? LocalDate.now() : fechaReferencia;
        if (!compras.isEmpty()) {
            base = compras.get(compras.size() - 1).getFecha();
        }
        return (int) java.time.temporal.ChronoUnit.MONTHS.between(base, LocalDate.now());
    }

    // Quita la última compra registrada (al eliminar una venta).
    public void eliminarUltimaCompra() {
        if (!compras.isEmpty()) {
            compras.remove(compras.size() - 1);
        }
    }

    @Override
    public String toString() {
        return "DetalleTarjeton{" + "medicamento='" + medicamento.getNombreComun() + '\'' +
        		", cantidadCorrespondiente=" + cantidadCorrespondiente +", compras=" + compras.size() +'}';
    }
}
