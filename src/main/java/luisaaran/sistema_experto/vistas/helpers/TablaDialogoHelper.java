package luisaaran.sistema_experto.vistas.helpers;

import java.awt.BorderLayout;
import java.util.List;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

/**
 * Utilidad sencilla para mostrar tablas en diálogos con renderizado de texto largo.
 * @author luisaAran
 */
public final class TablaDialogoHelper {
    private TablaDialogoHelper() {}

    /**
     * Crea y muestra un JDialog modal con una JTable y aplica renderizado de texto
     * largo a las columnas indicadas.
     * @param parent frame padre
     * @param titulo título del diálogo
     * @param columnas encabezados de tabla
     * @param filas filas como arreglos de objetos
     * @param columnasTexto indices de columnas a renderizar con área de texto
     */
    public static void mostrarTabla(JFrame parent, String titulo, String[] columnas, List<Object[]> filas, int[] columnasTexto) {
        DefaultTableModel model = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        for (Object[] fila : filas) {
            model.addRow(fila);
        }
        JTable tabla = new JTable(model);
        tabla.setRowHeight(26);
        if (columnasTexto != null) {
            for (int col : columnasTexto) {
                if (col >= 0 && col < tabla.getColumnModel().getColumnCount()) {
                    tabla.getColumnModel().getColumn(col).setCellRenderer(new RenderizadorTextoArea());
                }
            }
            ajustarAlturas(tabla, columnasTexto);
        }
        JDialog dialogo = new JDialog(parent, titulo, true);
        dialogo.getContentPane().setLayout(new BorderLayout());
        dialogo.getContentPane().add(new JScrollPane(tabla), BorderLayout.CENTER);
        dialogo.pack();
        dialogo.setLocationRelativeTo(parent);
        dialogo.setVisible(true);
    }

    private static void ajustarAlturas(JTable tabla, int[] columnasTexto) {
        for (int row = 0; row < tabla.getRowCount(); row++) {
            int maxHeight = tabla.getRowHeight();
            for (int col : columnasTexto) {
                if (col >= 0 && col < tabla.getColumnModel().getColumnCount()) {
                    int calc = tabla.prepareRenderer(tabla.getCellRenderer(row, col), row, col).getPreferredSize().height;
                    maxHeight = Math.max(maxHeight, calc);
                }
            }
            tabla.setRowHeight(row, maxHeight);
        }
    }
}
