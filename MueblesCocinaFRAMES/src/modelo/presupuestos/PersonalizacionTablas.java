package modelo.presupuestos;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

public final class PersonalizacionTablas {

    private PersonalizacionTablas() {}

    public static DefaultTableModel formatoCotizacion(JTable tabla) {

        DefaultTableModel modeloCliente = new DefaultTableModel(
                new Object[][]{
                    {"",  "Cotización de cocina", ""},
                    {"",  "A. Costo del Mobiliario", ""},
                    {"1", "Mobiliario", "₡0,00"},
                    {"",  "Descuento", "₡0,00"},
                    {"",  "Transporte e instalación", "₡0,00"},
                    {"",  "Otros", "₡0,00"},
                    {"",  "Subtotal", "₡0,00"},
                    {"",  "IVA", "₡0,00"},
                    {"",  "Total", "₡0,00"},
                    {"",  "B. Costo del Sobre o Encimera IVI", ""},
                    {"",  "Sobre o Encimera (mL)", "₡0,00"},
                    {"",  ".Salpicadero alto (mL)", "₡0,00"},
                    {"",  "Sobre de Isla (mL)", "₡0,00"},
                    {"",  ".Cascada (mL)", "₡0,00"},
                    {"",  ".Contratapa (mL)", "₡0,00"},
                    {"",  "Hueco Brillado", "₡0,00"},
                    {"",  "Transporte", "₡0,00"},
                    {"",  "Total", "₡0,00"},
                    {"",  "Total", "₡0,00"}
                },
                new Object[]{"", "Cotización de cocina", ""}
        ) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };

        tabla.setModel(modeloCliente);
        tabla.getTableHeader().setUI(null); // ocultar encabezado

        tabla.getColumnModel().getColumn(0).setPreferredWidth(35);
        tabla.getColumnModel().getColumn(1).setPreferredWidth(240);
        tabla.getColumnModel().getColumn(2).setPreferredWidth(120);

        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {

                JLabel c = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

                // Alineación por columna
                if (column == 0) c.setHorizontalAlignment(SwingConstants.CENTER);
                else if (column == 2) c.setHorizontalAlignment(SwingConstants.RIGHT);
                else c.setHorizontalAlignment(SwingConstants.LEFT);

                // Estilos por fila
                if (row == 0 || row == 18) {
                    c.setFont(new Font("Calibri", Font.BOLD, 16));
                    c.setBackground(new Color(255, 192, 0));
                    c.setForeground(Color.BLACK);
                    c.setHorizontalAlignment(SwingConstants.CENTER);
                } else if (row == 1 || row == 9) {
                    c.setFont(c.getFont().deriveFont(Font.BOLD));
                    c.setBackground(new Color(95, 95, 95));
                    c.setForeground(Color.WHITE);
                    c.setHorizontalAlignment(SwingConstants.CENTER);
                } else if (row == 8 || row == 17) {
                    c.setFont(c.getFont().deriveFont(Font.BOLD));
                    c.setBackground(new Color(208, 206, 206));
                    c.setForeground(Color.BLACK);
                } else {
                    c.setFont(c.getFont().deriveFont(Font.PLAIN));
                    c.setBackground(Color.WHITE);
                    c.setForeground(Color.BLACK);
                }

                return c;
            }
        };

        for (int i = 0; i < tabla.getColumnCount(); i++) {
            tabla.getColumnModel().getColumn(i).setCellRenderer(renderer);
        }

        return modeloCliente; // por si luego quiere actualizar valores con setValueAt
    }
}
