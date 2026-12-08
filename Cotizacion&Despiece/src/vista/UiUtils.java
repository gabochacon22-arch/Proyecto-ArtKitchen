package vista;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Image;
import java.awt.Rectangle;
import javax.swing.JInternalFrame;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JViewport;
import javax.swing.Scrollable;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;

public final class UiUtils {

    private UiUtils() {}

    /**
     * Panel contenedor que se estira al ancho/alto disponible en pantallas grandes (21")
     * y activa scroll automáticamente en pantallas pequeñas (13") sin recortar controles.
     */
    private static class PanelResponsivo extends JPanel implements Scrollable {
        PanelResponsivo(Component contenido) {
            super(new BorderLayout());
            add(contenido, BorderLayout.CENTER);
        }

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
            return 24;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
            return 96;
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            Container parent = getParent();
            return parent instanceof JViewport && parent.getWidth() >= getPreferredSize().width;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            Container parent = getParent();
            return parent instanceof JViewport && parent.getHeight() >= getPreferredSize().height;
        }
    }

    /**
     * Úsalo en JInternalFrame sin pestañas (Ifrm_ModulosCreados, Ifrm_editarBaseDeDatos,
     * Ifrm_EditorPreciosMateriales, ifrm_closetsInternas).
     */
    public static void hacerDesplazable(JInternalFrame frame) {
        Container contenido = frame.getContentPane();
        JScrollPane scroll = crearScroll(contenido);

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.add(scroll, BorderLayout.CENTER);
        frame.setContentPane(wrapper);
        frame.revalidate();
    }

    /**
     * Úsalo para envolver una pestaña específica de un JTabbedPane
     * (por ejemplo, la pestaña 0 "Cocina" en Ifrm_CrearModulos).
     */
    public static void envolverTabConScroll(JTabbedPane tabs, int index) {
        if (index < 0 || index >= tabs.getTabCount()) return;
        Component comp = tabs.getComponentAt(index);
        if (comp instanceof JScrollPane) return;

        // Quita restricciones artificiales si el .form tenía preferredSize menor al real
        tabs.setPreferredSize(null);

        String titulo = tabs.getTitleAt(index);
        javax.swing.Icon icono = tabs.getIconAt(index);
        String tip = tabs.getToolTipTextAt(index);

        tabs.removeTabAt(index);
        tabs.insertTab(titulo, icono, crearScroll(comp), tip, index);
        tabs.setSelectedIndex(index);
    }

    private static JScrollPane crearScroll(Component contenido) {
        JScrollPane scroll = new JScrollPane(new PanelResponsivo(contenido));
        scroll.setBorder(null);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        scroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scroll.getVerticalScrollBar().setUnitIncrement(24);
        scroll.getHorizontalScrollBar().setUnitIncrement(24);
        return scroll;
    }

    /**
     * Dibuja una imagen de fondo proporcional (estilo "cover") sin aplastarla
     * al redimensionar.
     */
    public static void dibujarFondoCover(Graphics g, Image img, Component comp) {
        if (img == null) {
            return;
        }
        int pw = comp.getWidth();
        int ph = comp.getHeight();
        int iw = img.getWidth(comp);
        int ih = img.getHeight(comp);
        if (pw <= 0 || ph <= 0 || iw <= 0 || ih <= 0) {
            return;
        }

        double escala = Math.max((double) pw / iw, (double) ph / ih);
        int nw = (int) Math.round(iw * escala);
        int nh = (int) Math.round(ih * escala);
        int x = (pw - nw) / 2;
        int y = (ph - nh) / 2;
        g.drawImage(img, x, y, nw, nh, comp);
    }

    public static void aplicarEstiloTarjeta(JPanel panel, int radioEsquinas, int opacidadAlpha) {
        panel.setOpaque(false);
        // Margen interno para que los textos y bordes no queden pegados al filo
        panel.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));

        panel.setUI(new javax.swing.plaf.basic.BasicPanelUI() {
            @Override
            public void paint(java.awt.Graphics g, javax.swing.JComponent c) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int w = c.getWidth();
                int h = c.getHeight();

                // Fondo color panel por defecto con transparencia (215 ≈ 84% opaco)
                g2.setColor(new Color(246, 247, 249, opacidadAlpha));
                g2.fillRoundRect(0, 0, w - 1, h - 1, radioEsquinas, radioEsquinas);

                // Borde sutil claro estilo glass/tarjeta
                g2.setColor(new Color(255, 255, 255, 200));
                g2.setStroke(new BasicStroke(1.2f));
                g2.drawRoundRect(0, 0, w - 1, h - 1, radioEsquinas, radioEsquinas);

                g2.dispose();
                super.paint(g, c);
            }
        });
    }
}