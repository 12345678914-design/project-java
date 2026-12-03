package com.mycompany.proyecto.java.vistas;

import com.mycompany.proyecto.java.logica.LectorExcel;
import com.mycompany.proyecto.java.logica.Tema4Combinatoria;
import com.mycompany.proyecto.java.logica.Tema5ProbabilidadSimulacion;
import com.mycompany.proyecto.java.vistas.ComponentesEntrada.TablaDatosPanel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;

/**
 * Paneles interactivos para la Unidad III: Análisis combinatorio y probabilidades (3.1 a 3.7).
 */
final class PanelesUnidad3 {

    private PanelesUnidad3() {
    }

    static JPanel crearCombinatoria(String codigo) {
        String titulo = switch (codigo) {
            case "3.1" -> "3.1. Introducción al análisis combinatorio (Suma y Multiplicación)";
            case "3.2" -> "3.2. Permutaciones (Simples, con repetición y circulares)";
            default -> "3.3. Combinaciones C(n,k) y comparación con Permutaciones";
        };
        JPanel root = PanelesTemas.crearContenedor(titulo);

        TablaDatosPanel tablaAlt = PanelesTemas.crearTablaNumerica("Alternativas por categoría", new double[]{4, 5, 6, 3, 4});
        JTextField txtPal = new JTextField("SISTEMA");
        JTextField txtN = new JTextField("12");
        JTextField txtK = new JTextField("5");
        JTextField txtGrupos = new JTextField("6, 4, 3, 2");
        JTextField txtMin = new JTextField("2, 1, 1, 1");
        JTextField txtTam = new JTextField("6");
        JButton btnCalc = new JButton("Calcular Operaciones");
        JTable tabla = new JTable();

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 4));
        form.add(new JLabel("Palabra (Permutación con repetición):")); form.add(txtPal);
        form.add(new JLabel("n (elementos):")); form.add(txtN);
        form.add(new JLabel("k (elegidos):")); form.add(txtK);
        form.add(new JLabel("Grupos disponibles (coma):")); form.add(txtGrupos);
        form.add(new JLabel("Mínimos por grupo (coma):")); form.add(txtMin);
        form.add(new JLabel("Tamaño del equipo:")); form.add(txtTam);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        btns.add(btnCalc);

        JPanel params = new JPanel(new BorderLayout(6, 6));
        params.add(form, BorderLayout.CENTER);
        params.add(btns, BorderLayout.SOUTH);

        JSplitPane topSplit = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, tablaAlt, params);
        topSplit.setResizeWeight(0.45);

        JSplitPane mainSplit = new JSplitPane(JSplitPane.VERTICAL_SPLIT, topSplit, new JScrollPane(tabla));
        mainSplit.setResizeWeight(0.5);
        root.add(mainSplit, BorderLayout.CENTER);

        btnCalc.addActionListener(e -> {
            try {
                int[] alt = PanelesTemas.convertirEnteros(tablaAlt.obtenerColumnaNumerica());
                int n = Integer.parseInt(txtN.getText().trim());
                int k = Integer.parseInt(txtK.getText().trim());
                int[] g = PanelesTemas.convertirEnteros(LectorExcel.parsearArregloManual(txtGrupos.getText()));
                int[] m = PanelesTemas.convertirEnteros(LectorExcel.parsearArregloManual(txtMin.getText()));
                int tam = Integer.parseInt(txtTam.getText().trim());
                tabla.setModel(Tema4Combinatoria.generarTablaResumen(alt, txtPal.getText(), n, k, g, m, tam));
            } catch (Exception ex) { PanelesTemas.mostrarError(root, ex); }
        });
        return root;
    }

    static JPanel crear3_4Clasica() {
        JPanel root = PanelesTemas.crearContenedor("3.4. Fundamentos de probabilidad (Probabilidad clásica)");
        JTextField txtFav = new JTextField("12");
        JTextField txtPos = new JTextField("40");
        JButton btnCalc = new JButton("Calcular P(E) y P(E')");
        JTextArea salida = PanelesTemas.crearAreaSalida();

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 6));
        form.add(new JLabel("Casos favorables n(E):")); form.add(txtFav);
        form.add(new JLabel("Espacio muestral n(S):")); form.add(txtPos);
        JPanel top = new JPanel(new BorderLayout(6, 6));
        top.add(form, BorderLayout.CENTER);
        top.add(btnCalc, BorderLayout.SOUTH);

        JPanel body = new JPanel(new BorderLayout(8, 8));
        body.add(top, BorderLayout.NORTH);
        body.add(new JScrollPane(salida), BorderLayout.CENTER);
        root.add(body, BorderLayout.CENTER);

        btnCalc.addActionListener(e -> {
            try {
                int fav = Integer.parseInt(txtFav.getText().trim());
                int pos = Integer.parseInt(txtPos.getText().trim());
                salida.setText(Tema5ProbabilidadSimulacion.probabilidadClasica(fav, pos));
            } catch (Exception ex) { PanelesTemas.mostrarError(root, ex); }
        });
        return root;
    }

    static JPanel crear3_5Reglas() {
        JPanel root = PanelesTemas.crearContenedor("3.5. Reglas de probabilidad (Unión, Intersección, Condicional e Independencia)");
        JTextField txtTotal = new JTextField("500");
        JTextField txtA = new JTextField("120");
        JTextField txtB = new JTextField("100");
        JTextField txtAmbos = new JTextField("40");
        JButton btnCalc = new JButton("Calcular Contingencia");
        JTextArea salida = PanelesTemas.crearAreaSalida();
        JTable tabla = new JTable();

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 5));
        form.add(new JLabel("Total de casos:")); form.add(txtTotal);
        form.add(new JLabel("Evento A:")); form.add(txtA);
        form.add(new JLabel("Evento B:")); form.add(txtB);
        form.add(new JLabel("Ambos (A y B):")); form.add(txtAmbos);
        JPanel top = new JPanel(new BorderLayout(6, 6));
        top.add(form, BorderLayout.CENTER);
        top.add(btnCalc, BorderLayout.SOUTH);

        JSplitPane sp = new JSplitPane(JSplitPane.VERTICAL_SPLIT, new JScrollPane(salida), new JScrollPane(tabla));
        sp.setResizeWeight(0.55);
        JPanel body = new JPanel(new BorderLayout(8, 8));
        body.add(top, BorderLayout.NORTH);
        body.add(sp, BorderLayout.CENTER);
        root.add(body, BorderLayout.CENTER);

        btnCalc.addActionListener(e -> {
            try {
                var r = Tema5ProbabilidadSimulacion.analizarContingencia(
                        Integer.parseInt(txtTotal.getText().trim()),
                        Integer.parseInt(txtA.getText().trim()),
                        Integer.parseInt(txtB.getText().trim()),
                        Integer.parseInt(txtAmbos.getText().trim()));
                salida.setText(Tema5ProbabilidadSimulacion.formatearContingencia(r));
                tabla.setModel(Tema5ProbabilidadSimulacion.generarTablaDobleEntrada(r));
            } catch (Exception ex) { PanelesTemas.mostrarError(root, ex); }
        });
        return root;
    }

    static JPanel crear3_6Bayes() {
        JPanel root = PanelesTemas.crearContenedor("3.6. Teorema de Bayes y probabilidad total");
        TablaDatosPanel tablaBayesIn = PanelesTemas.crearTablaPares(
                "P(Bi) Priori (ej. 0.30 o 30%)", "P(A | Bi) (ej. 0.02 o 2%)",
                new double[]{0.30, 0.50, 0.20}, new double[]{0.02, 0.04, 0.05});
        JButton btnCalc = new JButton("Calcular Teorema de Bayes");
        JTextArea salida = PanelesTemas.crearAreaSalida();
        JTable tabla = new JTable();

        JPanel top = new JPanel(new BorderLayout(6, 6));
        top.add(tablaBayesIn, BorderLayout.CENTER);
        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT));
        btns.add(btnCalc);
        top.add(btns, BorderLayout.SOUTH);

        JSplitPane spRes = new JSplitPane(JSplitPane.VERTICAL_SPLIT, new JScrollPane(salida), new JScrollPane(tabla));
        spRes.setResizeWeight(0.45);
        JSplitPane mainSplit = new JSplitPane(JSplitPane.VERTICAL_SPLIT, top, spRes);
        mainSplit.setResizeWeight(0.45);
        root.add(mainSplit, BorderLayout.CENTER);

        btnCalc.addActionListener(e -> {
            try {
                double[][] pares = tablaBayesIn.obtenerPares();
                var r = Tema5ProbabilidadSimulacion.calcularTeoremaBayes(pares[0], pares[1]);
                salida.setText(r.resumen());
                tabla.setModel(r.tabla());
            } catch (Exception ex) { PanelesTemas.mostrarError(root, ex); }
        });
        return root;
    }

    static JPanel crear3_7Simulacion() {
        JPanel root = PanelesTemas.crearContenedor("3.7. Integración combinatoria, probabilidades y simulación Monte Carlo");
        TablaDatosPanel tablaDisp = PanelesTemas.crearTablaNumerica("Disponibilidad (0..1 o %)", new double[]{0.98, 0.95, 0.97});
        JComboBox<String> cbEj = new JComboBox<>(new String[]{"Caso 5: Disponibilidad (0.98, 0.95, 0.97)", "Caso 2: Operatividad (0.95, 0.92, 0.90)"});
        tablaDisp.getToolbarExtra().add(new JLabel("Ejemplo:"));
        tablaDisp.getToolbarExtra().add(cbEj);
        cbEj.addActionListener(e -> {
            if (cbEj.getSelectedIndex() == 0) tablaDisp.cargarColumna(new double[]{0.98, 0.95, 0.97});
            else tablaDisp.cargarColumna(new double[]{0.95, 0.92, 0.90});
        });

        JSpinner spPruebas = new JSpinner(new SpinnerNumberModel(100, 10, 50000, 50));
        JButton btnSim = new JButton("Ejecutar Simulación");
        JButton btnGrafica = PanelesTemas.crearBotonGrafica();
        JTextArea salida = PanelesTemas.crearAreaSalida();
        JTable tblComp = new JTable();
        JTable tblPruebas = new JTable();
        final Tema5ProbabilidadSimulacion.ResultadoSimulacion[] ultimoResultado = new Tema5ProbabilidadSimulacion.ResultadoSimulacion[1];

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        btns.add(new JLabel("N° de escenarios simulados:")); btns.add(spPruebas);
        btns.add(btnSim); btns.add(btnGrafica);

        JPanel top = new JPanel(new BorderLayout(6, 6));
        top.add(tablaDisp, BorderLayout.CENTER);
        top.add(btns, BorderLayout.SOUTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Teórico vs Simulado", new JScrollPane(tblComp));
        tabs.addTab("Escenarios (máx 200)", new JScrollPane(tblPruebas));

        JSplitPane spRes = new JSplitPane(JSplitPane.VERTICAL_SPLIT, new JScrollPane(salida), tabs);
        spRes.setResizeWeight(0.35);
        JSplitPane mainSplit = new JSplitPane(JSplitPane.VERTICAL_SPLIT, top, spRes);
        mainSplit.setResizeWeight(0.42);
        root.add(mainSplit, BorderLayout.CENTER);

        btnSim.addActionListener(e -> {
            try {
                double[] disp = tablaDisp.obtenerColumnaNumerica();
                var r = Tema5ProbabilidadSimulacion.simularServidores(disp, (Integer) spPruebas.getValue());
                ultimoResultado[0] = r;
                salida.setText(r.resumenTexto());
                tblComp.setModel(r.tablaComparativa());
                tblPruebas.setModel(r.tablaPruebas());
            } catch (Exception ex) { PanelesTemas.mostrarError(root, ex); }
        });
        btnGrafica.addActionListener(e -> {
            try {
                if (ultimoResultado[0] == null) {
                    double[] disp = tablaDisp.obtenerColumnaNumerica();
                    ultimoResultado[0] = Tema5ProbabilidadSimulacion.simularServidores(disp, (Integer) spPruebas.getValue());
                    salida.setText(ultimoResultado[0].resumenTexto());
                    tblComp.setModel(ultimoResultado[0].tablaComparativa());
                    tblPruebas.setModel(ultimoResultado[0].tablaPruebas());
                }
                PanelesTemas.mostrarGraficoEnDialog(root, "Gráfica - Probabilidad Teórica vs Simulada (3.7)",
                        ultimoResultado[0].grafico());
            } catch (Exception ex) { PanelesTemas.mostrarError(root, ex); }
        });
        return root;
    }
}
