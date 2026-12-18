package app;

import gestor.Farmacia;
import interfaz.VentanaPrincipal;

import javax.swing.SwingUtilities;

public class Main {

    public static void main(String[] args) {
        final Farmacia farmacia = new Farmacia("Farmacia Central", "Calle 23 #456");
        farmacia.instancias();

        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new VentanaPrincipal(farmacia).setVisible(true);
            }
        });
    }
}
