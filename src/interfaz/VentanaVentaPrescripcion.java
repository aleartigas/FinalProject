package interfaz;

import enums.TipoMedicamento;
import gestor.Farmacia;
import modelo.DetalleReceta;
import modelo.Medico;
import modelo.Medicamento;
import modelo.Paciente;
import modelo.Receta;
import modelo.VentaMedicamento;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.util.ArrayList;

import util.Validaciones;

@SuppressWarnings("serial")
public class VentanaVentaPrescripcion extends JFrame {
    private Farmacia farmacia;

    private JComboBox<Paciente> cbPacientes;
    private JComboBox<Medico> cbMedicos;
    private JComboBox<Medicamento> cbMedicamentos;
    private JTextField txtMedicoNombre;
    private JTextField txtMedicoId;
    private JTextField txtFechaExpedicion;
    private JTextField txtCantidad;

    private JTable tablaDetalles;
    private DefaultTableModel modelDetalles;
    private ArrayList<Medicamento> medicamentos;
    private ArrayList<Integer> cantidades;

    public VentanaVentaPrescripcion(Farmacia farmacia) {
        setFarmacia(farmacia);
        medicamentos = new ArrayList<Medicamento>();
        cantidades = new ArrayList<Integer>();
        initComponents();
        EstiloInterfaz.aplicar(this, 15);
    }

    public void setFarmacia(Farmacia farmacia) {
        this.farmacia = farmacia;
    }

    private void initComponents() {
        setTitle("Venta con Prescripción");
        setSize(1300, 820);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(6, 6));

        JPanel formulario = new JPanel(new GridLayout(10, 2, 6, 6));

        formulario.add(new JLabel("Paciente:"));
        cbPacientes = new JComboBox<Paciente>();
        cbPacientes.setRenderer(new RendererNombre());
        cargarPacientes();
        formulario.add(cbPacientes);

        formulario.add(new JLabel("Paciente manual:"));
        JButton btnPacienteManual = new JButton("Ingresar paciente manualmente");
        formulario.add(btnPacienteManual);

        formulario.add(new JLabel("Médico registrado:"));
        cbMedicos = new JComboBox<Medico>();
        cbMedicos.setRenderer(new RendererNombre());
        cargarMedicos();
        formulario.add(cbMedicos);

        formulario.add(new JLabel("Médico manual:"));
        JButton btnMedicoManual = new JButton("Ingresar médico manualmente");
        formulario.add(btnMedicoManual);

        formulario.add(new JLabel("Nombre del médico:"));
        txtMedicoNombre = new JTextField();
        formulario.add(txtMedicoNombre);

        formulario.add(new JLabel("Identificación del médico:"));
        txtMedicoId = new JTextField();
        formulario.add(txtMedicoId);

        formulario.add(new JLabel("Fecha de expedición (aaaa-mm-dd):"));
        txtFechaExpedicion = new JTextField(LocalDate.now().minusDays(5).toString());
        formulario.add(txtFechaExpedicion);

        formulario.add(new JLabel("Medicamento prescrito:"));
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

        add(formulario, BorderLayout.NORTH);

        JPanel centro = new JPanel(new BorderLayout(6, 6));
        JPanel botonesDetalle = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnAgregar = new JButton("Agregar medicamento");
        JButton btnQuitar = new JButton("Quitar seleccionado");
        botonesDetalle.add(btnAgregar);
        botonesDetalle.add(btnQuitar);
        centro.add(botonesDetalle, BorderLayout.NORTH);

        modelDetalles = new DefaultTableModel(new String[]{
                "Medicamento", "Cantidad"
        }, 0);
        tablaDetalles = EstiloInterfaz.configurarTabla(new JTable(modelDetalles));
        centro.add(new JScrollPane(tablaDetalles), BorderLayout.CENTER);
        add(centro, BorderLayout.CENTER);

        JPanel sur = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnVender = new JButton("Vender");
        JButton btnCancelar = new JButton("Cancelar");
        sur.add(btnVender);
        sur.add(btnCancelar);
        add(sur, BorderLayout.SOUTH);

        cbMedicos.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evt) {
                Medico medico = (Medico) cbMedicos.getSelectedItem();
                if (medico != null) {
                    txtMedicoNombre.setText(medico.getNombre());
                    txtMedicoId.setText(medico.getIdentificacion());
                }
            }
        });

        btnPacienteManual.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evt) {
                VentanaManual dialogo = new VentanaManual(VentanaVentaPrescripcion.this, farmacia, VentanaManual.Modo.PACIENTE);
                dialogo.setVisible(true);
                if (dialogo.getResultado() instanceof Paciente) {
                    cargarPacientes();
                    cbPacientes.setSelectedItem(dialogo.getResultado());
                }
            }
        });

        btnMedicoManual.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evt) {
                VentanaManual dialogo = new VentanaManual(
                        VentanaVentaPrescripcion.this, farmacia,
                        VentanaManual.Modo.MEDICO);
                dialogo.setVisible(true);
                if (dialogo.getResultado() instanceof Medico) {
                    cargarMedicos();
                    cbMedicos.setSelectedItem(dialogo.getResultado());
                }
            }
        });

        btnMedicamentoManual.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evt) {
                VentanaManual dialogo = new VentanaManual(VentanaVentaPrescripcion.this, farmacia,
                        VentanaManual.Modo.MEDICAMENTO, TipoMedicamento.CON_PRESCRIPCION);
                dialogo.setVisible(true);
                if (dialogo.getResultado() instanceof Medicamento) {
                    cargarMedicamentos();
                    cbMedicamentos.setSelectedItem(dialogo.getResultado());
                }
            }
        });

        btnAgregar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evt) {
                try {
                    agregarMedicamento();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(VentanaVentaPrescripcion.this,
                            ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        btnQuitar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evt) {
                try {
                    quitarMedicamento();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(VentanaVentaPrescripcion.this,
                            ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        btnVender.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evt) {
                try {
                    vender();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(VentanaVentaPrescripcion.this,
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

    private void cargarPacientes() {
        Paciente seleccionado = (Paciente) cbPacientes.getSelectedItem();
        cbPacientes.removeAllItems();
        for (Paciente p : farmacia.getPacientes()) {
            cbPacientes.addItem(p);
        }
        if (seleccionado != null) {
            cbPacientes.setSelectedItem(seleccionado);
        }
    }

    private void cargarMedicos() {
        Medico seleccionado = (Medico) cbMedicos.getSelectedItem();
        cbMedicos.removeAllItems();
        for (Medico m : farmacia.generarListadoMedicos()) {
            cbMedicos.addItem(m);
        }
        if (seleccionado != null) {
            cbMedicos.setSelectedItem(seleccionado);
        }
    }

    private void cargarMedicamentos() {
        Medicamento seleccionado = (Medicamento) cbMedicamentos.getSelectedItem();
        cbMedicamentos.removeAllItems();
        for (Medicamento m : farmacia.getInventario()) {
            if (m.getTipoMedicamento() == TipoMedicamento.CON_PRESCRIPCION) {
                cbMedicamentos.addItem(m);
            }
        }
        if (seleccionado != null) {
            cbMedicamentos.setSelectedItem(seleccionado);
        }
    }

    private void agregarMedicamento() throws Exception {
        Medicamento med = (Medicamento) cbMedicamentos.getSelectedItem();
        if (med == null) {
            throw new Exception("No hay medicamentos con prescripción registrados");
        }
        int cantidad = Validaciones.enteroPositivo(txtCantidad.getText(), "La cantidad");
        for (Medicamento existente : medicamentos) {
            if (existente.equals(med)) {
                throw new Exception("Ese medicamento ya está en la receta");
            }
        }

        medicamentos.add(med);
        cantidades.add(cantidad);
        modelDetalles.addRow(new Object[]{
                med.getNombreComun() + " (" + med.getPresentacion() + ")", cantidad
        });
        txtCantidad.setText("");
    }

    private void quitarMedicamento() throws Exception {
        int fila = tablaDetalles.getSelectedRow();
        if (fila < 0) {
            throw new Exception("Seleccione un medicamento de la lista");
        }
        modelDetalles.removeRow(fila);
        medicamentos.remove(fila);
        cantidades.remove(fila);
    }

    private void vender() throws Exception {
        if (medicamentos.isEmpty()) {
            throw new Exception("Debe agregar al menos un medicamento a la receta");
        }

        Paciente paciente = (Paciente) cbPacientes.getSelectedItem();
        if (paciente == null) {
            throw new Exception("Debe seleccionar o ingresar un paciente");
        }

        String nombreMedico = Validaciones.nombre( txtMedicoNombre.getText(), "El nombre del médico");
        String idMedico = Validaciones.codigo(txtMedicoId.getText(), "MED", "La identificación del médico");

        LocalDate fechaExpedicion = Validaciones.fecha(txtFechaExpedicion.getText(), "La fecha de expedición");
        Medico medico = new Medico(nombreMedico, idMedico);
        Receta receta = new Receta(LocalDate.now(), fechaExpedicion, medico);

        for (int i = 0; i < medicamentos.size(); i++) {
            receta.agregarMedicamento(new DetalleReceta(medicamentos.get(i), cantidades.get(i)));
        }

        VentaMedicamento venta = farmacia.realizarVentaPrescripcion(receta, paciente);
        JOptionPane.showMessageDialog(this, "Venta con prescripción realizada.\nTotal a pagar: $"
                        + String.format("%.2f", venta.getMontoTotal()), "Venta realizada", JOptionPane.INFORMATION_MESSAGE);
        dispose();
    }
}
