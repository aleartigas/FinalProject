package interfaz;

import enums.TipoMedicamento;
import gestor.Farmacia;
import modelo.Medicamento;

import javax.swing.*;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;

import util.Validaciones;

@SuppressWarnings("serial")
public class VentanaRegistroMedicamento extends JFrame {
    private Farmacia farmacia;
    private JTextField txtNombre, txtPresentacion, txtPrecio, txtCantidad;
    private JComboBox<TipoMedicamento> cbTipo;

    public VentanaRegistroMedicamento(Farmacia farmacia) {
        setFarmacia(farmacia);
        initComponents();
        EstiloInterfaz.aplicar(this, 15);
    }

    public void setFarmacia(Farmacia farmacia) {
        this.farmacia = farmacia;
    }

    public void initComponents() {
        setTitle("Registrar Medicamento");
        setSize(900, 600);
        setLocationRelativeTo(null);
        setLayout(new GridLayout(6, 2, 5, 5));

        add(new JLabel("Nombre Común:"));
        txtNombre = new JTextField();
        add(txtNombre);

        add(new JLabel("Presentación:"));
        txtPresentacion = new JTextField();
        add(txtPresentacion);

        add(new JLabel("Precio:"));
        txtPrecio = new JTextField();
        add(txtPrecio);

        add(new JLabel("Cantidad:"));
        txtCantidad = new JTextField();
        add(txtCantidad);

        add(new JLabel("Tipo:"));
        cbTipo = new JComboBox<TipoMedicamento>(TipoMedicamento.values());
        add(cbTipo);

        JButton btnGuardar = new JButton("Guardar");
        add(new JLabel());
        add(btnGuardar);

        btnGuardar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evt) {
                guardarMedicamento();
            }
        });
    }

    public void guardarMedicamento() {
        try {
            String nombre = Validaciones.nombreMedicamento(txtNombre.getText(), "El nombre común del medicamento");
            String presentacion = Validaciones.presentacion(txtPresentacion.getText());
            double precio = Validaciones.decimalPositivo(txtPrecio.getText(), "El precio");
            int cantidad = Validaciones.enteroPositivo(txtCantidad.getText(), "La cantidad");
            TipoMedicamento tipo = (TipoMedicamento) cbTipo.getSelectedItem();

            Medicamento med = new Medicamento(nombre, nombre, presentacion, precio, tipo,100, 20, cantidad, LocalDate.now(), 
            		          LocalDate.now().plusYears(1));
            
            farmacia.registrarMedicamento(med);

            JOptionPane.showMessageDialog(this, "¡Medicamento registrado con éxito!");
            this.dispose();

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
