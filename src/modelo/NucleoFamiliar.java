package modelo;

import java.util.ArrayList;

import util.Validaciones;

public class NucleoFamiliar {
    private String direccionVivienda;
    private String identificador;
    private ArrayList<Mujer> mujeres;
    private JefeNucleo jefeNucleo;

    public NucleoFamiliar(String direccionVivienda, String identificador, JefeNucleo jefeNucleo) {
    	setDireccionVivienda(direccionVivienda);
    	setIdentificador(identificador);
    	setJefeNucleo(jefeNucleo);
        mujeres = new ArrayList<Mujer>();
    }

    public String getDireccionVivienda() {
    	return direccionVivienda;
    }
    public void setDireccionVivienda(String d) {
    	this.direccionVivienda = Validaciones.direccion(d, "La dirección de la vivienda");
    }

    public String getIdentificador() {
    	return identificador;
    }
    public void setIdentificador(String identificador) {
    	this.identificador = Validaciones.codigo(identificador, "NUC", "El identificador del núcleo");
    }

    public ArrayList<Mujer> getMujeres() {
    	return mujeres;
    }

    public JefeNucleo getJefeNucleo() {
    	return jefeNucleo;
    }
    public void setJefeNucleo(JefeNucleo jefeNucleo) {
    	if (jefeNucleo == null) {
    		throw new IllegalArgumentException("El jefe de núcleo no puede ser nulo");
    	}
    	this.jefeNucleo = jefeNucleo;
    }

    public void agregarMujer(Mujer m) {
        if (m == null) {
            throw new IllegalArgumentException("La mujer no puede ser nula");
        }
        if (!m.esBeneficiaria()) {
            throw new IllegalArgumentException("Edad incorrecta: la mujer beneficiaria debe tener entre 12 y 50 años.");
        }
        mujeres.add(m);
    }

    // Cantidad de mujeres beneficiarias (12–50 años). 
    public int cantidadMujeresBeneficiadas() {
        int cont = 0;
        for (Mujer m : mujeres) {
            if (m.esBeneficiaria()) {
                cont++;
            }
        }
        return cont;
    }

    @Override
    public String toString() {
        return "NucleoFamiliar{" +  "identificador='" + identificador + '\'' +  ", mujeresBeneficiarias=" + cantidadMujeresBeneficiadas() +
                ", jefe=" + (jefeNucleo != null ? jefeNucleo.getNombre() : "N/A") + '}';
    }
}
