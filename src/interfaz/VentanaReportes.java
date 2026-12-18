package interfaz;

import enums.TipoVenta;
import gestor.Farmacia;
import modelo.Medicamento;
import modelo.NucleoFamiliar;
import modelo.Paciente;
import modelo.PacienteControlado;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.YearMonth;
import java.util.ArrayList;

@SuppressWarnings("serial")
public class VentanaReportes extends JFrame {
    private Farmacia farmacia;

    private DefaultTableModel modelMedicamentos;
    private DefaultTableModel modelVentas;
    private DefaultTableModel modelPacientes;
    private DefaultTableModel modelNucleos;

    private JComboBox<String> cbFiltroPacientes;
    private JLabel lblPeriodoVentas;
    private JTabbedPane tabbedPane;
    private int reporteInicial;

    public VentanaReportes(Farmacia farmacia) {
        this(farmacia, 0);
    }

    public VentanaReportes(Farmacia farmacia, int reporteInicial) {
        setFarmacia(farmacia);
        setReporteInicial(reporteInicial);
        initComponents();
        EstiloInterfaz.aplicar(this, 15);
        actualizarReportes();
    }

    public void setFarmacia(Farmacia farmacia) {
        this.farmacia = farmacia;
    }

    public void setReporteInicial(int reporteInicial) {
        this.reporteInicial = reporteInicial;
    }

    private void initComponents() {
        setTitle("Reportes - " + farmacia.getNombre());
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1400, 820);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(5, 5));

        tabbedPane = new JTabbedPane();
        tabbedPane.addTab("R1. Medicamentos con menor existencia", crearPanelMedicamentos());
        tabbedPane.addTab("R2. Ventas del mes por tipo", crearPanelVentas());
        tabbedPane.addTab("R3. Pacientes controlados", crearPanelPacientes());
        tabbedPane.addTab("R4. Núcleos familiares", crearPanelNucleos());
        add(tabbedPane, BorderLayout.CENTER);
        seleccionarReporteInicial();

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnActualizar = new JButton("Actualizar reportes");
        JButton btnCerrar = new JButton("Cerrar");
        panelBotones.add(btnActualizar);
        panelBotones.add(btnCerrar);
        add(panelBotones, BorderLayout.SOUTH);

        btnActualizar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evt) {
                actualizarReportes();
            }
        });

        btnCerrar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evt) {
                dispose();
            }
        });
    }

    private JPanel crearPanelMedicamentos() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.add(new JLabel("Medicamentos con la menor cantidad en existencia:", SwingConstants.LEFT), BorderLayout.NORTH);

        modelMedicamentos = new DefaultTableModel(new String[]{
                "Nombre común", "Presentación", "Tipo", "Existencia", "Vencimiento"
        }, 0);
        JTable tabla = configurarTabla(modelMedicamentos);
        panel.add(new JScrollPane(tabla), BorderLayout.CENTER);
        return panel;
    }

    private JPanel crearPanelVentas() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        lblPeriodoVentas = new JLabel("Ventas del mes:", SwingConstants.LEFT);
        panel.add(lblPeriodoVentas, BorderLayout.NORTH);

        modelVentas = new DefaultTableModel(new String[]{
                "Tipo de venta", "Cantidad", "Monto recaudado"
        }, 0);
        JTable tabla = configurarTabla(modelVentas);
        panel.add(new JScrollPane(tabla), BorderLayout.CENTER);
        return panel;
    }

    private JPanel crearPanelPacientes() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        JPanel filtros = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filtros.add(new JLabel("Mostrar:"));
        cbFiltroPacientes = new JComboBox<String>(new String[]{
                "Todos", "Con tarjetón activo", "Sin tarjetón activo"
        });
        filtros.add(cbFiltroPacientes);
        panel.add(filtros, BorderLayout.NORTH);

        modelPacientes = new DefaultTableModel(new String[]{
                "Nombre", "Carné", "Patología", "Tarjetones activos", "Tarjetones inactivos", "Estado"
        }, 0);
        JTable tabla = configurarTabla(modelPacientes);
        panel.add(new JScrollPane(tabla), BorderLayout.CENTER);

        cbFiltroPacientes.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evt) {
                actualizarPacientes();
            }
        });
        return panel;
    }

    private JPanel crearPanelNucleos() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.add(new JLabel("Núcleos con mujeres beneficiarias:", SwingConstants.LEFT), BorderLayout.NORTH);

        modelNucleos = new DefaultTableModel(new String[]{
                "Identificador", "Dirección", "Jefe de núcleo", "Mujeres beneficiarias", "¿Recibió almohadillas este mes?"
        }, 0);
        JTable tabla = configurarTabla(modelNucleos);
        panel.add(new JScrollPane(tabla), BorderLayout.CENTER);
        return panel;
    }

    private JTable configurarTabla(DefaultTableModel model) {
        JTable tabla = new JTable(model);
        tabla.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        return EstiloInterfaz.configurarTabla(tabla);
    }

    private void seleccionarReporteInicial() {
        int indice = reporteInicial;
        if (indice < 0) {
            indice = 0;
        }
        if (indice >= tabbedPane.getTabCount()) {
            indice = 0;
        }
        tabbedPane.setSelectedIndex(indice);
    }

    private void actualizarReportes() {
        actualizarMedicamentos();
        actualizarVentas();
        actualizarPacientes();
        actualizarNucleos();
    }

    private void actualizarMedicamentos() {
        modelMedicamentos.setRowCount(0);
        for (Medicamento m : farmacia.medicamentosMenorExistencia()) {
            modelMedicamentos.addRow(new Object[]{
                    m.getNombreComun(),
                    m.getPresentacion(),
                    m.getTipoMedicamento(),
                    m.getCantidadExistencia(),
                    m.getFechaVencimiento()
            });
        }
    }

    private void actualizarVentas() {
        modelVentas.setRowCount(0);
        for (TipoVenta tipo : TipoVenta.values()) {
            modelVentas.addRow(new Object[]{
                    textoVenta(tipo),
                    farmacia.cantidadVentasDelMesPorTipo(tipo),
                    dinero(farmacia.montoTotalVentasDelMesPorTipo(tipo))
            });
        }
        modelVentas.addRow(new Object[]{
                "TOTAL",
                farmacia.ventasDelMes().size(),
                dinero(farmacia.montoTotalVentasDelMes())
        });
        lblPeriodoVentas.setText("Ventas del mes " + YearMonth.now() + ":");
    }

    private void actualizarPacientes() {
        modelPacientes.setRowCount(0);
        String filtro = (String) cbFiltroPacientes.getSelectedItem();
        ArrayList<PacienteControlado> lista;

        if ("Con tarjetón activo".equals(filtro)) {
            lista = farmacia.pacientesConTarjetonActivo();
        } else if ("Sin tarjetón activo".equals(filtro)) {
            lista = farmacia.pacientesConTarjetonInactivo();
        } else {
            lista = new ArrayList<PacienteControlado>();
            for (Paciente p : farmacia.getPacientes()) {
                if (p instanceof PacienteControlado) {
                    lista.add((PacienteControlado) p);
                }
            }
        }

        for (PacienteControlado pc : lista) {
            modelPacientes.addRow(new Object[]{
                    pc.getNombre(),
                    pc.getCarnetIdentidad(),
                    pc.getPatologia(),
                    pc.cantidadTarjetonesActivos(),
                    pc.cantidadTarjetonesInactivos(),
                    pc.tarjetonActivo() ? "Activo" : "Inactivo"
            });
        }
    }

    private void actualizarNucleos() {
        modelNucleos.setRowCount(0);
        for (NucleoFamiliar n : farmacia.nucleosConMujeresBeneficiarias()) {
            modelNucleos.addRow(new Object[]{
                    n.getIdentificador(),
                    n.getDireccionVivienda(),
                    n.getJefeNucleo() != null ? n.getJefeNucleo().getNombre() : "N/A",
                    n.cantidadMujeresBeneficiadas(),
                    farmacia.nucleoRecibioAlmohadillasEsteMes(n) ? "SÍ" : "NO"
            });
        }
    }

    private String textoVenta(TipoVenta tipo) {
        String texto;
        if (tipo == TipoVenta.LIBERADA) {
            texto = "Venta liberada";
        } else if (tipo == TipoVenta.PRESCRIPCION) {
            texto = "Con prescripción";
        } else if (tipo == TipoVenta.TARJETON) {
            texto = "Por tarjetón";
        } else if (tipo == TipoVenta.ALMOHADILLAS) {
            texto = "Almohadillas";
        } else {
            texto = tipo.toString();
        }
        return texto;
    }

    private String dinero(double monto) {
        return String.format("$ %.2f", monto);
    }
}
