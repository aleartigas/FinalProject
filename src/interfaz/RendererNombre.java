package interfaz;

import java.awt.Component;

import javax.swing.DefaultListCellRenderer;
import javax.swing.JList;

import modelo.DetalleTarjeton;
import modelo.Medico;
import modelo.Medicamento;
import modelo.NucleoFamiliar;
import modelo.Paciente;
import modelo.Receta;
import modelo.Tarjeton;
import modelo.Venta;

import enums.TipoVenta;

@SuppressWarnings("serial")
public class RendererNombre extends DefaultListCellRenderer {
    @Override
    public Component getListCellRendererComponent(JList<?> lista, Object valor, int indice, boolean seleccionado, boolean conFoco) {
        String texto = "";
        if (valor instanceof Paciente) {
            Paciente paciente = (Paciente) valor;
            texto = paciente.getNombre() + " - Carné: " + paciente.getCarnetIdentidad();
        } else if (valor instanceof Medico) {
            Medico medico = (Medico) valor;
            texto = medico.getNombre() + " - ID: " + medico.getIdentificacion();
        } else if (valor instanceof NucleoFamiliar) {
            NucleoFamiliar nucleo = (NucleoFamiliar) valor;
            texto = nucleo.getIdentificador();
            if (nucleo.getJefeNucleo() != null) {
                texto = texto + " - Jefe: " + nucleo.getJefeNucleo().getNombre() + " - Carné: " + nucleo.getJefeNucleo().getCarnetIdentidad();
            }
        } else if (valor instanceof Tarjeton) {
            Tarjeton tarjeton = (Tarjeton) valor;
            texto = tarjeton.getNombrePaciente() + " - Expedición: " + tarjeton.getFechaExpedicion()
                    + " - " + (tarjeton.isActivo() ? "activo" : "inactivo");
        } else if (valor instanceof DetalleTarjeton) {
            texto = ((DetalleTarjeton) valor).getMedicamento().getNombreComun();
        } else if (valor instanceof Medicamento) {
            texto = ((Medicamento) valor).getNombreComun();
        } else if (valor instanceof Venta) {
            Venta venta = (Venta) valor;
            texto = "Venta " + textoVenta(venta.getTipoVenta()) + " - "
                    + venta.getFecha() + " - $ " + String.format("%.2f", venta.getMontoTotal());
        } else if (valor instanceof Receta) {
            Receta receta = (Receta) valor;
            Medico medico = receta.getMedico();
            texto = "Receta - Médico: " + (medico != null ? medico.getNombre() : "N/A")
                    + " - Exp: " + receta.getFechaExpedicionReceta()
                    + " - Compra: " + receta.getFechaCompra();
        } else if (valor != null) {
            texto = valor.toString();
        }
        super.getListCellRendererComponent(lista, texto, indice, seleccionado, conFoco);
        return this;
    }

    private String textoVenta(TipoVenta tipo) {
        if (tipo == TipoVenta.LIBERADA) {
            return "liberada";
        } else if (tipo == TipoVenta.PRESCRIPCION) {
            return "con prescripción";
        } else if (tipo == TipoVenta.TARJETON) {
            return "por tarjetón";
        } else if (tipo == TipoVenta.ALMOHADILLAS) {
            return "de almohadillas";
        }
        return tipo.toString();
    }
}
