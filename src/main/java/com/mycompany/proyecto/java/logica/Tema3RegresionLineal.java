package com.mycompany.proyecto.java.logica;

import java.awt.BasicStroke;
import java.awt.Color;
import javax.swing.table.DefaultTableModel;
import org.apache.commons.math3.stat.regression.OLSMultipleLinearRegression;
import org.apache.commons.math3.stat.regression.SimpleRegression;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.plot.XYPlot;
import org.jfree.chart.renderer.xy.XYLineAndShapeRenderer;
import org.jfree.data.xy.XYSeries;
import org.jfree.data.xy.XYSeriesCollection;

/**
 * Unidad II: Regresión Lineal Simple y Múltiple simplificada con Apache Commons Math.
 */
public final class Tema3RegresionLineal {

    private Tema3RegresionLineal() {
    }

    public record ResultadoRegresion(
            int n,
            double mediaX,
            double mediaY,
            double pendiente,
            double interseccion,
            double correlacion,
            double rCuadrado,
            double errorEstandar,
            String ecuacion) {
    }

    public record ResultadoRegresionMultiple(
            int n,
            int p,
            double[] coeficientes,
            double rCuadrado,
            double rCuadradoAjustado,
            double errorEstandar,
            String ecuacion,
            DefaultTableModel tablaPredicciones) {
    }

    public static ResultadoRegresion calcular(double[] x, double[] y) {
        if (x == null || y == null || x.length != y.length || x.length < 3) {
            throw new IllegalArgumentException("Se requieren al menos 3 pares (X, Y) con la misma longitud.");
        }
        SimpleRegression reg = new SimpleRegression(true);
        double sx = 0, sy = 0;
        for (int i = 0; i < x.length; i++) {
            reg.addData(x[i], y[i]);
            sx += x[i];
            sy += y[i];
        }
        double m = reg.getSlope();
        if (Double.isNaN(m)) {
            throw new IllegalArgumentException("Los valores de X son todos iguales; no se puede calcular la pendiente.");
        }
        double b = reg.getIntercept();
        double r = Double.isNaN(reg.getR()) ? 0.0 : reg.getR();
        double r2 = Double.isNaN(reg.getRSquare()) ? 0.0 : reg.getRSquare();
        double errEst = Math.sqrt(reg.getMeanSquareError());
        String eq = String.format("y = %.4fx %s %.4f", m, (b >= 0 ? "+" : "-"), Math.abs(b));

        return new ResultadoRegresion(x.length, sx / x.length, sy / y.length, m, b, r, r2, errEst, eq);
    }

    public static String interpretarCorrelacion(double r) {
        double abs = Math.abs(r);
        String dir = r > 0.05 ? "positiva" : (r < -0.05 ? "negativa" : "nula");
        String fuerza;
        if (abs >= 0.9) fuerza = "muy fuerte";
        else if (abs >= 0.7) fuerza = "fuerte";
        else if (abs >= 0.4) fuerza = "moderada";
        else if (abs >= 0.1) fuerza = "débil";
        else fuerza = "nula / inexistente";
        return "Correlación " + dir + " " + fuerza + String.format(" (r = %.4f)", r);
    }

    public static String predecir(ResultadoRegresion res, double[] xOriginal, double xNuevo) {
        double minX = xOriginal[0], maxX = xOriginal[0];
        for (double v : xOriginal) {
            if (v < minX) minX = v;
            if (v > maxX) maxX = v;
        }
        double yPred = res.pendiente() * xNuevo + res.interseccion();
        String tipo = (xNuevo >= minX && xNuevo <= maxX) ? "Interpolación" : "Extrapolación";
        return String.format("Para X = %.4f -> Y estimado = %.4f (%s)", xNuevo, yPred, tipo);
    }

    public static String formatearResumen(ResultadoRegresion r) {
        return "=== REGRESIÓN LINEAL SIMPLE Y CORRELACIÓN ===\n"
                + "• Pares analizados (n): " + r.n() + "\n"
                + "• Media X: " + String.format("%.4f", r.mediaX()) + " | Media Y: " + String.format("%.4f", r.mediaY()) + "\n"
                + "• Pendiente (b1 / SLOPE): " + String.format("%.6f", r.pendiente()) + "\n"
                + "• Intersección (b0 / INTERCEPT): " + String.format("%.6f", r.interseccion()) + "\n"
                + "• Ecuación de la recta: " + r.ecuacion() + "\n"
                + "• Correlación de Pearson (r): " + interpretarCorrelacion(r.correlacion()) + "\n"
                + "• Coef. Determinación (R²): " + String.format("%.6f (%.2f%% explicado)", r.rCuadrado(), r.rCuadrado() * 100) + "\n"
                + "• Error estándar de estimación (Se): " + String.format("%.6f", r.errorEstandar());
    }

    public static DefaultTableModel generarTablaDesarrollo(double[] x, double[] y) {
        ResultadoRegresion res = calcular(x, y);
        DefaultTableModel modelo = LectorExcel.crearModeloNoEditable(new String[]{
            "X", "Y", "X - X̄", "Y - Ȳ", "(X-X̄)(Y-Ȳ)", "(X-X̄)²", "(Y-Ȳ)²", "Y estimado", "Residuo"
        });
        for (int i = 0; i < x.length; i++) {
            double dx = x[i] - res.mediaX();
            double dy = y[i] - res.mediaY();
            double yEst = res.pendiente() * x[i] + res.interseccion();
            modelo.addRow(new Object[]{
                String.format("%.2f", x[i]), String.format("%.2f", y[i]),
                String.format("%.3f", dx), String.format("%.3f", dy),
                String.format("%.3f", dx * dy), String.format("%.3f", dx * dx),
                String.format("%.3f", dy * dy), String.format("%.3f", yEst),
                String.format("%.3f", y[i] - yEst)
            });
        }
        return modelo;
    }

    public static ChartPanel crearGraficoDispersionYRecta(double[] x, double[] y) {
        ResultadoRegresion res = calcular(x, y);
        XYSeries puntos = new XYSeries("Datos reales");
        double minX = x[0], maxX = x[0];
        for (int i = 0; i < x.length; i++) {
            puntos.add(x[i], y[i]);
            if (x[i] < minX) minX = x[i];
            if (x[i] > maxX) maxX = x[i];
        }
        XYSeries recta = new XYSeries("Recta ajustada");
        recta.add(minX, res.pendiente() * minX + res.interseccion());
        recta.add(maxX, res.pendiente() * maxX + res.interseccion());

        XYSeriesCollection dataset = new XYSeriesCollection();
        dataset.addSeries(puntos);
        dataset.addSeries(recta);

        JFreeChart chart = ChartFactory.createXYLineChart(
                "Regresión Lineal (" + res.ecuacion() + ")",
                "X", "Y", dataset, PlotOrientation.VERTICAL, true, true, false);
        estilizarPlot(chart);

        XYLineAndShapeRenderer renderer = new XYLineAndShapeRenderer();
        renderer.setSeriesLinesVisible(0, false);
        renderer.setSeriesShapesVisible(0, true);
        renderer.setSeriesPaint(0, new Color(0x50, 0xFA, 0x7B));
        renderer.setSeriesLinesVisible(1, true);
        renderer.setSeriesShapesVisible(1, false);
        renderer.setSeriesStroke(1, new BasicStroke(2.2f));
        renderer.setSeriesPaint(1, new Color(0xFF, 0x79, 0xC6));
        chart.getXYPlot().setRenderer(renderer);

        ChartPanel cp = new ChartPanel(chart);
        cp.setBackground(new Color(0x28, 0x2A, 0x36));
        return cp;
    }

    public static ChartPanel crearGraficoResiduos(double[] x, double[] y) {
        ResultadoRegresion res = calcular(x, y);
        XYSeries residuos = new XYSeries("Residuos (Y - Ŷ)");
        double minX = x[0], maxX = x[0];
        for (int i = 0; i < x.length; i++) {
            double yEst = res.pendiente() * x[i] + res.interseccion();
            residuos.add(x[i], y[i] - yEst);
            if (x[i] < minX) minX = x[i];
            if (x[i] > maxX) maxX = x[i];
        }
        XYSeries cero = new XYSeries("Línea 0");
        cero.add(minX, 0);
        cero.add(maxX, 0);

        XYSeriesCollection dataset = new XYSeriesCollection();
        dataset.addSeries(residuos);
        dataset.addSeries(cero);

        JFreeChart chart = ChartFactory.createXYLineChart(
                "Análisis de Residuos (Y - Ŷ)", "X", "Residuo",
                dataset, PlotOrientation.VERTICAL, true, true, false);
        estilizarPlot(chart);

        XYLineAndShapeRenderer renderer = new XYLineAndShapeRenderer();
        renderer.setSeriesLinesVisible(0, false);
        renderer.setSeriesShapesVisible(0, true);
        renderer.setSeriesPaint(0, new Color(0xFF, 0xB8, 0x6C));
        renderer.setSeriesLinesVisible(1, true);
        renderer.setSeriesShapesVisible(1, false);
        renderer.setSeriesPaint(1, new Color(0x62, 0x72, 0xA4));
        chart.getXYPlot().setRenderer(renderer);

        ChartPanel cp = new ChartPanel(chart);
        cp.setBackground(new Color(0x28, 0x2A, 0x36));
        return cp;
    }

    public static ResultadoRegresionMultiple calcularRegresionMultiple(double[][] xFilas, double[] y) {
        if (xFilas == null || y == null || xFilas.length != y.length || xFilas.length == 0) {
            throw new IllegalArgumentException("Las observaciones de X e Y no coinciden.");
        }
        int n = y.length;
        int p = xFilas[0].length;
        if (n <= p + 1) {
            throw new IllegalArgumentException("Se necesitan más filas (n > p + 1) para estimar el modelo múltiple.");
        }

        OLSMultipleLinearRegression ols = new OLSMultipleLinearRegression();
        ols.newSampleData(y, xFilas);
        double[] betas = ols.estimateRegressionParameters();
        double[] residuos = ols.estimateResiduals();

        DefaultTableModel tabla = LectorExcel.crearModeloNoEditable(new String[]{"Obs", "Y real", "Ŷ estimado", "Residuo"});
        for (int i = 0; i < n; i++) {
            double yEst = y[i] - residuos[i];
            tabla.addRow(new Object[]{i + 1, String.format("%.3f", y[i]), String.format("%.3f", yEst), String.format("%.3f", residuos[i])});
        }

        StringBuilder eq = new StringBuilder(String.format("Ŷ = %.4f", betas[0]));
        for (int j = 1; j < betas.length; j++) {
            eq.append(String.format(" %s %.4f·X%d", betas[j] >= 0 ? "+" : "-", Math.abs(betas[j]), j));
        }

        return new ResultadoRegresionMultiple(
                n, p, betas,
                ols.calculateRSquared(),
                ols.calculateAdjustedRSquared(),
                ols.estimateRegressionStandardError(),
                eq.toString(), tabla);
    }

    public static double predecirMultiple(double[] betas, double[] xNuevo) {
        if (xNuevo.length != betas.length - 1) {
            throw new IllegalArgumentException("Se esperaban " + (betas.length - 1) + " predictores.");
        }
        double res = betas[0];
        for (int i = 0; i < xNuevo.length; i++) {
            res += betas[i + 1] * xNuevo[i];
        }
        return res;
    }

    private static void estilizarPlot(JFreeChart chart) {
        Color fondo = new Color(0x28, 0x2A, 0x36);
        Color texto = new Color(0xF8, 0xF8, 0xF2);
        chart.setBackgroundPaint(fondo);
        chart.getTitle().setPaint(texto);
        if (chart.getLegend() != null) {
            chart.getLegend().setBackgroundPaint(fondo);
            chart.getLegend().setItemPaint(texto);
        }
        XYPlot plot = chart.getXYPlot();
        plot.setBackgroundPaint(fondo);
        plot.setDomainGridlinePaint(new Color(0x62, 0x72, 0xA4));
        plot.setRangeGridlinePaint(new Color(0x62, 0x72, 0xA4));
        plot.getDomainAxis().setTickLabelPaint(texto);
        plot.getDomainAxis().setLabelPaint(texto);
        plot.getRangeAxis().setTickLabelPaint(texto);
        plot.getRangeAxis().setLabelPaint(texto);
    }
}
