package com.mycompany.proyecto.java.vistas;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.KeyStroke;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingUtilities;

/**
 * Antes de exportar a Excel: «¿Desea escribir su interpretación?». Un cuadro de texto y un botón
 * «+» para agregar otra interpretación (cada una se exporta en su propio cuadro).
 */
class DialogoInterpretacion extends JDialog {

    private final JPanel lista = new JPanel();
    private final List<JTextArea> cuadros = new ArrayList<>();
    private final JScrollPane scroll;
    private List<String> resultado;

    DialogoInterpretacion(Component padre, String herramienta) {
        super(SwingUtilities.getWindowAncestor(padre), "Exportar a Excel · " + herramienta, ModalityType.APPLICATION_MODAL);

        JLabel pregunta = new JLabel("¿Desea escribir su interpretación?");
        pregunta.setFont(pregunta.getFont().deriveFont(Font.BOLD, 15f));
        JLabel detalle = new JLabel("<html>Se agregará al final del Excel, cada una en su propio cuadro. "
                + "Puedes dejarla en blanco y exportar solo los resultados.</html>");
        detalle.setForeground(VentanaInicio.TEXTO_SUAVE);
        JPanel cabecera = new JPanel();
        cabecera.setLayout(new BoxLayout(cabecera, BoxLayout.Y_AXIS));
        pregunta.setAlignmentX(LEFT_ALIGNMENT);
        detalle.setAlignmentX(LEFT_ALIGNMENT);
        cabecera.add(pregunta);
        cabecera.add(Box.createVerticalStrut(4));
        cabecera.add(detalle);
        cabecera.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

        lista.setLayout(new BoxLayout(lista, BoxLayout.Y_AXIS));
        scroll = new JScrollPane(lista, ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED, ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.setPreferredSize(new Dimension(560, 300));

        JButton mas = new JButton("+");
        mas.setFont(mas.getFont().deriveFont(Font.BOLD, 16f));
        mas.setToolTipText("Agregar otra interpretación");
        mas.addActionListener(e -> agregar());
        JLabel lblMas = new JLabel("Agregar otra interpretación");
        lblMas.setForeground(VentanaInicio.TEXTO_SUAVE);
        JPanel filaMas = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 6));
        filaMas.add(mas);
        filaMas.add(lblMas);

        JButton cancelar = new JButton("Cancelar");
        cancelar.addActionListener(e -> dispose());
        JButton exportar = new JButton("Exportar");
        exportar.setFont(exportar.getFont().deriveFont(Font.BOLD));
        exportar.addActionListener(e -> aceptar());
        JPanel pie = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        pie.add(cancelar);
        pie.add(exportar);

        JPanel centro = new JPanel(new BorderLayout());
        centro.add(scroll, BorderLayout.CENTER);
        centro.add(filaMas, BorderLayout.SOUTH);

        JPanel raiz = new JPanel(new BorderLayout(0, 8));
        raiz.setBorder(BorderFactory.createEmptyBorder(16, 18, 14, 18));
        raiz.add(cabecera, BorderLayout.NORTH);
        raiz.add(centro, BorderLayout.CENTER);
        raiz.add(pie, BorderLayout.SOUTH);
        setContentPane(raiz);
        getRootPane().setDefaultButton(exportar);
        getRootPane().registerKeyboardAction(e -> dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);

        agregar();
        pack();
        setMinimumSize(getSize());
        setLocationRelativeTo(padre);
    }

    /** Muestra el diálogo; devuelve las interpretaciones (puede estar vacía) o null si se canceló. */
    List<String> mostrar() {
        setVisible(true);
        return resultado;
    }

    /** Agrega un cuadro de interpretación (botón +). */
    void agregar() {
        JTextArea area = new JTextArea(4, 40);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setMargin(new java.awt.Insets(6, 8, 6, 8));
        // Tab pasa al siguiente control en vez de escribir un tabulador.
        area.setFocusTraversalKeys(java.awt.KeyboardFocusManager.FORWARD_TRAVERSAL_KEYS, null);
        area.setFocusTraversalKeys(java.awt.KeyboardFocusManager.BACKWARD_TRAVERSAL_KEYS, null);
        cuadros.add(area);
        reconstruir();
        SwingUtilities.invokeLater(() -> {
            area.requestFocusInWindow();
            area.scrollRectToVisible(area.getBounds());
            scroll.getVerticalScrollBar().setValue(scroll.getVerticalScrollBar().getMaximum());
        });
    }

    private void quitar(JTextArea area) {
        cuadros.remove(area);
        if (cuadros.isEmpty()) agregar();
        else reconstruir();
    }

    private void reconstruir() {
        lista.removeAll();
        for (int i = 0; i < cuadros.size(); i++) {
            JTextArea area = cuadros.get(i);
            JLabel titulo = new JLabel("Interpretación " + (i + 1));
            titulo.setFont(titulo.getFont().deriveFont(Font.BOLD));
            titulo.setForeground(VentanaInicio.ACENTO);
            JPanel cabeza = new JPanel(new BorderLayout());
            cabeza.add(titulo, BorderLayout.WEST);
            if (cuadros.size() > 1) {
                JButton menos = new JButton("−");
                menos.setToolTipText("Quitar esta interpretación");
                menos.addActionListener(e -> quitar(area));
                cabeza.add(menos, BorderLayout.EAST);
            }
            JPanel cuadro = new JPanel(new BorderLayout(0, 4));
            cuadro.setBorder(BorderFactory.createEmptyBorder(0, 0, 12, 4));
            cuadro.add(cabeza, BorderLayout.NORTH);
            JScrollPane sp = new JScrollPane(area);
            sp.setPreferredSize(new Dimension(500, 92));
            cuadro.add(sp, BorderLayout.CENTER);
            cuadro.setAlignmentX(LEFT_ALIGNMENT);
            cuadro.setMaximumSize(new Dimension(Integer.MAX_VALUE, cuadro.getPreferredSize().height));
            lista.add(cuadro);
        }
        lista.revalidate();
        lista.repaint();
    }

    void aceptar() {
        resultado = new ArrayList<>();
        for (JTextArea a : cuadros) if (!a.getText().isBlank()) resultado.add(a.getText().strip());
        dispose();
    }

    // ---- acceso para pruebas ----

    List<JTextArea> getCuadros() {
        return cuadros;
    }
}
