package interfaz;

import enums.TipoMedicamento;
import gestor.Farmacia;
import modelo.DetalleTarjeton;
import modelo.JefeNucleo;
import modelo.Medico;
import modelo.Medicamento;
import modelo.Mujer;
import modelo.NucleoFamiliar;
import modelo.Paciente;
import modelo.PacienteControlado;
import modelo.Tarjeton;

import javax.swing.*;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;

import util.Validaciones;

@SuppressWarnings("serial")
public class VentanaManual extends JDialog {
    public enum Modo {
        MEDICO, PACIENTE, PACIENTE_CONTROLADO, NUCLEO, MEDICAMENTO, TARJETON
    }

    private Farmacia farmacia;
    private Modo modo;
    private Object resultado;
    private int fila;

    private JTextField txtNombre;
    private JTextField txtIdentificacion;
    private JTextField txtDireccion;
    private JTextField txtPatologia;
    private JTextField txtPresentacion;
    private JTextField txtIdentificador;
    private JTextField txtEntero;
    private JTextField txtPrecio;
    private JComboBox<TipoMedicamento> cbTipo;
    private JComboBox<PacienteControlado> cbPacientes;
    private JComboBox<Medicamento> cbMedicamentos;

    public VentanaManual(Frame owner, Farmacia farmacia, Modo modo) {
        super(owner, "Ingreso manual de datos", true);
        setFarmacia(farmacia);
        setModo(modo);
        initComponents();
        EstiloInterfaz.aplicar(this, 15);
    }

    public void setFarmacia(Farmacia farmacia) {
        this.farmacia = farmacia;
    }

    public void setModo(Modo modo) {
        this.modo = modo;
    }

    public VentanaManual(Frame owner, Farmacia farmacia, Modo modo, TipoMedicamento tipoInicial) {
        this(owner, farmacia, modo);
        cbTipo.setSelectedItem(tipoInicial);
    }

    public Object getResultado() {
        return resultado;
    }

    private void initComponents() {
        setSize(1000, 680);
        setLocationRelativeTo(getOwner());
        setLayout(new BorderLayout(5, 5));

        JPanel formulario = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        fila = 0;

        txtNombre = new JTextField();
        txtIdentificacion = new JTextField();
        txtDireccion = new JTextField();
        txtPatologia = new JTextField();
        txtPresentacion = new JTextField("Tabletas");
        txtIdentificador = new JTextField();
        txtEntero = new JTextField();
        txtPrecio = new JTextField();

        cbTipo = new JComboBox<TipoMedicamento>(TipoMedicamento.values());
        cbPacientes = new JComboBox<PacienteControlado>();
        cbPacientes.setRenderer(new RendererNombre());
        cbMedicamentos = new JComboBox<Medicamento>();
        cbMedicamentos.setRenderer(new RendererNombre());
        for (Paciente p : farmacia.getPacientes()) {
            if (p instanceof PacienteControlado) {
                cbPacientes.addItem((PacienteControlado) p);
            }
        }
        for (Medicamento m : farmacia.getInventario()) {
            if (m.getTipoMedicamento() == TipoMedicamento.CONTROLADO) {
                cbMedicamentos.addItem(m);
            }
        }

        if (modo == Modo.MEDICO) {
            agregar(formulario, gbc, "Nombre del médico:", txtNombre);
            agregar(formulario, gbc, "Identificación:", txtIdentificacion);
        } else if (modo == Modo.PACIENTE) {
            agregar(formulario, gbc, "Nombre del paciente:", txtNombre);
            agregar(formulario, gbc, "Carné de identidad:", txtIdentificacion);
            agregar(formulario, gbc, "Dirección:", txtDireccion);
        } else if (modo == Modo.PACIENTE_CONTROLADO) {
            agregar(formulario, gbc, "Nombre del paciente:", txtNombre);
            agregar(formulario, gbc, "Carné de identidad:", txtIdentificacion);
            agregar(formulario, gbc, "Dirección:", txtDireccion);
            agregar(formulario, gbc, "Patología:", txtPatologia);
        } else if (modo == Modo.NUCLEO) {
            agregar(formulario, gbc, "Identificador del núcleo:", txtIdentificador);
            agregar(formulario, gbc, "Dirección de la vivienda:", txtDireccion);
            agregar(formulario, gbc, "Nombre del jefe:", txtNombre);
            agregar(formulario, gbc, "Carné del jefe:", txtIdentificacion);
            agregar(formulario, gbc, "Número de beneficiarias:", txtEntero);
        } else if (modo == Modo.MEDICAMENTO) {
            agregar(formulario, gbc, "Nombre común:", txtNombre);
            agregar(formulario, gbc, "Presentación:", txtPresentacion);
            agregar(formulario, gbc, "Precio:", txtPrecio);
            agregar(formulario, gbc, "Existencia:", txtEntero);
            agregar(formulario, gbc, "Tipo:", cbTipo);
        } else if (modo == Modo.TARJETON) {
            agregar(formulario, gbc, "Paciente controlado:", cbPacientes);
            agregar(formulario, gbc, "Medicamento controlado:", cbMedicamentos);
            agregar(formulario, gbc, "Cantidad correspondiente:", txtEntero);
        }

        add(formulario, BorderLayout.CENTER);

        JPanel sur = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnAceptar = new JButton("Aceptar");
        JButton btnCancelar = new JButton("Cancelar");
        sur.add(btnAceptar);
        sur.add(btnCancelar);
        add(sur, BorderLayout.SOUTH);

        btnAceptar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evt) {
                aceptar();
            }
        });
        btnCancelar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evt) {
                dispose();
            }
        });
    }

    private void agregar(JPanel panel, GridBagConstraints gbc,
                         String etiqueta, JComponent campo) {
        gbc.gridx = 0;
        gbc.gridy = fila;
        panel.add(new JLabel(etiqueta), gbc);
        gbc.gridx = 1;
        panel.add(campo, gbc);
        fila++;
    }

    private String carnetBeneficiariaDisponible(long base, int indice) {
        String carnet = "";
        boolean disponible = false;
        long desplazamiento = indice;
        while (!disponible) {
            carnet = "900101" + String.format("%05d", (base + desplazamiento) % 100000);
            disponible = !farmacia.existeCarnetPersona(carnet);
            desplazamiento++;
        }
        return carnet;
    }

    private void aceptar() {
        try {
            if (modo == Modo.MEDICO) {
                String nombre = Validaciones.nombre(txtNombre.getText(), "El nombre del médico");
                String identificacion = Validaciones.codigo(txtIdentificacion.getText(), "MED", "La identificación del médico");
                Medico medico = new Medico(nombre, identificacion);
                farmacia.registrarMedico(medico);
                resultado = medico;
                JOptionPane.showMessageDialog(this,
                        "Médico registrado.\nNombre: " + medico.getNombre()
                        + "\nIdentificación: " + medico.getIdentificacion(),
                        "Registro exitoso", JOptionPane.INFORMATION_MESSAGE);
            } else if (modo == Modo.PACIENTE) {
                Paciente paciente = new Paciente(
                        Validaciones.nombre(txtNombre.getText(), "El nombre del paciente"),
                        Validaciones.carnet(txtIdentificacion.getText()),
                        Validaciones.direccion(txtDireccion.getText(), "La dirección del paciente"));
                farmacia.registrarPaciente(paciente);
                resultado = paciente;
                JOptionPane.showMessageDialog(this,
                        "Paciente registrado.\nNombre: " + paciente.getNombre()
                        + "\nCarné de identidad: " + paciente.getCarnetIdentidad(),
                        "Registro exitoso", JOptionPane.INFORMATION_MESSAGE);
            } else if (modo == Modo.PACIENTE_CONTROLADO) {
                PacienteControlado paciente = new PacienteControlado(
                        Validaciones.nombre(txtNombre.getText(), "El nombre del paciente"),
                        Validaciones.carnet(txtIdentificacion.getText()),
                        Validaciones.direccion(txtDireccion.getText(), "La dirección del paciente"),
                        Validaciones.patologia(txtPatologia.getText()));
                farmacia.registrarPaciente(paciente);
                resultado = paciente;
                JOptionPane.showMessageDialog(this,
                        "Paciente controlado registrado.\nNombre: " + paciente.getNombre()
                        + "\nCarné de identidad: " + paciente.getCarnetIdentidad()
                        + "\nPatología: " + paciente.getPatologia(),
                        "Registro exitoso", JOptionPane.INFORMATION_MESSAGE);
            } else if (modo == Modo.NUCLEO) {
                int beneficiarias = Validaciones.enteroPositivo(txtEntero.getText(), "El número de beneficiarias");
                String direccion = Validaciones.direccion(txtDireccion.getText(), "La dirección de la vivienda");
                String identificador = Validaciones.codigo(txtIdentificador.getText(),
                		"NUC", "El identificador del núcleo");
                if (farmacia.existeIdentificadorNucleo(identificador)) {
                    throw new IllegalArgumentException("Ya existe un núcleo familiar con el identificador "
                            + identificador + ". Cada núcleo debe tener un identificador único.");
                }
                JefeNucleo jefe = new JefeNucleo(
                        Validaciones.nombre(txtNombre.getText(), "El nombre del jefe"),
                        Validaciones.carnet(txtIdentificacion.getText()), direccion);
                if (farmacia.existeCarnetPersona(jefe.getCarnetIdentidad())) {
                    throw new IllegalArgumentException("El carné del jefe de núcleo "
                            + jefe.getCarnetIdentidad()
                            + " ya está registrado. Cada persona debe tener un carné único.");
                }
                NucleoFamiliar nucleo = new NucleoFamiliar(direccion, identificador, jefe);
                String[] nombresMujeres = {
                        "María Luisa", "Carmen Rosa", "Ana Lucía", "Elena María",
                        "Rosa Paula", "Sandra Luz", "Paula Andrea", "Lucía Elena"
                };
                long sufijo = System.currentTimeMillis() % 100000;
                for (int i = 0; i < beneficiarias; i++) {
                    String carnet = carnetBeneficiariaDisponible(sufijo, i);
                    Paciente beneficiaria = new Paciente(
                            nombresMujeres[i % nombresMujeres.length], carnet, direccion);
                    farmacia.registrarPaciente(beneficiaria);
                    nucleo.agregarMujer(new Mujer(beneficiaria, 25));
                }
                farmacia.registrarNucleo(nucleo);
                resultado = nucleo;
                JOptionPane.showMessageDialog(this,
                        "Núcleo familiar registrado.\nIdentificador: " + nucleo.getIdentificador()
                        + "\nJefe de núcleo: " + jefe.getNombre()
                        + "\nCarné del jefe: " + jefe.getCarnetIdentidad()
                        + "\nBeneficiarias: " + nucleo.cantidadMujeresBeneficiadas(),
                        "Registro exitoso", JOptionPane.INFORMATION_MESSAGE);
            } else if (modo == Modo.MEDICAMENTO) {
                double precio = Validaciones.decimalPositivo(txtPrecio.getText(), "El precio");
                int existencia = Validaciones.enteroPositivo( txtEntero.getText(), "La existencia");
                String nombre = Validaciones.nombreMedicamento(txtNombre.getText(), "El nombre del medicamento");
                String presentacion = Validaciones.presentacion(txtPresentacion.getText());
                Medicamento medicamento = new Medicamento(nombre, nombre, presentacion, precio,
                        (TipoMedicamento) cbTipo.getSelectedItem(),100, 20, existencia,
                        LocalDate.now(), LocalDate.now().plusYears(1));
                farmacia.registrarMedicamento(medicamento);
                resultado = medicamento;
            } else if (modo == Modo.TARJETON) {
                PacienteControlado paciente = (PacienteControlado) cbPacientes.getSelectedItem();
                Medicamento medicamento = (Medicamento) cbMedicamentos.getSelectedItem();
                if (paciente == null) {
                    throw new IllegalArgumentException("Debe seleccionar un paciente controlado");
                }
                if (medicamento == null) {
                    throw new IllegalArgumentException("Debe seleccionar un medicamento controlado");
                }
                int cantidad = Validaciones.enteroPositivo(txtEntero.getText(), "La cantidad correspondiente");
                Tarjeton tarjeton = new Tarjeton(paciente.getNombre(), paciente.getDireccion(),LocalDate.now(),LocalDate.now().plusYears(1), paciente);
                tarjeton.agregarMedicamento(new DetalleTarjeton(medicamento, cantidad));
                farmacia.registrarTarjeton(tarjeton);
                resultado = tarjeton;
            }
            dispose();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
