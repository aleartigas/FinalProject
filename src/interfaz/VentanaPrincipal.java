package interfaz;

import gestor.Farmacia;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

@SuppressWarnings("serial")
public class VentanaPrincipal extends JFrame {
    private Farmacia farmacia;
    private JLabel lblTitulo;
    private JLabel lblSubtitulo;
    private JLabel lblAutores;

    public VentanaPrincipal(Farmacia farmacia) {
        setFarmacia(farmacia);
        initComponents();
        EstiloInterfaz.aplicar(this, 16);
        ajustarPresentacion();
    }

    public void setFarmacia(Farmacia farmacia) {
        this.farmacia = farmacia;
    }

    public void initComponents() {
        setTitle("Sistema de Gestión de Farmacias - Enunciado 10");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 760);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JPanel cabecera = new JPanel(new GridLayout(3, 1, 2, 2));
        cabecera.setBackground(new Color(31, 78, 121));
        cabecera.setBorder(new EmptyBorder(18, 20, 18, 20));

        lblTitulo = new JLabel("Sistema de Gestión de Farmacias", SwingConstants.CENTER);
        lblSubtitulo = new JLabel("Enunciado 10: Gestión de proceso en las farmacias", SwingConstants.CENTER);
        lblAutores = new JLabel("Enrique Alejandro Artigas Núñez y Mauricio Alaiza Martínez", SwingConstants.CENTER);
        lblTitulo.setForeground(Color.WHITE);
        lblSubtitulo.setForeground(new Color(220, 235, 250));
        lblAutores.setForeground(new Color(220, 235, 250));

        cabecera.add(lblTitulo);
        cabecera.add(lblSubtitulo);
        cabecera.add(lblAutores);
        add(cabecera, BorderLayout.NORTH);

        JPanel panelBotones = new JPanel(new GridLayout(4, 1, 12, 12));
        panelBotones.setBorder(new EmptyBorder(25, 180, 20, 180));

        JButton btnRegistros = new JButton("1. Registros");
        JButton btnReportes = new JButton("2. Mostrar Reportes");
        JButton btnDatos = new JButton("3. Mostrar todos los Datos");
        JButton btnSalir = new JButton("4. Salir");

        btnRegistros.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evt) {
                VentanaRegistros ventana = new VentanaRegistros(farmacia);
                ventana.setVisible(true);
            }
        });

        btnReportes.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evt) {
                VentanaMenuReportes ventana = new VentanaMenuReportes(farmacia);
                ventana.setVisible(true);
            }
        });

        btnDatos.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evt) {
                VentanaDatos ventana = new VentanaDatos(farmacia);
                ventana.setVisible(true);
            }
        });

        btnSalir.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evt) {
                salir();
            }
        });

        panelBotones.add(btnRegistros);
        panelBotones.add(btnReportes);
        panelBotones.add(btnDatos);
        panelBotones.add(btnSalir);
        add(panelBotones, BorderLayout.CENTER);

        JLabel lblPie = new JLabel("Seleccione una opción para comenzar", SwingConstants.CENTER);
        lblPie.setBorder(new EmptyBorder(0, 10, 14, 10));
        add(lblPie, BorderLayout.SOUTH);
    }

    private void ajustarPresentacion() {
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 30));
        lblSubtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 19));
        lblAutores.setFont(new Font("Segoe UI", Font.ITALIC, 14));
    }

    private void salir() {
        int respuesta = JOptionPane.showConfirmDialog(this,
                "¿Desea salir del sistema?", "Salir",
                JOptionPane.YES_NO_OPTION);
        if (respuesta == JOptionPane.YES_OPTION) {
            dispose();
            System.exit(0);
        }
    }
}
