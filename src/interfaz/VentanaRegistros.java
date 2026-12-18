package interfaz;

import gestor.Farmacia;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

@SuppressWarnings("serial")
public class VentanaRegistros extends JFrame {
    private Farmacia farmacia;

    public VentanaRegistros(Farmacia farmacia) {
        setFarmacia(farmacia);
        initComponents();
        EstiloInterfaz.aplicar(this, 15);
    }

    public void setFarmacia(Farmacia farmacia) {
        this.farmacia = farmacia;
    }

    private void initComponents() {
        setTitle("Registros - Sistema de Gestión de Farmacias");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1050, 720);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JPanel contenido = new JPanel(new BorderLayout(12, 12));
        contenido.setBorder(new EmptyBorder(12, 18, 8, 18));

        JPanel panelDatos = new JPanel(new GridLayout(3, 2, 10, 10));
        panelDatos.setBorder(BorderFactory.createTitledBorder("Registrar datos"));

        JButton btnMedicamento = new JButton("Registrar medicamento");
        JButton btnMedico = new JButton("Registrar médico");
        JButton btnPaciente = new JButton("Registrar paciente");
        JButton btnControlado = new JButton("Registrar paciente controlado");
        JButton btnNucleo = new JButton("Registrar núcleo familiar");
        JButton btnTarjeton = new JButton("Registrar tarjetón");

        btnMedicamento.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evt) {
                VentanaRegistroMedicamento ventana = new VentanaRegistroMedicamento(farmacia);
                ventana.setVisible(true);
            }
        });

        btnMedico.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evt) {
                abrirManual(VentanaManual.Modo.MEDICO);
            }
        });

        btnPaciente.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evt) {
                abrirManual(VentanaManual.Modo.PACIENTE);
            }
        });

        btnControlado.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evt) {
                abrirManual(VentanaManual.Modo.PACIENTE_CONTROLADO);
            }
        });

        btnNucleo.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evt) {
                abrirManual(VentanaManual.Modo.NUCLEO);
            }
        });

        btnTarjeton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evt) {
                abrirManual(VentanaManual.Modo.TARJETON);
            }
        });

        panelDatos.add(btnMedicamento);
        panelDatos.add(btnMedico);
        panelDatos.add(btnPaciente);
        panelDatos.add(btnControlado);
        panelDatos.add(btnNucleo);
        panelDatos.add(btnTarjeton);

        JPanel panelVentas = new JPanel(new GridLayout(2, 2, 10, 10));
        panelVentas.setBorder(BorderFactory.createTitledBorder("Realizar ventas"));

        JButton btnVentaLiberada = new JButton("Venta liberada");
        JButton btnVentaPrescripcion = new JButton("Venta con prescripción");
        JButton btnVentaTarjeton = new JButton("Venta por tarjetón");
        JButton btnAlmohadillas = new JButton("Venta de almohadillas");

        btnVentaLiberada.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evt) {
                VentanaVentaLiberada ventana = new VentanaVentaLiberada(farmacia);
                ventana.setVisible(true);
            }
        });

        btnVentaPrescripcion.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evt) {
                VentanaVentaPrescripcion ventana = new VentanaVentaPrescripcion(farmacia);
                ventana.setVisible(true);
            }
        });

        btnVentaTarjeton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evt) {
                VentanaVentaTarjeton ventana = new VentanaVentaTarjeton(farmacia);
                ventana.setVisible(true);
            }
        });

        btnAlmohadillas.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evt) {
                VentanaAlmohadillas ventana = new VentanaAlmohadillas(farmacia);
                ventana.setVisible(true);
            }
        });

        panelVentas.add(btnVentaLiberada);
        panelVentas.add(btnVentaPrescripcion);
        panelVentas.add(btnVentaTarjeton);
        panelVentas.add(btnAlmohadillas);

        contenido.add(panelDatos, BorderLayout.NORTH);
        contenido.add(panelVentas, BorderLayout.CENTER);
        add(contenido, BorderLayout.CENTER);

        JPanel sur = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnGestion = new JButton("Modificar / eliminar registros");
        JButton btnCerrar = new JButton("Cerrar");
        btnGestion.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evt) {
                VentanaGestion ventana = new VentanaGestion(farmacia);
                ventana.setVisible(true);
            }
        });
        sur.add(btnGestion);
        sur.add(btnCerrar);
        btnCerrar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evt) {
                dispose();
            }
        });
        add(sur, BorderLayout.SOUTH);
    }

    private void abrirManual(VentanaManual.Modo modo) {
        VentanaManual ventana = new VentanaManual(this, farmacia, modo);
        ventana.setVisible(true);
    }
}
