package com.mycompany.proyecto.java.vistas;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Rectangle;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.Scrollable;
import javax.swing.SwingUtilities;

/** Utilidades de interfaz compartidas por las ventanas de XProcess. */
final class UiUtil {

    private UiUtil() {
    }

    static JPanel encabezado(String titulo, String detalle) {
        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.setBackground(VentanaInicio.FONDO);
        p.setBorder(BorderFactory.createEmptyBorder(14, 16, 8, 16));
        JLabel t = new JLabel(titulo);
        t.setFont(t.getFont().deriveFont(Font.BOLD, 16f));
        t.setForeground(VentanaInicio.TEXTO);
        p.add(t, BorderLayout.NORTH);
        if (detalle != null) {
            JLabel d = new JLabel(detalle);
            d.setForeground(VentanaInicio.TEXTO_SUAVE);
            p.add(d, BorderLayout.CENTER);
        }
        return p;
    }

    static JLabel subtitulo(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(l.getFont().deriveFont(Font.BOLD, 14f));
        l.setForeground(VentanaInicio.ACENTO);
        l.setBorder(BorderFactory.createEmptyBorder(6, 0, 6, 0));
        return l;
    }

    /** Fila de componentes que no se estira en vertical dentro de un BoxLayout. */
    static JPanel fila(Component... comps) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0)) {
            @Override
            public Dimension getMaximumSize() {
                return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
            }
        };
        p.setOpaque(false);
        for (Component c : comps) p.add(c);
        return p;
    }

    /** Rejilla de botones del mismo ancho que no se estira en vertical. */
    static JPanel rejilla(int filas, int cols, Component... comps) {
        JPanel p = new JPanel(new java.awt.GridLayout(filas, cols, 6, 6)) {
            @Override
            public Dimension getMaximumSize() {
                return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
            }
        };
        p.setOpaque(false);
        for (Component c : comps) p.add(c);
        return p;
    }

    static <T extends JComponent> T alinear(T c) {
        c.setAlignmentX(Component.LEFT_ALIGNMENT);
        return c;
    }

    static void detenerEdicion(JTable t) {
        if (t.isEditing() && t.getCellEditor() != null) t.getCellEditor().stopCellEditing();
    }

    /** Ajusta el alto visible de una tabla a sus filas (hasta un máximo) para que no quede espacio vacío. */
    static void ajustarAlto(JTable t, int maxFilas) {
        int filas = Math.max(2, Math.min(maxFilas, t.getRowCount()));
        t.setPreferredScrollableViewportSize(new Dimension(t.getPreferredScrollableViewportSize().width, filas * t.getRowHeight()));
        Component sc = SwingUtilities.getAncestorOfClass(JScrollPane.class, t);
        if (sc != null) {
            sc.setMaximumSize(new Dimension(Integer.MAX_VALUE, filas * t.getRowHeight() + t.getTableHeader().getPreferredSize().height + 4));
            sc.revalidate();
        }
    }

    static int indiceEn(Container cont, Component comp) {
        for (int i = 0; i < cont.getComponentCount(); i++) if (cont.getComponent(i) == comp) return i;
        return -1;
    }

    static String columna(int c) {
        return "Col " + (c + 1);
    }

    static String texto(Object o) {
        return o == null ? "" : o.toString().trim();
    }

    static JScrollPane scrollVertical(JComponent contenido) {
        JScrollPane scroll = new JScrollPane(contenido);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(contenido.isOpaque() ? contenido.getBackground() : VentanaInicio.FONDO);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        return scroll;
    }

    /** Panel que dentro de un JScrollPane toma el ancho visible (solo hay desplazamiento vertical). */
    static class PanelAjustadoAlAncho extends JPanel implements Scrollable {
        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle r, int orientacion, int dir) {
            return 16;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle r, int orientacion, int dir) {
            return Math.max(16, r.height - 32);
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return false;
        }
    }
}
