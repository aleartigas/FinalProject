package modelo;

import java.time.LocalDate;
import java.util.ArrayList;

import util.Validaciones;

public class Tarjeton {
	private String nombrePaciente;
	private String direccionPaciente;
	private LocalDate fechaExpedicion;
	private LocalDate fechaVencimiento;
	private ArrayList<DetalleTarjeton> medicamentos;
	private boolean activo;
	private PacienteControlado paciente;

	public Tarjeton(String nombrePaciente, String direccionPaciente, LocalDate fechaExpedicion, LocalDate fechaVencimiento,
			       PacienteControlado paciente) {
		setNombrePaciente(nombrePaciente);
		setDireccionPaciente(direccionPaciente);
		setFechaExpedicion(fechaExpedicion);
		setFechaVencimiento(fechaVencimiento);
		medicamentos = new ArrayList<DetalleTarjeton>();
		setActivo(true);
		setPaciente(paciente);
	}

	public String getNombrePaciente() {
		return nombrePaciente;
	}
	public void setNombrePaciente(String nombrePaciente) {
		this.nombrePaciente = Validaciones.nombre(nombrePaciente, "El nombre del paciente del tarjetón");
	}

	public String getDireccionPaciente() {
		return direccionPaciente;
	}
	public void setDireccionPaciente(String direccionPaciente) {
		this.direccionPaciente = Validaciones.direccion(direccionPaciente, "La dirección del paciente del tarjetón");
	}

	public LocalDate getFechaExpedicion() {
		return fechaExpedicion;
	}
	public void setFechaExpedicion(LocalDate fechaExpedicion) {
		if (fechaExpedicion == null) {
			throw new IllegalArgumentException("La fecha de expedición del tarjetón no puede estar vacía");
		}
		if (fechaVencimiento != null && fechaExpedicion.isAfter(fechaVencimiento)) {
			throw new IllegalArgumentException("La fecha de expedición no puede ser posterior al vencimiento");
		}
		this.fechaExpedicion = fechaExpedicion;
	}

	public LocalDate getFechaVencimiento() {
		return fechaVencimiento;
	}
	public void setFechaVencimiento(LocalDate fechaVencimiento) {
		if (fechaVencimiento == null) {
			throw new IllegalArgumentException("La fecha de vencimiento del tarjetón no puede estar vacía");
		}
		if (fechaExpedicion != null && fechaVencimiento.isBefore(fechaExpedicion)) {
			throw new IllegalArgumentException("La fecha de vencimiento no puede ser anterior a la expedición");
		}
		this.fechaVencimiento = fechaVencimiento;
	}

	public ArrayList<DetalleTarjeton> getMedicamentos() {
		return medicamentos;
	}

	public boolean isActivo() {
		return activo;
	}
	public void setActivo(boolean activo) {
		this.activo = activo;
	}

	public PacienteControlado getPaciente() {
		return paciente;
	}
	public void setPaciente(PacienteControlado paciente) {
		if (paciente == null) {
			throw new IllegalArgumentException("El paciente controlado del tarjetón no puede ser nulo");
		}
		this.paciente = paciente;
	}

    public void agregarMedicamento(DetalleTarjeton d) {
        if (d == null) {
            throw new IllegalArgumentException("El detalle no puede ser nulo");
        }
        if (medicamentos.size() >= 4) {
            throw new IllegalStateException("El tarjetón admite un máximo de 4 medicamentos");
        }
        if (verificarMedicamentoDuplicado(d.getMedicamento())) {
            throw new IllegalStateException(
                "El medicamento " + d.getMedicamento().getNombreComun() + " ya está en el tarjetón (no se admite otra presentación)");
        }
        medicamentos.add(d);
    }

    //Verifica si el medicamento ya está en el tarjetón (mismo nombre común).
    public boolean verificarMedicamentoDuplicado(Medicamento m) {
        boolean duplicado = false;
        for (int i = 0; i < medicamentos.size() && !duplicado; i++) {
            DetalleTarjeton d = medicamentos.get(i);
            if (d.getMedicamento().getNombreComun().equalsIgnoreCase(m.getNombreComun())) {
                duplicado = true;
            }
        }
        return duplicado;
    }

    public void desactivar() {
        this.activo = false;
    }

    public boolean estaVigente() {
        return activo && (fechaVencimiento == null || !fechaVencimiento.isBefore(LocalDate.now()));
    }

    //Devuelve true si algún medicamento lleva 3 meses sin comprarse.
    public boolean debeDesactivarse() {
        boolean desactivar = false;
        for (int i = 0; i < medicamentos.size() && !desactivar; i++) {
            DetalleTarjeton d = medicamentos.get(i);
            if (d.mesesSinComprar(fechaExpedicion) >= 3) {
                desactivar = true;
            }
        }
        return desactivar;
    }

    @Override
    public String toString() {
        return "Tarjeton{" + "paciente='" + nombrePaciente + '\'' + ", activo=" + activo + ", medicamentos=" + medicamentos.size() + '}';
    }
}
