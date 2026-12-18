package modelo;

import java.util.ArrayList;

import util.Validaciones;

public class PacienteControlado extends Paciente {
	private String patologia;
    private ArrayList<Tarjeton> tarjetones;

    public PacienteControlado(String nombre, String carnetIdentidad, String direccion,String patologia) {
        super(nombre, carnetIdentidad, direccion);
        setPatologia(patologia);
        tarjetones = new ArrayList<Tarjeton>();
    }

    public String getPatologia() {
        return patologia;
    }

    public void setPatologia(String patologia) {
        this.patologia = Validaciones.patologia(patologia);
    }

    public ArrayList<Tarjeton> getTarjetones() {
        return tarjetones;
    }

    public void agregarTarjeton(Tarjeton t) {
        if (t == null) {
            throw new IllegalArgumentException("El tarjetón no puede ser nulo");
        }
        tarjetones.add(t);
    }

    // Devuelve true si al menos un tarjetón está activo. 
    public boolean tarjetonActivo() {
        boolean activo = false;
        for (int i = 0; i < tarjetones.size() && !activo; i++) {
            Tarjeton t = tarjetones.get(i);
            if (t.isActivo()) {
                activo = true;
            }
        }
        return activo;
    }

    // Cantidad de tarjetones activos del paciente (para el reporte).
    public int cantidadTarjetonesActivos() {
        int cont = 0;
        for (Tarjeton t : tarjetones) {
            if (t.isActivo()) {
                cont++;
            }
        }
        return cont;
    }

    // Cantidad de tarjetones inactivos del paciente (para el reporte). 
    public int cantidadTarjetonesInactivos() {
        return tarjetones.size() - cantidadTarjetonesActivos();
    }

    //Desactiva los tarjetones cuyos medicamentos lleven 3 meses sin comprarse.Se invoca periódicamente o al momento de la venta.
    public void verificarInactividad() {
        for (Tarjeton t : tarjetones) {
            if (t.isActivo() && t.debeDesactivarse()) {
                t.desactivar();
            }
        }
    }

    @Override
    public String toString() {
        return "PacienteControlado{" + "nombre='" + getNombre() + '\'' + ", patologia='" + patologia + '\'' +
                ", tarjetones=" + tarjetones.size() + '}';
    }
    
}
