package com.mycompany.proyecto.java.vistas;

import com.mycompany.proyecto.java.logica.Tema1AnalisisDescriptivo;
import com.mycompany.proyecto.java.logica.Tema2FrecuenciasMedidas;
import com.mycompany.proyecto.java.logica.Unidad1Descriptiva;
import com.mycompany.proyecto.java.vistas.ComponentesEntrada.TablaDatosPanel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import org.jfree.chart.ChartPanel;

/**
 * Paneles interactivos para la Unidad I: Análisis de datos descriptivos (1.1 a 1.7).
 */
final class PanelesUnidad1 {

    private static final double[] DATOS_40 = {
        8, 12, 15, 10, 18, 20, 14, 16, 11, 13,
        17, 22, 19, 15, 12, 25, 21, 18, 16, 14,
        10, 13, 17, 20, 23, 15, 19, 12, 16, 18,
        24, 21, 14, 11, 17, 20, 15, 22, 13, 19
    };

    private PanelesUnidad1() {
    }

    static JPanel crear1_1() {
        JPanel root = PanelesTemas.crearContenedor("1.1. Introducción al análisis descriptivo");
        JTextField txtPob = new JTextField("Tiempos de atención en jornadas laborales");
        JTextField txtMarco = new JTextField("Atenciones registradas durante la jornada");
        JTextField txtMuestra = new JTextField("40 tiempos de atención");
        JTextField txtUObs = new JTextField("Atención al cliente");
        JTextField txtUMues = new JTextField("Atención al cliente");
        JCheckBox chkRep = new JCheckBox("Muestra representativa", true);
        JCheckBox chkOrd = new JCheckBox("Categorías ordenables (Ordinal)");

        TablaDatosPanel tablaDatos = PanelesTemas.crearTablaTexto(
                "Valores de la variable", new String[]{"8", "12", "15", "10", "18", "20"});
        JTextArea salida = PanelesTemas.crearAreaSalida();
        JTable tabla = new JTable(Tema1AnalisisDescriptivo.obtenerGuiaSesion1());

        JButton btnFicha = new JButton("Generar Ficha");
        JButton btnClasificar = new JButton("Clasificar Variable");

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 4));
        form.add(new JLabel("Población:")); form.add(txtPob);
        form.add(new JLabel("Marco muestral:")); form.add(txtMarco);
        form.add(new JLabel("Muestra:")); form.add(txtMuestra);
        form.add(new JLabel("Unidad de observación:")); form.add(txtUObs);
        form.add(new JLabel("Unidad de muestreo:")); form.add(txtUMues);
        form.add(chkRep); form.add(chkOrd);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        btns.add(btnFicha);
        btns.add(btnClasificar);

        JPanel izq = new JPanel(new BorderLayout(6, 6));
        izq.add(form, BorderLayout.NORTH);
        izq.add(tablaDatos, BorderLayout.CENTER);
        izq.add(btns, BorderLayout.SOUTH);

        JSplitPane spRes = new JSplitPane(JSplitPane.VERTICAL_SPLIT, new JScrollPane(salida), new JScrollPane(tabla));
        spRes.setResizeWeight(0.42);

        JSplitPane mainSplit = new JSplitPane(JSplitPane.VERTICAL_SPLIT, izq, spRes);
        mainSplit.setResizeWeight(0.5);
        root.add(mainSplit, BorderLayout.CENTER);

        btnFicha.addActionListener(e -> {
            String[] v = tablaDatos.obtenerColumnaTexto();
            var f = Tema1AnalisisDescriptivo.crearFichaEstudio(txtPob.getText(), txtMarco.getText(), txtMuestra.getText(),
                    txtUObs.getText(), txtUMues.getText(), chkRep.isSelected(), v.length);
            salida.setText(Tema1AnalisisDescriptivo.generarResumenConceptual(f));
        });
        btnClasificar.addActionListener(e -> {
            String[] v = tablaDatos.obtenerColumnaTexto();
            var r = Tema1AnalisisDescriptivo.clasificarValores(v, chkOrd.isSelected());
            salida.setText("=== CLASIFICACIÓN DE VARIABLE (1.1) ===\n• Tipo: " + r.tipoDetectado().getEtiqueta()
                    + "\n• Escala: " + r.tipoDetectado().getEscala()
                    + "\n• Válidos: " + r.validos() + " | Únicos: " + r.unicos()
                    + "\n• Observación: " + r.observacion());
        });
        return root;
    }

    static JPanel crear1_2() {
        JPanel root = PanelesTemas.crearContenedor("1.2. Organización y presentación de datos (Depuración y Frecuencias)");
        TablaDatosPanel tablaDatos = PanelesTemas.crearTablaTexto(
                "Dato (número o texto)", convertirATexto(DATOS_40));
        JSpinner spInt = new JSpinner(new SpinnerNumberModel(6, 1, 30, 1));
        JButton btnDepurar = new JButton("Depurar y Codificar");
        JButton btnFrec = new JButton("Tabla de Frecuencias");
        JButton btnGrafica = PanelesTemas.crearBotonGrafica();

        JTextArea salida = PanelesTemas.crearAreaSalida();
        JTable tabla = new JTable();

        JPanel r2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        r2.add(new JLabel("Intervalos:")); r2.add(spInt);
        r2.add(btnDepurar); r2.add(btnFrec); r2.add(btnGrafica);

        JPanel top = new JPanel(new BorderLayout(6, 6));
        top.add(tablaDatos, BorderLayout.CENTER);
        top.add(r2, BorderLayout.SOUTH);

        JSplitPane sp = new JSplitPane(JSplitPane.VERTICAL_SPLIT, new JScrollPane(salida), new JScrollPane(tabla));
        sp.setResizeWeight(0.32);
        JSplitPane mainSplit = new JSplitPane(JSplitPane.VERTICAL_SPLIT, top, sp);
        mainSplit.setResizeWeight(0.45);
        root.add(mainSplit, BorderLayout.CENTER);

        btnDepurar.addActionListener(e -> {
            var dep = Unidad1Descriptiva.depurarYCodificar(tablaDatos.obtenerColumnaTexto());
            salida.setText(dep.resumen());
            tabla.setModel(dep.tablaCodificacion());
        });
        btnFrec.addActionListener(e -> {
            try {
                double[] d = tablaDatos.obtenerColumnaNumerica();
                int k = (Integer) spInt.getValue();
                tabla.setModel(Tema2FrecuenciasMedidas.generarTablaFrecuencias(d, k));
                salida.setText(Tema2FrecuenciasMedidas.formatearResumen(Tema2FrecuenciasMedidas.calcularResumen(d)));
            } catch (Exception ex) { PanelesTemas.mostrarError(root, ex); }
        });
        btnGrafica.addActionListener(e -> {
            try {
                double[] d = tablaDatos.obtenerColumnaNumerica();
                if (d.length == 0) throw new IllegalArgumentException("Ingresa datos numéricos válidos.");
                PanelesTemas.mostrarGraficoEnDialog(root, "Gráfica - Tabla de Frecuencias (1.2)",
                        Tema2FrecuenciasMedidas.crearHistograma(d, (Integer) spInt.getValue()));
            } catch (Exception ex) { PanelesTemas.mostrarError(root, ex); }
        });
        return root;
    }

    static JPanel crear1_3() {
        JPanel root = PanelesTemas.crearContenedor("1.3. Representación gráfica de datos");
        TablaDatosPanel tablaDatos = PanelesTemas.crearTablaNumerica("Valor numérico", DATOS_40);
        JComboBox<String> cbTipo = new JComboBox<>(new String[]{
            "Histograma / Barras", "Sectores (Pastel)", "Polígono de Frecuencias", "Líneas (Serie)"
        });
        JSpinner spInt = new JSpinner(new SpinnerNumberModel(6, 1, 25, 1));
        JButton btnGrafica = PanelesTemas.crearBotonGrafica();
        JButton btnTodas = new JButton("Ver Todas en Pestañas");
        JTable tabla = new JTable();

        JPanel r2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        r2.add(new JLabel("Tipo gráfico:")); r2.add(cbTipo);
        r2.add(new JLabel("Intervalos:")); r2.add(spInt);
        r2.add(btnGrafica); r2.add(btnTodas);

        JPanel top = new JPanel(new BorderLayout(6, 6));
        top.add(tablaDatos, BorderLayout.CENTER);
        top.add(r2, BorderLayout.SOUTH);

        JSplitPane mainSplit = new JSplitPane(JSplitPane.VERTICAL_SPLIT, top, new JScrollPane(tabla));
        mainSplit.setResizeWeight(0.5);
        root.add(mainSplit, BorderLayout.CENTER);

        btnGrafica.addActionListener(e -> {
            try {
                double[] d = tablaDatos.obtenerColumnaNumerica();
                if (d.length == 0) throw new IllegalArgumentException("Ingresa datos numéricos válidos.");
                int k = (Integer) spInt.getValue();
                tabla.setModel(Tema2FrecuenciasMedidas.generarTablaFrecuencias(d, k));
                String tipo = (String) cbTipo.getSelectedItem();
                PanelesTemas.mostrarGraficoEnDialog(root, "1.3 Representación Gráfica - " + tipo,
                        Unidad1Descriptiva.crearGraficoSegunTipo(tipo, d, k));
            } catch (Exception ex) { PanelesTemas.mostrarError(root, ex); }
        });
        btnTodas.addActionListener(e -> {
            try {
                double[] d = tablaDatos.obtenerColumnaNumerica();
                if (d.length == 0) throw new IllegalArgumentException("Ingresa datos numéricos válidos.");
                int k = (Integer) spInt.getValue();
                tabla.setModel(Tema2FrecuenciasMedidas.generarTablaFrecuencias(d, k));
                String[] tipos = {"Histograma / Barras", "Sectores (Pastel)", "Polígono de Frecuencias", "Líneas (Serie)"};
                ChartPanel[] charts = new ChartPanel[tipos.length];
                for (int i = 0; i < tipos.length; i++) charts[i] = Unidad1Descriptiva.crearGraficoSegunTipo(tipos[i], d, k);
                PanelesTemas.mostrarGraficosEnDialog(root, "1.3 Representación Gráfica Completa", tipos, charts, 0);
            } catch (Exception ex) { PanelesTemas.mostrarError(root, ex); }
        });
        return root;
    }

    static JPanel crear1_4() {
        JPanel root = PanelesTemas.crearContenedor("1.4. Medidas de tendencia central y posición (Q, D, P)");
        TablaDatosPanel tablaDatos = PanelesTemas.crearTablaNumerica("Dato", DATOS_40);
        JSpinner spDecil = new JSpinner(new SpinnerNumberModel(5, 1, 9, 1));
        JSpinner spPerc = new JSpinner(new SpinnerNumberModel(90, 1, 99, 1));
        JButton btnCalc = new JButton("Calcular Tendencia y Posición");
        JTextArea salida = PanelesTemas.crearAreaSalida();

        JPanel r2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        r2.add(new JLabel("Decil Dk:")); r2.add(spDecil);
        r2.add(new JLabel("Percentil Pk:")); r2.add(spPerc);
        r2.add(btnCalc);

        JPanel top = new JPanel(new BorderLayout(6, 6));
        top.add(tablaDatos, BorderLayout.CENTER);
        top.add(r2, BorderLayout.SOUTH);

        JSplitPane sp = new JSplitPane(JSplitPane.VERTICAL_SPLIT, top, new JScrollPane(salida));
        sp.setResizeWeight(0.5);
        root.add(sp, BorderLayout.CENTER);

        btnCalc.addActionListener(e -> {
            try {
                double[] d = tablaDatos.obtenerColumnaNumerica();
                var r1Desc = Tema2FrecuenciasMedidas.calcularResumen(d);
                var rPos = Unidad1Descriptiva.calcularPosicion(d, (Integer) spDecil.getValue(), (Integer) spPerc.getValue());
                salida.setText(Tema2FrecuenciasMedidas.formatearResumen(r1Desc) + "\n\n" + Unidad1Descriptiva.formatearPosicion(rPos));
            } catch (Exception ex) { PanelesTemas.mostrarError(root, ex); }
        });
        return root;
    }

    static JPanel crear1_5() {
        JPanel root = PanelesTemas.crearContenedor("1.5. Medidas de dispersión y comparación de variabilidad");
        TablaDatosPanel tablaA = PanelesTemas.crearTablaNumerica("Grupo A", DATOS_40);
        TablaDatosPanel tablaB = PanelesTemas.crearTablaNumerica("Grupo B", new double[]{12, 14, 15, 15, 16, 17, 15, 14, 16, 15});
        JButton btnCalc = new JButton("Calcular y Comparar Dispersión");
        JTextArea salida = PanelesTemas.crearAreaSalida();

        JSplitPane grupos = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, tablaA, tablaB);
        grupos.setResizeWeight(0.5);

        JPanel top = new JPanel(new BorderLayout(6, 6));
        top.add(grupos, BorderLayout.CENTER);
        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT));
        btns.add(btnCalc);
        top.add(btns, BorderLayout.SOUTH);

        JSplitPane mainSplit = new JSplitPane(JSplitPane.VERTICAL_SPLIT, top, new JScrollPane(salida));
        mainSplit.setResizeWeight(0.55);
        root.add(mainSplit, BorderLayout.CENTER);

        btnCalc.addActionListener(e -> {
            try {
                salida.setText(Unidad1Descriptiva.compararVariabilidad(
                        tablaA.obtenerColumnaNumerica(), tablaB.obtenerColumnaNumerica()));
            } catch (Exception ex) { PanelesTemas.mostrarError(root, ex); }
        });
        return root;
    }

    static JPanel crear1_6_y_7(String codigo) {
        String titulo = codigo.equals("1.6")
                ? "1.6. Análisis descriptivo con herramientas informáticas (Excel)"
                : "1.7. Integración e interpretación de resultados";
        JPanel root = PanelesTemas.crearContenedor(titulo);
        TablaDatosPanel tablaDatos = PanelesTemas.crearTablaNumerica("Dato", DATOS_40);
        JComboBox<String> cbEj = new JComboBox<>(new String[]{"Tiempos de atención (40)", "Notas de prueba (15)"});
        JSpinner spInt = new JSpinner(new SpinnerNumberModel(6, 1, 25, 1));
        JButton btnAnalizar = new JButton("Generar Reporte Integrado");
        JButton btnGrafica = PanelesTemas.crearBotonGrafica();

        JTextArea salida = PanelesTemas.crearAreaSalida();
        JTable tabla = new JTable();

        tablaDatos.getToolbarExtra().add(new JLabel("Ejemplo:"));
        tablaDatos.getToolbarExtra().add(cbEj);
        cbEj.addActionListener(e -> {
            if (cbEj.getSelectedIndex() == 0) tablaDatos.cargarColumna(DATOS_40);
            else tablaDatos.cargarColumna(new double[]{12, 15, 18, 14, 16, 11, 19, 15, 17, 13, 14, 16, 18, 20, 15});
        });

        JPanel r2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        r2.add(new JLabel("Intervalos:")); r2.add(spInt);
        r2.add(btnAnalizar); r2.add(btnGrafica);

        JPanel top = new JPanel(new BorderLayout(6, 6));
        top.add(tablaDatos, BorderLayout.CENTER);
        top.add(r2, BorderLayout.SOUTH);

        JSplitPane spRes = new JSplitPane(JSplitPane.VERTICAL_SPLIT, new JScrollPane(salida), new JScrollPane(tabla));
        spRes.setResizeWeight(0.45);
        JSplitPane mainSplit = new JSplitPane(JSplitPane.VERTICAL_SPLIT, top, spRes);
        mainSplit.setResizeWeight(0.45);
        root.add(mainSplit, BorderLayout.CENTER);

        btnAnalizar.addActionListener(e -> {
            try {
                double[] d = tablaDatos.obtenerColumnaNumerica();
                int k = (Integer) spInt.getValue();
                salida.setText(Unidad1Descriptiva.generarReporteIntegrador(d, k));
                tabla.setModel(Tema2FrecuenciasMedidas.generarTablaFrecuencias(d, k));
            } catch (Exception ex) { PanelesTemas.mostrarError(root, ex); }
        });
        btnGrafica.addActionListener(e -> {
            try {
                double[] d = tablaDatos.obtenerColumnaNumerica();
                if (d.length == 0) throw new IllegalArgumentException("Ingresa datos numéricos válidos.");
                int k = (Integer) spInt.getValue();
                String[] tabs = {"Histograma", "Polígono de Frecuencias", "Sectores"};
                ChartPanel[] charts = {
                    Tema2FrecuenciasMedidas.crearHistograma(d, k),
                    Unidad1Descriptiva.crearGraficoSegunTipo("Polígono de Frecuencias", d, k),
                    Unidad1Descriptiva.crearGraficoSegunTipo("Sectores (Pastel)", d, k)
                };
                PanelesTemas.mostrarGraficosEnDialog(root, "Gráficas - Análisis Descriptivo (" + codigo + ")", tabs, charts, 0);
            } catch (Exception ex) { PanelesTemas.mostrarError(root, ex); }
        });
        return root;
    }

    private static String[] convertirATexto(double[] vals) {
        String[] res = new String[vals.length];
        for (int i = 0; i < vals.length; i++) {
            res[i] = Math.rint(vals[i]) == vals[i] ? String.valueOf((long) vals[i]) : String.valueOf(vals[i]);
        }
        return res;
    }
}
