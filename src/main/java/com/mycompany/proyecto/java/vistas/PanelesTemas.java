package com.mycompany.proyecto.java.vistas;

import com.mycompany.proyecto.java.logica.LectorExcel;
import com.mycompany.proyecto.java.vistas.ComponentesEntrada.TablaDatosPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Toolkit;
import java.awt.Window;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import org.jfree.chart.ChartPanel;

/**
 * Despachador central de paneles por tema (1.1 a 4.7) y utilidades compartidas.
 */
public final class PanelesTemas {

    private PanelesTemas() {
    }

    public static JPanel crearPanelPorCodigo(String codigo) {
        return switch (codigo) {
            case "1.1" -> PanelesUnidad1.crear1_1();
            case "1.2" -> PanelesUnidad1.crear1_2();
            case "1.3" -> PanelesUnidad1.crear1_3();
            case "1.4" -> PanelesUnidad1.crear1_4();
            case "1.5" -> PanelesUnidad1.crear1_5();
            case "1.6", "1.7" -> PanelesUnidad1.crear1_6_y_7(codigo);
            case "2.1", "2.2", "2.3", "2.4", "2.5" -> PanelesUnidad2.crearSimple(codigo);
            case "2.6" -> PanelesUnidad2.crear2_6Multiple();
            case "2.7" -> PanelesUnidad2.crearSimple("2.7");
            case "3.1", "3.2", "3.3" -> PanelesUnidad3.crearCombinatoria(codigo);
            case "3.4" -> PanelesUnidad3.crear3_4Clasica();
            case "3.5" -> PanelesUnidad3.crear3_5Reglas();
            case "3.6" -> PanelesUnidad3.crear3_6Bayes();
            case "3.7" -> PanelesUnidad3.crear3_7Simulacion();
            case "4.1", "4.2" -> PanelesUnidad4.crear4_1_y_2(codigo);
            case "4.3" -> PanelesUnidad4.crear4_3Binomial();
            case "4.4" -> PanelesUnidad4.crear4_4Poisson();
            case "4.5" -> PanelesUnidad4.crear4_5Uniforme();
            case "4.6" -> PanelesUnidad4.crear4_6Normal();
            case "4.7" -> PanelesUnidad4.crear4_7Integracion();
            default -> crearContenedor("Tema " + codigo);
        };
    }

    static TablaDatosPanel crearTablaNumerica(String nombreCol, double[] iniciales) {
        Object[][] rows = new Object[iniciales.length][1];
        for (int i = 0; i < iniciales.length; i++) {
            rows[i][0] = Math.rint(iniciales[i]) == iniciales[i] ? (long) iniciales[i] : iniciales[i];
        }
        final TablaDatosPanel[] ref = new TablaDatosPanel[1];
        ref[0] = new TablaDatosPanel(new String[]{nombreCol}, rows, file -> {
            double[] datos = ComponentesEntrada.importarColumnaNumericaDeArchivo(ref[0], file);
            if (datos != null && datos.length > 0) ref[0].cargarColumna(datos);
        });
        return ref[0];
    }

    static TablaDatosPanel crearTablaTexto(String nombreCol, String[] iniciales) {
        Object[][] rows = new Object[iniciales.length][1];
        for (int i = 0; i < iniciales.length; i++) rows[i][0] = iniciales[i];
        final TablaDatosPanel[] ref = new TablaDatosPanel[1];
        ref[0] = new TablaDatosPanel(new String[]{nombreCol}, rows, file -> {
            String[] datos = ComponentesEntrada.importarColumnaTextoDeArchivo(ref[0], file);
            if (datos != null && datos.length > 0) ref[0].cargarTextos(datos);
        });
        return ref[0];
    }

    static TablaDatosPanel crearTablaPares(String colX, String colY, double[] xIni, double[] yIni) {
        int n = Math.min(xIni.length, yIni.length);
        Object[][] rows = new Object[n][2];
        for (int i = 0; i < n; i++) {
            rows[i][0] = Math.rint(xIni[i]) == xIni[i] ? (long) xIni[i] : xIni[i];
            rows[i][1] = Math.rint(yIni[i]) == yIni[i] ? (long) yIni[i] : yIni[i];
        }
        final TablaDatosPanel[] ref = new TablaDatosPanel[1];
        ref[0] = new TablaDatosPanel(new String[]{colX, colY}, rows, file -> {
            double[][] pares = ComponentesEntrada.importarParesDeArchivo(ref[0], file);
            if (pares != null && pares[0].length > 0) ref[0].cargarPares(pares[0], pares[1]);
        });
        return ref[0];
    }

    static JButton crearBotonGrafica() {
        JButton btn = new JButton("Ver Gráfica");
        btn.setFont(btn.getFont().deriveFont(Font.BOLD));
        btn.setBackground(new Color(0x62, 0x72, 0xA4));
        btn.setForeground(new Color(0xF8, 0xF8, 0xF2));
        return btn;
    }

    static void mostrarGraficoEnDialog(Component parent, String titulo, ChartPanel grafico) {
        abrirDialogoGrafico(parent, titulo, grafico);
    }

    static void mostrarGraficosEnDialog(
            Component parent, String titulo, String[] nombresTabs, ChartPanel[] graficos, int indiceInicial) {
        JTabbedPane tabs = new JTabbedPane();
        for (int i = 0; i < graficos.length; i++) {
            String nombre = (nombresTabs != null && i < nombresTabs.length) ? nombresTabs[i] : ("Gráfica " + (i + 1));
            tabs.addTab(nombre, graficos[i]);
        }
        if (indiceInicial >= 0 && indiceInicial < tabs.getTabCount()) {
            tabs.setSelectedIndex(indiceInicial);
        }
        abrirDialogoGrafico(parent, titulo, tabs);
    }

    private static void abrirDialogoGrafico(Component parent, String titulo, JComponent contenido) {
        Window owner = (parent != null) ? SwingUtilities.getWindowAncestor(parent) : null;
        JDialog dialog = new JDialog(owner, titulo, JDialog.ModalityType.APPLICATION_MODAL);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
        int ancho = Math.min(1140, Math.max(820, (int) (screen.width * 0.82)));
        int alto = Math.min(760, Math.max(560, (int) (screen.height * 0.80)));

        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        root.add(contenido, BorderLayout.CENTER);

        JButton btnCerrar = new JButton("Cerrar");
        btnCerrar.addActionListener(e -> dialog.dispose());
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        footer.add(btnCerrar);
        root.add(footer, BorderLayout.SOUTH);

        dialog.setContentPane(root);
        dialog.setSize(ancho, alto);
        dialog.setResizable(true);
        dialog.setLocationRelativeTo(owner);
        dialog.setVisible(true);
    }

    static JPanel crearContenedor(String titulo) {
        JPanel p = new JPanel(new BorderLayout(10, 10));
        p.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        JLabel lbl = new JLabel(titulo);
        lbl.setFont(lbl.getFont().deriveFont(Font.BOLD, 16f));
        p.add(lbl, BorderLayout.NORTH);
        return p;
    }

    static JTextArea crearAreaSalida() {
        JTextArea area = new JTextArea(6, 40);
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        return area;
    }

    static double[] parsearProbabilidades(String texto) {
        if (texto == null || texto.trim().isEmpty()) return new double[0];
        String[] tokens = texto.trim().split("[,;\\t\\s\\n]+");
        double[] res = new double[tokens.length];
        for (int i = 0; i < tokens.length; i++) {
            res[i] = LectorExcel.parsearProbabilidad(tokens[i]);
        }
        return res;
    }

    static int[] convertirEnteros(double[] arr) {
        int[] res = new int[arr.length];
        for (int i = 0; i < arr.length; i++) res[i] = (int) Math.round(arr[i]);
        return res;
    }

    static void mostrarError(Component parent, Exception ex) {
        JOptionPane.showMessageDialog(parent, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }
}
