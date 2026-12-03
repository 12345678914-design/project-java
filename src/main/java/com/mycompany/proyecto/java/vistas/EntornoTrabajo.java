package com.mycompany.proyecto.java.vistas;

import com.mycompany.proyecto.java.logica.ExtractorVariables;
import com.mycompany.proyecto.java.logica.LectorDocumento;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.HierarchyEvent;
import java.io.File;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JEditorPane;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSplitPane;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.WindowConstants;

/**
 * Entorno de trabajo: a la izquierda (2/3 del ancho) el contenido del documento;
 * a la derecha (1/3) las variables detectadas y las tablas, todo editable.
 * "Ver herramientas" confirma las variables y abre la ventana de fórmulas.
 */
public class EntornoTrabajo extends JFrame {

    static final Color PANEL = new Color(0x21, 0x22, 0x2C);

    private final File documento;
    private final JEditorPane visor = VisorDocumento.crearVisor();
    private final PanelVariables panelVariables = new PanelVariables("Variables del problema", "Doble clic para corregir.");
    private final JSplitPane division;
    private final JButton btnHerramientas = new JButton("Ver herramientas  →");
    private List<LectorDocumento.Bloque> bloques = List.of();

    public EntornoTrabajo(File documento) {
        super("XProcess - " + documento.getName());
        this.documento = documento;
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);

        division = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, crearPanelDocumento(), panelVariables);
        panelVariables.setMinimumSize(new Dimension(380, 0));
        division.setResizeWeight(2.0 / 3.0);
        division.setContinuousLayout(true);
        division.setBorder(null);
        // Al mostrarse, el contenido ocupa dos tercios del ancho; luego el usuario puede mover el divisor.
        division.addHierarchyListener(e -> {
            if ((e.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) != 0 && division.isShowing()) {
                SwingUtilities.invokeLater(() -> division.setDividerLocation(2.0 / 3.0));
            }
        });

        JPanel raiz = new JPanel(new BorderLayout());
        raiz.setBackground(VentanaInicio.FONDO);
        raiz.add(crearBarraSuperior(), BorderLayout.NORTH);
        raiz.add(division, BorderLayout.CENTER);
        setContentPane(raiz);
        setMinimumSize(new Dimension(900, 560));
        setSize(1280, 760);
        setExtendedState(getExtendedState() | MAXIMIZED_BOTH);

        cargarDocumento();
    }

    private JPanel crearBarraSuperior() {
        JPanel barra = new JPanel(new BorderLayout());
        barra.setBackground(PANEL);
        barra.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));
        JLabel titulo = new JLabel("XProcess  ·  " + documento.getName());
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 15f));
        titulo.setForeground(VentanaInicio.TEXTO);
        barra.add(titulo, BorderLayout.WEST);

        JButton btnCambiar = new JButton("Cambiar documento");
        btnCambiar.addActionListener(e -> {
            VentanaInicio inicio = new VentanaInicio();
            inicio.setLocationRelativeTo(this);
            inicio.setVisible(true);
            dispose();
        });
        btnHerramientas.setFont(btnHerramientas.getFont().deriveFont(Font.BOLD));
        btnHerramientas.setBackground(new Color(0x3B, 0x8E, 0x5A));
        btnHerramientas.setForeground(Color.WHITE);
        btnHerramientas.setToolTipText("Confirma las variables y abre las fórmulas");
        btnHerramientas.setEnabled(false);
        btnHerramientas.addActionListener(e -> verHerramientas());

        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        acciones.setOpaque(false);
        acciones.add(btnCambiar);
        acciones.add(btnHerramientas);
        barra.add(acciones, BorderLayout.EAST);
        return barra;
    }

    private JPanel crearPanelDocumento() {
        visor.setText(VisorDocumento.html("<p class='nota'>Leyendo documento…</p>"));
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(VentanaInicio.FONDO);
        p.add(UiUtil.encabezado("Contenido del documento", "Los números resaltados son los que se tomaron como variables."), BorderLayout.NORTH);
        p.add(UiUtil.scrollVertical(visor), BorderLayout.CENTER);
        p.setMinimumSize(new Dimension(360, 0));
        return p;
    }

    private void cargarDocumento() {
        new SwingWorker<List<LectorDocumento.Bloque>, Void>() {
            @Override
            protected List<LectorDocumento.Bloque> doInBackground() throws Exception {
                return LectorDocumento.leer(documento);
            }

            @Override
            protected void done() {
                try {
                    mostrar(get());
                } catch (Exception ex) {
                    Throwable causa = ex.getCause() != null ? ex.getCause() : ex;
                    visor.setText(VisorDocumento.html("<p class='error'>No se pudo leer el documento.</p><p class='nota'>"
                            + VisorDocumento.esc(String.valueOf(causa.getMessage())) + "</p>"));
                    panelVariables.setEstado("No se pudo leer el documento. Puedes agregar las variables a mano.", VentanaInicio.COLOR_ERROR);
                    btnHerramientas.setEnabled(true);
                }
            }
        }.execute();
    }

    /** Muestra el contenido y carga las variables detectadas (usado también por pruebas). */
    void mostrar(List<LectorDocumento.Bloque> bloques) {
        this.bloques = bloques;
        visor.setText(VisorDocumento.html(bloques.isEmpty()
                ? "<p class='nota'>El documento no tiene texto legible (¿es un PDF escaneado como imagen?).</p>"
                : VisorDocumento.aHtml(bloques)));
        visor.setCaretPosition(0);
        ExtractorVariables.Resultado r = ExtractorVariables.extraer(bloques);
        panelVariables.cargar(r.variables(), r.tablas());
        panelVariables.setEstado(r.variables().size() + (r.variables().size() == 1 ? " variable · " : " variables · ")
                + r.tablas().size() + (r.tablas().size() == 1 ? " tabla" : " tablas"), VentanaInicio.ACENTO);
        btnHerramientas.setEnabled(true);
    }

    /** Confirma las variables y abre la ventana de herramientas con ellas. */
    void verHerramientas() {
        int malos = panelVariables.valoresNoNumericos();
        if (malos > 0) {
            int r = JOptionPane.showConfirmDialog(this,
                    malos + (malos == 1 ? " variable tiene" : " variables tienen") + " un valor que no es número (en rojo).\n"
                    + "¿Continuar de todos modos? Podrás corregirlas en Menú Principal.",
                    "Revisar variables", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (r != JOptionPane.YES_OPTION) return;
        }
        VentanaHerramientas h = new VentanaHerramientas(documento, bloques, getVariables(), getTablas());
        h.setLocationRelativeTo(this);
        h.setVisible(true);
        dispose();
    }

    PanelVariables getPanelVariables() {
        return panelVariables;
    }

    /** Variables tal como las dejó el usuario. */
    public List<ExtractorVariables.Variable> getVariables() {
        return panelVariables.getVariables();
    }

    /** Tablas tal como las dejó el usuario. */
    public List<ExtractorVariables.TablaVariable> getTablas() {
        return panelVariables.getTablas();
    }

    public File getDocumento() {
        return documento;
    }
}
