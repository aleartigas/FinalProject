package interfaz;

import enums.TipoMedicamento;
import enums.TipoVenta;
import gestor.Farmacia;
import modelo.Medico;
import modelo.Medicamento;
import modelo.NucleoFamiliar;
import modelo.Paciente;
import modelo.PacienteControlado;
import modelo.Receta;
import modelo.Tarjeton;
import modelo.Venta;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.util.ArrayList;

import util.Validaciones;

@SuppressWarnings("serial")
public class VentanaGestion extends JFrame {
    private static final int MEDICAMENTOS = 0;
    private static final int PACIENTES = 1;
    private static final int NUCLEOS = 2;
    private static final int MEDICOS = 3;
    private static final int TARJETONES = 4;
    private static final int VENTAS = 5;
    private static final int RECETAS = 6;

    private Farmacia farmacia;
    private JComboBox<String> cbEntidad;
    private JComboBox<Object> cbRegistros;
    private JButton btnModificar;
    private JButton btnEliminar;
    private JLabel lblCantidad;
    private JTextField txtBusqueda;
    private ArrayList<Object> itemsCompletos = new ArrayList<Object>();

    public VentanaGestion(Farmacia farmacia) {
        setFarmacia(farmacia);
        initComponents();
        EstiloInterfaz.aplicar(this, 15);
        cargarRegistros();
    }

    public void setFarmacia(Farmacia farmacia) {
        this.farmacia = farmacia;
    }

    private void initComponents() {
        setTitle("Modificar y eliminar registros - " + farmacia.getNombre());
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(900, 420);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JLabel titulo = new JLabel("Seleccione el tipo de dato y el registro que desea modificar o eliminar", SwingConstants.CENTER);
        titulo.setBorder(new EmptyBorder(18, 10, 5, 10));
        add(titulo, BorderLayout.NORTH);

        JPanel centro = new JPanel(new GridBagLayout());
        centro.setBorder(new EmptyBorder(10, 40, 10, 40));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        cbEntidad = new JComboBox<String>(new String[]{
                "Medicamentos", "Pacientes", "Núcleos familiares", "Médicos",
                "Tarjetones", "Ventas", "Recetas"
        });
        cbRegistros = new JComboBox<Object>();
        cbRegistros.setRenderer(new RendererNombre());
        lblCantidad = new JLabel(" ");
        txtBusqueda = new JTextField();
        txtBusqueda.setToolTipText("Escriba para filtrar los registros...");

        gbc.gridx = 0;
        gbc.gridy = 0;
        centro.add(new JLabel("Tipo de dato:"), gbc);
        gbc.gridx = 1;
        centro.add(cbEntidad, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        centro.add(new JLabel("Registro:"), gbc);
        gbc.gridx = 1;
        centro.add(cbRegistros, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        centro.add(lblCantidad, gbc);

        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        centro.add(new JLabel("Buscar registros:"), gbc);

        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 2;
        centro.add(txtBusqueda, gbc);

        add(centro, BorderLayout.CENTER);

        JPanel sur = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnModificar = new JButton("Modificar");
        btnEliminar = new JButton("Eliminar");
        JButton btnActualizar = new JButton("Actualizar lista");
        JButton btnCerrar = new JButton("Cerrar");
        sur.add(btnModificar);
        sur.add(btnEliminar);
        sur.add(btnActualizar);
        sur.add(btnCerrar);
        add(sur, BorderLayout.SOUTH);

        cbEntidad.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evt) {
                txtBusqueda.setText("");
                cargarRegistros();
            }
        });

        btnModificar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evt) {
                modificar();
            }
        });

        btnEliminar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evt) {
                eliminar();
            }
        });

        btnActualizar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evt) {
                cargarRegistros();
            }
        });

        btnCerrar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evt) {
                dispose();
            }
        });

        txtBusqueda.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent evt) {
                filtrarRegistros(txtBusqueda.getText());
            }

            @Override
            public void removeUpdate(DocumentEvent evt) {
                filtrarRegistros(txtBusqueda.getText());
            }

            @Override
            public void changedUpdate(DocumentEvent evt) {
                filtrarRegistros(txtBusqueda.getText());
            }
        });
    }

    private void cargarRegistros() {
        cbRegistros.removeAllItems();
        itemsCompletos.clear();
        int indice = cbEntidad.getSelectedIndex();
        if (indice == MEDICAMENTOS) {
            for (Medicamento m : farmacia.generarListadoMedicamentos()) {
                itemsCompletos.add(m);
                cbRegistros.addItem(m);
            }
        } else if (indice == PACIENTES) {
            for (Paciente p : farmacia.generarListadoPacientes()) {
                itemsCompletos.add(p);
                cbRegistros.addItem(p);
            }
        } else if (indice == NUCLEOS) {
            for (NucleoFamiliar n : farmacia.generarListadoNucleos()) {
                itemsCompletos.add(n);
                cbRegistros.addItem(n);
            }
        } else if (indice == MEDICOS) {
            for (Medico m : farmacia.generarListadoMedicos()) {
                itemsCompletos.add(m);
                cbRegistros.addItem(m);
            }
        } else if (indice == TARJETONES) {
            for (Tarjeton t : farmacia.generarListadoTarjetones()) {
                itemsCompletos.add(t);
                cbRegistros.addItem(t);
            }
        } else if (indice == VENTAS) {
            for (Venta v : farmacia.generarListadoVentas()) {
                itemsCompletos.add(v);
                cbRegistros.addItem(v);
            }
        } else if (indice == RECETAS) {
            for (Receta r : farmacia.generarListadoRecetas()) {
                itemsCompletos.add(r);
                cbRegistros.addItem(r);
            }
        }
        btnModificar.setEnabled(indice == MEDICAMENTOS || indice == PACIENTES || indice == NUCLEOS
                || indice == MEDICOS || indice == TARJETONES || indice == VENTAS || indice == RECETAS);
        btnEliminar.setEnabled(cbRegistros.getItemCount() > 0);
        lblCantidad.setText("Registros disponibles: " + cbRegistros.getItemCount());
    }

    // Filtra los ítems del combo según el texto escrito en el campo de búsqueda.
    private void filtrarRegistros(String texto) {
        cbRegistros.removeAllItems();
        if (texto == null || texto.trim().isEmpty()) {
            for (Object item : itemsCompletos) {
                cbRegistros.addItem(item);
            }
        } else {
            String filtro = texto.trim().toLowerCase();
            for (Object item : itemsCompletos) {
                String etiqueta = nombreResumen(item);
                if (etiqueta.toLowerCase().contains(filtro)) {
                    cbRegistros.addItem(item);
                }
            }
        }
        btnEliminar.setEnabled(cbRegistros.getItemCount() > 0);
        lblCantidad.setText("Registros disponibles: " + cbRegistros.getItemCount());
    }

    private void modificar() {
        Object seleccionado = cbRegistros.getSelectedItem();
        if (seleccionado == null) {
            JOptionPane.showMessageDialog(this, "No hay registros para modificar", "Aviso", JOptionPane.WARNING_MESSAGE);
        } else {
            try {
                boolean modificado = false;
                int indice = cbEntidad.getSelectedIndex();
                if (indice == MEDICAMENTOS) {
                    modificado = modificarMedicamento();
                } else if (indice == PACIENTES) {
                    modificado = modificarPaciente();
                } else if (indice == NUCLEOS) {
                    modificado = modificarNucleo();
                } else if (indice == MEDICOS) {
                    modificado = modificarMedico();
                } else if (indice == TARJETONES) {
                    modificado = modificarTarjeton();
                } else if (indice == VENTAS) {
                    modificado = modificarVenta();
                } else if (indice == RECETAS) {
                    modificado = modificarReceta();
                }
                if (modificado) {
                    cargarRegistros();
                    JOptionPane.showMessageDialog(this, "Registro modificado correctamente",
                            "Modificación exitosa", JOptionPane.INFORMATION_MESSAGE);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void eliminar() {
        Object seleccionado = cbRegistros.getSelectedItem();
        if (seleccionado == null) {
            JOptionPane.showMessageDialog(this, "No hay registros para eliminar", "Aviso", JOptionPane.WARNING_MESSAGE);
        } else {
            int opcion = JOptionPane.showConfirmDialog(this,
                    "¿Eliminar definitivamente el registro seleccionado?\n" + nombreResumen(seleccionado),
                    "Confirmar eliminación", JOptionPane.YES_NO_OPTION);
            if (opcion == JOptionPane.YES_OPTION) {
                try {
                    int indice = cbEntidad.getSelectedIndex();
                    if (indice == MEDICAMENTOS) {
                        farmacia.eliminarMedicamento((Medicamento) seleccionado);
                    } else if (indice == PACIENTES) {
                        farmacia.eliminarPaciente((Paciente) seleccionado);
                    } else if (indice == NUCLEOS) {
                        farmacia.eliminarNucleo((NucleoFamiliar) seleccionado);
                    } else if (indice == MEDICOS) {
                        farmacia.eliminarMedico((Medico) seleccionado);
                    } else if (indice == TARJETONES) {
                        farmacia.eliminarTarjeton((Tarjeton) seleccionado);
                    } else if (indice == VENTAS) {
                        farmacia.eliminarVenta((Venta) seleccionado);
                    } else if (indice == RECETAS) {
                        farmacia.eliminarReceta((Receta) seleccionado);
                    }
                    cargarRegistros();
                    JOptionPane.showMessageDialog(this, "Registro eliminado correctamente",
                            "Eliminación exitosa", JOptionPane.INFORMATION_MESSAGE);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }
    }

    private boolean modificarMedicamento() {
        Medicamento original = (Medicamento) cbRegistros.getSelectedItem();
        Medicamento datos = pedirMedicamento(original);
        boolean modificado = false;
        if (datos != null) {
            farmacia.actualizarMedicamento(original, datos);
            modificado = true;
        }
        return modificado;
    }

    private Medicamento pedirMedicamento(Medicamento m) {
        JTextField txtNombreComun = new JTextField(m.getNombreComun());
        JTextField txtNombreCientifico = new JTextField(m.getNombreCientifico());
        JTextField txtPresentacion = new JTextField(m.getPresentacion());
        JTextField txtPrecio = new JTextField(String.valueOf(m.getPrecio()));
        JTextField txtFortaleza = new JTextField(String.valueOf(m.getFortaleza()));
        JTextField txtTemperatura = new JTextField(String.valueOf(m.getTemperaturaAlmacenamiento()));
        JTextField txtExistencia = new JTextField(String.valueOf(m.getCantidadExistencia()));
        LocalDate produccion = m.getFechaProduccion() != null ? m.getFechaProduccion() : LocalDate.now();
        LocalDate vencimiento = m.getFechaVencimiento() != null ? m.getFechaVencimiento() : LocalDate.now().plusYears(1);
        JTextField txtProduccion = new JTextField(produccion.toString());
        JTextField txtVencimiento = new JTextField(vencimiento.toString());
        JComboBox<TipoMedicamento> cbTipo = new JComboBox<TipoMedicamento>(TipoMedicamento.values());
        cbTipo.setSelectedItem(m.getTipoMedicamento());

        JPanel panel = new JPanel(new GridLayout(0, 2, 5, 5));
        panel.add(new JLabel("Nombre común:"));
        panel.add(txtNombreComun);
        panel.add(new JLabel("Nombre científico:"));
        panel.add(txtNombreCientifico);
        panel.add(new JLabel("Presentación:"));
        panel.add(txtPresentacion);
        panel.add(new JLabel("Precio:"));
        panel.add(txtPrecio);
        panel.add(new JLabel("Tipo:"));
        panel.add(cbTipo);
        panel.add(new JLabel("Fortaleza:"));
        panel.add(txtFortaleza);
        panel.add(new JLabel("Temperatura:"));
        panel.add(txtTemperatura);
        panel.add(new JLabel("Existencia:"));
        panel.add(txtExistencia);
        panel.add(new JLabel("Fecha producción:"));
        panel.add(txtProduccion);
        panel.add(new JLabel("Fecha vencimiento:"));
        panel.add(txtVencimiento);

        Medicamento resultado = null;
        int opcion = JOptionPane.showConfirmDialog(this, panel, "Modificar medicamento",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (opcion == JOptionPane.OK_OPTION) {
            resultado = new Medicamento(
                    txtNombreComun.getText(),
                    txtNombreCientifico.getText(),
                    txtPresentacion.getText(),
                    Validaciones.decimalPositivo(txtPrecio.getText(), "El precio"),
                    (TipoMedicamento) cbTipo.getSelectedItem(),
                    Validaciones.decimalPositivo(txtFortaleza.getText(), "La fortaleza"),
                    Validaciones.decimal(txtTemperatura.getText(), "La temperatura de almacenamiento"),
                    Validaciones.entero(txtExistencia.getText(), "La cantidad en existencia"),
                    Validaciones.fecha(txtProduccion.getText(), "La fecha de producción"),
                    Validaciones.fecha(txtVencimiento.getText(), "La fecha de vencimiento"));
        }
        return resultado;
    }

    private boolean modificarPaciente() {
        Paciente original = (Paciente) cbRegistros.getSelectedItem();
        boolean controlado = original instanceof PacienteControlado;
        String[] etiquetas;
        String[] valores;
        if (controlado) {
            etiquetas = new String[]{"Nombre:", "Carné de identidad:", "Dirección:", "Patología:"};
            valores = new String[]{original.getNombre(), original.getCarnetIdentidad(),
                    original.getDireccion(), ((PacienteControlado) original).getPatologia()};
        } else {
            etiquetas = new String[]{"Nombre:", "Carné de identidad:", "Dirección:"};
            valores = new String[]{original.getNombre(), original.getCarnetIdentidad(), original.getDireccion()};
        }
        String[] datos = pedirDatos("Modificar paciente", etiquetas, valores);
        boolean modificado = false;
        if (datos != null) {
            String patologia = controlado ? datos[3] : "No aplica";
            farmacia.actualizarPaciente(original, datos[0], datos[1], datos[2], patologia);
            modificado = true;
        }
        return modificado;
    }

    private boolean modificarNucleo() {
        NucleoFamiliar original = (NucleoFamiliar) cbRegistros.getSelectedItem();
        String[] etiquetas = new String[]{"Identificador:", "Dirección de la vivienda:",
                "Nombre del jefe:", "Carné del jefe:"};
        String[] valores = new String[]{original.getIdentificador(), original.getDireccionVivienda(),
                original.getJefeNucleo().getNombre(), original.getJefeNucleo().getCarnetIdentidad()};
        String[] datos = pedirDatos("Modificar núcleo familiar", etiquetas, valores);
        boolean modificado = false;
        if (datos != null) {
            farmacia.actualizarNucleo(original, datos[0], datos[1], datos[2], datos[3]);
            modificado = true;
        }
        return modificado;
    }

    private boolean modificarMedico() {
        Medico original = (Medico) cbRegistros.getSelectedItem();
        String[] etiquetas = new String[]{"Nombre del médico:", "Identificación:"};
        String[] valores = new String[]{original.getNombre(), original.getIdentificacion()};
        String[] datos = pedirDatos("Modificar médico", etiquetas, valores);
        boolean modificado = false;
        if (datos != null) {
            farmacia.actualizarMedico(original, datos[0], datos[1]);
            modificado = true;
        }
        return modificado;
    }

    // Muestra solo una etiqueta corta del registro para la confirmación de eliminación.
    // Para los medicamentos solo se muestra el nombre común; los demás se identifican con
    // nombre / carné / identificador según corresponda.
    private String nombreResumen(Object registro) {
        if (registro instanceof Medicamento) {
            return "Medicamento: " + ((Medicamento) registro).getNombreComun();
        } else if (registro instanceof Paciente) {
            Paciente p = (Paciente) registro;
            return "Paciente: " + p.getNombre() + " (Carné: " + p.getCarnetIdentidad() + ")";
        } else if (registro instanceof NucleoFamiliar) {
            return "Núcleo: " + ((NucleoFamiliar) registro).getIdentificador();
        } else if (registro instanceof Medico) {
            Medico m = (Medico) registro;
            return "Médico: " + m.getNombre() + " (ID: " + m.getIdentificacion() + ")";
        } else if (registro instanceof Tarjeton) {
            Tarjeton t = (Tarjeton) registro;
            return "Tarjetón de: " + t.getNombrePaciente();
        } else if (registro instanceof Venta) {
            return "Venta " + textoVenta(((Venta) registro).getTipoVenta());
        } else if (registro instanceof Receta) {
            Receta r = (Receta) registro;
            Medico med = r.getMedico();
            return "Receta de " + (med != null ? med.getNombre() : "N/A");
        }
        return registro != null ? registro.toString() : "";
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

    private String[] pedirDatos(String titulo, String[] etiquetas, String[] valores) {
        JPanel panel = new JPanel(new GridLayout(0, 2, 5, 5));
        JTextField[] campos = new JTextField[etiquetas.length];
        for (int i = 0; i < etiquetas.length; i++) {
            panel.add(new JLabel(etiquetas[i]));
            campos[i] = new JTextField(valores[i]);
            panel.add(campos[i]);
        }
        String[] resultado = null;
        int opcion = JOptionPane.showConfirmDialog(this, panel, titulo,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (opcion == JOptionPane.OK_OPTION) {
            resultado = new String[campos.length];
            for (int i = 0; i < campos.length; i++) {
                resultado[i] = campos[i].getText();
            }
        }
        return resultado;
    }

    private boolean modificarTarjeton() {
        Tarjeton original = (Tarjeton) cbRegistros.getSelectedItem();
        String nombrePaciente = original.getNombrePaciente();
        String direccion = original.getDireccionPaciente();
        LocalDate expedicion = original.getFechaExpedicion() != null
                ? original.getFechaExpedicion() : LocalDate.now();
        LocalDate vencimiento = original.getFechaVencimiento() != null
                ? original.getFechaVencimiento() : LocalDate.now().plusYears(1);

        JTextField txtNombre = new JTextField(nombrePaciente);
        JTextField txtDireccion = new JTextField(direccion);
        JTextField txtExpedicion = new JTextField(expedicion.toString());
        JTextField txtVencimiento = new JTextField(vencimiento.toString());
        JCheckBox chkActivo = new JCheckBox("Activo", original.isActivo());

        JPanel panel = new JPanel(new GridLayout(0, 2, 5, 5));
        panel.add(new JLabel("Nombre del paciente:"));
        panel.add(txtNombre);
        panel.add(new JLabel("Dirección del paciente:"));
        panel.add(txtDireccion);
        panel.add(new JLabel("Fecha expedición (aaaa-mm-dd):"));
        panel.add(txtExpedicion);
        panel.add(new JLabel("Fecha vencimiento (aaaa-mm-dd):"));
        panel.add(txtVencimiento);
        panel.add(new JLabel("Estado:"));
        panel.add(chkActivo);

        boolean modificado = false;
        int opcion = JOptionPane.showConfirmDialog(this, panel, "Modificar tarjetón",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (opcion == JOptionPane.OK_OPTION) {
            farmacia.actualizarTarjeton(original, txtNombre.getText(), txtDireccion.getText(),
                    Validaciones.fecha(txtExpedicion.getText(), "La fecha de expedición"),
                    Validaciones.fecha(txtVencimiento.getText(), "La fecha de vencimiento"),
                    chkActivo.isSelected());
            modificado = true;
        }
        return modificado;
    }

    private boolean modificarVenta() {
        Venta original = (Venta) cbRegistros.getSelectedItem();
        LocalDate fecha = original.getFecha() != null ? original.getFecha() : LocalDate.now();
        double monto = original.getMontoTotal();

        JTextField txtFecha = new JTextField(fecha.toString());
        JTextField txtMonto = new JTextField(String.valueOf(monto));

        JPanel panel = new JPanel(new GridLayout(0, 2, 5, 5));
        panel.add(new JLabel("Fecha (aaaa-mm-dd):"));
        panel.add(txtFecha);
        panel.add(new JLabel("Monto total:"));
        panel.add(txtMonto);

        boolean modificado = false;
        int opcion = JOptionPane.showConfirmDialog(this, panel, "Modificar venta",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (opcion == JOptionPane.OK_OPTION) {
            farmacia.actualizarVenta(original,
                    Validaciones.fecha(txtFecha.getText(), "La fecha de la venta"),
                    Validaciones.decimalPositivo(txtMonto.getText(), "El monto total"));
            modificado = true;
        }
        return modificado;
    }

    private boolean modificarReceta() {
        Receta original = (Receta) cbRegistros.getSelectedItem();
        LocalDate expedicion = original.getFechaExpedicionReceta() != null
                ? original.getFechaExpedicionReceta() : LocalDate.now();
        LocalDate compra = original.getFechaCompra() != null
                ? original.getFechaCompra() : LocalDate.now();
        Medico medicoActual = original.getMedico();

        JTextField txtExpedicion = new JTextField(expedicion.toString());
        JTextField txtCompra = new JTextField(compra.toString());
        JComboBox<Medico> cbMedico = new JComboBox<Medico>();
        for (Medico m : farmacia.generarListadoMedicos()) {
            cbMedico.addItem(m);
        }
        if (medicoActual != null) {
            cbMedico.setSelectedItem(medicoActual);
        }

        JPanel panel = new JPanel(new GridLayout(0, 2, 5, 5));
        panel.add(new JLabel("Fecha expedición (aaaa-mm-dd):"));
        panel.add(txtExpedicion);
        panel.add(new JLabel("Fecha compra (aaaa-mm-dd):"));
        panel.add(txtCompra);
        panel.add(new JLabel("Médico:"));
        panel.add(cbMedico);

        boolean modificado = false;
        int opcion = JOptionPane.showConfirmDialog(this, panel, "Modificar receta",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (opcion == JOptionPane.OK_OPTION) {
            farmacia.actualizarReceta(original,
                    Validaciones.fecha(txtExpedicion.getText(), "La fecha de expedición"),
                    Validaciones.fecha(txtCompra.getText(), "La fecha de compra"),
                    (Medico) cbMedico.getSelectedItem());
            modificado = true;
        }
        return modificado;
    }
}
