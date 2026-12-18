package interfaz;

import gestor.Farmacia;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

@SuppressWarnings("serial")
public class VentanaMenuReportes extends JFrame {
    private Farmacia farmacia;

    public VentanaMenuReportes(Farmacia farmacia) {
        setFarmacia(farmacia);
        initComponents();
        EstiloInterfaz.aplicar(this, 15);
    }

    public void setFarmacia(Farmacia farmacia) {
        this.farmacia = farmacia;
    }

    private void initComponents() {
        setTitle("Mostrar Reportes - Sistema de Gestión de Farmacias");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(900, 650);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JLabel titulo = new JLabel("Seleccione el reporte que desea consultar", SwingConstants.CENTER);
        titulo.setBorder(new EmptyBorder(18, 10, 5, 10));
        add(titulo, BorderLayout.NORTH);

        JPanel panelBotones = new JPanel(new GridLayout(4, 1, 10, 10));
        panelBotones.setBorder(new EmptyBorder(15, 80, 15, 80));

        JButton btnR1 = new JButton("R1. Medicamentos con menor existencia");
        JButton btnR2 = new JButton("R2. Ventas del mes por tipo");
        JButton btnR3 = new JButton("R3. Pacientes controlados");
        JButton btnR4 = new JButton("R4. Núcleos familiares");

        btnR1.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evt) {
                abrirReporte(0);
            }
        });

        btnR2.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evt) {
                abrirReporte(1);
            }
        });

        btnR3.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evt) {
                abrirReporte(2);
            }
        });

        btnR4.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evt) {
                abrirReporte(3);
            }
        });

        panelBotones.add(btnR1);
        panelBotones.add(btnR2);
        panelBotones.add(btnR3);
        panelBotones.add(btnR4);
        add(panelBotones, BorderLayout.CENTER);

        JPanel sur = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnCerrar = new JButton("Cerrar");
        btnCerrar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evt) {
                dispose();
            }
        });
        sur.add(btnCerrar);
        add(sur, BorderLayout.SOUTH);
    }

    private void abrirReporte(int indice) {
        VentanaReportes ventana = new VentanaReportes(farmacia, indice);
        ventana.setVisible(true);
    }
}
