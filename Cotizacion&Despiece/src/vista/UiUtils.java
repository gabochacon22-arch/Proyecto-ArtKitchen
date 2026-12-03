package vista;

import java.awt.BorderLayout;
import java.awt.Container;
import java.awt.Dimension;
import javax.swing.JInternalFrame;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

public final class UiUtils {

    private UiUtils() {}

    /**
     * Envuelve el contenido actual de un JInternalFrame en un JScrollPane
     * para que nunca se recorte en pantallas pequeñas o al redimensionar.
     */
    public static void hacerDesplazable(JInternalFrame frame, int anchoMinimoContenido, int altoMinimoContenido) {
        Container contenidoActual = frame.getContentPane();
        contenidoActual.setPreferredSize(new Dimension(anchoMinimoContenido, altoMinimoContenido));

        JScrollPane scroll = new JScrollPane(contenidoActual);
        scroll.setBorder(null);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        scroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.getHorizontalScrollBar().setUnitIncrement(16);

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.add(scroll, BorderLayout.CENTER);
        frame.setContentPane(wrapper);
        frame.revalidate();
    }
}