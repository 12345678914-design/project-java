package com.mycompany.proyecto.java.vistas;

import com.mycompany.proyecto.java.logica.LectorExcel;
import com.mycompany.proyecto.java.logica.Tema3RegresionLineal;
import com.mycompany.proyecto.java.vistas.ComponentesEntrada.TablaDatosPanel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import org.jfree.chart.ChartPanel;

/**
 * Paneles interactivos para la Unidad II: Proyecciones y regresión estadística (2.1 a 2.7).
 */
final class PanelesUnidad2 {

    private PanelesUnidad2() {
    }

    static JPanel crearSimple(String codigo) {
        String titulo = switch (codigo) {
            case "2.1" -> "2.1. Introducción a la regresión estadística y dispersión";
            case "2.2" -> "2.2. Correlación estadística (Coeficiente de Pearson r)";
            case "2.3" -> "2.3. Regresión lineal simple (Mínimos cuadrados)";
            case "2.4" -> "2.4. Estimación y predicción (Interpolación / Extrapolación)";
            case "2.5" -> "2.5. Evaluación del modelo (R², Error estándar y Residuos)";
            default -> "2.7. Proyecto integrador de proyección estadística";
        };
        JPanel root = PanelesTemas.crearContenedor(titulo);

        TablaDatosPanel tablaPares = PanelesTemas.crearTablaPares(
                "X (Independiente)", "Y (Dependiente)",
                new double[]{10, 20, 30, 40, 50, 60},
                new double[]{100, 120, 150, 170, 200, 220});

        JComboBox<String> cbEj = new JComboBox<>(new String[]{
            "Usuarios vs Respuesta (ms)", "Presupuesto vs Fallas", "Días vs Almacenamiento"
        });
        tablaPares.getToolbarExtra().add(new JLabel("Ejemplo:"));
        tablaPares.getToolbarExtra().add(cbEj);

        JTextField txtPred = new JTextField("75", 8);
        JButton btnCalc = new JButton("Calcular Regresión");
        JButton btnGrafica = PanelesTemas.crearBotonGrafica();
        JTextArea salida = PanelesTemas.crearAreaSalida();
        JTable tabla = new JTable();

        cbEj.addActionListener(e -> {
            switch (cbEj.getSelectedIndex()) {
                case 0 -> {
                    tablaPares.cargarPares(new double[]{10, 20, 30, 40, 50, 60}, new double[]{100, 120, 150, 170, 200, 220});
                    txtPred.setText("75");
                }
                case 1 -> {
                    tablaPares.cargarPares(new double[]{1, 2, 3, 4, 5, 6}, new double[]{18, 16, 13, 12, 9, 8});
                    txtPred.setText("7");
                }
                default -> {
                    tablaPares.cargarPares(new double[]{0, 30, 60, 90, 120}, new double[]{120, 145, 180, 225, 280});
                    txtPred.setText("150");
                }
            }
        });

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        btns.add(new JLabel("Predecir para X ="));
        btns.add(txtPred);
        btns.add(btnCalc);
        btns.add(btnGrafica);

        JPanel top = new JPanel(new BorderLayout(6, 6));
        top.add(tablaPares, BorderLayout.CENTER);
        top.add(btns, BorderLayout.SOUTH);

        JSplitPane spRes = new JSplitPane(JSplitPane.VERTICAL_SPLIT, new JScrollPane(salida), new JScrollPane(tabla));
        spRes.setResizeWeight(0.42);
        JSplitPane mainSplit = new JSplitPane(JSplitPane.VERTICAL_SPLIT, top, spRes);
        mainSplit.setResizeWeight(0.45);
        root.add(mainSplit, BorderLayout.CENTER);

        btnCalc.addActionListener(e -> {
            try {
                double[][] pares = tablaPares.obtenerPares();
                var res = Tema3RegresionLineal.calcular(pares[0], pares[1]);
                StringBuilder sb = new StringBuilder(Tema3RegresionLineal.formatearResumen(res));
                Double xp = LectorExcel.parsearNumero(txtPred.getText());
                if (xp != null) sb.append("\n\n• Predicción: ").append(Tema3RegresionLineal.predecir(res, pares[0], xp));
                salida.setText(sb.toString());
                tabla.setModel(Tema3RegresionLineal.generarTablaDesarrollo(pares[0], pares[1]));
            } catch (Exception ex) { PanelesTemas.mostrarError(root, ex); }
        });

        btnGrafica.addActionListener(e -> {
            try {
                double[][] pares = tablaPares.obtenerPares();
                String[] tabs = {"Dispersión + Recta Ajustada", "Análisis de Residuos"};
                ChartPanel[] charts = {
                    Tema3RegresionLineal.crearGraficoDispersionYRecta(pares[0], pares[1]),
                    Tema3RegresionLineal.crearGraficoResiduos(pares[0], pares[1])
                };
                int tabIni = "2.5".equals(codigo) ? 1 : 0;
                PanelesTemas.mostrarGraficosEnDialog(root, "Gráficas - " + titulo, tabs, charts, tabIni);
            } catch (Exception ex) { PanelesTemas.mostrarError(root, ex); }
        });
        return root;
    }

    static JPanel crear2_6Multiple() {
        JPanel root = PanelesTemas.crearContenedor("2.6. Regresión múltiple y proyecciones");

        Object[][] matrizIni = {
            {10, 2, 105},
            {20, 3, 130},
            {30, 5, 165},
            {40, 4, 175},
            {50, 7, 220},
            {60, 8, 250}
        };
        final TablaDatosPanel[] ref = new TablaDatosPanel[1];
        ref[0] = new TablaDatosPanel(new String[]{"X1", "X2", "Y"}, matrizIni, file -> {
            try {
                List<String> hojas = LectorExcel.listarHojas(file);
                if (!hojas.isEmpty()) {
                    List<List<String>> filas = LectorExcel.leerHoja(file, hojas.get(0));
                    double[][] parsed = extraerMatrizNumerica(filas);
                    if (parsed.length > 0) ref[0].cargarMatriz(parsed);
                }
            } catch (Exception ex) { PanelesTemas.mostrarError(root, ex); }
        });

        JButton btnAddCol = new JButton("+ Predictor X");
        ref[0].getToolbarExtra().add(btnAddCol);
        btnAddCol.addActionListener(e -> ref[0].agregarColumnaPredictor());

        JTextField txtNuevoX = new JTextField("45, 6", 14);
        JButton btnCalc = new JButton("Calcular Modelo Múltiple");
        JTextArea salida = PanelesTemas.crearAreaSalida();
        JTable tabla = new JTable();

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        btns.add(new JLabel("Predecir (X1, X2...):"));
        btns.add(txtNuevoX);
        btns.add(btnCalc);

        JPanel top = new JPanel(new BorderLayout(6, 6));
        top.add(ref[0], BorderLayout.CENTER);
        top.add(btns, BorderLayout.SOUTH);

        JSplitPane spRes = new JSplitPane(JSplitPane.VERTICAL_SPLIT, new JScrollPane(salida), new JScrollPane(tabla));
        spRes.setResizeWeight(0.45);
        JSplitPane mainSplit = new JSplitPane(JSplitPane.VERTICAL_SPLIT, top, spRes);
        mainSplit.setResizeWeight(0.48);
        root.add(mainSplit, BorderLayout.CENTER);

        btnCalc.addActionListener(e -> {
            try {
                double[][] xMat = ref[0].obtenerMatrizX();
                double[] y = ref[0].obtenerColumnaYMultiple();
                var r = Tema3RegresionLineal.calcularRegresionMultiple(xMat, y);
                StringBuilder sb = new StringBuilder("=== REGRESIÓN LINEAL MÚLTIPLE (2.6) ===\n");
                sb.append("• Observaciones (n): ").append(r.n()).append(" | Predictores (p): ").append(r.p()).append("\n");
                sb.append("• Ecuación: ").append(r.ecuacion()).append("\n");
                sb.append(String.format("• R² = %.6f | R² Ajustado = %.6f | Error Estándar = %.6f\n", r.rCuadrado(), r.rCuadradoAjustado(), r.errorEstandar()));
                double[] nuevo = LectorExcel.parsearArregloManual(txtNuevoX.getText());
                if (nuevo.length == r.p()) {
                    sb.append(String.format("• Predicción para (%s): Ŷ = %.4f", txtNuevoX.getText().trim(), Tema3RegresionLineal.predecirMultiple(r.coeficientes(), nuevo)));
                }
                salida.setText(sb.toString());
                tabla.setModel(r.tablaPredicciones());
            } catch (Exception ex) { PanelesTemas.mostrarError(root, ex); }
        });
        return root;
    }

    private static double[][] extraerMatrizNumerica(List<List<String>> filas) {
        java.util.List<double[]> res = new java.util.ArrayList<>();
        for (List<String> f : filas) {
            java.util.List<Double> nums = new java.util.ArrayList<>();
            for (String cell : f) {
                Double d = LectorExcel.parsearNumero(cell);
                if (d != null) nums.add(d);
            }
            if (nums.size() >= 3) {
                double[] row = new double[nums.size()];
                for (int i = 0; i < nums.size(); i++) row[i] = nums.get(i);
                res.add(row);
            }
        }
        return res.toArray(new double[0][]);
    }
}
