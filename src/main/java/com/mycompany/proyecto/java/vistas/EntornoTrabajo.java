package com.mycompany.proyecto.java.vistas;

import com.mycompany.proyecto.java.logica.ExtractorVariables;
import com.mycompany.proyecto.java.logica.LectorDocumento;
import com.mycompany.proyecto.java.logica.LectorExcel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.HierarchyEvent;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JEditorPane;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.WindowConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.text.html.HTMLEditorKit;

/**
 * Entorno de trabajo: a la izquierda (1/3 del ancho) el contenido del documento;
 * a la derecha las variables detectadas y las tablas, todo editable.
 */
public class EntornoTrabajo extends JFrame {

    private static final Color PANEL = new Color(0x21, 0x22, 0x2C);
    private static final Color NUMERO = new Color(0xFF, 0xB8, 0x6C);

    private final File documento;
    private final JEditorPane visor = new JEditorPane();
    private final JLabel lblEstado = new JLabel("Leyendo documento…");
    private final DefaultTableModel modeloVariables = new DefaultTableModel(new Object[]{"Variable", "Valor", "Contexto en el texto"}, 0) {
        @Override
        public boolean isCellEditable(int fila, int col) {
            return col < 2;
        }
    };
    private final JTable tablaVariables = new JTable(modeloVariables);
    private final JPanel panelTablas = new JPanel();
    private final List<EditorTabla> editoresTabla = new ArrayList<>();
    private final JSplitPane division;

    public EntornoTrabajo(File documento) {
        super("XProcess - " + documento.getName());
        this.documento = documento;
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);

        division = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, crearPanelDocumento(), crearPanelVariables());
        division.setResizeWeight(1.0 / 3.0);
        division.setContinuousLayout(true);
        division.setBorder(null);
        // Al mostrarse, el contenido ocupa exactamente un tercio del ancho; luego el usuario puede moverlo.
        division.addHierarchyListener(e -> {
            if ((e.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) != 0 && division.isShowing()) {
                SwingUtilities.invokeLater(() -> division.setDividerLocation(1.0 / 3.0));
            }
        });

        JPanel raiz = new JPanel(new BorderLayout());
        raiz.setBackground(VentanaInicio.FONDO);
        raiz.add(crearBarraSuperior(), BorderLayout.NORTH);
        raiz.add(division, BorderLayout.CENTER);
        setContentPane(raiz);
        setMinimumSize(new Dimension(900, 560));
        setSize(1280, 760);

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
        JButton btnTemario = new JButton("Abrir temario");
        btnTemario.setToolTipText("Abre el menú de temas con las fórmulas de las Unidades I a IV");
        btnTemario.addActionListener(e -> {
            MenuPrincipal menu = new MenuPrincipal();
            menu.setDocumento(documento);
            menu.setLocationRelativeTo(this);
            menu.setVisible(true);
        });
        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        acciones.setOpaque(false);
        acciones.add(btnCambiar);
        acciones.add(btnTemario);
        barra.add(acciones, BorderLayout.EAST);
        return barra;
    }

    private JPanel crearPanelDocumento() {
        visor.setEditable(false);
        visor.setEditorKit(new HTMLEditorKit());
        visor.setBackground(VentanaInicio.FONDO);
        visor.putClientProperty(JEditorPane.HONOR_DISPLAY_PROPERTIES, Boolean.TRUE);
        visor.setFont(visor.getFont().deriveFont(14f));
        visor.setText(html("<p class='nota'>Leyendo documento…</p>"));
        JScrollPane scroll = new JScrollPane(visor);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(VentanaInicio.FONDO);
        p.add(encabezado("Contenido del documento", "Los números resaltados son los que se tomaron como variables."), BorderLayout.NORTH);
        p.add(scroll, BorderLayout.CENTER);
        p.setMinimumSize(new Dimension(240, 0));
        return p;
    }

    private JPanel crearPanelVariables() {
        tablaVariables.setRowHeight(28);
        tablaVariables.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        tablaVariables.putClientProperty("terminateEditOnFocusLost", Boolean.TRUE);
        tablaVariables.getColumnModel().getColumn(0).setPreferredWidth(190);
        tablaVariables.getColumnModel().getColumn(1).setPreferredWidth(110);
        tablaVariables.getColumnModel().getColumn(2).setPreferredWidth(360);
        tablaVariables.getColumnModel().getColumn(1).setCellRenderer(new RenderValor());
        tablaVariables.getColumnModel().getColumn(2).setCellRenderer(new RenderContexto());

        JButton btnAgregar = new JButton("+ Agregar variable");
        btnAgregar.addActionListener(e -> {
            detenerEdicion(tablaVariables);
            modeloVariables.addRow(new Object[]{"nueva variable", "", "Agregada manualmente"});
            int f = modeloVariables.getRowCount() - 1;
            ajustarAlto(tablaVariables, 14);
            tablaVariables.changeSelection(f, 0, false, false);
            tablaVariables.editCellAt(f, 0);
            tablaVariables.requestFocusInWindow();
        });
        JButton btnQuitar = new JButton("Quitar seleccionadas");
        btnQuitar.addActionListener(e -> {
            detenerEdicion(tablaVariables);
            int[] sel = tablaVariables.getSelectedRows();
            for (int i = sel.length - 1; i >= 0; i--) modeloVariables.removeRow(tablaVariables.convertRowIndexToModel(sel[i]));
            ajustarAlto(tablaVariables, 14);
        });
        JButton btnAgregarTabla = new JButton("+ Agregar tabla");
        btnAgregarTabla.addActionListener(e -> {
            List<List<String>> filas = new ArrayList<>();
            filas.add(new ArrayList<>(List.of("Columna 1", "Columna 2")));
            filas.add(new ArrayList<>(List.of("", "")));
            agregarEditorTabla(new ExtractorVariables.TablaVariable("Tabla " + (editoresTabla.size() + 1), filas));
        });

        JPanel contenido = new JPanel();
        contenido.setLayout(new BoxLayout(contenido, BoxLayout.Y_AXIS));
        contenido.setBackground(VentanaInicio.FONDO);
        contenido.setBorder(BorderFactory.createEmptyBorder(4, 16, 16, 16));

        contenido.add(alinear(subtitulo("Variables")));
        JScrollPane scrollVars = new JScrollPane(tablaVariables);
        contenido.add(alinear(scrollVars));
        contenido.add(Box.createVerticalStrut(6));
        contenido.add(alinear(fila(btnAgregar, btnQuitar)));
        contenido.add(Box.createVerticalStrut(18));
        contenido.add(alinear(subtitulo("Tablas")));
        panelTablas.setLayout(new BoxLayout(panelTablas, BoxLayout.Y_AXIS));
        panelTablas.setOpaque(false);
        contenido.add(alinear(panelTablas));
        contenido.add(alinear(fila(btnAgregarTabla)));
        contenido.add(Box.createVerticalGlue());

        JScrollPane scroll = new JScrollPane(contenido);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(VentanaInicio.FONDO);
        JPanel cab = encabezado("Variables para resolver el problema",
                "Detectadas automáticamente. Revisa y corrige: doble clic para editar nombre o valor.");
        cab.add(lblEstado, BorderLayout.SOUTH);
        lblEstado.setForeground(VentanaInicio.ACENTO);
        lblEstado.setBorder(BorderFactory.createEmptyBorder(6, 0, 0, 0));
        p.add(cab, BorderLayout.NORTH);
        p.add(scroll, BorderLayout.CENTER);
        p.setMinimumSize(new Dimension(420, 0));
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
                    visor.setText(html("<p class='error'>No se pudo leer el documento.</p><p class='nota'>"
                            + esc(String.valueOf(causa.getMessage())) + "</p>"));
                    lblEstado.setText("No se pudo leer el documento. Puedes agregar las variables a mano.");
                    lblEstado.setForeground(VentanaInicio.COLOR_ERROR);
                    ajustarAlto(tablaVariables, 14);
                }
            }
        }.execute();
    }

    /** Muestra el contenido y carga las variables detectadas (usado también por pruebas). */
    void mostrar(List<LectorDocumento.Bloque> bloques) {
        visor.setText(html(aHtml(bloques)));
        visor.setCaretPosition(0);
        ExtractorVariables.Resultado r = ExtractorVariables.extraer(bloques);
        modeloVariables.setRowCount(0);
        for (ExtractorVariables.Variable v : r.variables()) {
            modeloVariables.addRow(new Object[]{v.nombre(), v.valor(), v.contexto()});
        }
        ajustarAlto(tablaVariables, 14);
        for (ExtractorVariables.TablaVariable t : r.tablas()) agregarEditorTabla(t);
        if (bloques.isEmpty()) {
            visor.setText(html("<p class='nota'>El documento no tiene texto legible (¿es un PDF escaneado como imagen?).</p>"));
        }
        lblEstado.setText(r.variables().size() + " variable(s) y " + r.tablas().size() + " tabla(s) detectadas.");
    }

    private void agregarEditorTabla(ExtractorVariables.TablaVariable t) {
        EditorTabla ed = new EditorTabla(t);
        editoresTabla.add(ed);
        panelTablas.add(ed);
        panelTablas.add(Box.createVerticalStrut(12));
        panelTablas.revalidate();
        panelTablas.repaint();
    }

    /** Variables tal como las dejó el usuario. */
    public List<ExtractorVariables.Variable> getVariables() {
        detenerEdicion(tablaVariables);
        List<ExtractorVariables.Variable> res = new ArrayList<>();
        for (int i = 0; i < modeloVariables.getRowCount(); i++) {
            res.add(new ExtractorVariables.Variable(
                    String.valueOf(modeloVariables.getValueAt(i, 0)).trim(),
                    String.valueOf(modeloVariables.getValueAt(i, 1)).trim(),
                    String.valueOf(modeloVariables.getValueAt(i, 2))));
        }
        return res;
    }

    /** Tablas tal como las dejó el usuario. */
    public List<ExtractorVariables.TablaVariable> getTablas() {
        List<ExtractorVariables.TablaVariable> res = new ArrayList<>();
        for (EditorTabla ed : editoresTabla) {
            if (ed.getParent() != null) res.add(ed.valor());
        }
        return res;
    }

    public File getDocumento() {
        return documento;
    }

    /** Editor de una tabla del documento: nombre editable, celdas editables y filas/columnas que se pueden agregar o quitar. */
    private final class EditorTabla extends JPanel {

        private final JTextField txtNombre;
        private final DefaultTableModel modelo;
        private final JTable tabla;

        EditorTabla(ExtractorVariables.TablaVariable t) {
            setLayout(new BorderLayout(0, 6));
            setOpaque(false);
            int cols = 0;
            for (List<String> f : t.filas()) cols = Math.max(cols, f.size());
            String[] cab = new String[cols];
            for (int c = 0; c < cols; c++) cab[c] = columna(c);
            modelo = new DefaultTableModel(cab, 0);
            for (List<String> f : t.filas()) {
                Object[] fila = new Object[cols];
                for (int c = 0; c < cols; c++) fila[c] = c < f.size() ? f.get(c) : "";
                modelo.addRow(fila);
            }
            tabla = new JTable(modelo);
            tabla.setRowHeight(26);
            tabla.putClientProperty("terminateEditOnFocusLost", Boolean.TRUE);
            tabla.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
            tabla.getTableHeader().setReorderingAllowed(false);
            anchoColumnas();
            ajustarAlto(tabla, 12);

            txtNombre = new JTextField(t.nombre(), 18);
            txtNombre.setFont(txtNombre.getFont().deriveFont(Font.BOLD));
            txtNombre.setToolTipText("Nombre de la tabla (editable)");

            JButton masFila = new JButton("+ Fila");
            masFila.addActionListener(e -> {
                detenerEdicion(tabla);
                modelo.addRow(new Object[modelo.getColumnCount()]);
                ajustarAlto(tabla, 12);
            });
            JButton masCol = new JButton("+ Columna");
            masCol.addActionListener(e -> {
                detenerEdicion(tabla);
                modelo.addColumn(columna(modelo.getColumnCount()));
                anchoColumnas();
            });
            JButton menosFila = new JButton("− Fila");
            menosFila.setToolTipText("Quita las filas seleccionadas");
            menosFila.addActionListener(e -> {
                detenerEdicion(tabla);
                int[] sel = tabla.getSelectedRows();
                for (int i = sel.length - 1; i >= 0; i--) modelo.removeRow(sel[i]);
                ajustarAlto(tabla, 12);
            });
            JButton menosCol = new JButton("− Columna");
            menosCol.setToolTipText("Quita la columna seleccionada");
            menosCol.addActionListener(e -> quitarColumnaSeleccionada());
            JButton quitar = new JButton("Quitar tabla");
            quitar.addActionListener(e -> {
                int idx = indiceEn(panelTablas, this);
                panelTablas.remove(this);
                if (idx >= 0 && idx < panelTablas.getComponentCount()) panelTablas.remove(idx); // separador
                editoresTabla.remove(this);
                panelTablas.revalidate();
                panelTablas.repaint();
            });

            JPanel cabecera = new JPanel(new BorderLayout(8, 0));
            cabecera.setOpaque(false);
            cabecera.add(txtNombre, BorderLayout.WEST);
            cabecera.add(fila(masFila, masCol, menosFila, menosCol, quitar), BorderLayout.EAST);
            add(cabecera, BorderLayout.NORTH);
            JScrollPane sc = new JScrollPane(tabla);
            add(sc, BorderLayout.CENTER);
            ajustarAlto(tabla, 12);
        }

        @Override
        public Dimension getMaximumSize() {
            // En el BoxLayout vertical, la tabla ocupa solo el alto de sus filas.
            return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
        }

        private void quitarColumnaSeleccionada() {
            detenerEdicion(tabla);
            int c = tabla.getSelectedColumn();
            if (c < 0 || modelo.getColumnCount() <= 1) return;
            int n = modelo.getColumnCount();
            List<Object[]> filas = new ArrayList<>();
            for (int r = 0; r < modelo.getRowCount(); r++) {
                Object[] f = new Object[n - 1];
                for (int k = 0, j = 0; k < n; k++) if (k != c) f[j++] = modelo.getValueAt(r, k);
                filas.add(f);
            }
            String[] cab = new String[n - 1];
            for (int k = 0; k < n - 1; k++) cab[k] = columna(k);
            modelo.setDataVector(filas.toArray(new Object[0][]), cab);
            anchoColumnas();
        }

        private void anchoColumnas() {
            for (int c = 0; c < tabla.getColumnCount(); c++) tabla.getColumnModel().getColumn(c).setPreferredWidth(110);
        }

        ExtractorVariables.TablaVariable valor() {
            detenerEdicion(tabla);
            List<List<String>> filas = new ArrayList<>();
            for (int r = 0; r < modelo.getRowCount(); r++) {
                List<String> f = new ArrayList<>();
                for (int c = 0; c < modelo.getColumnCount(); c++) {
                    Object v = modelo.getValueAt(r, c);
                    f.add(v == null ? "" : v.toString().trim());
                }
                filas.add(f);
            }
            return new ExtractorVariables.TablaVariable(txtNombre.getText().trim(), filas);
        }
    }

    /** Valores que no son número se marcan en rojo para que el usuario los revise. */
    private static final class RenderValor extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foco, int f, int c) {
            Component comp = super.getTableCellRendererComponent(t, v, sel, foco, f, c);
            boolean valido = v != null && LectorExcel.parsearNumero(v.toString()) != null;
            if (!sel) comp.setForeground(valido ? NUMERO : VentanaInicio.COLOR_ERROR);
            setToolTipText(valido ? null : "No es un número válido: corrígelo");
            return comp;
        }
    }

    private static final class RenderContexto extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foco, int f, int c) {
            Component comp = super.getTableCellRendererComponent(t, v, sel, foco, f, c);
            if (!sel) comp.setForeground(VentanaInicio.TEXTO_SUAVE);
            setToolTipText(v == null ? null : v.toString());
            return comp;
        }
    }

    // ---------- utilidades ----------

    private static String aHtml(List<LectorDocumento.Bloque> bloques) {
        StringBuilder sb = new StringBuilder();
        int nTabla = 0;
        for (LectorDocumento.Bloque b : bloques) {
            if (b instanceof LectorDocumento.Parrafo p) {
                sb.append("<p>").append(resaltarNumeros(p.texto()).replace("\n", "<br>")).append("</p>");
            } else if (b instanceof LectorDocumento.Tabla t) {
                nTabla++;
                sb.append("<p class='etiqueta'>Tabla ").append(nTabla).append("</p><table cellspacing='0' cellpadding='4'>");
                for (List<String> fila : t.filas()) {
                    sb.append("<tr>");
                    for (String celda : fila) sb.append("<td>").append(esc(celda)).append("</td>");
                    sb.append("</tr>");
                }
                sb.append("</table>");
            }
        }
        return sb.toString();
    }

    private static String resaltarNumeros(String texto) {
        StringBuilder sb = new StringBuilder();
        Matcher m = ExtractorVariables.NUMERO.matcher(texto);
        int ult = 0;
        while (m.find()) {
            sb.append(esc(texto.substring(ult, m.start())));
            sb.append("<span class='num'>").append(esc(m.group())).append("</span>");
            ult = m.end();
        }
        sb.append(esc(texto.substring(ult)));
        return sb.toString();
    }

    private static String html(String cuerpo) {
        return "<html><head><style>"
                + "body{color:#F8F8F2;font-size:13pt;margin:14px 16px;}"
                + "p{margin-top:0;margin-bottom:10px;}"
                + ".num{color:#FFB86C;font-weight:bold;}"
                + ".nota{color:#A9B1D6;}"
                + ".error{color:#FF5555;font-weight:bold;}"
                + ".etiqueta{color:#8BE9FD;font-weight:bold;margin-bottom:4px;}"
                + "table{border:1px solid #6272A4;margin-bottom:12px;}"
                + "td{border:1px solid #6272A4;color:#F8F8F2;}"
                + "</style></head><body>" + cuerpo + "</body></html>";
    }

    private static String esc(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private static String columna(int c) {
        return "Col " + (c + 1);
    }

    private static JPanel encabezado(String titulo, String detalle) {
        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.setBackground(VentanaInicio.FONDO);
        p.setBorder(BorderFactory.createEmptyBorder(14, 16, 8, 16));
        JLabel t = new JLabel(titulo);
        t.setFont(t.getFont().deriveFont(Font.BOLD, 16f));
        t.setForeground(VentanaInicio.TEXTO);
        JLabel d = new JLabel(detalle);
        d.setForeground(VentanaInicio.TEXTO_SUAVE);
        p.add(t, BorderLayout.NORTH);
        p.add(d, BorderLayout.CENTER);
        return p;
    }

    private static JLabel subtitulo(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(l.getFont().deriveFont(Font.BOLD, 14f));
        l.setForeground(VentanaInicio.ACENTO);
        l.setBorder(BorderFactory.createEmptyBorder(6, 0, 6, 0));
        return l;
    }

    private static JPanel fila(Component... comps) {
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

    private static <T extends javax.swing.JComponent> T alinear(T c) {
        c.setAlignmentX(Component.LEFT_ALIGNMENT);
        return c;
    }

    private static void detenerEdicion(JTable t) {
        if (t.isEditing() && t.getCellEditor() != null) t.getCellEditor().stopCellEditing();
    }

    /** Ajusta el alto visible de una tabla a sus filas (hasta un máximo) para que no quede espacio vacío. */
    private static void ajustarAlto(JTable t, int maxFilas) {
        int filas = Math.max(2, Math.min(maxFilas, t.getRowCount()));
        t.setPreferredScrollableViewportSize(new Dimension(t.getPreferredScrollableViewportSize().width, filas * t.getRowHeight()));
        Component sc = SwingUtilities.getAncestorOfClass(JScrollPane.class, t);
        if (sc != null) {
            sc.setMaximumSize(new Dimension(Integer.MAX_VALUE, filas * t.getRowHeight() + t.getTableHeader().getPreferredSize().height + 4));
            sc.revalidate();
        }
    }

    private static int indiceEn(java.awt.Container cont, Component comp) {
        for (int i = 0; i < cont.getComponentCount(); i++) if (cont.getComponent(i) == comp) return i;
        return -1;
    }
}
