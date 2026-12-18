package interfaz;

import gestor.Farmacia;
import modelo.DetalleTarjeton;
import modelo.DetalleVenta;
import modelo.Paciente;
import modelo.PacienteControlado;
import modelo.Tarjeton;
import modelo.VentaMedicamento;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;

import util.Validaciones;

@SuppressWarnings("serial")
public class VentanaVentaTarjeton extends JFrame {
    private Farmacia farmacia;

    private JComboBox<PacienteControlado> cbPacientes;
    private JComboBox<Tarjeton> cbTarjetones;
    private JComboBox<DetalleTarjeton> cbMedicamentos;
    private JTextField txtCantidad;
    private JLabel lblEstadoTarjeton;

    private JTable tablaDetalles;
    private DefaultTableModel modelDetalles;
    private ArrayList<DetalleTarjeton> autorizados;
    private ArrayList<Integer> cantidades;
    private boolean cargandoCombos;

    public VentanaVentaTarjeton(Farmacia farmacia) {
        setFarmacia(farmacia);
        autorizados = new ArrayList<DetalleTarjeton>();
        cantidades = new ArrayList<Integer>();
        cargandoCombos = false;
        initComponents();
        EstiloInterfaz.aplicar(this, 15);
        cargarTarjetones();
    }

    public void setFarmacia(Farmacia farmacia) {
        this.farmacia = farmacia;
    }

    private void initComponents() {
        setTitle("Venta por Tarjetón");
        setSize(1300, 820);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(6, 6));

        JPanel formulario = new JPanel(new GridLayout(7, 2, 6, 6));

        formulario.add(new JLabel("Paciente controlado:"));
        cbPacientes = new JComboBox<PacienteControlado>();
        cbPacientes.setRenderer(new RendererNombre());
        cargarPacientes();
        formulario.add(cbPacientes);

        formulario.add(new JLabel("Paciente manual:"));
        JButton btnPacienteManual = new JButton("Ingresar paciente manualmente");
        formulario.add(btnPacienteManual);

        formulario.add(new JLabel("Tarjetón:"));
        cbTarjetones = new JComboBox<Tarjeton>();
        cbTarjetones.setRenderer(new RendererNombre());
        formulario.add(cbTarjetones);

        formulario.add(new JLabel("Tarjetón manual:"));
        JButton btnTarjetonManual = new JButton("Ingresar tarjetón manualmente");
        formulario.add(btnTarjetonManual);

        lblEstadoTarjeton = new JLabel("Tarjetón: N/A");
        formulario.add(lblEstadoTarjeton);
        formulario.add(new JLabel());

        formulario.add(new JLabel("Medicamento autorizado:"));
        cbMedicamentos = new JComboBox<DetalleTarjeton>();
        cbMedicamentos.setRenderer(new RendererNombre());
        formulario.add(cbMedicamentos);

        formulario.add(new JLabel("Cantidad a despachar:"));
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

        cbPacientes.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evt) {
                if (!cargandoCombos) {
                    cargarTarjetones();
                }
            }
        });

        cbTarjetones.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evt) {
                if (!cargandoCombos) {
                    cargarMedicamentos();
                }
            }
        });

        btnPacienteManual.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evt) {
                VentanaManual dialogo = new VentanaManual(VentanaVentaTarjeton.this, farmacia, VentanaManual.Modo.PACIENTE_CONTROLADO);
                dialogo.setVisible(true);
                if (dialogo.getResultado() instanceof PacienteControlado) {
                    cargarPacientes();
                    cbPacientes.setSelectedItem(dialogo.getResultado());
                    cargarTarjetones();
                }
            }
        });

        btnTarjetonManual.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evt) {
                VentanaManual dialogo = new VentanaManual(VentanaVentaTarjeton.this, farmacia, VentanaManual.Modo.TARJETON);
                dialogo.setVisible(true);
                if (dialogo.getResultado() instanceof Tarjeton) {
                    Tarjeton creado = (Tarjeton) dialogo.getResultado();
                    cargarPacientes();
                    cbPacientes.setSelectedItem(creado.getPaciente());
                    cargarTarjetones();
                    cbTarjetones.setSelectedItem(creado);
                }
            }
        });

        btnAgregar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evt) {
                try {
                    agregarMedicamento();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(VentanaVentaTarjeton.this,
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
                    JOptionPane.showMessageDialog(VentanaVentaTarjeton.this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        btnVender.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evt) {
                try {
                    vender();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(VentanaVentaTarjeton.this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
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
        cargandoCombos = true;
        PacienteControlado seleccionado = (PacienteControlado) cbPacientes.getSelectedItem();
        cbPacientes.removeAllItems();
        for (Paciente p : farmacia.getPacientes()) {
            if (p instanceof PacienteControlado) {
                cbPacientes.addItem((PacienteControlado) p);
            }
        }
        if (seleccionado != null) {
            cbPacientes.setSelectedItem(seleccionado);
        }
        cargandoCombos = false;
    }

    private void cargarTarjetones() {
        cargandoCombos = true;
        cbTarjetones.removeAllItems();
        cbMedicamentos.removeAllItems();

        PacienteControlado paciente = (PacienteControlado) cbPacientes.getSelectedItem();
        if (paciente != null) {
            for (Tarjeton t : paciente.getTarjetones()) {
                cbTarjetones.addItem(t);
            }
        }
        cargandoCombos = false;
        actualizarEstado();
        cargarMedicamentos();
        limpiarDetalles();
    }

    private void cargarMedicamentos() {
        cargandoCombos = true;
        cbMedicamentos.removeAllItems();

        Tarjeton tarjeton = (Tarjeton) cbTarjetones.getSelectedItem();
        if (tarjeton != null) {
            for (DetalleTarjeton d : tarjeton.getMedicamentos()) {
                cbMedicamentos.addItem(d);
            }
        }
        cargandoCombos = false;
        actualizarEstado();
        limpiarDetalles();
    }

    private void actualizarEstado() {
        Tarjeton tarjeton = (Tarjeton) cbTarjetones.getSelectedItem();
        if (tarjeton == null) {
            lblEstadoTarjeton.setText("Tarjetón: N/A");
        } else {
            lblEstadoTarjeton.setText("Tarjetón: " + (tarjeton.estaVigente() ? "VIGENTE" : "NO VIGENTE"));
        }
    }

    private void limpiarDetalles() {
        autorizados.clear();
        cantidades.clear();
        if (modelDetalles != null) {
            modelDetalles.setRowCount(0);
        }
    }

    private void agregarMedicamento() throws Exception {
        DetalleTarjeton detalle = (DetalleTarjeton) cbMedicamentos.getSelectedItem();
        if (detalle == null) {
            throw new Exception("No hay medicamentos autorizados en este tarjetón");
        }

        int cantidad = Validaciones.enteroPositivo(txtCantidad.getText(), "La cantidad");
        if (cantidad > detalle.getCantidadCorrespondiente()) {
            throw new Exception("La cantidad no puede exceder la que le corresponde (" + detalle.getCantidadCorrespondiente() + ")");
        }
        if (!detalle.puedeComprarEsteMes()) {
            throw new Exception("Ese medicamento ya fue comprado este mes");
        }
        for (DetalleTarjeton existente : autorizados) {
            if (existente == detalle) {
                throw new Exception("Ese medicamento ya está en la venta");
            }
        }

        autorizados.add(detalle);
        cantidades.add(cantidad);
        modelDetalles.addRow(new Object[]{
                detalle.getMedicamento().getNombreComun() + " (" + detalle.getMedicamento().getPresentacion() + ")", cantidad
        });
        txtCantidad.setText("");
    }

    private void quitarMedicamento() throws Exception {
        int fila = tablaDetalles.getSelectedRow();
        if (fila < 0) {
            throw new Exception("Seleccione un medicamento de la lista");
        }
        modelDetalles.removeRow(fila);
        autorizados.remove(fila);
        cantidades.remove(fila);
    }

    private void vender() throws Exception {
        Tarjeton tarjeton = (Tarjeton) cbTarjetones.getSelectedItem();
        if (tarjeton == null) {
            throw new Exception("Debe seleccionar o ingresar un tarjetón");
        }
        if (autorizados.isEmpty()) {
            throw new Exception("Debe agregar al menos un medicamento autorizado");
        }

        ArrayList<DetalleVenta> detalles = new ArrayList<DetalleVenta>();
        for (int i = 0; i < autorizados.size(); i++) {
            detalles.add(new DetalleVenta(autorizados.get(i).getMedicamento(), cantidades.get(i)));
        }

        VentaMedicamento venta = farmacia.realizarVentaTarjeton(tarjeton, detalles);
        JOptionPane.showMessageDialog(this,"Venta por tarjetón realizada.\nTotal a pagar: $"
                        + String.format("%.2f", venta.getMontoTotal()), "Venta realizada", JOptionPane.INFORMATION_MESSAGE);
        dispose();
    }
}
