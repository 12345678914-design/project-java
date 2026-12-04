package com.mycompany.proyecto.java.vistas;

import com.mycompany.proyecto.java.logica.ExtractorVariables;
import com.mycompany.proyecto.java.logica.LectorDocumento;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.io.File;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JToggleButton;
import javax.swing.SwingConstants;
import javax.swing.WindowConstants;

/**
 * Ventana de herramientas: menú lateral con "Menú Principal" (variables y tablas confirmadas,
 * editables y creables) y un botón por cada fórmula. Cada fórmula se calcula con las variables
 * elegidas y muestra el resultado a la derecha. "Ver documento" abre el contenido en un JDialog.
 */
public class VentanaHerramientas extends JFrame {

    static final String MENU_PRINCIPAL = "Menú Principal";

    private final File documento;
    private final List<LectorDocumento.Bloque> bloques;
    private final PanelVariables panelVariables = new PanelVariables(MENU_PRINCIPAL,
            "Variables extraídas del documento. Corrígelas o crea nuevas: las fórmulas las usarán.");
    private final List<Herramienta> herramientas = CatalogoHerramientas.todas();
    private final Map<String, PanelFormula> paneles = new HashMap<>();
    private final Map<String, JToggleButton> botones = new HashMap<>();
    private final JPanel contenido = new JPanel(new BorderLayout());
    private JDialog dialogoDocumento;

    public VentanaHerramientas(File documento, List<LectorDocumento.Bloque> bloques,
            List<ExtractorVariables.Variable> variables, List<ExtractorVariables.TablaVariable> tablas) {
        super("XProcess - Herramientas - " + documento.getName());
        this.documento = documento;
        this.bloques = bloques == null ? List.of() : bloques;
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);

        panelVariables.cargar(variables, tablas);
        panelVariables.setEstado(variables.size() + (variables.size() == 1 ? " variable · " : " variables · ")
                + tablas.size() + (tablas.size() == 1 ? " tabla" : " tablas"), VentanaInicio.ACENTO);

        JPanel raiz = new JPanel(new BorderLayout());
        raiz.setBackground(VentanaInicio.FONDO);
        raiz.add(crearBarraSuperior(), BorderLayout.NORTH);
        raiz.add(crearMenuLateral(), BorderLayout.WEST);
        contenido.setBackground(VentanaInicio.FONDO);
        raiz.add(contenido, BorderLayout.CENTER);
        setContentPane(raiz);
        setMinimumSize(new Dimension(960, 600));
        setSize(1320, 780);
        setExtendedState(getExtendedState() | MAXIMIZED_BOTH);

        mostrar(MENU_PRINCIPAL);
    }

    private JPanel crearBarraSuperior() {
        JPanel barra = new JPanel(new BorderLayout());
        barra.setBackground(EntornoTrabajo.PANEL);
        barra.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));
        JLabel titulo = new JLabel("XProcess  ·  Herramientas  ·  " + documento.getName());
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 15f));
        titulo.setForeground(VentanaInicio.TEXTO);
        barra.add(titulo, BorderLayout.WEST);

        JButton verDocumento = new JButton("Ver documento");
        verDocumento.setToolTipText("Abre el contenido del documento en una ventana aparte");
        verDocumento.addActionListener(e -> verDocumento());
        JButton cambiar = new JButton("Cambiar documento");
        cambiar.addActionListener(e -> {
            VentanaInicio inicio = new VentanaInicio();
            inicio.setLocationRelativeTo(this);
            inicio.setVisible(true);
            dispose();
        });
        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        acciones.setOpaque(false);
        acciones.add(verDocumento);
        acciones.add(cambiar);
        barra.add(acciones, BorderLayout.EAST);
        return barra;
    }

    private JComponent crearMenuLateral() {
        JPanel menu = new UiUtil.PanelAjustadoAlAncho();
        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));
        menu.setBackground(EntornoTrabajo.PANEL);
        menu.setBorder(BorderFactory.createEmptyBorder(10, 10, 14, 10));
        ButtonGroup grupo = new ButtonGroup();

        JToggleButton principal = botonMenu(MENU_PRINCIPAL, grupo);
        principal.setFont(principal.getFont().deriveFont(Font.BOLD, 14f));
        principal.setToolTipText("Todas las variables y tablas extraídas");
        menu.add(principal);

        String unidad = null;
        for (Herramienta h : herramientas) {
            if (!h.unidad.equals(unidad)) {
                unidad = h.unidad;
                menu.add(Box.createVerticalStrut(12));
                JLabel l = new JLabel(unidad);
                l.setFont(l.getFont().deriveFont(Font.BOLD, 12.5f));
                l.setForeground(VentanaInicio.ACENTO);
                l.setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));
                l.setAlignmentX(Component.LEFT_ALIGNMENT);
                menu.add(l);
            }
            JToggleButton b = botonMenu(h.nombre, grupo);
            b.setToolTipText(h.descripcion);
            menu.add(b);
            menu.add(Box.createVerticalStrut(3));
        }
        JComponent scroll = UiUtil.scrollVertical(menu);
        scroll.setPreferredSize(new Dimension(250, 0));
        scroll.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, new Color(0x44, 0x47, 0x5A)));
        return scroll;
    }

    private JToggleButton botonMenu(String nombre, ButtonGroup grupo) {
        JToggleButton b = new JToggleButton(nombre);
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        b.setAlignmentX(Component.LEFT_ALIGNMENT);
        b.addActionListener(e -> mostrar(nombre));
        grupo.add(b);
        botones.put(nombre, b);
        return b;
    }

    /** Muestra Menú Principal o la fórmula con ese nombre. Devuelve el panel de la fórmula (null para Menú Principal). */
    PanelFormula mostrar(String nombre) {
        contenido.removeAll();
        PanelFormula panel = null;
        if (MENU_PRINCIPAL.equals(nombre)) {
            contenido.add(panelVariables, BorderLayout.CENTER);
        } else {
            Herramienta h = herramientas.stream().filter(x -> x.nombre.equals(nombre)).findFirst()
                    .orElseThrow(() -> new IllegalArgumentException("No existe la herramienta " + nombre));
            panel = paneles.computeIfAbsent(nombre, k -> new PanelFormula(h, panelVariables));
            panel.refrescar();
            contenido.add(panel, BorderLayout.CENTER);
        }
        JToggleButton b = botones.get(nombre);
        if (b != null) b.setSelected(true);
        contenido.revalidate();
        contenido.repaint();
        return panel;
    }

    /** Abre (o trae al frente) el JDialog con el contenido del documento. */
    void verDocumento() {
        if (dialogoDocumento == null || !dialogoDocumento.isDisplayable()) {
            dialogoDocumento = VisorDocumento.crearDialogo(this, documento.getName(), bloques);
        }
        dialogoDocumento.setVisible(true);
        dialogoDocumento.toFront();
    }

    JDialog getDialogoDocumento() {
        return dialogoDocumento;
    }

    PanelVariables getPanelVariables() {
        return panelVariables;
    }

    List<Herramienta> getHerramientas() {
        return herramientas;
    }

    File getDocumento() {
        return documento;
    }
}
