package interfaz;

import enums.TipoMedicamento;
import gestor.Farmacia;
import modelo.DetalleVenta;
import modelo.Medicamento;
import modelo.Paciente;

import javax.swing.*;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;

import util.Validaciones;

@SuppressWarnings("serial")
public class VentanaVentaLiberada extends JFrame {
    private Farmacia farmacia;

    private JComboBox<Medicamento> cbMedicamentos;
    private JTextField txtCantidad;
    private JLabel lblPaciente;
    private Paciente pacienteManual;

    public VentanaVentaLiberada(Farmacia farmacia) {
        setFarmacia(farmacia);
        initComponents();
        EstiloInterfaz.aplicar(this, 15);
    }

    public void setFarmacia(Farmacia farmacia) {
        this.farmacia = farmacia;
    }

    private void initComponents() {
        setTitle("Venta Liberada");
        setSize(1100, 650);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(6, 6));

        JPanel formulario = new JPanel(new GridLayout(5, 2, 6, 6));

        formulario.add(new JLabel("Medicamento:"));
        cbMedicamentos = new JComboBox<Medicamento>();
        cbMedicamentos.setRenderer(new RendererNombre());
        cargarMedicamentos();
        formulario.add(cbMedicamentos);

        formulario.add(new JLabel("Medicamento manual:"));
        JButton btnMedicamentoManual = new JButton("Ingresar medicamento manualmente");
        formulario.add(btnMedicamentoManual);

        formulario.add(new JLabel("Cantidad:"));
        txtCantidad = new JTextField();
        formulario.add(txtCantidad);

        formulario.add(new JLabel("Paciente (opcional):"));
        JButton btnPacienteManual = new JButton("Ingresar paciente manualmente");
        formulario.add(btnPacienteManual);

        lblPaciente = new JLabel("Paciente: N/A");
        formulario.add(lblPaciente);
        formulario.add(new JLabel());

        add(formulario, BorderLayout.CENTER);

        JPanel sur = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnVender = new JButton("Vender");
        JButton btnCancelar = new JButton("Cancelar");
        sur.add(btnVender);
        sur.add(btnCancelar);
        add(sur, BorderLayout.SOUTH);

        btnMedicamentoManual.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evt) {
                VentanaManual dialogo = new VentanaManual(VentanaVentaLiberada.this, farmacia, VentanaManual.Modo.MEDICAMENTO, 
                		                TipoMedicamento.VENTA_LIBRE);
                dialogo.setVisible(true);
                if (dialogo.getResultado() instanceof Medicamento) {
                    cargarMedicamentos();
                    cbMedicamentos.setSelectedItem(dialogo.getResultado());
                }
            }
        });

        btnPacienteManual.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evt) {
                VentanaManual dialogo = new VentanaManual(VentanaVentaLiberada.this, farmacia, VentanaManual.Modo.PACIENTE);
                dialogo.setVisible(true);
                if (dialogo.getResultado() instanceof Paciente) {
                    pacienteManual = (Paciente) dialogo.getResultado();
                    lblPaciente.setText("Paciente: " + pacienteManual.getNombre());
                }
            }
        });

        btnVender.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evt) {
                try {
                    realizarVenta();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(VentanaVentaLiberada.this,
                            ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        btnCancelar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evt) {
                dispose();
            }
        });
    }

    private void cargarMedicamentos() {
        Medicamento seleccionado = (Medicamento) cbMedicamentos.getSelectedItem();
        cbMedicamentos.removeAllItems();
        for (Medicamento m : farmacia.getInventario()) {
            if (m.getTipoMedicamento() == TipoMedicamento.VENTA_LIBRE) {
                cbMedicamentos.addItem(m);
            }
        }
        if (seleccionado != null) {
            cbMedicamentos.setSelectedItem(seleccionado);
        }
    }

    private void realizarVenta() throws Exception {
        Medicamento med = (Medicamento) cbMedicamentos.getSelectedItem();
        int cantidad = Validaciones.enteroPositivo(txtCantidad.getText(), "La cantidad");

        if (med == null) {
            throw new Exception("No hay medicamento seleccionado");
        }

        DetalleVenta detalle = new DetalleVenta(med, cantidad);
        ArrayList<DetalleVenta> lista = new ArrayList<DetalleVenta>();
        lista.add(detalle);

        double total = farmacia.realizarVentaLiberada(pacienteManual, lista).getMontoTotal();
        JOptionPane.showMessageDialog(this, "Venta exitosa. Total a pagar: $" + String.format("%.2f", total));
        dispose();
    }
}
