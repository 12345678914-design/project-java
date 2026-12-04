package com.mycompany.proyecto.java.vistas;

import com.mycompany.proyecto.java.logica.LectorExcel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

/**
 * Diálogo para crear una columna de datos valor por valor: un campo de texto con botón
 * "Agregar" (o Enter) y debajo una tabla con los valores agregados, que se pueden corregir o quitar.
 */
class DialogoNuevaColumna extends JDialog {

    /** Qué valores acepta la columna. */
    enum Clase { NUMERO, PROBABILIDAD, TEXTO }

    record Resultado(String nombre, List<String> valores) {
    }

    private final Clase clase;
    private final JTextField txtNombre;
    private final JTextField txtValor = new JTextField();
    private final JLabel lblAviso = new JLabel(" ");
    private final JLabel lblCantidad = new JLabel("0 valores");
    private final DefaultTableModel modelo = new DefaultTableModel(new Object[]{"#", "Valor"}, 0) {
        @Override
        public boolean isCellEditable(int fila, int col) {
            return col == 1;
        }
    };
    private final JTable tabla = new JTable(modelo);
    private Resultado resultado;

    DialogoNuevaColumna(Component padre, String titulo, String nombreInicial, Clase clase) {
        this(padre, titulo, nombreInicial, clase, List.of());
    }

    /** Con {@code iniciales} la tabla empieza con esos valores (para editar una columna existente). */
    DialogoNuevaColumna(Component padre, String titulo, String nombreInicial, Clase clase, List<String> iniciales) {
        super(SwingUtilities.getWindowAncestor(padre), titulo, ModalityType.APPLICATION_MODAL);
        this.clase = clase;
        txtNombre = new JTextField(nombreInicial);

        JButton agregar = new JButton("Agregar");
        agregar.addActionListener(e -> agregar());
        txtValor.addActionListener(e -> agregar()); // Enter también agrega
        txtValor.setToolTipText(switch (clase) {
            case NUMERO -> "Escribe un número (12, 3.5 o 3,5) y pulsa Agregar o Enter";
            case PROBABILIDAD -> "Escribe una probabilidad (0.25, 25% o 25) y pulsa Agregar o Enter";
            case TEXTO -> "Escribe un valor o categoría y pulsa Agregar o Enter";
        });

        tabla.setRowHeight(26);
        tabla.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        tabla.putClientProperty("terminateEditOnFocusLost", Boolean.TRUE);
        tabla.getTableHeader().setReorderingAllowed(false);
        tabla.getColumnModel().getColumn(0).setMaxWidth(48);
        tabla.getColumnModel().getColumn(0).setPreferredWidth(40);
        modelo.addTableModelListener(e -> {
            if (e.getColumn() == 1 && e.getFirstRow() >= 0 && e.getFirstRow() < modelo.getRowCount()) {
                String v = UiUtil.texto(modelo.getValueAt(e.getFirstRow(), 1));
                String error = validar(v);
                aviso(error == null ? " " : "Fila " + (e.getFirstRow() + 1) + ": " + error);
            }
        });
        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setPreferredSize(new Dimension(360, 220));

        JButton quitar = new JButton("− Quitar seleccionados");
        quitar.addActionListener(e -> quitarSeleccionados());
        JButton cancelar = new JButton("Cancelar");
        cancelar.addActionListener(e -> dispose());
        JButton aceptar = new JButton("Aceptar");
        aceptar.addActionListener(e -> aceptar());

        lblAviso.setForeground(VentanaInicio.COLOR_ERROR);
        lblCantidad.setForeground(VentanaInicio.TEXTO_SUAVE);

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.gridy = 0;
        g.gridwidth = 2;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(0, 0, 4, 0);
        form.add(new JLabel("Nombre de la columna:"), g);
        g.gridy++;
        g.insets = new Insets(0, 0, 12, 0);
        form.add(txtNombre, g);
        g.gridy++;
        g.insets = new Insets(0, 0, 4, 0);
        form.add(new JLabel("Valor:"), g);
        g.gridy++;
        g.gridwidth = 1;
        g.insets = new Insets(0, 0, 4, 6);
        form.add(txtValor, g);
        g.gridx = 1;
        g.weightx = 0;
        g.insets = new Insets(0, 0, 4, 0);
        form.add(agregar, g);
        g.gridx = 0;
        g.gridy++;
        g.gridwidth = 2;
        g.weightx = 1;
        form.add(lblAviso, g);
        g.gridy++;
        g.weighty = 1;
        g.fill = GridBagConstraints.BOTH;
        g.insets = new Insets(4, 0, 4, 0);
        form.add(scroll, g);
        g.gridy++;
        g.weighty = 0;
        g.fill = GridBagConstraints.HORIZONTAL;
        JPanel bajoTabla = new JPanel(new BorderLayout());
        bajoTabla.add(quitar, BorderLayout.WEST);
        bajoTabla.add(lblCantidad, BorderLayout.EAST);
        form.add(bajoTabla, g);

        JPanel pie = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        pie.setBorder(BorderFactory.createEmptyBorder(12, 0, 0, 0));
        pie.add(cancelar);
        pie.add(aceptar);

        JPanel raiz = new JPanel(new BorderLayout());
        raiz.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        raiz.add(form, BorderLayout.CENTER);
        raiz.add(pie, BorderLayout.SOUTH);
        setContentPane(raiz);
        getRootPane().registerKeyboardAction(e -> dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
        for (String v : iniciales) modelo.addRow(new Object[]{modelo.getRowCount() + 1, v});
        actualizarCantidad();
        pack();
        setMinimumSize(getSize());
        setLocationRelativeTo(padre);
        SwingUtilities.invokeLater(txtValor::requestFocusInWindow);
    }

    /** Muestra el diálogo y devuelve lo creado, o null si se canceló. */
    Resultado mostrar() {
        setVisible(true);
        return resultado;
    }

    /** Agrega el valor del campo a la tabla (botón Agregar o Enter). */
    void agregar() {
        String v = txtValor.getText().trim();
        if (v.isEmpty()) {
            aviso("Escribe un valor antes de agregar.");
            return;
        }
        String error = validar(v);
        if (error != null) {
            aviso(error);
            txtValor.selectAll();
            return;
        }
        modelo.addRow(new Object[]{modelo.getRowCount() + 1, v});
        int f = modelo.getRowCount() - 1;
        tabla.scrollRectToVisible(tabla.getCellRect(f, 0, true));
        txtValor.setText("");
        aviso(" ");
        actualizarCantidad();
        txtValor.requestFocusInWindow();
    }

    private void quitarSeleccionados() {
        UiUtil.detenerEdicion(tabla);
        int[] sel = tabla.getSelectedRows();
        for (int i = sel.length - 1; i >= 0; i--) modelo.removeRow(sel[i]);
        for (int i = 0; i < modelo.getRowCount(); i++) modelo.setValueAt(i + 1, i, 0);
        actualizarCantidad();
    }

    void aceptar() {
        UiUtil.detenerEdicion(tabla);
        List<String> valores = new ArrayList<>();
        for (int i = 0; i < modelo.getRowCount(); i++) {
            String v = UiUtil.texto(modelo.getValueAt(i, 1));
            if (v.isEmpty()) continue;
            String error = validar(v);
            if (error != null) {
                aviso("Fila " + (i + 1) + ": " + error);
                tabla.changeSelection(i, 1, false, false);
                return;
            }
            valores.add(v);
        }
        if (valores.isEmpty()) {
            aviso("Agrega al menos un valor.");
            txtValor.requestFocusInWindow();
            return;
        }
        String nombre = txtNombre.getText().isBlank() ? "Datos" : txtNombre.getText().trim();
        resultado = new Resultado(nombre, valores);
        dispose();
    }

    /** null si el valor es válido para esta columna; si no, el motivo. */
    String validar(String v) {
        return switch (clase) {
            case TEXTO -> null;
            case NUMERO -> LectorExcel.parsearNumero(v) == null ? "«" + v + "» no es un número." : null;
            case PROBABILIDAD -> {
                try {
                    double p = LectorExcel.parsearProbabilidad(v);
                    yield p < 0 || p > 1 ? "«" + v + "» no es una probabilidad entre 0 y 1." : null;
                } catch (IllegalArgumentException ex) {
                    yield "«" + v + "» no es una probabilidad.";
                }
            }
        };
    }

    private void aviso(String texto) {
        lblAviso.setText(texto);
    }

    private void actualizarCantidad() {
        int n = modelo.getRowCount();
        lblCantidad.setText(n + (n == 1 ? " valor" : " valores"));
    }

    // ---- acceso para pruebas ----

    void escribir(String v) {
        txtValor.setText(v);
    }

    String getAviso() {
        return lblAviso.getText();
    }

    List<String> getValores() {
        List<String> r = new ArrayList<>();
        for (int i = 0; i < modelo.getRowCount(); i++) r.add(UiUtil.texto(modelo.getValueAt(i, 1)));
        return r;
    }

    JTable getTabla() {
        return tabla;
    }

    Resultado getResultado() {
        return resultado;
    }
}
