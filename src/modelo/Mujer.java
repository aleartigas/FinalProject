package modelo;

/**
 * Rol de mujer beneficiaria dentro de un núcleo familiar.
 * Referencia al Paciente que conserva la farmacia, de modo que una misma
 * persona (mismo carné) puede ser beneficiaria y, a la vez, paciente controlada.
 */
public class Mujer {
    private Paciente paciente;
    private int edad;

    public Mujer(Paciente paciente, int edad) {
        setPaciente(paciente);
        setEdad(edad);
    }

    public Paciente getPaciente() {
        return paciente;
    }

    public void setPaciente(Paciente paciente) {
        if (paciente == null) {
            throw new IllegalArgumentException("La paciente beneficiaria no puede ser nula");
        }
        this.paciente = paciente;
    }

    public int getEdad() {
        return edad;
    }

    public void setEdad(int edad) {
        if (edad < 12 || edad > 50) {
            throw new IllegalArgumentException("Edad incorrecta: la mujer beneficiaria debe tener entre 12 y 50 años.");
        }
        this.edad = edad;
    }

    //Beneficiaria si tiene entre 12 y 50 años.
    public boolean esBeneficiaria() {
        return edad >= 12 && edad <= 50;
    }

    @Override
    public String toString() {
        return "Mujer{" + "nombre='" + paciente.getNombre() + '\'' +
                ", carnet='" + paciente.getCarnetIdentidad() + '\'' +
                ", edad=" + edad + ", beneficiaria=" + esBeneficiaria() + '}';
    }
}
