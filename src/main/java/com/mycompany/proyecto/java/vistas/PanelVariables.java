package com.mycompany.proyecto.java.vistas;

import static com.mycompany.proyecto.java.vistas.UiUtil.ajustarAlto;
import static com.mycompany.proyecto.java.vistas.UiUtil.alinear;
import static com.mycompany.proyecto.java.vistas.UiUtil.columna;
import static com.mycompany.proyecto.java.vistas.UiUtil.detenerEdicion;
import static com.mycompany.proyecto.java.vistas.UiUtil.fila;
import static com.mycompany.proyecto.java.vistas.UiUtil.subtitulo;
import static com.mycompany.proyecto.java.vistas.UiUtil.texto;

import com.mycompany.proyecto.java.logica.ExtractorVariables;
import com.mycompany.proyecto.java.logica.LectorExcel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JEditorPane;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableColumn;

/**
 * Lista editable de variables (nombre, valor, botón "Ver" contexto) y de tablas.
 * Se usa en el entorno de trabajo y en el "Menú Principal" de la ventana de herramientas.
 */
class PanelVariables extends JPanel {

    static final Color NUMERO = new Color(0xFF, 0xB8, 0x6C);

    private final DefaultTableModel modeloVariables = new DefaultTableModel(new Object[]{"Variable", "Valor", "Contexto"}, 0) {
        @Override
        public boolean isCellEditable(int fila, int col) {
            return col < 2;
        }
    };
    private final JTable tablaVariables = new JTable(modeloVariables);
    private final JPanel panelTablas = new JPanel();
    private final List<EditorTabla> editoresTabla = new ArrayList<>();
    private final JLabel lblEstado = new JLabel(" ");

    /** Último diálogo de contexto creado (para pruebas). */
    JDialog ultimoDialogo;

    PanelVariables(String titulo, String detalle) {
        super(new BorderLayout());
        setBackground(VentanaInicio.FONDO);

        tablaVariables.setRowHeight(28);
        tablaVariables.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        tablaVariables.putClientProperty("terminateEditOnFocusLost", Boolean.TRUE);
        tablaVariables.getColumnModel().getColumn(0).setPreferredWidth(200);
        tablaVariables.getColumnModel().getColumn(1).setPreferredWidth(80);
        tablaVariables.getColumnModel().getColumn(1).setMinWidth(56);
        tablaVariables.getColumnModel().getColumn(0).setCellRenderer(new RenderNombre());
        tablaVariables.getColumnModel().getColumn(1).setCellRenderer(new RenderValor());
        TableColumn colContexto = tablaVariables.getColumnModel().getColumn(2);
        colContexto.setPreferredWidth(72);
        colContexto.setMinWidth(72);
        colContexto.setMaxWidth(72);
        colContexto.setCellRenderer(new RenderBotonContexto());
        tablaVariables.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int f = tablaVariables.rowAtPoint(e.getPoint());
                int c = tablaVariables.columnAtPoint(e.getPoint());
                if (f >= 0 && tablaVariables.convertColumnIndexToModel(c) == 2) {
                    abrirContexto(tablaVariables.convertRowIndexToModel(f));
                }
            }
        });

        JButton btnAgregar = new JButton("+ Agregar");
        btnAgregar.setToolTipText("Agregar una variable a mano");
        btnAgregar.addActionListener(e -> {
            detenerEdicion(tablaVariables);
            modeloVariables.addRow(new Object[]{"nueva variable", "", null});
            int f = modeloVariables.getRowCount() - 1;
            ajustarAlto(tablaVariables, 14);
            tablaVariables.changeSelection(f, 0, false, false);
            tablaVariables.editCellAt(f, 0);
            tablaVariables.requestFocusInWindow();
        });
        JButton btnQuitar = new JButton("− Quitar");
        btnQuitar.setToolTipText("Quitar las variables seleccionadas");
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
            agregarTabla(new ExtractorVariables.TablaVariable(nombreTablaLibre(), filas));
        });

        JPanel contenido = new UiUtil.PanelAjustadoAlAncho();
        contenido.setLayout(new BoxLayout(contenido, BoxLayout.Y_AXIS));
        contenido.setBackground(VentanaInicio.FONDO);
        contenido.setBorder(BorderFactory.createEmptyBorder(4, 16, 16, 16));
        contenido.add(alinear(subtitulo("Variables")));
        contenido.add(alinear(new JScrollPane(tablaVariables)));
        contenido.add(Box.createVerticalStrut(6));
        contenido.add(alinear(UiUtil.rejilla(1, 2, btnAgregar, btnQuitar)));
        contenido.add(Box.createVerticalStrut(18));
        contenido.add(alinear(subtitulo("Tablas")));
        panelTablas.setLayout(new BoxLayout(panelTablas, BoxLayout.Y_AXIS));
        panelTablas.setOpaque(false);
        contenido.add(alinear(panelTablas));
        contenido.add(alinear(fila(btnAgregarTabla)));
        contenido.add(Box.createVerticalGlue());

        JPanel cab = UiUtil.encabezado(titulo, detalle);
        cab.add(lblEstado, BorderLayout.SOUTH);
        lblEstado.setForeground(VentanaInicio.ACENTO);
        lblEstado.setBorder(BorderFactory.createEmptyBorder(6, 0, 0, 0));
        add(cab, BorderLayout.NORTH);
        add(UiUtil.scrollVertical(contenido), BorderLayout.CENTER);
        ajustarAlto(tablaVariables, 14);
    }

    void setEstado(String texto, Color color) {
        lblEstado.setText(texto);
        lblEstado.setForeground(color);
    }

    /** Reemplaza el contenido por estas variables y tablas. */
    void cargar(List<ExtractorVariables.Variable> variables, List<ExtractorVariables.TablaVariable> tablas) {
        detenerEdicion(tablaVariables);
        modeloVariables.setRowCount(0);
        for (ExtractorVariables.Variable v : variables) modeloVariables.addRow(new Object[]{v.nombre(), v.valor(), v});
        ajustarAlto(tablaVariables, 14);
        for (EditorTabla ed : new ArrayList<>(editoresTabla)) ed.quitar();
        for (ExtractorVariables.TablaVariable t : tablas) agregarTabla(t);
    }

    /** Agrega una variable creada a mano y devuelve el nombre con el que quedó (único). */
    String agregarVariable(String nombre, String valor) {
        detenerEdicion(tablaVariables);
        String base = nombre == null || nombre.isBlank() ? "variable" : nombre.trim();
        String unico = base;
        int n = 2;
        while (existeVariable(unico)) unico = base + " " + n++;
        modeloVariables.addRow(new Object[]{unico, valor == null ? "" : valor.trim(), null});
        ajustarAlto(tablaVariables, 14);
        return unico;
    }

    private boolean existeVariable(String nombre) {
        for (int i = 0; i < modeloVariables.getRowCount(); i++) {
            if (texto(modeloVariables.getValueAt(i, 0)).equalsIgnoreCase(nombre)) return true;
        }
        return false;
    }

    String nombreTablaLibre() {
        int n = 1;
        while (true) {
            String nombre = "Tabla " + n++;
            boolean usado = false;
            for (ExtractorVariables.TablaVariable t : getTablas()) usado |= t.nombre().equalsIgnoreCase(nombre);
            if (!usado) return nombre;
        }
    }

    void agregarTabla(ExtractorVariables.TablaVariable t) {
        EditorTabla ed = new EditorTabla(t);
        editoresTabla.add(ed);
        panelTablas.add(ed);
        panelTablas.add(Box.createVerticalStrut(12));
        panelTablas.revalidate();
        panelTablas.repaint();
    }

    /**
     * Reemplaza los valores de una columna de la tabla {@code tabla} (las demás columnas no cambian).
     * Si la tabla tiene encabezado, la fila 0 recibe {@code encabezado}. Devuelve false si no existe.
     */
    boolean editarColumna(String tabla, int columna, boolean conEncabezado, String encabezado, List<String> valores) {
        for (EditorTabla ed : editoresTabla) {
            if (ed.valor().nombre().equalsIgnoreCase(tabla)) {
                ed.reemplazarColumna(columna, conEncabezado, encabezado, valores);
                return true;
            }
        }
        return false;
    }

    /** Variables tal como las dejó el usuario. */
    List<ExtractorVariables.Variable> getVariables() {
        detenerEdicion(tablaVariables);
        List<ExtractorVariables.Variable> res = new ArrayList<>();
        for (int i = 0; i < modeloVariables.getRowCount(); i++) {
            String nombre = texto(modeloVariables.getValueAt(i, 0));
            String valor = texto(modeloVariables.getValueAt(i, 1));
            if (modeloVariables.getValueAt(i, 2) instanceof ExtractorVariables.Variable o) {
                res.add(new ExtractorVariables.Variable(nombre, valor, o.contexto(), o.inicio(), o.fin()));
            } else {
                res.add(new ExtractorVariables.Variable(nombre, valor));
            }
        }
        return res;
    }

    /** Tablas tal como las dejó el usuario. */
    List<ExtractorVariables.TablaVariable> getTablas() {
        List<ExtractorVariables.TablaVariable> res = new ArrayList<>();
        for (EditorTabla ed : editoresTabla) res.add(ed.valor());
        return res;
    }

    /** Cantidad de valores que no son número (para avisar antes de continuar). */
    int valoresNoNumericos() {
        int n = 0;
        for (ExtractorVariables.Variable v : getVariables()) if (LectorExcel.parsearNumero(v.valor()) == null) n++;
        return n;
    }

    /** Abre un diálogo con el párrafo donde aparece la variable y su número resaltado. */
    void abrirContexto(int filaModelo) {
        detenerEdicion(tablaVariables);
        String nombre = texto(modeloVariables.getValueAt(filaModelo, 0));
        String valor = texto(modeloVariables.getValueAt(filaModelo, 1));
        Object o = modeloVariables.getValueAt(filaModelo, 2);
        String cuerpo;
        if (o instanceof ExtractorVariables.Variable v && v.tieneContexto()) {
            String ctx = v.contexto();
            int a = Math.max(0, Math.min(v.inicio(), ctx.length()));
            int b = Math.max(a, Math.min(v.fin(), ctx.length()));
            cuerpo = "<p>" + (VisorDocumento.esc(ctx.substring(0, a)) + "<span class='marca'>" + VisorDocumento.esc(ctx.substring(a, b))
                    + "</span>" + VisorDocumento.esc(ctx.substring(b))).replace("\n", "<br>") + "</p>";
        } else {
            cuerpo = "<p class='nota'>Esta variable se agregó a mano: no tiene texto de origen.</p>";
        }

        JDialog dlg = new JDialog(SwingUtilities.getWindowAncestor(this), "Contexto de «" + nombre + "»", JDialog.ModalityType.APPLICATION_MODAL);
        JLabel lblVar = new JLabel("<html><b>" + VisorDocumento.esc(nombre) + "</b> = <span style='color:#FFB86C'><b>"
                + VisorDocumento.esc(valor) + "</b></span></html>");
        lblVar.setFont(lblVar.getFont().deriveFont(15f));
        lblVar.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));
        JEditorPane visor = VisorDocumento.crearVisor();
        visor.setText(VisorDocumento.html(cuerpo));
        visor.setCaretPosition(0);
        JScrollPane sc = new JScrollPane(visor);
        sc.setBorder(BorderFactory.createLineBorder(VentanaInicio.BORDE_REPOSO));
        JButton cerrar = new JButton("Cerrar");
        cerrar.addActionListener(e -> dlg.dispose());
        JPanel pie = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        pie.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        pie.add(cerrar);

        JPanel raiz = new JPanel(new BorderLayout());
        raiz.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        raiz.add(lblVar, BorderLayout.NORTH);
        raiz.add(sc, BorderLayout.CENTER);
        raiz.add(pie, BorderLayout.SOUTH);
        dlg.setContentPane(raiz);
        dlg.getRootPane().setDefaultButton(cerrar);
        dlg.getRootPane().registerKeyboardAction(e -> dlg.dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
        dlg.setSize(560, 300);
        dlg.setLocationRelativeTo(SwingUtilities.getWindowAncestor(this));
        ultimoDialogo = dlg;
        dlg.setVisible(true);
    }

    /** Editor de una tabla: nombre editable, celdas editables y filas/columnas que se pueden agregar o quitar. */
    private final class EditorTabla extends JPanel {

        private final JTextField txtNombre;
        private final DefaultTableModel modelo;
        private final JTable tabla;

        EditorTabla(ExtractorVariables.TablaVariable t) {
            setLayout(new BorderLayout(0, 6));
            setOpaque(false);
            int cols = 0;
            for (List<String> f : t.filas()) cols = Math.max(cols, f.size());
            cols = Math.max(cols, 1);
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
            tabla.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
            tabla.getTableHeader().setReorderingAllowed(false);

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
            quitar.addActionListener(e -> quitar());

            JPanel lineaNombre = new JPanel(new BorderLayout(8, 0));
            lineaNombre.setOpaque(false);
            lineaNombre.add(txtNombre, BorderLayout.CENTER);
            lineaNombre.add(quitar, BorderLayout.EAST);
            for (JButton b : new JButton[]{masFila, masCol, menosFila, menosCol}) b.setMargin(new Insets(2, 4, 2, 4));
            JPanel cabecera = new JPanel(new BorderLayout(0, 6));
            cabecera.setOpaque(false);
            cabecera.add(lineaNombre, BorderLayout.NORTH);
            cabecera.add(UiUtil.rejilla(2, 2, masFila, masCol, menosFila, menosCol), BorderLayout.SOUTH);
            add(cabecera, BorderLayout.NORTH);
            add(new JScrollPane(tabla), BorderLayout.CENTER);
            ajustarAlto(tabla, 12);
        }

        @Override
        public Dimension getMaximumSize() {
            // En el BoxLayout vertical, la tabla ocupa solo el alto de sus filas.
            return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
        }

        void quitar() {
            int idx = UiUtil.indiceEn(panelTablas, this);
            panelTablas.remove(this);
            if (idx >= 0 && idx < panelTablas.getComponentCount()) panelTablas.remove(idx); // separador
            editoresTabla.remove(this);
            panelTablas.revalidate();
            panelTablas.repaint();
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
        }

        void reemplazarColumna(int col, boolean conEncabezado, String encabezado, List<String> valores) {
            detenerEdicion(tabla);
            while (modelo.getColumnCount() <= col) modelo.addColumn(columna(modelo.getColumnCount()));
            int inicio = conEncabezado ? 1 : 0;
            if (conEncabezado) {
                if (modelo.getRowCount() == 0) modelo.addRow(new Object[modelo.getColumnCount()]);
                modelo.setValueAt(encabezado, 0, col);
            }
            for (int i = 0; i < valores.size(); i++) {
                int fila = inicio + i;
                while (modelo.getRowCount() <= fila) {
                    Object[] vacia = new Object[modelo.getColumnCount()];
                    java.util.Arrays.fill(vacia, "");
                    modelo.addRow(vacia);
                }
                modelo.setValueAt(valores.get(i), fila, col);
            }
            for (int fila = inicio + valores.size(); fila < modelo.getRowCount(); fila++) modelo.setValueAt("", fila, col);
            // Quita las filas finales que quedaron vacías en todas las columnas.
            for (int fila = modelo.getRowCount() - 1; fila >= inicio + valores.size(); fila--) {
                boolean vacia = true;
                for (int c = 0; c < modelo.getColumnCount(); c++) vacia &= texto(modelo.getValueAt(fila, c)).isEmpty();
                if (!vacia) break;
                modelo.removeRow(fila);
            }
            ajustarAlto(tabla, 12);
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
            String nombre = txtNombre.getText().trim();
            return new ExtractorVariables.TablaVariable(nombre.isEmpty() ? "Tabla" : nombre, filas);
        }
    }

    /** Muestra el nombre completo al pasar el ratón (útil cuando la columna es estrecha). */
    private static final class RenderNombre extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foco, int f, int c) {
            Component comp = super.getTableCellRendererComponent(t, v, sel, foco, f, c);
            setToolTipText(v == null ? null : v.toString());
            return comp;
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

    /** Botón "Ver" dibujado en la celda; el clic lo atiende el MouseListener de la tabla. */
    private static final class RenderBotonContexto implements TableCellRenderer {
        private final JButton boton = new JButton("Ver");
        private final JPanel celda = new JPanel(new GridBagLayout());

        RenderBotonContexto() {
            boton.setMargin(new Insets(1, 10, 1, 10));
            boton.setFocusable(false);
            celda.add(boton);
        }

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foco, int f, int c) {
            boolean hay = v instanceof ExtractorVariables.Variable var && var.tieneContexto();
            boton.setEnabled(hay);
            boton.setToolTipText(hay ? "Ver dónde aparece en el documento" : "Variable agregada a mano: sin contexto");
            celda.setBackground(sel ? t.getSelectionBackground() : t.getBackground());
            return celda;
        }
    }

    static String normalizar(String s) {
        return java.text.Normalizer.normalize(s.toLowerCase(Locale.ROOT), java.text.Normalizer.Form.NFD).replaceAll("\\p{M}", "").trim();
    }
}
