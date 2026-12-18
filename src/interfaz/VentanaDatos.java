package interfaz;

import enums.TipoVenta;
import gestor.Farmacia;
import modelo.CompraMensual;
import modelo.DetalleReceta;
import modelo.DetalleTarjeton;
import modelo.DetalleVenta;
import modelo.Medico;
import modelo.Medicamento;
import modelo.NucleoFamiliar;
import modelo.Paciente;
import modelo.PacienteControlado;
import modelo.Receta;
import modelo.Tarjeton;
import modelo.Venta;
import modelo.VentaAlmohadilla;
import modelo.VentaMedicamento;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.util.ArrayList;

@SuppressWarnings("serial")
public class VentanaDatos extends JFrame {
    private Farmacia farmacia;

    private DefaultTableModel modelMedicamentos;
    private DefaultTableModel modelPacientes;
    private DefaultTableModel modelNucleos;
    private DefaultTableModel modelTarjetones;
    private DefaultTableModel modelRecetas;
    private DefaultTableModel modelMedicos;
    private DefaultTableModel modelVentas;

    // Campos de búsqueda dentro de cada pestaña
    private JTextField txtBuscarMedicamento;
    private JTextField txtBuscarPaciente;
    private JTextField txtBuscarMedico;
    private JTextField txtBuscarReceta;
    private JTextField txtBuscarNucleo;

    // Filtros dentro de cada pestaña
    private JComboBox<String> cbFiltroTarjeton;
    private JComboBox<String> cbFiltroVenta;

    public VentanaDatos(Farmacia farmacia) {
        setFarmacia(farmacia);
        initComponents();
        EstiloInterfaz.aplicar(this, 15);
        actualizar();
    }

    public void setFarmacia(Farmacia farmacia) {
        this.farmacia = farmacia;
    }

    private void initComponents() {
        setTitle("Todos los datos - " + farmacia.getNombre());
        setSize(1400, 850);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(5, 5));

        modelMedicamentos = crearModelo(new String[]{
                "Nombre común", "Nombre científico", "Presentación", "Precio", "Tipo",
                "Fortaleza", "Temperatura", "Existencia", "Producción", "Vencimiento"
        });
        modelPacientes = crearModelo(new String[]{
                "Nombre", "Carné", "Dirección", "Tipo", "Patología", "Tarjetones"
        });
        modelNucleos = crearModelo(new String[]{
                "Identificador", "Dirección", "Jefe de núcleo", "Carné del jefe", "Mujeres", "Beneficiarias"
        });
        modelTarjetones = crearModelo(new String[]{
                "Paciente", "Activo", "Vigente", "Expedición", "Vencimiento", "Medicamentos"
        });
        modelRecetas = crearModelo(new String[]{
                "Médico", "Identificación", "Fecha expedición", "Fecha compra",
                "Medicamentos", "Importe"
        });
        modelMedicos = crearModelo(new String[]{"Nombre", "Identificación"});
        modelVentas = crearModelo(new String[]{
                "Fecha", "Tipo", "Cliente", "Detalles", "Monto"
        });

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Medicamentos", crearPestanaMedicamentos());
        tabs.addTab("Pacientes", crearPestanaPacientes());
        tabs.addTab("Núcleos familiares", crearPestanaNucleos());
        tabs.addTab("Tarjetones", crearPestanaTarjetones());
        tabs.addTab("Recetas", crearPestanaRecetas());
        tabs.addTab("Médicos", crearPestanaMedicos());
        tabs.addTab("Ventas", crearPestanaVentas());
        add(tabs, BorderLayout.CENTER);

        JPanel sur = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnActualizar = new JButton("Actualizar");
        JButton btnGestion = new JButton("Modificar / eliminar registros");
        JButton btnCerrar = new JButton("Cerrar");
        sur.add(btnActualizar);
        sur.add(btnGestion);
        sur.add(btnCerrar);
        add(sur, BorderLayout.SOUTH);

        btnActualizar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evt) {
                actualizar();
            }
        });

        btnGestion.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evt) {
                VentanaGestion ventana = new VentanaGestion(farmacia);
                ventana.setVisible(true);
            }
        });

        btnCerrar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evt) {
                dispose();
            }
        });

        // Listeners de búsqueda en tiempo real (campos de texto)
        DocumentListener listenerBusqueda = new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent evt) {
                actualizar();
            }

            @Override
            public void removeUpdate(DocumentEvent evt) {
                actualizar();
            }

            @Override
            public void changedUpdate(DocumentEvent evt) {
                actualizar();
            }
        };

        txtBuscarMedicamento.getDocument().addDocumentListener(listenerBusqueda);
        txtBuscarPaciente.getDocument().addDocumentListener(listenerBusqueda);
        txtBuscarMedico.getDocument().addDocumentListener(listenerBusqueda);
        txtBuscarReceta.getDocument().addDocumentListener(listenerBusqueda);
        txtBuscarNucleo.getDocument().addDocumentListener(listenerBusqueda);

        // Listeners de filtros (combos)
        cbFiltroTarjeton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evt) {
                actualizar();
            }
        });

        cbFiltroVenta.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evt) {
                actualizar();
            }
        });
    }

    // ---------- Pestaña Medicamentos: búsqueda por nombre ----------
    private JPanel crearPestanaMedicamentos() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        JPanel norte = new JPanel(new FlowLayout(FlowLayout.LEFT));
        norte.add(new JLabel("Buscar por nombre:"));
        txtBuscarMedicamento = new JTextField(20);
        norte.add(txtBuscarMedicamento);
        panel.add(norte, BorderLayout.NORTH);
        panel.add(new JScrollPane(crearTabla(modelMedicamentos)), BorderLayout.CENTER);
        return panel;
    }

    // ---------- Pestaña Pacientes: búsqueda por carné ----------
    private JPanel crearPestanaPacientes() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        JPanel norte = new JPanel(new FlowLayout(FlowLayout.LEFT));
        norte.add(new JLabel("Buscar por carné:"));
        txtBuscarPaciente = new JTextField(20);
        norte.add(txtBuscarPaciente);
        panel.add(norte, BorderLayout.NORTH);
        panel.add(new JScrollPane(crearTabla(modelPacientes)), BorderLayout.CENTER);
        return panel;
    }

    // ---------- Pestaña Núcleos familiares: búsqueda por identificador ----------
    private JPanel crearPestanaNucleos() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        JPanel norte = new JPanel(new FlowLayout(FlowLayout.LEFT));
        norte.add(new JLabel("Buscar por identificador (NUC-...):"));
        txtBuscarNucleo = new JTextField(20);
        norte.add(txtBuscarNucleo);
        panel.add(norte, BorderLayout.NORTH);
        panel.add(new JScrollPane(crearTabla(modelNucleos)), BorderLayout.CENTER);
        return panel;
    }

    // ---------- Pestaña Médicos: búsqueda por identificación ----------
    private JPanel crearPestanaMedicos() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        JPanel norte = new JPanel(new FlowLayout(FlowLayout.LEFT));
        norte.add(new JLabel("Buscar por identificación (MED-...):"));
        txtBuscarMedico = new JTextField(20);
        norte.add(txtBuscarMedico);
        panel.add(norte, BorderLayout.NORTH);
        panel.add(new JScrollPane(crearTabla(modelMedicos)), BorderLayout.CENTER);
        return panel;
    }

    // ---------- Pestaña Recetas: búsqueda por ID del médico ----------
    private JPanel crearPestanaRecetas() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        JPanel norte = new JPanel(new FlowLayout(FlowLayout.LEFT));
        norte.add(new JLabel("Buscar por ID médico:"));
        txtBuscarReceta = new JTextField(20);
        norte.add(txtBuscarReceta);
        panel.add(norte, BorderLayout.NORTH);
        panel.add(new JScrollPane(crearTabla(modelRecetas)), BorderLayout.CENTER);
        return panel;
    }

    // ---------- Pestaña Tarjetones: filtro por estado ----------
    private JPanel crearPestanaTarjetones() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        JPanel norte = new JPanel(new FlowLayout(FlowLayout.LEFT));
        norte.add(new JLabel("Estado:"));
        cbFiltroTarjeton = new JComboBox<String>(new String[]{"Todos", "Activo", "Inactivo"});
        norte.add(cbFiltroTarjeton);
        panel.add(norte, BorderLayout.NORTH);
        panel.add(new JScrollPane(crearTabla(modelTarjetones)), BorderLayout.CENTER);
        return panel;
    }

    // ---------- Pestaña Ventas: filtro por tipo ----------
    private JPanel crearPestanaVentas() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        JPanel norte = new JPanel(new FlowLayout(FlowLayout.LEFT));
        norte.add(new JLabel("Tipo:"));
        cbFiltroVenta = new JComboBox<String>(new String[]{"Todos", "Liberada", "Con prescripción", "Por tarjetón", "Almohadillas"});
        norte.add(cbFiltroVenta);
        panel.add(norte, BorderLayout.NORTH);
        panel.add(new JScrollPane(crearTabla(modelVentas)), BorderLayout.CENTER);
        return panel;
    }

    private DefaultTableModel crearModelo(String[] columnas) {
        return new DefaultTableModel(columnas, 0);
    }

    private JTable crearTabla(DefaultTableModel modelo) {
        return EstiloInterfaz.configurarTabla(new JTable(modelo));
    }

    private void actualizar() {
        cargarMedicamentos();
        cargarPacientes();
        cargarNucleos();
        cargarTarjetones();
        cargarRecetas();
        cargarMedicos();
        cargarVentas();
    }

    private void cargarMedicamentos() {
        modelMedicamentos.setRowCount(0);
        String filtro = txtBuscarMedicamento.getText();
        ArrayList<Medicamento> lista;
        if (filtro != null && !filtro.trim().isEmpty()) {
            lista = farmacia.buscarMedicamentoPorNombre(filtro);
        } else {
            lista = farmacia.generarListadoMedicamentos();
        }
        for (Medicamento m : lista) {
            modelMedicamentos.addRow(new Object[]{
                    m.getNombreComun(),
                    m.getNombreCientifico(),
                    m.getPresentacion(),
                    dinero(m.getPrecio()),
                    m.getTipoMedicamento(),
                    m.getFortaleza(),
                    m.getTemperaturaAlmacenamiento(),
                    m.getCantidadExistencia(),
                    textoFecha(m.getFechaProduccion()),
                    textoFecha(m.getFechaVencimiento())
            });
        }
    }

    private void cargarPacientes() {
        modelPacientes.setRowCount(0);
        String filtro = txtBuscarPaciente.getText();
        ArrayList<Paciente> lista;
        if (filtro != null && !filtro.trim().isEmpty()) {
            Paciente p = farmacia.buscarPacientePorCarnet(filtro);
            lista = new ArrayList<Paciente>();
            if (p != null) {
                lista.add(p);
            }
        } else {
            lista = farmacia.generarListadoPacientes();
        }
        for (Paciente p : lista) {
            String tipo = "General";
            String patologia = "—";
            String tarjetones = "0";
            if (p instanceof PacienteControlado) {
                PacienteControlado pc = (PacienteControlado) p;
                tipo = "Controlado";
                patologia = pc.getPatologia();
                tarjetones = String.valueOf(pc.getTarjetones().size());
            }
            if (farmacia.esBeneficiaria(p)) {
                if ("General".equals(tipo)) {
                    tipo = "Beneficiaria";
                } else {
                    tipo = tipo + " + Beneficiaria";
                }
            }
            modelPacientes.addRow(new Object[]{
                    p.getNombre(), p.getCarnetIdentidad(), p.getDireccion(), tipo, patologia, tarjetones
            });
        }
    }

    private void cargarNucleos() {
        modelNucleos.setRowCount(0);
        String filtro = txtBuscarNucleo.getText();
        ArrayList<NucleoFamiliar> lista;
        if (filtro != null && !filtro.trim().isEmpty()) {
            NucleoFamiliar n = farmacia.buscarNucleoPorIdentificador(filtro);
            lista = new ArrayList<NucleoFamiliar>();
            if (n != null) {
                lista.add(n);
            }
        } else {
            lista = farmacia.generarListadoNucleos();
        }
        for (NucleoFamiliar n : lista) {
            modelNucleos.addRow(new Object[]{
                    n.getIdentificador(),
                    n.getDireccionVivienda(),
                    n.getJefeNucleo() != null ? n.getJefeNucleo().getNombre() : "N/A",
                    n.getJefeNucleo() != null ? n.getJefeNucleo().getCarnetIdentidad() : "N/A",
                    n.getMujeres().size(),
                    n.cantidadMujeresBeneficiadas()
            });
        }
    }

    private void cargarTarjetones() {
        modelTarjetones.setRowCount(0);
        String filtroEstado = (String) cbFiltroTarjeton.getSelectedItem();
        boolean soloActivo = "Activo".equals(filtroEstado);
        boolean soloInactivo = "Inactivo".equals(filtroEstado);
        for (Tarjeton t : farmacia.generarListadoTarjetones()) {
            if (soloActivo && !t.isActivo()) {
                continue;
            }
            if (soloInactivo && t.isActivo()) {
                continue;
            }
            modelTarjetones.addRow(new Object[]{
                    t.getPaciente() != null ? t.getPaciente().getNombre() : t.getNombrePaciente(),
                    t.isActivo() ? "SÍ" : "NO",
                    t.estaVigente() ? "SÍ" : "NO",
                    textoFecha(t.getFechaExpedicion()),
                    textoFecha(t.getFechaVencimiento()),
                    resumenTarjeton(t)
            });
        }
    }

    private void cargarRecetas() {
        modelRecetas.setRowCount(0);
        String filtro = txtBuscarReceta.getText();
        ArrayList<Receta> lista;
        if (filtro != null && !filtro.trim().isEmpty()) {
            lista = farmacia.buscarRecetasPorMedico(filtro);
        } else {
            lista = farmacia.generarListadoRecetas();
        }
        for (Receta r : lista) {
            Medico medico = r.getMedico();
            modelRecetas.addRow(new Object[]{
                    medico != null ? medico.getNombre() : "N/A",
                    medico != null ? medico.getIdentificacion() : "N/A",
                    textoFecha(r.getFechaExpedicionReceta()),
                    textoFecha(r.getFechaCompra()),
                    resumenReceta(r),
                    dinero(r.getImporteTotal())
            });
        }
    }

    private void cargarMedicos() {
        modelMedicos.setRowCount(0);
        String filtro = txtBuscarMedico.getText();
        ArrayList<Medico> lista;
        if (filtro != null && !filtro.trim().isEmpty()) {
            Medico m = farmacia.buscarMedicoPorIdentificacion(filtro);
            lista = new ArrayList<Medico>();
            if (m != null) {
                lista.add(m);
            }
        } else {
            lista = farmacia.generarListadoMedicos();
        }
        for (Medico m : lista) {
            modelMedicos.addRow(new Object[]{m.getNombre(), m.getIdentificacion()});
        }
    }

    private void cargarVentas() {
        modelVentas.setRowCount(0);
        String filtroTipo = (String) cbFiltroVenta.getSelectedItem();
        TipoVenta tipoSeleccionado = null;
        if ("Liberada".equals(filtroTipo)) {
            tipoSeleccionado = TipoVenta.LIBERADA;
        } else if ("Con prescripción".equals(filtroTipo)) {
            tipoSeleccionado = TipoVenta.PRESCRIPCION;
        } else if ("Por tarjetón".equals(filtroTipo)) {
            tipoSeleccionado = TipoVenta.TARJETON;
        } else if ("Almohadillas".equals(filtroTipo)) {
            tipoSeleccionado = TipoVenta.ALMOHADILLAS;
        }
        ArrayList<Venta> lista;
        if (tipoSeleccionado != null) {
            lista = farmacia.buscarVentasPorTipo(tipoSeleccionado);
        } else {
            lista = farmacia.generarListadoVentas();
        }
        for (Venta v : lista) {
            String cliente = "N/A";
            String detalles = "";
            if (v instanceof VentaMedicamento) {
                VentaMedicamento vm = (VentaMedicamento) v;
                cliente = vm.getPaciente() != null ? vm.getPaciente().getNombre() : "N/A";
                StringBuilder sb = new StringBuilder();
                for (DetalleVenta d : vm.getDetalles()) {
                    if (sb.length() > 0) {
                        sb.append(", ");
                    }
                    sb.append(d.getMedicamento().getNombreComun()).append(" x").append(d.getCantidad());
                }
                detalles = sb.toString();
            } else if (v instanceof VentaAlmohadilla) {
                VentaAlmohadilla va = (VentaAlmohadilla) v;
                cliente = va.getNucleoFamiliar() != null ? va.getNucleoFamiliar().getIdentificador() : "N/A";
                detalles = "Almohadillas x" + va.getCantidadMujeres();
            }
            modelVentas.addRow(new Object[]{
                    textoFecha(v.getFecha()),
                    textoVenta(v.getTipoVenta()),
                    cliente,
                    detalles,
                    dinero(v.getMontoTotal())
            });
        }
    }

    private String resumenTarjeton(Tarjeton tarjeton) {
        StringBuilder sb = new StringBuilder();
        for (DetalleTarjeton d : tarjeton.getMedicamentos()) {
            if (sb.length() > 0) {
                sb.append(", ");
            }
            sb.append(d.getMedicamento().getNombreComun()).append(" (").append(d.getCantidadCorrespondiente()).append(")");
            for (CompraMensual c : d.getCompras()) {
                sb.append(" [").append(textoFecha(c.getFecha())).append(": ").append(c.getCantidadDispensada()).append("]");
            }
        }
        return sb.toString();
    }

    private String resumenReceta(Receta receta) {
        StringBuilder sb = new StringBuilder();
        for (DetalleReceta d : receta.getMedicamentos()) {
            if (sb.length() > 0) {
                sb.append(", ");
            }
            sb.append(d.getMedicamento().getNombreComun()).append(" x").append(d.getCantidad());
        }
        return sb.toString();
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

    private String textoFecha(LocalDate fecha) {
        return fecha != null ? fecha.toString() : "N/A";
    }

    private String dinero(double monto) {
        return String.format("$ %.2f", monto);
    }
}
