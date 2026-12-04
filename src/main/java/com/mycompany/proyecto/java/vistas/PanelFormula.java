package com.mycompany.proyecto.java.vistas;

import com.mycompany.proyecto.java.logica.ExtractorVariables;
import com.mycompany.proyecto.java.logica.LectorExcel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.io.File;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.SwingUtilities;
import javax.swing.JDialog;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;

/**
 * Interfaz de una fórmula: a la izquierda se asigna a cada dato una variable o columna
 * extraída del documento (listas desplegables); a la derecha se muestra el resultado.
 */
class PanelFormula extends JPanel {

    private final Herramienta herramienta;
    private final PanelVariables variables;
    private final Map<String, Selector> selectores = new LinkedHashMap<>();
    private final Map<String, List<JComponent>> componentesDe = new LinkedHashMap<>();
    private JDialog dialogoFormulas;
    private final JTabbedPane pestanas = new JTabbedPane();
    /** Texto original del resultado (no se muestra; la vista usa tablas). Sirve a las pruebas. */
    private String textoResultado = "";
    private final JSplitPane division;
    /** Último cálculo correcto (lo que se exporta a Excel). */
    private ExportadorExcel.Calculado ultimo;
    private JButton exportar;

    PanelFormula(Herramienta herramienta, PanelVariables variables) {
        super(new BorderLayout());
        this.herramienta = herramienta;
        this.variables = variables;
        setBackground(VentanaInicio.FONDO);

        JLabel indicacion = new JLabel("Elige los datos a la izquierda y pulsa Calcular.", javax.swing.SwingConstants.CENTER);
        indicacion.setForeground(VentanaInicio.TEXTO_SUAVE);
        pestanas.addTab("Resultados", indicacion);

        JPanel derecha = new JPanel(new BorderLayout());
        derecha.setBackground(VentanaInicio.FONDO);
        derecha.add(UiUtil.encabezado("Resultado", null), BorderLayout.NORTH);
        JPanel marco = new JPanel(new BorderLayout());
        marco.setOpaque(false);
        marco.setBorder(BorderFactory.createEmptyBorder(0, 16, 16, 16));
        marco.add(pestanas, BorderLayout.CENTER);
        derecha.add(marco, BorderLayout.CENTER);

        pestanas.setTabLayoutPolicy(JTabbedPane.SCROLL_TAB_LAYOUT);
        division = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, crearEntradas(), derecha);
        division.setResizeWeight(0.4);
        division.setBorder(null);
        division.setContinuousLayout(true);
        add(division, BorderLayout.CENTER);
        // Con poco ancho (ventana a media pantalla) los datos van arriba y el resultado abajo.
        addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                ajustarOrientacion();
            }
        });
    }

    static final int ANCHO_MINIMO_LADO_A_LADO = 760;

    void ajustarOrientacion() {
        int orientacion = getWidth() < ANCHO_MINIMO_LADO_A_LADO ? JSplitPane.VERTICAL_SPLIT : JSplitPane.HORIZONTAL_SPLIT;
        if (division.getOrientation() != orientacion) {
            division.setOrientation(orientacion);
            division.setResizeWeight(orientacion == JSplitPane.VERTICAL_SPLIT ? 0.45 : 0.4);
            javax.swing.SwingUtilities.invokeLater(() -> division.setDividerLocation(orientacion == JSplitPane.VERTICAL_SPLIT ? 0.45 : 0.4));
        }
    }

    private JComponent crearEntradas() {
        JPanel contenido = new UiUtil.PanelAjustadoAlAncho();
        contenido.setLayout(new GridBagLayout());
        contenido.setBackground(VentanaInicio.FONDO);
        contenido.setBorder(BorderFactory.createEmptyBorder(4, 16, 16, 16));
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.gridy = 0;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.anchor = GridBagConstraints.NORTHWEST;

        JLabel desc = new JLabel("<html>" + VisorDocumento.esc(herramienta.descripcion) + "</html>");
        desc.setForeground(VentanaInicio.TEXTO_SUAVE);
        g.insets = new Insets(0, 0, 10, 0);
        contenido.add(desc, g);

        JButton verFormulas = new JButton("Ver fórmulas");
        verFormulas.setToolTipText("Fórmulas que usa esta herramienta y cómo trata cada dato");
        verFormulas.addActionListener(e -> verFormulas());
        g.gridy++;
        g.fill = GridBagConstraints.NONE;
        contenido.add(verFormulas, g);
        g.fill = GridBagConstraints.HORIZONTAL;
        g.gridy++;
        contenido.add(UiUtil.subtitulo("Datos de la fórmula"), g);

        for (Herramienta.Param p : herramienta.params) {
            Selector s = crearSelector(p);
            selectores.put(p.clave(), s);
            List<JComponent> partes = new ArrayList<>();
            g.gridy++;
            g.insets = new Insets(6, 0, 2, 0);
            if (p.tipo() != Herramienta.Tipo.BOOL) {
                JLabel l = new JLabel(p.etiqueta() + (p.opcional() ? "  (opcional)" : ""));
                l.setForeground(VentanaInicio.TEXTO);
                contenido.add(l, g);
                partes.add(l);
                g.gridy++;
                g.insets = new Insets(0, 0, 4, 0);
            }
            contenido.add(s.componente(), g);
            partes.add(s.componente());
            componentesDe.put(p.clave(), partes);
        }
        // Datos que dependen de una opción (p. ej. «Tipo»): se muestran u ocultan al cambiarla.
        for (Herramienta.Condicion c : herramienta.condiciones.values()) {
            if (selectores.get(c.claveOpcion()) instanceof SelectorOpcion so) so.alCambiar(this::actualizarVisibles);
        }
        actualizarVisibles();

        JButton calcular = new JButton("Calcular");
        calcular.setFont(calcular.getFont().deriveFont(Font.BOLD, 14f));
        calcular.setBackground(new Color(0x3B, 0x8E, 0x5A));
        calcular.setForeground(Color.WHITE);
        calcular.addActionListener(e -> calcular());
        exportar = new JButton("Exportar a Excel");
        exportar.setFont(exportar.getFont().deriveFont(Font.BOLD, 14f));
        exportar.setBackground(new Color(0x21, 0x73, 0x46));
        exportar.setForeground(Color.WHITE);
        exportar.setToolTipText("Calcula primero; luego exporta los resultados a un archivo Excel");
        exportar.setEnabled(false);
        exportar.addActionListener(e -> exportarExcel());
        JPanel botones = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 0, 0));
        botones.setOpaque(false);
        botones.add(calcular);
        botones.add(javax.swing.Box.createHorizontalStrut(10));
        botones.add(exportar);
        g.gridy++;
        g.insets = new Insets(16, 0, 6, 0);
        g.fill = GridBagConstraints.NONE;
        contenido.add(botones, g);

        JLabel ayuda = new JLabel("<html>¿Falta un dato? Usa <b>+ Nueva</b> o créalo en <b>Menú Principal</b>.</html>");
        ayuda.setForeground(VentanaInicio.TEXTO_SUAVE);
        g.gridy++;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(6, 0, 0, 0);
        contenido.add(ayuda, g);
        g.gridy++;
        g.weighty = 1;
        contenido.add(new JPanel() {
            {
                setOpaque(false);
            }
        }, g);

        JPanel izquierda = new JPanel(new BorderLayout());
        izquierda.setBackground(VentanaInicio.FONDO);
        izquierda.add(UiUtil.encabezado(herramienta.nombre, herramienta.unidad), BorderLayout.NORTH);
        izquierda.add(UiUtil.scrollVertical(contenido), BorderLayout.CENTER);
        izquierda.setMinimumSize(new Dimension(280, 160));
        return izquierda;
    }

    /** Abre (o trae al frente) el JDialog con las fórmulas de esta herramienta. */
    void verFormulas() {
        if (dialogoFormulas == null || !dialogoFormulas.isDisplayable()) {
            dialogoFormulas = DialogoFormulas.crear(SwingUtilities.getWindowAncestor(this), herramienta);
        }
        dialogoFormulas.setVisible(true);
        dialogoFormulas.toFront();
    }

    JDialog getDialogoFormulas() {
        return dialogoFormulas;
    }

    /** ¿El dato se pide con las opciones elegidas ahora? */
    boolean visible(String clave) {
        Herramienta.Condicion c = herramienta.condiciones.get(clave);
        return c == null || c.valores().contains(Objects.toString(selectores.get(c.claveOpcion()).resolver(), ""));
    }

    private void actualizarVisibles() {
        for (var e : componentesDe.entrySet()) {
            boolean v = visible(e.getKey());
            for (JComponent comp : e.getValue()) comp.setVisible(v);
        }
        revalidate();
        repaint();
    }

    /** Vuelve a leer variables y tablas (por si cambiaron en Menú Principal), conservando lo elegido. */
    void refrescar() {
        for (Selector s : selectores.values()) s.refrescar();
    }

    /** Resuelve los datos elegidos, calcula y muestra el resultado a la derecha. */
    void calcular() {
        while (pestanas.getTabCount() > 0) pestanas.removeTabAt(0);
        Map<String, Object> valores = new LinkedHashMap<>();
        ultimo = null;
        if (exportar != null) exportar.setEnabled(false);
        try {
            for (Herramienta.Param p : herramienta.params) {
                valores.put(p.clave(), visible(p.clave()) ? selectores.get(p.clave()).resolver() : null);
            }
            Herramienta.Salida s = herramienta.calculo.calcular(new Herramienta.Entradas(valores));
            List<TablaResultado.Fila> filas = new ArrayList<>(TablaResultado.convertir(s.texto()));
            filas.add(new TablaResultado.Fila("Datos usados", "", true));
            StringBuilder usados = new StringBuilder();
            List<String[]> datos = new ArrayList<>();
            for (Herramienta.Param p : herramienta.params) {
                if (!visible(p.clave())) continue;
                String d = selectores.get(p.clave()).descripcion();
                if (d.isBlank()) continue;
                datos.add(new String[]{p.clave(), p.etiqueta(), d});
                filas.add(new TablaResultado.Fila(p.etiqueta(), d, false));
                usados.append("• ").append(p.etiqueta()).append(": ").append(d).append('\n');
            }
            textoResultado = s.texto() + "\n\n--- Datos usados ---\n" + usados.toString().trim();
            // Si la fórmula ya trae su propia tabla de resultados, esa va primero y esta queda como «Resumen».
            pestanas.addTab(s.resultadoEnTabla() ? "Resumen" : "Resultados", TablaResultado.crear(filas, false));
            for (Herramienta.Pestana p : s.pestanas()) pestanas.addTab(p.titulo(), p.contenido());
            if (s.resultadoEnTabla() && pestanas.getTabCount() > 1) {
                java.awt.Component principal = pestanas.getComponentAt(1);
                String titulo = pestanas.getTitleAt(1);
                pestanas.removeTabAt(1);
                pestanas.insertTab(titulo, null, principal, null, 0);
            }
            ultimo = new ExportadorExcel.Calculado(filas, s.pestanas(), datos, valores);
            if (exportar != null) exportar.setEnabled(true);
        } catch (Exception ex) {
            String motivo = ex.getMessage() == null ? ex.toString() : ex.getMessage();
            textoResultado = "No se pudo calcular:\n" + motivo;
            pestanas.addTab("Resultados", TablaResultado.crear(List.of(
                    new TablaResultado.Fila("No se pudo calcular", "", true),
                    new TablaResultado.Fila("Motivo", motivo, false)), true));
        }
        pestanas.setSelectedIndex(0);
    }

    /** Botón «Exportar a Excel»: pide interpretaciones, elige el archivo y lo escribe. */
    void exportarExcel() {
        if (ultimo == null) {
            JOptionPane.showMessageDialog(this, "Primero pulsa Calcular.", "Exportar a Excel", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        List<String> interpretaciones = new DialogoInterpretacion(this, herramienta.nombre).mostrar();
        if (interpretaciones == null) return;
        File carpeta = new File(System.getProperty("user.home"), "Documentos");
        if (!carpeta.isDirectory()) carpeta = new File(System.getProperty("user.home"));
        javax.swing.JFileChooser fc = new javax.swing.JFileChooser(carpeta);
        fc.setDialogTitle("Guardar resultados en Excel");
        fc.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Libro de Excel (*.xlsx)", "xlsx"));
        fc.setSelectedFile(new File(carpeta, ExportadorExcel.nombreHoja(herramienta.nombre).replace(' ', '_') + ".xlsx"));
        if (fc.showSaveDialog(this) != javax.swing.JFileChooser.APPROVE_OPTION) return;
        File destino = fc.getSelectedFile();
        if (!destino.getName().toLowerCase(java.util.Locale.ROOT).endsWith(".xlsx")) {
            destino = new File(destino.getParentFile(), destino.getName() + ".xlsx");
        }
        if (destino.exists() && JOptionPane.showConfirmDialog(this, "«" + destino.getName() + "» ya existe. ¿Reemplazarlo?",
                "Exportar a Excel", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE) != JOptionPane.YES_OPTION) return;
        try {
            exportarA(destino, interpretaciones);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "No se pudo exportar:\n" + ex.getMessage(), "Exportar a Excel", JOptionPane.ERROR_MESSAGE);
            return;
        }
        Object[] op = {"Abrir", "Cerrar"};
        int r = JOptionPane.showOptionDialog(this, "Resultados exportados a:\n" + destino.getAbsolutePath(), "Exportar a Excel",
                JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE, null, op, op[0]);
        if (r == 0) {
            File f = destino;
            new Thread(() -> {
                try {
                    java.awt.Desktop.getDesktop().open(f);
                } catch (Exception ignorado) {
                    // Sin programa asociado: el archivo queda guardado igual.
                }
            }, "abrir-excel").start();
        }
    }

    /** Escribe el último resultado en {@code destino} (sin diálogos). */
    void exportarA(File destino, List<String> interpretaciones) throws Exception {
        String doc = SwingUtilities.getWindowAncestor(this) instanceof VentanaHerramientas v && v.getDocumento() != null
                ? v.getDocumento().getName() : null;
        ExportadorExcel.exportar(destino, herramienta, doc, ultimo, interpretaciones);
    }

    ExportadorExcel.Calculado getUltimo() {
        return ultimo;
    }

    String getTextoResultado() {
        return textoResultado;
    }

    String getPestanaSeleccionada() {
        return pestanas.getTitleAt(pestanas.getSelectedIndex());
    }

    /** Tabla mostrada en la pestaña indicada (null si no es una tabla) — para pruebas. */
    javax.swing.table.TableModel getTablaDePestana(String titulo) {
        int i = pestanas.indexOfTab(titulo);
        if (i < 0 || !(pestanas.getComponentAt(i) instanceof JScrollPane sp) || !(sp.getViewport().getView() instanceof javax.swing.JTable t)) return null;
        return t.getModel();
    }

    int getCantidadPestanas() {
        return pestanas.getTabCount();
    }

    /** Elige por programa la opción cuyo texto empieza por {@code texto} (o escribe el valor) — para pruebas. */
    void elegir(String clave, String texto) {
        selectores.get(clave).elegir(texto);
    }

    // =================== selectores ===================

    private Selector crearSelector(Herramienta.Param p) {
        return switch (p.tipo()) {
            case NUM, ENTERO, PROB -> new SelectorVariable(p);
            case SERIE, SERIE_PROB, SERIE_TEXTO -> new SelectorColumna(p);
            case SERIES -> new SelectorColumnas(p);
            case TEXTO -> new SelectorTexto(p);
            case OPCION -> new SelectorOpcion(p);
            case BOOL -> new SelectorBool(p);
        };
    }

    private interface Selector {
        JComponent componente();

        Object resolver();

        default void refrescar() {
        }

        default String descripcion() {
            return "";
        }

        default void elegir(String texto) {
        }
    }

    /** Variable del documento en una lista desplegable; también admite escribir un número. */
    private final class SelectorVariable implements Selector {
        private final Herramienta.Param p;
        private final JComboBox<Object> combo = new JComboBox<>();
        private final JPanel panel = new JPanel(new BorderLayout(6, 0));

        SelectorVariable(Herramienta.Param p) {
            this.p = p;
            combo.setEditable(true);
            combo.setToolTipText("Elige una variable extraída o escribe un número");
            JButton nueva = new JButton("+ Nueva");
            nueva.setToolTipText("Crear una variable nueva");
            nueva.addActionListener(e -> crearVariable());
            panel.setOpaque(false);
            panel.add(combo, BorderLayout.CENTER);
            panel.add(nueva, BorderLayout.EAST);
            refrescar();
            Object pre = preseleccion();
            if (pre != null) combo.setSelectedItem(pre);
            else combo.setSelectedItem(p.porDefecto() == null ? "" : p.porDefecto());
        }

        @Override
        public JComponent componente() {
            return panel;
        }

        @Override
        public void refrescar() {
            Object actual = combo.getSelectedItem();
            DefaultComboBoxModel<Object> m = new DefaultComboBoxModel<>();
            for (ExtractorVariables.Variable v : variables.getVariables()) m.addElement(new ItemVariable(v.nombre(), v.valor()));
            combo.setModel(m);
            if (actual instanceof ItemVariable iv) {
                ItemVariable nuevo = buscar(iv.nombre());
                combo.setSelectedItem(nuevo != null ? nuevo : "");
            } else {
                combo.setSelectedItem(actual == null ? "" : actual);
            }
        }

        private ItemVariable buscar(String nombre) {
            for (int i = 0; i < combo.getItemCount(); i++) {
                if (combo.getItemAt(i) instanceof ItemVariable iv && iv.nombre().equalsIgnoreCase(nombre)) return iv;
            }
            return null;
        }

        private Object preseleccion() {
            for (String alias : p.alias()) {
                String a = PanelVariables.normalizar(alias);
                for (int i = 0; i < combo.getItemCount(); i++) {
                    if (combo.getItemAt(i) instanceof ItemVariable iv && coincide(iv.nombre(), a)) return iv;
                }
            }
            return null;
        }

        private void crearVariable() {
            JTextField nombre = new JTextField(p.alias().isEmpty() ? "" : p.alias().get(0));
            JTextField valor = new JTextField();
            Object[] campos = {"Nombre:", nombre, "Valor:", valor};
            int r = JOptionPane.showConfirmDialog(PanelFormula.this, campos, "Nueva variable para «" + p.etiqueta() + "»",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (r != JOptionPane.OK_OPTION) return;
            String creado = variables.agregarVariable(nombre.getText(), valor.getText());
            refrescar();
            combo.setSelectedItem(buscar(creado));
        }

        @Override
        public Object resolver() {
            // Se lee lo que muestra el editor: una variable elegida ("media = 12,5") o un número escrito a mano.
            Object enEditor = combo.getEditor().getItem();
            String s = enEditor == null ? "" : enEditor.toString().trim();
            ItemVariable elegida = null;
            for (int i = 0; i < combo.getItemCount(); i++) {
                if (combo.getItemAt(i) instanceof ItemVariable iv && iv.toString().equals(s)) elegida = iv;
            }
            String texto = elegida != null ? elegida.valor() : s;
            if (texto.isBlank()) {
                if (p.opcional()) return null;
                throw new IllegalArgumentException("Falta elegir la variable para «" + p.etiqueta() + "».");
            }
            return switch (p.tipo()) {
                case PROB -> {
                    double v = LectorExcel.parsearProbabilidad(texto);
                    if (v < 0 || v > 1) throw new IllegalArgumentException("«" + p.etiqueta() + "» debe ser una probabilidad entre 0 y 1.");
                    yield v;
                }
                case ENTERO -> {
                    double v = numero(texto);
                    if (Math.rint(v) != v) throw new IllegalArgumentException("«" + p.etiqueta() + "» debe ser un número entero (es " + texto + ").");
                    yield (int) v;
                }
                default -> numero(texto);
            };
        }

        private double numero(String texto) {
            Double v = LectorExcel.parsearNumero(texto);
            if (v == null) throw new IllegalArgumentException("«" + p.etiqueta() + "»: «" + texto + "» no es un número.");
            return v;
        }

        @Override
        public String descripcion() {
            Object sel = combo.getEditor().getItem();
            return sel == null ? "" : sel.toString();
        }

        @Override
        public void elegir(String texto) {
            for (int i = 0; i < combo.getItemCount(); i++) {
                if (combo.getItemAt(i) instanceof ItemVariable iv && iv.nombre().equalsIgnoreCase(texto)) {
                    combo.setSelectedItem(iv);
                    return;
                }
            }
            combo.setSelectedItem(texto);
        }
    }

    /** Una columna de una tabla (datos numéricos, probabilidades o texto). */
    private final class SelectorColumna implements Selector {
        private final Herramienta.Param p;
        private final JComboBox<Object> combo = new JComboBox<>();
        private final JPanel panel = new JPanel(new BorderLayout(6, 0));
        private final JButton editar = new JButton("Editar");

        SelectorColumna(Herramienta.Param p) {
            this.p = p;
            combo.setToolTipText("Columna de una tabla del documento");
            JButton nueva = new JButton("+ Nueva");
            nueva.setToolTipText("Crear una tabla nueva con estos datos");
            nueva.addActionListener(e -> crearColumna());
            editar.setToolTipText("Editar los valores de la columna elegida (se guardan en su tabla)");
            editar.addActionListener(e -> editarColumna());
            combo.addActionListener(e -> editar.setEnabled(combo.getSelectedItem() instanceof ItemColumna));
            JPanel botones = new JPanel(new java.awt.GridLayout(1, 2, 6, 0));
            botones.setOpaque(false);
            botones.add(editar);
            botones.add(nueva);
            panel.setOpaque(false);
            panel.add(combo, BorderLayout.CENTER);
            panel.add(botones, BorderLayout.EAST);
            refrescar();
            ItemColumna pre = preseleccion();
            if (pre != null) combo.setSelectedItem(pre);
            editar.setEnabled(combo.getSelectedItem() instanceof ItemColumna);
        }

        @Override
        public JComponent componente() {
            return panel;
        }

        @Override
        public void refrescar() {
            Object actual = combo.getSelectedItem();
            DefaultComboBoxModel<Object> m = new DefaultComboBoxModel<>();
            m.addElement("— elige una columna —");
            for (ItemColumna c : columnas(variables.getTablas())) m.addElement(c);
            combo.setModel(m);
            if (actual instanceof ItemColumna ic) {
                ItemColumna nuevo = buscar(ic.tabla(), ic.columna());
                if (nuevo != null) combo.setSelectedItem(nuevo);
            }
            editar.setEnabled(combo.getSelectedItem() instanceof ItemColumna);
        }

        private ItemColumna buscar(String tabla, int col) {
            for (int i = 0; i < combo.getItemCount(); i++) {
                if (combo.getItemAt(i) instanceof ItemColumna c && c.tabla().equalsIgnoreCase(tabla) && c.columna() == col) return c;
            }
            return null;
        }

        private ItemColumna preseleccion() {
            List<ItemColumna> candidatas = new ArrayList<>();
            for (int i = 0; i < combo.getItemCount(); i++) {
                if (combo.getItemAt(i) instanceof ItemColumna c && (p.tipo() == Herramienta.Tipo.SERIE_TEXTO || c.numerica())) candidatas.add(c);
            }
            for (String alias : p.alias()) {
                String a = PanelVariables.normalizar(alias);
                for (ItemColumna c : candidatas) if (coincide(c.encabezado(), a)) return c;
            }
            return candidatas.size() == 1 ? candidatas.get(0) : null;
        }

        private DialogoNuevaColumna.Clase clase() {
            return switch (p.tipo()) {
                case SERIE_TEXTO -> DialogoNuevaColumna.Clase.TEXTO;
                case SERIE_PROB -> DialogoNuevaColumna.Clase.PROBABILIDAD;
                default -> DialogoNuevaColumna.Clase.NUMERO;
            };
        }

        /** Abre la columna elegida con sus valores; al aceptar, se guardan en su tabla (Menú Principal). */
        void editarColumna() {
            if (!(combo.getSelectedItem() instanceof ItemColumna elegida)) return;
            ItemColumna c = buscar(elegida.tabla(), elegida.columna());
            if (c == null) {
                refrescar();
                return;
            }
            DialogoNuevaColumna.Resultado r = new DialogoNuevaColumna(PanelFormula.this,
                    "Editar «" + c.tabla() + " › " + c.encabezado() + "»", c.encabezado(), clase(), c.datos()).mostrar();
            if (r == null) return;
            variables.editarColumna(c.tabla(), c.columna(), c.conEncabezado(), r.nombre(), r.valores());
            PanelFormula.this.refrescar();
            ItemColumna nueva = buscar(c.tabla(), c.columna());
            if (nueva != null) combo.setSelectedItem(nueva);
        }

        private void crearColumna() {
            DialogoNuevaColumna.Clase clase = clase();
            DialogoNuevaColumna.Resultado r = new DialogoNuevaColumna(PanelFormula.this,
                    "Nueva tabla para «" + p.etiqueta() + "»", p.etiqueta(), clase).mostrar();
            if (r == null) return;
            List<List<String>> filas = new ArrayList<>();
            filas.add(new ArrayList<>(List.of(r.nombre())));
            for (String v : r.valores()) filas.add(new ArrayList<>(List.of(v)));
            String tabla = variables.nombreTablaLibre();
            variables.agregarTabla(new ExtractorVariables.TablaVariable(tabla, filas));
            refrescar();
            ItemColumna nueva = buscar(tabla, 0);
            if (nueva != null) combo.setSelectedItem(nueva);
        }

        @Override
        public Object resolver() {
            if (!(combo.getSelectedItem() instanceof ItemColumna c)) {
                throw new IllegalArgumentException("Falta elegir la columna para «" + p.etiqueta() + "».");
            }
            List<String> celdas = datosDe(c);
            if (celdas.isEmpty()) throw new IllegalArgumentException("La columna «" + c + "» está vacía.");
            if (p.tipo() == Herramienta.Tipo.SERIE_TEXTO) return celdas.toArray(new String[0]);
            double[] r = new double[celdas.size()];
            for (int i = 0; i < r.length; i++) {
                String s = celdas.get(i);
                if (p.tipo() == Herramienta.Tipo.SERIE_PROB) {
                    try {
                        r[i] = LectorExcel.parsearProbabilidad(s);
                    } catch (IllegalArgumentException ex) {
                        throw new IllegalArgumentException("En «" + c + "», «" + s + "» no es una probabilidad.");
                    }
                } else {
                    Double v = LectorExcel.parsearNumero(s);
                    if (v == null) throw new IllegalArgumentException("En «" + c + "», «" + s + "» no es un número.");
                    r[i] = v;
                }
            }
            return r;
        }

        @Override
        public String descripcion() {
            return combo.getSelectedItem() instanceof ItemColumna c ? c.toString() : "";
        }

        @Override
        public void elegir(String texto) {
            for (int i = 0; i < combo.getItemCount(); i++) {
                if (combo.getItemAt(i) instanceof ItemColumna c && c.toString().startsWith(texto)) {
                    combo.setSelectedItem(c);
                    return;
                }
            }
            throw new IllegalArgumentException("No hay columna " + texto);
        }
    }

    /** Varias columnas numéricas (Ctrl+clic). */
    private final class SelectorColumnas implements Selector {
        private final Herramienta.Param p;
        private final DefaultListModel<ItemColumna> modelo = new DefaultListModel<>();
        private final JList<ItemColumna> lista = new JList<>(modelo);
        private final JPanel panel = new JPanel(new BorderLayout(0, 2));

        SelectorColumnas(Herramienta.Param p) {
            this.p = p;
            lista.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
            lista.setVisibleRowCount(4);
            JLabel ayuda = new JLabel("Ctrl + clic para elegir varias");
            ayuda.setForeground(VentanaInicio.TEXTO_SUAVE);
            panel.setOpaque(false);
            panel.add(new JScrollPane(lista), BorderLayout.CENTER);
            panel.add(ayuda, BorderLayout.SOUTH);
            refrescar();
        }

        @Override
        public JComponent componente() {
            return panel;
        }

        @Override
        public void refrescar() {
            List<ItemColumna> antes = lista.getSelectedValuesList();
            modelo.clear();
            for (ItemColumna c : columnas(variables.getTablas())) if (c.numerica()) modelo.addElement(c);
            List<Integer> indices = new ArrayList<>();
            for (int i = 0; i < modelo.size(); i++) {
                for (ItemColumna a : antes) {
                    if (a.tabla().equalsIgnoreCase(modelo.get(i).tabla()) && a.columna() == modelo.get(i).columna()) indices.add(i);
                }
            }
            lista.setSelectedIndices(indices.stream().mapToInt(Integer::intValue).toArray());
        }

        @Override
        public Object resolver() {
            List<ItemColumna> sel = lista.getSelectedValuesList();
            if (sel.size() < 2) throw new IllegalArgumentException("Elige al menos 2 columnas para «" + p.etiqueta() + "».");
            double[][] r = new double[sel.size()][];
            for (int j = 0; j < sel.size(); j++) {
                List<String> celdas = datosDe(sel.get(j));
                r[j] = new double[celdas.size()];
                for (int i = 0; i < celdas.size(); i++) {
                    Double v = LectorExcel.parsearNumero(celdas.get(i));
                    if (v == null) throw new IllegalArgumentException("En «" + sel.get(j) + "», «" + celdas.get(i) + "» no es un número.");
                    r[j][i] = v;
                }
            }
            return r;
        }

        @Override
        public String descripcion() {
            return String.join(" + ", lista.getSelectedValuesList().stream().map(Object::toString).toList());
        }

        @Override
        public void elegir(String texto) {
            List<Integer> idx = new ArrayList<>();
            for (String t : texto.split("\\|")) {
                for (int i = 0; i < modelo.size(); i++) if (modelo.get(i).toString().startsWith(t.trim())) idx.add(i);
            }
            lista.setSelectedIndices(idx.stream().mapToInt(Integer::intValue).toArray());
        }
    }

    private static final class SelectorTexto implements Selector {
        private final Herramienta.Param p;
        private final JTextField campo;

        SelectorTexto(Herramienta.Param p) {
            this.p = p;
            campo = new JTextField(p.porDefecto() == null ? "" : p.porDefecto());
        }

        @Override
        public JComponent componente() {
            return campo;
        }

        @Override
        public Object resolver() {
            String t = campo.getText().trim();
            if (t.isEmpty() && !p.opcional()) throw new IllegalArgumentException("Falta completar «" + p.etiqueta() + "».");
            return t;
        }

        @Override
        public String descripcion() {
            return campo.getText().trim();
        }

        @Override
        public void elegir(String texto) {
            campo.setText(texto);
        }
    }

    private static final class SelectorOpcion implements Selector {
        private final JComboBox<String> combo;

        SelectorOpcion(Herramienta.Param p) {
            combo = new JComboBox<>(p.opciones().toArray(new String[0]));
        }

        void alCambiar(Runnable r) {
            combo.addActionListener(e -> r.run());
        }

        @Override
        public JComponent componente() {
            return combo;
        }

        @Override
        public Object resolver() {
            return Objects.toString(combo.getSelectedItem(), "");
        }

        @Override
        public String descripcion() {
            return Objects.toString(combo.getSelectedItem(), "");
        }

        @Override
        public void elegir(String texto) {
            combo.setSelectedItem(texto);
        }
    }

    private static final class SelectorBool implements Selector {
        private final JCheckBox check;

        SelectorBool(Herramienta.Param p) {
            check = new JCheckBox(p.etiqueta());
            check.setOpaque(false);
        }

        @Override
        public JComponent componente() {
            return check;
        }

        @Override
        public Object resolver() {
            return check.isSelected();
        }

        @Override
        public String descripcion() {
            return check.isSelected() ? "Sí" : "No";
        }

        @Override
        public void elegir(String texto) {
            check.setSelected(Boolean.parseBoolean(texto) || texto.equalsIgnoreCase("si") || texto.equalsIgnoreCase("sí"));
        }
    }

    // =================== datos de tablas ===================

    record ItemVariable(String nombre, String valor) {
        @Override
        public String toString() {
            return nombre + " = " + valor;
        }
    }

    /**
     * Columna de una tabla. Si la primera fila no tiene números (y hay más filas) se toma como encabezado.
     */
    record ItemColumna(String tabla, int columna, String encabezado, int cantidad, boolean numerica, List<String> datos,
            boolean conEncabezado) {
        @Override
        public String toString() {
            return tabla + " › " + encabezado + " (" + cantidad + (cantidad == 1 ? " dato)" : " datos)");
        }
    }

    static List<ItemColumna> columnas(List<ExtractorVariables.TablaVariable> tablas) {
        List<ItemColumna> res = new ArrayList<>();
        for (ExtractorVariables.TablaVariable t : tablas) {
            List<List<String>> filas = t.filas();
            if (filas.isEmpty()) continue;
            int cols = 0;
            for (List<String> f : filas) cols = Math.max(cols, f.size());
            boolean conEncabezado = filas.size() >= 2 && filas.get(0).stream().noneMatch(c -> LectorExcel.parsearNumero(c) != null);
            for (int c = 0; c < cols; c++) {
                String enc = conEncabezado && c < filas.get(0).size() && !filas.get(0).get(c).isBlank()
                        ? filas.get(0).get(c) : UiUtil.columna(c);
                List<String> datos = new ArrayList<>();
                boolean numerica = true;
                for (int r = conEncabezado ? 1 : 0; r < filas.size(); r++) {
                    String v = c < filas.get(r).size() ? filas.get(r).get(c).trim() : "";
                    if (v.isEmpty()) continue;
                    datos.add(v);
                    if (LectorExcel.parsearNumero(v) == null) numerica = false;
                }
                res.add(new ItemColumna(t.nombre(), c, enc, datos.size(), numerica && !datos.isEmpty(), datos, conEncabezado));
            }
        }
        return res;
    }

    /** Datos actuales de la columna (se releen por si se editaron en Menú Principal). */
    private List<String> datosDe(ItemColumna c) {
        for (ItemColumna actual : columnas(variables.getTablas())) {
            if (actual.tabla().equalsIgnoreCase(c.tabla()) && actual.columna() == c.columna()) return actual.datos();
        }
        throw new IllegalArgumentException("La columna «" + c + "» ya no existe.");
    }

    /** ¿El nombre coincide con el alias como palabra completa? ("desviación estándar" coincide con "desviacion"). */
    static boolean coincide(String nombre, String aliasNormalizado) {
        String n = " " + PanelVariables.normalizar(nombre).replaceAll("[^\\p{L}\\p{N}]+", " ") + " ";
        return n.contains(" " + aliasNormalizado + " ");
    }
}
