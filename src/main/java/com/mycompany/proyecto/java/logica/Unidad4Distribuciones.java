package com.mycompany.proyecto.java.logica;

import java.awt.BasicStroke;
import java.awt.Color;
import javax.swing.table.DefaultTableModel;
import org.apache.commons.math3.distribution.BinomialDistribution;
import org.apache.commons.math3.distribution.NormalDistribution;
import org.apache.commons.math3.distribution.PoissonDistribution;
import org.apache.commons.math3.distribution.UniformRealDistribution;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.plot.XYPlot;
import org.jfree.chart.renderer.xy.XYLineAndShapeRenderer;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.xy.XYSeries;
import org.jfree.data.xy.XYSeriesCollection;

/**
 * Unidad IV: Distribuciones discretas y continuas usando Apache Commons Math.
 */
public final class Unidad4Distribuciones {

    private Unidad4Distribuciones() {
    }

    public record ResultadoDistribucion(
            DefaultTableModel tabla,
            ChartPanel grafico,
            String resumen) {
    }

    public static ResultadoDistribucion analizarDiscreta(double[] x, double[] p) {
        if (x == null || p == null || x.length != p.length || x.length == 0) {
            throw new IllegalArgumentException("X y P(X) deben tener la misma longitud y al menos 1 elemento.");
        }
        double sumaP = 0;
        for (double pi : p) {
            if (pi < 0 || pi > 1) throw new IllegalArgumentException("Cada probabilidad debe estar en [0, 1].");
            sumaP += pi;
        }
        if (Math.abs(sumaP - 1.0) > 0.02) {
            throw new IllegalArgumentException("La suma de probabilidades debe ser 1 (actual: " + String.format("%.4f", sumaP) + ").");
        }

        double esperanza = 0;
        for (int i = 0; i < x.length; i++) esperanza += x[i] * p[i];
        double varianza = 0;
        for (int i = 0; i < x.length; i++) varianza += Math.pow(x[i] - esperanza, 2) * p[i];
        double desv = Math.sqrt(varianza);

        DefaultTableModel modelo = LectorExcel.crearModeloNoEditable(
                new String[]{"x", "P(X = x)", "F(x) Acumulada", "x · P(x)", "(x - μ)² · P(x)"});
        DefaultCategoryDataset ds = new DefaultCategoryDataset();

        double acum = 0;
        for (int i = 0; i < x.length; i++) {
            acum += p[i];
            modelo.addRow(new Object[]{
                x[i], String.format("%.5f", p[i]), String.format("%.5f", acum),
                String.format("%.5f", x[i] * p[i]),
                String.format("%.5f", Math.pow(x[i] - esperanza, 2) * p[i])
            });
            ds.addValue(p[i], "P(X=x)", String.valueOf(x[i]));
        }

        ChartPanel cp = crearBarChart("Distribución de Probabilidad Discreta", "x", "P(X=x)", ds, false);
        String res = String.format("=== VARIABLE ALEATORIA DISCRETA (4.1 - 4.2) ===\n• Suma P(x) = %.4f\n• Valor esperado E(X) = %.4f\n• Varianza Var(X) = %.4f\n• Desviación estándar σ = %.4f",
                sumaP, esperanza, varianza, desv);
        return new ResultadoDistribucion(modelo, cp, res);
    }

    public static ResultadoDistribucion calcularBinomial(int n, double p, int k) {
        if (n < 1 || n > 1000) throw new IllegalArgumentException("n debe estar entre 1 y 1000.");
        if (p < 0 || p > 1) throw new IllegalArgumentException("p debe estar entre 0 y 1.");
        if (k < 0 || k > n) throw new IllegalArgumentException("k debe estar entre 0 y n.");

        BinomialDistribution dist = new BinomialDistribution(n, p);
        DefaultTableModel modelo = LectorExcel.crearModeloNoEditable(
                new String[]{"k", "P(X = k)", "P(X <= k) Acumulada"});
        DefaultCategoryDataset ds = new DefaultCategoryDataset();

        for (int i = 0; i <= n; i++) {
            if (n <= 60 || Math.abs(i - k) <= 25) {
                modelo.addRow(new Object[]{i, String.format("%.6f", dist.probability(i)), String.format("%.6f", dist.cumulativeProbability(i))});
                ds.addValue(dist.probability(i), "Binomial", String.valueOf(i));
            }
        }
        double pExacto = dist.probability(k);
        double pMenorIgual = dist.cumulativeProbability(k);
        double pMayorIgual = 1.0 - pMenorIgual + pExacto;

        ChartPanel cp = crearBarChart("Distribución Binomial B(" + n + ", " + p + ")", "k", "P(X=k)", ds, false);
        String res = String.format("=== DISTRIBUCIÓN BINOMIAL B(%d, %.4f) (4.3) ===\n• P(X = %d) = %.6f (%.4f%%)\n• P(X <= %d) = %.6f\n• P(X >= %d) = %.6f\n• Media μ = %.4f | Varianza σ² = %.4f | Desv. σ = %.4f",
                n, p, k, pExacto, pExacto * 100, k, pMenorIgual, k, pMayorIgual,
                dist.getNumericalMean(), dist.getNumericalVariance(), Math.sqrt(dist.getNumericalVariance()));
        return new ResultadoDistribucion(modelo, cp, res);
    }

    public static ResultadoDistribucion calcularPoisson(double lambda, int k) {
        if (lambda <= 0) throw new IllegalArgumentException("λ debe ser mayor que 0.");
        if (k < 0) throw new IllegalArgumentException("k debe ser >= 0.");

        PoissonDistribution dist = new PoissonDistribution(lambda);
        int limite = Math.min(200, Math.max(k + 10, (int) Math.ceil(lambda + 5 * Math.sqrt(lambda))));

        DefaultTableModel modelo = LectorExcel.crearModeloNoEditable(
                new String[]{"k", "P(X = k)", "P(X <= k) Acumulada"});
        DefaultCategoryDataset ds = new DefaultCategoryDataset();

        for (int i = 0; i <= limite; i++) {
            modelo.addRow(new Object[]{i, String.format("%.6f", dist.probability(i)), String.format("%.6f", dist.cumulativeProbability(i))});
            ds.addValue(dist.probability(i), "Poisson", String.valueOf(i));
        }

        double pExacto = dist.probability(k);
        double pMenorIgual = dist.cumulativeProbability(k);
        double pMayorIgual = 1.0 - pMenorIgual + pExacto;

        ChartPanel cp = crearBarChart("Distribución de Poisson (λ = " + lambda + ")", "k", "P(X=k)", ds, false);
        String res = String.format("=== DISTRIBUCIÓN DE POISSON λ = %.4f (4.4) ===\n• P(X = %d) = %.6f (%.4f%%)\n• P(X <= %d) = %.6f\n• P(X >= %d) = %.6f\n• Media μ = %.4f | Varianza σ² = %.4f | Desv. σ = %.4f",
                lambda, k, pExacto, pExacto * 100, k, pMenorIgual, k, pMayorIgual,
                dist.getNumericalMean(), dist.getNumericalVariance(), Math.sqrt(dist.getNumericalVariance()));
        return new ResultadoDistribucion(modelo, cp, res);
    }

    public static ResultadoDistribucion compararBinomialYPoisson(int n, double p, int k) {
        if (n < 1 || p <= 0 || p >= 1 || k < 0 || k > n) {
            throw new IllegalArgumentException("Verifica 1 <= n, 0 < p < 1 y 0 <= k <= n.");
        }
        double lambda = n * p;
        BinomialDistribution bin = new BinomialDistribution(n, p);
        PoissonDistribution pois = new PoissonDistribution(lambda);

        DefaultTableModel modelo = LectorExcel.crearModeloNoEditable(
                new String[]{"k", "Binomial P(X=k)", "Poisson P(X=k)", "Diferencia"});
        DefaultCategoryDataset ds = new DefaultCategoryDataset();

        int desde = Math.max(0, k - 10);
        int hasta = Math.min(n, k + 10);
        for (int i = desde; i <= hasta; i++) {
            double pb = bin.probability(i);
            double pp = pois.probability(i);
            modelo.addRow(new Object[]{i, String.format("%.6f", pb), String.format("%.6f", pp), String.format("%.6f", Math.abs(pb - pp))});
            ds.addValue(pb, "Binomial", String.valueOf(i));
            ds.addValue(pp, "Poisson (λ=np)", String.valueOf(i));
        }

        boolean buenaAprox = n >= 20 && p <= 0.05;
        ChartPanel cp = crearBarChart("Comparación Binomial vs Poisson (λ=" + String.format("%.2f", lambda) + ")", "k", "Probabilidad", ds, true);
        String res = String.format("=== COMPARACIÓN BINOMIAL vs POISSON ===\n• Parámetros: n=%d, p=%.4f -> λ=np=%.4f\n• Binomial P(X=%d) = %.6f | Poisson P(X=%d) = %.6f\n• Criterio (n>=20 y p<=0.05): %s",
                n, p, lambda, k, bin.probability(k), k, pois.probability(k),
                buenaAprox ? "Aproximación de Poisson muy buena." : "Aproximación orientativa (conviene usar Binomial exacta).");
        return new ResultadoDistribucion(modelo, cp, res);
    }

    public static ResultadoDistribucion calcularUniformeContinua(double a, double b, double c, double d) {
        if (b <= a) throw new IllegalArgumentException("Se requiere b > a.");
        UniformRealDistribution dist = new UniformRealDistribution(a, b);
        double inf = Math.max(a, Math.min(c, d));
        double sup = Math.min(b, Math.max(c, d));
        double prob = (sup > inf) ? dist.cumulativeProbability(sup) - dist.cumulativeProbability(inf) : 0.0;

        XYSeries serie = new XYSeries("f(x) Uniforme");
        double margen = (b - a) * 0.2;
        serie.add(a - margen, 0);
        serie.add(a, 0);
        serie.add(a, dist.density((a + b) / 2.0));
        serie.add(b, dist.density((a + b) / 2.0));
        serie.add(b, 0);
        serie.add(b + margen, 0);

        JFreeChart chart = ChartFactory.createXYLineChart(
                "Distribución Uniforme Continua U(" + a + ", " + b + ")", "x", "f(x)",
                new XYSeriesCollection(serie), PlotOrientation.VERTICAL, false, true, false);
        estilizarXY(chart, new Color(0x8B, 0xE9, 0xFD));

        DefaultTableModel modelo = LectorExcel.crearModeloNoEditable(new String[]{"Parámetro / Cálculo", "Valor"});
        modelo.addRow(new Object[]{"f(x) densidad", String.format("%.6f", dist.density((a + b) / 2.0))});
        modelo.addRow(new Object[]{"P(" + c + " <= X <= " + d + ")", String.format("%.6f", prob)});
        modelo.addRow(new Object[]{"Media μ = (a+b)/2", String.format("%.4f", dist.getNumericalMean())});
        modelo.addRow(new Object[]{"Varianza σ² = (b-a)²/12", String.format("%.4f", dist.getNumericalVariance())});
        modelo.addRow(new Object[]{"Desviación estándar σ", String.format("%.4f", Math.sqrt(dist.getNumericalVariance()))});

        String res = String.format("=== DISTRIBUCIÓN UNIFORME CONTINUA U(%.2f, %.2f) (4.5) ===\n• f(x) = %.6f en [%.2f, %.2f]\n• P(%.2f <= X <= %.2f) = %.6f (%.2f%%)\n• Media = %.4f | Desviación estándar = %.4f",
                a, b, dist.density((a + b) / 2.0), a, b, c, d, prob, prob * 100, dist.getNumericalMean(), Math.sqrt(dist.getNumericalVariance()));
        return new ResultadoDistribucion(modelo, crearPanel(chart), res);
    }

    public static ResultadoDistribucion calcularNormal(double mu, double sigma, double x1, double x2) {
        if (sigma <= 0) throw new IllegalArgumentException("La desviación estándar σ debe ser > 0.");
        NormalDistribution dist = new NormalDistribution(mu, sigma);
        double low = Math.min(x1, x2);
        double high = Math.max(x1, x2);
        double z1 = (low - mu) / sigma;
        double z2 = (high - mu) / sigma;
        double pMenorX1 = dist.cumulativeProbability(low);
        double pMayorX1 = 1.0 - pMenorX1;
        double pEntre = dist.cumulativeProbability(high) - pMenorX1;

        XYSeries curva = new XYSeries("Curva Normal");
        double start = mu - 4.0 * sigma;
        double end = mu + 4.0 * sigma;
        int steps = 120;
        for (int i = 0; i <= steps; i++) {
            double x = start + i * (end - start) / steps;
            curva.add(x, dist.density(x));
        }

        JFreeChart chart = ChartFactory.createXYLineChart(
                String.format("Distribución Normal N(μ=%.2f, σ=%.2f)", mu, sigma),
                "x", "f(x)", new XYSeriesCollection(curva), PlotOrientation.VERTICAL, false, true, false);
        estilizarXY(chart, new Color(0x50, 0xFA, 0x7B));

        DefaultTableModel modelo = LectorExcel.crearModeloNoEditable(new String[]{"Indicador", "Valor"});
        modelo.addRow(new Object[]{"Z para x1=" + low, String.format("%.4f", z1)});
        modelo.addRow(new Object[]{"Z para x2=" + high, String.format("%.4f", z2)});
        modelo.addRow(new Object[]{"P(X <= " + low + ")", String.format("%.6f", pMenorX1)});
        modelo.addRow(new Object[]{"P(X >= " + low + ")", String.format("%.6f", pMayorX1)});
        modelo.addRow(new Object[]{"P(" + low + " <= X <= " + high + ")", String.format("%.6f", pEntre)});

        String res = String.format("=== DISTRIBUCIÓN NORMAL N(μ=%.4f, σ=%.4f) (4.6) ===\n• Z1 = %.4f | Z2 = %.4f\n• P(X <= %.4f) = %.6f (%.2f%%)\n• P(X >= %.4f) = %.6f (%.2f%%)\n• P(%.4f <= X <= %.4f) = %.6f (%.2f%%)",
                mu, sigma, z1, z2, low, pMenorX1, pMenorX1 * 100, low, pMayorX1, pMayorX1 * 100, low, high, pEntre, pEntre * 100);
        return new ResultadoDistribucion(modelo, crearPanel(chart), res);
    }

    public static String aproximacionNormalABinomial(int n, double p, int k) {
        if (n < 1 || p <= 0 || p >= 1 || k < 0 || k > n) {
            throw new IllegalArgumentException("Verifica n >= 1, 0 < p < 1 y 0 <= k <= n.");
        }
        BinomialDistribution bin = new BinomialDistribution(n, p);
        double mu = n * p;
        double sigma = Math.sqrt(n * p * (1.0 - p));
        NormalDistribution norm = new NormalDistribution(mu, sigma);
        boolean valido = (n * p >= 5.0) && (n * (1.0 - p) >= 5.0);

        double exactoLe = bin.cumulativeProbability(k);
        double aproxLe = norm.cumulativeProbability(k + 0.5);
        double exactoEq = bin.probability(k);
        double aproxEq = norm.cumulativeProbability(k + 0.5) - norm.cumulativeProbability(k - 0.5);

        return String.format("=== APROXIMACIÓN NORMAL A LA BINOMIAL (4.7) ===\n• np = %.2f | n(1-p) = %.2f -> %s\n• Media μ = %.4f | Desv. σ = %.4f\n• P(X <= %d): Binomial exacta = %.6f | Normal (k+0.5) = %.6f\n• P(X = %d): Binomial exacta = %.6f | Normal [k-0.5, k+0.5] = %.6f",
                n * p, n * (1.0 - p),
                valido ? "Cumple np >= 5 y n(1-p) >= 5 (válida)" : "No cumple np>=5 y n(1-p)>=5 (usar exacta)",
                mu, sigma, k, exactoLe, aproxLe, k, exactoEq, aproxEq);
    }

    private static ChartPanel crearBarChart(
            String titulo, String ejeX, String ejeY, DefaultCategoryDataset ds, boolean leyenda) {
        JFreeChart ch = ChartFactory.createBarChart(
                titulo, ejeX, ejeY, ds, PlotOrientation.VERTICAL, leyenda, true, false);
        Color fondo = new Color(0x28, 0x2A, 0x36);
        Color texto = new Color(0xF8, 0xF8, 0xF2);
        ch.setBackgroundPaint(fondo);
        ch.getTitle().setPaint(texto);
        if (ch.getLegend() != null) {
            ch.getLegend().setBackgroundPaint(fondo);
            ch.getLegend().setItemPaint(texto);
        }
        CategoryPlot plot = ch.getCategoryPlot();
        plot.setBackgroundPaint(fondo);
        plot.setRangeGridlinePaint(new Color(0x62, 0x72, 0xA4));
        plot.getDomainAxis().setTickLabelPaint(texto);
        plot.getDomainAxis().setLabelPaint(texto);
        plot.getRangeAxis().setTickLabelPaint(texto);
        plot.getRangeAxis().setLabelPaint(texto);
        return crearPanel(ch);
    }

    private static void estilizarXY(JFreeChart ch, Color linea) {
        Color fondo = new Color(0x28, 0x2A, 0x36);
        Color texto = new Color(0xF8, 0xF8, 0xF2);
        ch.setBackgroundPaint(fondo);
        ch.getTitle().setPaint(texto);
        XYPlot plot = ch.getXYPlot();
        plot.setBackgroundPaint(fondo);
        plot.setDomainGridlinePaint(new Color(0x62, 0x72, 0xA4));
        plot.setRangeGridlinePaint(new Color(0x62, 0x72, 0xA4));
        plot.getDomainAxis().setTickLabelPaint(texto);
        plot.getDomainAxis().setLabelPaint(texto);
        plot.getRangeAxis().setTickLabelPaint(texto);
        plot.getRangeAxis().setLabelPaint(texto);
        XYLineAndShapeRenderer r = new XYLineAndShapeRenderer(true, false);
        r.setSeriesPaint(0, linea);
        r.setSeriesStroke(0, new BasicStroke(2.2f));
        plot.setRenderer(r);
    }

    private static ChartPanel crearPanel(JFreeChart ch) {
        ChartPanel cp = new ChartPanel(ch);
        cp.setBackground(new Color(0x28, 0x2A, 0x36));
        return cp;
    }
}
