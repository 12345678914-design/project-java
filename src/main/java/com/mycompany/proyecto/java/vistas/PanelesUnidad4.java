package com.mycompany.proyecto.java.vistas;

import com.mycompany.proyecto.java.logica.LectorExcel;
import com.mycompany.proyecto.java.logica.Unidad4Distribuciones;
import com.mycompany.proyecto.java.vistas.ComponentesEntrada.TablaDatosPanel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import org.jfree.chart.ChartPanel;

/**
 * Paneles interactivos para la Unidad IV: Distribuciones discretas y continuas (4.1 a 4.7).
 */
final class PanelesUnidad4 {

    private PanelesUnidad4() {
    }

    static JPanel crear4_1_y_2(String codigo) {
        String titulo = "4.1".equals(codigo)
                ? "4.1. Variables aleatorias (Función de probabilidad y distribución)"
                : "4.2. Distribuciones discretas (Valor esperado, varianza y desv. estándar)";
        JPanel root = PanelesTemas.crearContenedor(titulo);
        TablaDatosPanel tablaXP = PanelesTemas.crearTablaPares(
                "x (Valor)", "P(X=x) (ej. 0.30 o 30%)",
                new double[]{0, 1, 2, 3}, new double[]{0.10, 0.30, 0.45, 0.15});
        JButton btnCalc = new JButton("Calcular E(X), Var(X) y Distribución");
        JButton btnGrafica = PanelesTemas.crearBotonGrafica();
        JTextArea salida = PanelesTemas.crearAreaSalida();
        JTable tabla = new JTable();

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        btns.add(btnCalc); btns.add(btnGrafica);

        JPanel top = new JPanel(new BorderLayout(6, 6));
        top.add(tablaXP, BorderLayout.CENTER);
        top.add(btns, BorderLayout.SOUTH);

        JSplitPane spRes = new JSplitPane(JSplitPane.VERTICAL_SPLIT, new JScrollPane(salida), new JScrollPane(tabla));
        spRes.setResizeWeight(0.38);
        JSplitPane mainSplit = new JSplitPane(JSplitPane.VERTICAL_SPLIT, top, spRes);
        mainSplit.setResizeWeight(0.45);
        root.add(mainSplit, BorderLayout.CENTER);

        btnCalc.addActionListener(e -> {
            try {
                double[][] pares = tablaXP.obtenerPares();
                var r = Unidad4Distribuciones.analizarDiscreta(pares[0], pares[1]);
                salida.setText(r.resumen());
                tabla.setModel(r.tabla());
            } catch (Exception ex) { PanelesTemas.mostrarError(root, ex); }
        });
        btnGrafica.addActionListener(e -> {
            try {
                double[][] pares = tablaXP.obtenerPares();
                var r = Unidad4Distribuciones.analizarDiscreta(pares[0], pares[1]);
                salida.setText(r.resumen());
                tabla.setModel(r.tabla());
                PanelesTemas.mostrarGraficoEnDialog(root, "Gráfica - " + titulo, r.grafico());
            } catch (Exception ex) { PanelesTemas.mostrarError(root, ex); }
        });
        return root;
    }

    static JPanel crear4_3Binomial() {
        String titulo = "4.3. Distribución binomial B(n, p)";
        JPanel root = PanelesTemas.crearContenedor(titulo);
        JTextField txtN = new JTextField("10");
        JTextField txtP = new JTextField("0.30");
        JTextField txtK = new JTextField("3");
        JButton btnCalc = new JButton("Calcular Binomial");

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 5));
        form.add(new JLabel("Número de ensayos (n):")); form.add(txtN);
        form.add(new JLabel("Probabilidad de éxito p (0..1 o %):")); form.add(txtP);
        form.add(new JLabel("Éxitos deseados (k):")); form.add(txtK);
        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        btns.add(btnCalc);

        return construirVistaDistribucion(root, titulo, form, btns, btnCalc, () ->
                Unidad4Distribuciones.calcularBinomial(
                        Integer.parseInt(txtN.getText().trim()),
                        LectorExcel.parsearProbabilidad(txtP.getText()),
                        Integer.parseInt(txtK.getText().trim())));
    }

    static JPanel crear4_4Poisson() {
        JPanel root = PanelesTemas.crearContenedor("4.4. Distribución de Poisson y comparación con Binomial");
        JTextField txtLambda = new JTextField("3.5");
        JTextField txtK = new JTextField("2");
        JTextField txtN = new JTextField("100");
        JTextField txtP = new JTextField("0.035");
        JButton btnPois = new JButton("Calcular Poisson");
        JButton btnComp = new JButton("Comparar Poisson vs Binomial");
        JButton btnGrafica = PanelesTemas.crearBotonGrafica();

        JTextArea salida = PanelesTemas.crearAreaSalida();
        JTable tabla = new JTable();
        final boolean[] modoComparacion = {false};

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 5));
        form.add(new JLabel("Tasa promedio λ:")); form.add(txtLambda);
        form.add(new JLabel("Eventos k:")); form.add(txtK);
        form.add(new JLabel("(Comparación) n ensayos:")); form.add(txtN);
        form.add(new JLabel("(Comparación) p probabilidad (0..1 o %):")); form.add(txtP);
        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        btns.add(btnPois); btns.add(btnComp); btns.add(btnGrafica);

        JPanel top = new JPanel(new BorderLayout(6, 6));
        top.add(form, BorderLayout.CENTER);
        top.add(btns, BorderLayout.SOUTH);

        JSplitPane sp = new JSplitPane(JSplitPane.VERTICAL_SPLIT, new JScrollPane(salida), new JScrollPane(tabla));
        sp.setResizeWeight(0.38);

        JPanel body = new JPanel(new BorderLayout(8, 8));
        body.add(top, BorderLayout.NORTH);
        body.add(sp, BorderLayout.CENTER);
        root.add(body, BorderLayout.CENTER);

        btnPois.addActionListener(e -> {
            try {
                modoComparacion[0] = false;
                var r = Unidad4Distribuciones.calcularPoisson(
                        LectorExcel.parsearNumeroRequerido(txtLambda.getText(), "λ"),
                        Integer.parseInt(txtK.getText().trim()));
                salida.setText(r.resumen());
                tabla.setModel(r.tabla());
            } catch (Exception ex) { PanelesTemas.mostrarError(root, ex); }
        });
        btnComp.addActionListener(e -> {
            try {
                modoComparacion[0] = true;
                var r = Unidad4Distribuciones.compararBinomialYPoisson(
                        Integer.parseInt(txtN.getText().trim()),
                        LectorExcel.parsearProbabilidad(txtP.getText()),
                        Integer.parseInt(txtK.getText().trim()));
                salida.setText(r.resumen());
                tabla.setModel(r.tabla());
            } catch (Exception ex) { PanelesTemas.mostrarError(root, ex); }
        });
        btnGrafica.addActionListener(e -> {
            try {
                var rPois = Unidad4Distribuciones.calcularPoisson(
                        LectorExcel.parsearNumeroRequerido(txtLambda.getText(), "λ"),
                        Integer.parseInt(txtK.getText().trim()));
                var rComp = Unidad4Distribuciones.compararBinomialYPoisson(
                        Integer.parseInt(txtN.getText().trim()),
                        LectorExcel.parsearProbabilidad(txtP.getText()),
                        Integer.parseInt(txtK.getText().trim()));
                String[] tabs = {"Poisson", "Comparación Binomial vs Poisson"};
                ChartPanel[] charts = {rPois.grafico(), rComp.grafico()};
                PanelesTemas.mostrarGraficosEnDialog(root, "Gráficas - Distribución de Poisson (4.4)",
                        tabs, charts, modoComparacion[0] ? 1 : 0);
            } catch (Exception ex) { PanelesTemas.mostrarError(root, ex); }
        });
        return root;
    }

    static JPanel crear4_5Uniforme() {
        String titulo = "4.5. Distribuciones continuas (Uniforme continua U(a, b))";
        JPanel root = PanelesTemas.crearContenedor(titulo);
        JTextField txtA = new JTextField("10");
        JTextField txtB = new JTextField("30");
        JTextField txtC = new JTextField("15");
        JTextField txtD = new JTextField("22");
        JButton btnCalc = new JButton("Calcular Uniforme Continua");

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 5));
        form.add(new JLabel("Límite inferior a:")); form.add(txtA);
        form.add(new JLabel("Límite superior b:")); form.add(txtB);
        form.add(new JLabel("Intervalo consulta c:")); form.add(txtC);
        form.add(new JLabel("Intervalo consulta d:")); form.add(txtD);
        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        btns.add(btnCalc);

        return construirVistaDistribucion(root, titulo, form, btns, btnCalc, () ->
                Unidad4Distribuciones.calcularUniformeContinua(
                        LectorExcel.parsearNumeroRequerido(txtA.getText(), "a"),
                        LectorExcel.parsearNumeroRequerido(txtB.getText(), "b"),
                        LectorExcel.parsearNumeroRequerido(txtC.getText(), "c"),
                        LectorExcel.parsearNumeroRequerido(txtD.getText(), "d")));
    }

    static JPanel crear4_6Normal() {
        String titulo = "4.6. Distribución normal N(μ, σ) y puntuación Z";
        JPanel root = PanelesTemas.crearContenedor(titulo);
        JTextField txtMu = new JTextField("50");
        JTextField txtSigma = new JTextField("10");
        JTextField txtX1 = new JTextField("45");
        JTextField txtX2 = new JTextField("65");
        JButton btnCalc = new JButton("Calcular Normal y Z");

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 5));
        form.add(new JLabel("Media μ:")); form.add(txtMu);
        form.add(new JLabel("Desviación estándar σ:")); form.add(txtSigma);
        form.add(new JLabel("Valor x1:")); form.add(txtX1);
        form.add(new JLabel("Valor x2 (para intervalo [x1, x2]):")); form.add(txtX2);
        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        btns.add(btnCalc);

        return construirVistaDistribucion(root, titulo, form, btns, btnCalc, () ->
                Unidad4Distribuciones.calcularNormal(
                        LectorExcel.parsearNumeroRequerido(txtMu.getText(), "μ"),
                        LectorExcel.parsearNumeroRequerido(txtSigma.getText(), "σ"),
                        LectorExcel.parsearNumeroRequerido(txtX1.getText(), "x1"),
                        LectorExcel.parsearNumeroRequerido(txtX2.getText(), "x2")));
    }

    static JPanel crear4_7Integracion() {
        JPanel root = PanelesTemas.crearContenedor("4.7. Aplicación e integración de distribuciones (Aproximación Normal a Binomial)");
        JTextField txtN = new JTextField("60");
        JTextField txtP = new JTextField("0.40");
        JTextField txtK = new JTextField("25");
        JButton btnAprox = new JButton("Aproximar Binomial -> Normal (Corrección 0.5)");
        JButton btnPois = new JButton("Aproximar Binomial -> Poisson");
        JButton btnGrafica = PanelesTemas.crearBotonGrafica();
        JTextArea salida = PanelesTemas.crearAreaSalida();
        JTable tabla = new JTable();
        final boolean[] modoPoisson = {false};

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 5));
        form.add(new JLabel("Ensayos (n):")); form.add(txtN);
        form.add(new JLabel("Probabilidad p (0..1 o %):")); form.add(txtP);
        form.add(new JLabel("Valor objetivo (k):")); form.add(txtK);
        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        btns.add(btnAprox); btns.add(btnPois); btns.add(btnGrafica);

        JPanel top = new JPanel(new BorderLayout(6, 6));
        top.add(form, BorderLayout.CENTER);
        top.add(btns, BorderLayout.SOUTH);

        JSplitPane sp = new JSplitPane(JSplitPane.VERTICAL_SPLIT, new JScrollPane(salida), new JScrollPane(tabla));
        sp.setResizeWeight(0.42);

        JPanel body = new JPanel(new BorderLayout(8, 8));
        body.add(top, BorderLayout.NORTH);
        body.add(sp, BorderLayout.CENTER);
        root.add(body, BorderLayout.CENTER);

        btnAprox.addActionListener(e -> {
            try {
                modoPoisson[0] = false;
                int n = Integer.parseInt(txtN.getText().trim());
                double p = LectorExcel.parsearProbabilidad(txtP.getText());
                int k = Integer.parseInt(txtK.getText().trim());
                salida.setText(Unidad4Distribuciones.aproximacionNormalABinomial(n, p, k));
                var rNorm = Unidad4Distribuciones.calcularNormal(n * p, Math.sqrt(n * p * (1 - p)), k - 0.5, k + 0.5);
                tabla.setModel(rNorm.tabla());
            } catch (Exception ex) { PanelesTemas.mostrarError(root, ex); }
        });
        btnPois.addActionListener(e -> {
            try {
                modoPoisson[0] = true;
                int n = Integer.parseInt(txtN.getText().trim());
                double p = LectorExcel.parsearProbabilidad(txtP.getText());
                int k = Integer.parseInt(txtK.getText().trim());
                var r = Unidad4Distribuciones.compararBinomialYPoisson(n, p, k);
                salida.setText(r.resumen());
                tabla.setModel(r.tabla());
            } catch (Exception ex) { PanelesTemas.mostrarError(root, ex); }
        });
        btnGrafica.addActionListener(e -> {
            try {
                int n = Integer.parseInt(txtN.getText().trim());
                double p = LectorExcel.parsearProbabilidad(txtP.getText());
                int k = Integer.parseInt(txtK.getText().trim());
                var rNorm = Unidad4Distribuciones.calcularNormal(n * p, Math.sqrt(n * p * (1 - p)), k - 0.5, k + 0.5);
                var rPois = Unidad4Distribuciones.compararBinomialYPoisson(n, p, k);
                String[] tabs = {"Aproximación Normal", "Comparación Binomial vs Poisson"};
                ChartPanel[] charts = {rNorm.grafico(), rPois.grafico()};
                PanelesTemas.mostrarGraficosEnDialog(root, "Gráficas - Integración de Distribuciones (4.7)",
                        tabs, charts, modoPoisson[0] ? 1 : 0);
            } catch (Exception ex) { PanelesTemas.mostrarError(root, ex); }
        });
        return root;
    }

    @FunctionalInterface
    private interface ProveedorDistribucion {
        Unidad4Distribuciones.ResultadoDistribucion calcular() throws Exception;
    }

    private static JPanel construirVistaDistribucion(
            JPanel root, String titulo, JPanel form, JPanel btns, JButton btnCalc,
            ProveedorDistribucion proveedor) {
        JTextArea salida = PanelesTemas.crearAreaSalida();
        JTable tabla = new JTable();
        JButton btnGrafica = PanelesTemas.crearBotonGrafica();
        btns.add(btnGrafica);

        JPanel top = new JPanel(new BorderLayout(6, 6));
        top.add(form, BorderLayout.CENTER);
        top.add(btns, BorderLayout.SOUTH);

        JSplitPane sp = new JSplitPane(JSplitPane.VERTICAL_SPLIT, new JScrollPane(salida), new JScrollPane(tabla));
        sp.setResizeWeight(0.38);

        JPanel body = new JPanel(new BorderLayout(8, 8));
        body.add(top, BorderLayout.NORTH);
        body.add(sp, BorderLayout.CENTER);
        root.add(body, BorderLayout.CENTER);

        btnCalc.addActionListener(e -> {
            try {
                var r = proveedor.calcular();
                salida.setText(r.resumen());
                tabla.setModel(r.tabla());
            } catch (Exception ex) { PanelesTemas.mostrarError(root, ex); }
        });
        btnGrafica.addActionListener(e -> {
            try {
                var r = proveedor.calcular();
                salida.setText(r.resumen());
                tabla.setModel(r.tabla());
                PanelesTemas.mostrarGraficoEnDialog(root, "Gráfica - " + titulo, r.grafico());
            } catch (Exception ex) { PanelesTemas.mostrarError(root, ex); }
        });
        return root;
    }
}
