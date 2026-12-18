package interfaz;

import gestor.Farmacia;
import modelo.NucleoFamiliar;
import modelo.VentaAlmohadilla;

import javax.swing.*;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import util.Validaciones;

@SuppressWarnings("serial")
public class VentanaAlmohadillas extends JFrame {
    private Farmacia farmacia;

    private JComboBox<NucleoFamiliar> cbNucleos;
    private JTextField txtPrecioUnitario;
    private JLabel lblDetalle;

    public VentanaAlmohadillas(Farmacia farmacia) {
        setFarmacia(farmacia);
        initComponents();
        EstiloInterfaz.aplicar(this, 15);
        actualizarDetalle();
    }

    public void setFarmacia(Farmacia farmacia) {
        this.farmacia = farmacia;
    }

    private void initComponents() {
        setTitle("Venta de Almohadillas Sanitarias");
        setSize(1100, 600);
        setLocationRelativeTo(null);
        setLayout(new GridLayout(5, 2, 6, 6));

        add(new JLabel("Núcleo familiar:"));
        cbNucleos = new JComboBox<NucleoFamiliar>();
        cbNucleos.setRenderer(new RendererNombre());
        cargarNucleos();
        add(cbNucleos);

        add(new JLabel("Núcleo manual:"));
        JButton btnNucleoManual = new JButton("Ingresar núcleo manualmente");
        add(btnNucleoManual);

        add(new JLabel("Precio unitario:"));
        txtPrecioUnitario = new JTextField("2.50");
        add(txtPrecioUnitario);

        lblDetalle = new JLabel("Beneficiarias: 0");
        add(lblDetalle);
        add(new JLabel());

        JButton btnVender = new JButton("Vender");
        JButton btnCancelar = new JButton("Cancelar");
        add(btnVender);
        add(btnCancelar);

        btnNucleoManual.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evt) {
                VentanaManual dialogo = new VentanaManual(VentanaAlmohadillas.this, farmacia, VentanaManual.Modo.NUCLEO);
                dialogo.setVisible(true);
                if (dialogo.getResultado() instanceof NucleoFamiliar) {
                    cargarNucleos();
                    cbNucleos.setSelectedItem(dialogo.getResultado());
                    actualizarDetalle();
                }
            }
        });

        cbNucleos.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evt) {
                actualizarDetalle();
            }
        });

        btnVender.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evt) {
                try {
                    vender();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(VentanaAlmohadillas.this,ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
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

    private void cargarNucleos() {
        NucleoFamiliar seleccionado = (NucleoFamiliar) cbNucleos.getSelectedItem();
        cbNucleos.removeAllItems();
        for (NucleoFamiliar n : farmacia.getNucleosFamiliares()) {
            cbNucleos.addItem(n);
        }
        if (seleccionado != null) {
            cbNucleos.setSelectedItem(seleccionado);
        }
    }

    private void actualizarDetalle() {
        NucleoFamiliar nucleo = (NucleoFamiliar) cbNucleos.getSelectedItem();
        if (nucleo == null) {
            lblDetalle.setText("No hay núcleos registrados");
            return;
        }
        lblDetalle.setText("Beneficiarias: " + nucleo.cantidadMujeresBeneficiadas() + " | ¿Recibió este mes?: "+ (farmacia.yaVendioAlmohadillasEsteMes(nucleo) ? "SÍ" : "NO"));
    }

    private void vender() throws Exception {
        NucleoFamiliar nucleo = (NucleoFamiliar) cbNucleos.getSelectedItem();
        if (nucleo == null) {
            throw new Exception("Debe seleccionar o ingresar un núcleo familiar");
        }

        double precioUnitario = Validaciones.decimalPositivo(txtPrecioUnitario.getText(), "El precio unitario");

        VentaAlmohadilla venta = farmacia.venderAlmohadillas(nucleo, precioUnitario);
        JOptionPane.showMessageDialog(this,"Venta de almohadillas realizada.\n"  + "Mujeres beneficiarias: " + venta.getCantidadMujeres()+ "\nTotal a pagar: $" + String.format("%.2f", venta.getMontoTotal()), "Venta realizada", JOptionPane.INFORMATION_MESSAGE);
        dispose();
    }
}
