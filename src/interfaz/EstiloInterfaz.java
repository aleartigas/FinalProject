package interfaz;

import java.awt.Component;
import java.awt.Container;
import java.awt.Font;

import javax.swing.JTable;

// Aumenta la letra de todas las ventanas para que se lean sin zoom. 
public final class EstiloInterfaz {
    private EstiloInterfaz() {
    }

    public static void aplicar(Component root, int tamano) {
        if (root == null) {
            return;
        }
        Font actual = root.getFont();
        String familia = actual == null ? Font.DIALOG : actual.getFamily();
        int estilo = actual == null ? Font.PLAIN : actual.getStyle();
        root.setFont(new Font(familia, estilo, tamano));

        if (root instanceof JTable) {
            JTable tabla = (JTable) root;
            tabla.setRowHeight(tamano + 12);
            configurarTabla(tabla);
        }

        if (root instanceof Container) {
            Container contenedor = (Container) root;
            for (int i = 0; i < contenedor.getComponentCount(); i++) {
                aplicar(contenedor.getComponent(i), tamano);
            }
        }
    }

    
    // Columnas validadas
    public static JTable configurarTabla(JTable tabla) {
        if (tabla != null) {
            if (tabla.getTableHeader() != null) {
                tabla.getTableHeader().setReorderingAllowed(false);
                tabla.getTableHeader().setResizingAllowed(false);
            }
            tabla.setDefaultEditor(Object.class, null);
            tabla.setDefaultEditor(Number.class, null);
        }
        return tabla;
    }
}
