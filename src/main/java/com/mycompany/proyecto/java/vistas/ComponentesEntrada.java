package com.mycompany.proyecto.java.vistas;

import com.mycompany.proyecto.java.logica.LectorExcel;
import com.mycompany.proyecto.java.logica.LectorExcel.ColumnaDetectada;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.Toolkit;
import java.awt.datatransfer.DataFlavor;
import java.awt.dnd.DnDConstants;
import java.awt.dnd.DropTarget;
import java.awt.dnd.DropTargetAdapter;
import java.awt.dnd.DropTargetDragEvent;
import java.awt.dnd.DropTargetDropEvent;
import java.awt.dnd.DropTargetEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;

/**
 * Componentes visuales simples para entrada de datos:
 * - DropAreaExcel (arrastrar y soltar .xlsx / .xls / .csv o hacer clic)
 * - Selector visual de columnas por nombre (sin índices 0-based)
 * - TablaDatosPanel (mini-hoja editable con Pegar desde Excel, + Fila, Limpiar)
 */
public final class ComponentesEntrada {

    private ComponentesEntrada() {
    }

    /**
     * Área visual para arrastrar y soltar archivos Excel o hacer clic para buscar.
     */
    public static class DropAreaExcel extends JPanel {

        private boolean arrastrando = false;
        private final JLabel lblTexto;

        public DropAreaExcel(String mensaje, Consumer<File> alRecibirArchivo) {
            super(new BorderLayout());
            setPreferredSize(new Dimension(200, 48));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setOpaque(true);
            setBackground(new Color(0x2B, 0x2E, 0x3B));
            setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));

            lblTexto = new JLabel(mensaje, SwingConstants.CENTER);
            lblTexto.setFont(lblTexto.getFont().deriveFont(Font.BOLD, 12.5f));
            lblTexto.setForeground(new Color(0x8B, 0xE9, 0xFD));
            add(lblTexto, BorderLayout.CENTER);

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    JFileChooser fc = new JFileChooser();
                    fc.setFileFilter(new FileNameExtensionFilter("Excel o CSV (*.xlsx, *.xls, *.csv)", "xlsx", "xls", "csv"));
                    if (fc.showOpenDialog(DropAreaExcel.this) == JFileChooser.APPROVE_OPTION) {
                        alRecibirArchivo.accept(fc.getSelectedFile());
                    }
                }
            });

            new DropTarget(this, DnDConstants.ACTION_COPY, new DropTargetAdapter() {
                @Override
                public void dragEnter(DropTargetDragEvent dtde) {
                    arrastrando = true;
                    setBackground(new Color(0x37, 0x3D, 0x52));
                    repaint();
                }

                @Override
                public void dragExit(DropTargetEvent dte) {
                    arrastrando = false;
                    setBackground(new Color(0x2B, 0x2E, 0x3B));
                    repaint();
                }

                @Override
                public void drop(DropTargetDropEvent dtde) {
                    arrastrando = false;
                    setBackground(new Color(0x2B, 0x2E, 0x3B));
                    repaint();
                    try {
                        dtde.acceptDrop(DnDConstants.ACTION_COPY);
                        Object data = dtde.getTransferable().getTransferData(DataFlavor.javaFileListFlavor);
                        if (data instanceof List<?> files && !files.isEmpty() && files.get(0) instanceof File f) {
                            String n = f.getName().toLowerCase();
                            if (n.endsWith(".xlsx") || n.endsWith(".xls") || n.endsWith(".csv")) {
                                alRecibirArchivo.accept(f);
                                dtde.dropComplete(true);
                                return;
                            } else {
                                JOptionPane.showMessageDialog(DropAreaExcel.this,
                                        "Suelta un archivo Excel (.xlsx, .xls) o .csv.",
                                        "Formato no compatible", JOptionPane.WARNING_MESSAGE);
                            }
                        }
                    } catch (Exception ex) {
                        PanelesTemas.mostrarError(DropAreaExcel.this, ex);
                    }
                    dtde.dropComplete(false);
                }
            }, true);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(arrastrando ? new Color(0x50, 0xFA, 0x7B) : new Color(0x62, 0x72, 0xA4));
            g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND, 0, new float[]{6f, 4f}, 0));
            g2.drawRoundRect(2, 2, getWidth() - 5, getHeight() - 5, 10, 10);
            g2.dispose();
        }
    }

    /**
     * Mini-tabla editable estilo hoja de cálculo con botones + Fila, - Quitar, Pegar de Excel y Limpiar.
     */
    public static class TablaDatosPanel extends JPanel {

        private final DefaultTableModel modelo;
        private final JTable tabla;
        private final JLabel lblContador;
        private final JPanel toolbarExtra;

        public TablaDatosPanel(String[] columnas, Object[][] datosIniciales, Consumer<File> onExcelDrop) {
            super(new BorderLayout(6, 6));
            this.modelo = new DefaultTableModel(datosIniciales, columnas);
            this.tabla = new JTable(modelo);
            this.tabla.putClientProperty("terminateEditOnFocusLost", Boolean.TRUE);
            this.lblContador = new JLabel();
            this.toolbarExtra = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));

            JPanel top = new JPanel(new BorderLayout(6, 6));
            if (onExcelDrop != null) {
                top.add(new DropAreaExcel("Arrastra aquí tu Excel (.xlsx / .xls / .csv) o haz clic para importar", onExcelDrop),
                        BorderLayout.NORTH);
            }

            JPanel barra = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
            JButton btnAdd = new JButton("+ Fila");
            JButton btnDel = new JButton("- Quitar");
            JButton btnPegar = new JButton("Pegar de Excel");
            JButton btnLimpiar = new JButton("Limpiar");

            barra.add(btnAdd);
            barra.add(btnDel);
            barra.add(btnPegar);
            barra.add(btnLimpiar);
            barra.add(toolbarExtra);
            barra.add(lblContador);
            top.add(barra, BorderLayout.SOUTH);

            JScrollPane scroll = new JScrollPane(tabla);
            scroll.setPreferredSize(new Dimension(400, 150));

            add(top, BorderLayout.NORTH);
            add(scroll, BorderLayout.CENTER);

            btnAdd.addActionListener(e -> {
                terminarEdicion();
                modelo.addRow(new Object[modelo.getColumnCount()]);
                actualizarContador();
            });
            btnDel.addActionListener(e -> {
                terminarEdicion();
                int[] rows = tabla.getSelectedRows();
                if (rows.length > 0) {
                    for (int i = rows.length - 1; i >= 0; i--) {
                        modelo.removeRow(rows[i]);
                    }
                } else if (modelo.getRowCount() > 0) {
                    modelo.removeRow(modelo.getRowCount() - 1);
                }
                actualizarContador();
            });
            btnPegar.addActionListener(e -> pegarDesdePortapapeles());
            btnLimpiar.addActionListener(e -> {
                terminarEdicion();
                modelo.setRowCount(0);
                actualizarContador();
            });
            modelo.addTableModelListener(e -> actualizarContador());
            actualizarContador();
        }

        public JPanel getToolbarExtra() {
            return toolbarExtra;
        }

        public void agregarColumnaPredictor() {
            terminarEdicion();
            int nCols = modelo.getColumnCount();
            int idxY = nCols - 1;
            Object[][] respaldo = new Object[modelo.getRowCount()][nCols + 1];
            String[] nuevosNombres = new String[nCols + 1];
            for (int c = 0; c < idxY; c++) nuevosNombres[c] = modelo.getColumnName(c);
            nuevosNombres[idxY] = "X" + (idxY + 1);
            nuevosNombres[idxY + 1] = "Y";
            for (int r = 0; r < modelo.getRowCount(); r++) {
                for (int c = 0; c < idxY; c++) respaldo[r][c] = modelo.getValueAt(r, c);
                respaldo[r][idxY] = "";
                respaldo[r][idxY + 1] = modelo.getValueAt(r, idxY);
            }
            modelo.setDataVector(respaldo, nuevosNombres);
            actualizarContador();
        }

        public void cargarColumna(double[] valores) {
            terminarEdicion();
            modelo.setRowCount(0);
            for (double v : valores) {
                modelo.addRow(new Object[]{Math.rint(v) == v ? (long) v : v});
            }
            actualizarContador();
        }

        public void cargarTextos(String[] textos) {
            terminarEdicion();
            modelo.setRowCount(0);
            for (String s : textos) {
                modelo.addRow(new Object[]{s});
            }
            actualizarContador();
        }

        public void cargarPares(double[] x, double[] y) {
            terminarEdicion();
            modelo.setRowCount(0);
            int n = Math.min(x.length, y.length);
            for (int i = 0; i < n; i++) {
                modelo.addRow(new Object[]{
                    Math.rint(x[i]) == x[i] ? (long) x[i] : x[i],
                    Math.rint(y[i]) == y[i] ? (long) y[i] : y[i]
                });
            }
            actualizarContador();
        }

        public void cargarMatriz(double[][] filas) {
            terminarEdicion();
            if (filas.length == 0) return;
            int cols = filas[0].length;
            String[] headers = new String[cols];
            for (int c = 0; c < cols - 1; c++) headers[c] = "X" + (c + 1);
            headers[cols - 1] = "Y";
            Object[][] data = new Object[filas.length][cols];
            for (int r = 0; r < filas.length; r++) {
                for (int c = 0; c < cols; c++) data[r][c] = filas[r][c];
            }
            modelo.setDataVector(data, headers);
            actualizarContador();
        }

        public double[] obtenerColumnaNumerica() {
            terminarEdicion();
            List<Double> lista = new ArrayList<>();
            for (int r = 0; r < modelo.getRowCount(); r++) {
                Object val = modelo.getValueAt(r, 0);
                if (val != null) {
                    Double num = LectorExcel.parsearNumero(val.toString());
                    if (num != null) lista.add(num);
                }
            }
            double[] arr = new double[lista.size()];
            for (int i = 0; i < lista.size(); i++) arr[i] = lista.get(i);
            return arr;
        }

        public String[] obtenerColumnaTexto() {
            terminarEdicion();
            List<String> lista = new ArrayList<>();
            for (int r = 0; r < modelo.getRowCount(); r++) {
                Object val = modelo.getValueAt(r, 0);
                if (val != null && !val.toString().trim().isEmpty()) {
                    lista.add(val.toString().trim());
                }
            }
            return lista.toArray(new String[0]);
        }

        public double[][] obtenerPares() {
            terminarEdicion();
            List<Double> xs = new ArrayList<>();
            List<Double> ys = new ArrayList<>();
            for (int r = 0; r < modelo.getRowCount(); r++) {
                Object vx = modelo.getValueAt(r, 0);
                Object vy = modelo.getColumnCount() > 1 ? modelo.getValueAt(r, 1) : null;
                if (vx != null && vy != null) {
                    Double x = LectorExcel.parsearNumero(vx.toString());
                    Double y = LectorExcel.parsearNumero(vy.toString());
                    if (x != null && y != null) {
                        xs.add(x);
                        ys.add(y);
                    }
                }
            }
            double[] ax = new double[xs.size()];
            double[] ay = new double[ys.size()];
            for (int i = 0; i < xs.size(); i++) {
                ax[i] = xs.get(i);
                ay[i] = ys.get(i);
            }
            return new double[][]{ax, ay};
        }

        public double[][] obtenerMatrizX() {
            terminarEdicion();
            int p = modelo.getColumnCount() - 1;
            List<double[]> filas = new ArrayList<>();
            for (int r = 0; r < modelo.getRowCount(); r++) {
                double[] row = new double[p];
                boolean ok = true;
                for (int c = 0; c < p; c++) {
                    Object v = modelo.getValueAt(r, c);
                    Double num = (v == null) ? null : LectorExcel.parsearNumero(v.toString());
                    if (num == null) { ok = false; break; }
                    row[c] = num;
                }
                Object vy = modelo.getValueAt(r, p);
                if (vy == null || LectorExcel.parsearNumero(vy.toString()) == null) ok = false;
                if (ok) filas.add(row);
            }
            return filas.toArray(new double[0][]);
        }

        public double[] obtenerColumnaYMultiple() {
            terminarEdicion();
            int colY = modelo.getColumnCount() - 1;
            int p = colY;
            List<Double> ys = new ArrayList<>();
            for (int r = 0; r < modelo.getRowCount(); r++) {
                boolean ok = true;
                for (int c = 0; c < p; c++) {
                    Object v = modelo.getValueAt(r, c);
                    if (v == null || LectorExcel.parsearNumero(v.toString()) == null) { ok = false; break; }
                }
                Object vy = modelo.getValueAt(r, colY);
                Double numY = (vy == null) ? null : LectorExcel.parsearNumero(vy.toString());
                if (ok && numY != null) ys.add(numY);
            }
            double[] arr = new double[ys.size()];
            for (int i = 0; i < ys.size(); i++) arr[i] = ys.get(i);
            return arr;
        }

        private void pegarDesdePortapapeles() {
            try {
                terminarEdicion();
                String texto = (String) Toolkit.getDefaultToolkit().getSystemClipboard().getData(DataFlavor.stringFlavor);
                if (texto == null || texto.trim().isEmpty()) {
                    JOptionPane.showMessageDialog(this, "El portapapeles está vacío. Copia celdas de Excel primero.");
                    return;
                }
                String[] lineas = texto.trim().split("\\r?\\n");
                int colsTabla = modelo.getColumnCount();
                List<Object[]> nuevas = new ArrayList<>();

                for (String linea : lineas) {
                    if (linea.trim().isEmpty()) continue;
                    String[] celdas = linea.contains("\t") ? linea.split("\t")
                            : (colsTabla == 1 ? linea.split("[,;]+") : linea.split("[;\\t]+"));
                    if (colsTabla == 1 && !linea.contains("\t")) {
                        for (String c : celdas) {
                            if (!c.trim().isEmpty()) nuevas.add(new Object[]{c.trim()});
                        }
                    } else {
                        Object[] row = new Object[colsTabla];
                        for (int c = 0; c < colsTabla; c++) {
                            row[c] = (c < celdas.length) ? celdas[c].trim() : "";
                        }
                        nuevas.add(row);
                    }
                }
                if (!nuevas.isEmpty()) {
                    modelo.setRowCount(0);
                    for (Object[] r : nuevas) modelo.addRow(r);
                    actualizarContador();
                }
            } catch (Exception ex) {
                PanelesTemas.mostrarError(this, ex);
            }
        }

        private void terminarEdicion() {
            if (tabla.isEditing() && tabla.getCellEditor() != null) {
                tabla.getCellEditor().stopCellEditing();
            }
        }

        private void actualizarContador() {
            lblContador.setText("  (" + modelo.getRowCount() + " filas)");
        }
    }

    /**
     * Selector visual inteligente para importar 1 columna desde un File Excel (.xlsx/.xls/.csv).
     */
    public static double[] importarColumnaNumericaDeArchivo(Component parent, File file) {
        SeleccionHoja sel = abrirSelectorHoja(parent, file);
        if (sel == null) return null;

        List<ColumnaDetectada> cols = LectorExcel.detectarColumnas(sel.filas);
        if (cols.isEmpty()) {
            JOptionPane.showMessageDialog(parent, "No se detectaron datos en esa hoja.");
            return null;
        }
        JComboBox<ColumnaDetectada> cbCol = new JComboBox<>(cols.toArray(new ColumnaDetectada[0]));
        JSpinner spFila = new JSpinner(new SpinnerNumberModel(cols.get(0).filaInicioDatos() + 1, 1, Math.max(1, sel.filas.size()), 1));

        JTable preview = crearPreviewInteractivo(sel.filas, colIdx -> seleccionarColumnaEnCombo(cbCol, colIdx));
        cbCol.addActionListener(e -> {
            ColumnaDetectada c = (ColumnaDetectada) cbCol.getSelectedItem();
            if (c != null) spFila.setValue(c.filaInicioDatos() + 1);
        });

        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setPreferredSize(new Dimension(680, 380));
        panel.add(new JLabel("Haz clic en la columna que quieres importar o elígela abajo:"), BorderLayout.NORTH);
        panel.add(new JScrollPane(preview), BorderLayout.CENTER);

        JPanel controles = new JPanel(new GridLayout(2, 2, 8, 6));
        controles.add(new JLabel("Columna a importar:")); controles.add(cbCol);
        controles.add(new JLabel("Empezar desde la fila:")); controles.add(spFila);
        panel.add(controles, BorderLayout.SOUTH);

        if (JOptionPane.showConfirmDialog(parent, panel, "Importar datos de Excel", JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) {
            return null;
        }
        ColumnaDetectada elegida = (ColumnaDetectada) cbCol.getSelectedItem();
        if (elegida == null) return null;
        int filaInicio0 = ((Integer) spFila.getValue()) - 1;
        return LectorExcel.extraerColumnaNumerica(sel.filas, elegida.indice(), filaInicio0);
    }

    public static String[] importarColumnaTextoDeArchivo(Component parent, File file) {
        SeleccionHoja sel = abrirSelectorHoja(parent, file);
        if (sel == null) return null;

        List<ColumnaDetectada> cols = LectorExcel.detectarColumnas(sel.filas);
        if (cols.isEmpty()) return null;

        JComboBox<ColumnaDetectada> cbCol = new JComboBox<>(cols.toArray(new ColumnaDetectada[0]));
        JSpinner spFila = new JSpinner(new SpinnerNumberModel(cols.get(0).filaInicioDatos() + 1, 1, Math.max(1, sel.filas.size()), 1));
        JTable preview = crearPreviewInteractivo(sel.filas, colIdx -> seleccionarColumnaEnCombo(cbCol, colIdx));

        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setPreferredSize(new Dimension(680, 380));
        panel.add(new JLabel("Haz clic en la columna o selecciónala por nombre:"), BorderLayout.NORTH);
        panel.add(new JScrollPane(preview), BorderLayout.CENTER);

        JPanel controles = new JPanel(new GridLayout(2, 2, 8, 6));
        controles.add(new JLabel("Columna a importar:")); controles.add(cbCol);
        controles.add(new JLabel("Empezar desde la fila:")); controles.add(spFila);
        panel.add(controles, BorderLayout.SOUTH);

        if (JOptionPane.showConfirmDialog(parent, panel, "Importar columna de Excel", JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) {
            return null;
        }
        ColumnaDetectada elegida = (ColumnaDetectada) cbCol.getSelectedItem();
        if (elegida == null) return null;
        return LectorExcel.extraerColumnaTexto(sel.filas, elegida.indice(), ((Integer) spFila.getValue()) - 1);
    }

    public static double[][] importarParesDeArchivo(Component parent, File file) {
        SeleccionHoja sel = abrirSelectorHoja(parent, file);
        if (sel == null) return null;

        List<ColumnaDetectada> cols = LectorExcel.detectarColumnas(sel.filas);
        if (cols.size() < 2) {
            JOptionPane.showMessageDialog(parent, "Se necesitan al menos 2 columnas con datos.");
            return null;
        }
        JComboBox<ColumnaDetectada> cbX = new JComboBox<>(cols.toArray(new ColumnaDetectada[0]));
        JComboBox<ColumnaDetectada> cbY = new JComboBox<>(cols.toArray(new ColumnaDetectada[0]));
        cbY.setSelectedIndex(Math.min(1, cols.size() - 1));
        int filaSugerida = Math.max(cols.get(0).filaInicioDatos(), cols.get(Math.min(1, cols.size() - 1)).filaInicioDatos()) + 1;
        JSpinner spFila = new JSpinner(new SpinnerNumberModel(filaSugerida, 1, Math.max(1, sel.filas.size()), 1));

        final boolean[] turnoY = {false};
        JTable preview = crearPreviewInteractivo(sel.filas, colIdx -> {
            seleccionarColumnaEnCombo(turnoY[0] ? cbY : cbX, colIdx);
            turnoY[0] = !turnoY[0];
        });

        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setPreferredSize(new Dimension(680, 400));
        panel.add(new JLabel("Elige las columnas X e Y (también puedes hacer clic alternado sobre la tabla):"), BorderLayout.NORTH);
        panel.add(new JScrollPane(preview), BorderLayout.CENTER);

        JPanel controles = new JPanel(new GridLayout(3, 2, 8, 6));
        controles.add(new JLabel("Columna X:")); controles.add(cbX);
        controles.add(new JLabel("Columna Y:")); controles.add(cbY);
        controles.add(new JLabel("Empezar desde la fila:")); controles.add(spFila);
        panel.add(controles, BorderLayout.SOUTH);

        if (JOptionPane.showConfirmDialog(parent, panel, "Importar columnas X e Y", JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) {
            return null;
        }
        ColumnaDetectada cx = (ColumnaDetectada) cbX.getSelectedItem();
        ColumnaDetectada cy = (ColumnaDetectada) cbY.getSelectedItem();
        if (cx == null || cy == null) return null;
        return LectorExcel.extraerParesNumericos(sel.filas, cx.indice(), cy.indice(), ((Integer) spFila.getValue()) - 1);
    }

    private record SeleccionHoja(List<List<String>> filas) {}

    private static SeleccionHoja abrirSelectorHoja(Component parent, File file) {
        try {
            List<String> hojas = LectorExcel.listarHojas(file);
            if (hojas.isEmpty()) {
                JOptionPane.showMessageDialog(parent, "El archivo no contiene hojas.");
                return null;
            }
            String elegida = hojas.get(0);
            if (hojas.size() > 1) {
                JComboBox<String> cb = new JComboBox<>(new DefaultComboBoxModel<>(hojas.toArray(new String[0])));
                if (JOptionPane.showConfirmDialog(parent, cb, "Selecciona la hoja de " + file.getName(), JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) {
                    return null;
                }
                elegida = (String) cb.getSelectedItem();
            }
            return new SeleccionHoja(LectorExcel.leerHoja(file, elegida));
        } catch (Exception ex) {
            PanelesTemas.mostrarError(parent, ex);
            return null;
        }
    }

    private static JTable crearPreviewInteractivo(List<List<String>> filas, Consumer<Integer> alClickearColumna) {
        JTable preview = new JTable(LectorExcel.generarPreviewTabla(filas));
        preview.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        preview.setColumnSelectionAllowed(true);
        preview.setRowSelectionAllowed(false);
        preview.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int col = preview.columnAtPoint(e.getPoint());
                if (col >= 1) { // col 0 es "Fila"
                    alClickearColumna.accept(col - 1);
                }
            }
        });
        return preview;
    }

    private static void seleccionarColumnaEnCombo(JComboBox<ColumnaDetectada> cb, int colIndex) {
        for (int i = 0; i < cb.getItemCount(); i++) {
            if (cb.getItemAt(i).indice() == colIndex) {
                cb.setSelectedIndex(i);
                return;
            }
        }
    }
}
