package com.mycompany.proyecto.java.logica;

import java.awt.BasicStroke;
import java.awt.Color;
import javax.swing.table.DefaultTableModel;
import org.apache.commons.math3.distribution.BinomialDistribution;
import org.apache.commons.math3.distribution.NormalDistribution;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.chart.plot.DatasetRenderingOrder;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.plot.XYPlot;
import org.jfree.chart.renderer.xy.StandardXYBarPainter;
import org.jfree.chart.renderer.xy.XYAreaRenderer;
import org.jfree.chart.renderer.xy.XYBarRenderer;
import org.jfree.chart.renderer.xy.XYLineAndShapeRenderer;
import org.jfree.data.xy.XYSeries;
import org.jfree.data.xy.XYSeriesCollection;

/**
 * Gráfico y tabla comparativa para la aproximación normal a la binomial (4.7):
 * barras de la binomial B(n, p), curva normal N(np, √(np(1−p))) y el área de la
 * corrección de continuidad [k − 0.5, k + 0.5]. Complementa a
 * {@link Unidad4Distribuciones#aproximacionNormalABinomial}, que no se modifica.
 */
public final class AproximacionNormalGrafico {

    private AproximacionNormalGrafico() {
    }

    public record Resultado(ChartPanel grafico, DefaultTableModel comparacion) {
    }

    public static Resultado crear(int n, double p, int k) {
        if (n < 1) throw new IllegalArgumentException("n debe ser ≥ 1.");
        if (p <= 0 || p >= 1) throw new IllegalArgumentException("p debe estar entre 0 y 1 (sin incluirlos).");
        if (k < 0 || k > n) throw new IllegalArgumentException("k debe estar entre 0 y n.");
        double mu = n * p;
        double sigma = Math.sqrt(n * p * (1 - p));
        BinomialDistribution bin = new BinomialDistribution(n, p);
        NormalDistribution nor = new NormalDistribution(mu, sigma);

        // Rango visible: μ ± 4σ, ampliado para que siempre se vea k, dentro de [0, n].
        int desde = Math.max(0, Math.min(k, (int) Math.floor(mu - 4 * sigma)));
        int hasta = Math.min(n, Math.max(k, (int) Math.ceil(mu + 4 * sigma)));

        XYSeries barras = new XYSeries("Binomial P(X = x)");
        XYSeries barraK = new XYSeries("x = " + k);
        DefaultTableModel tabla = LectorExcel.crearModeloNoEditable(
                new String[]{"x", "Binomial exacta", "Normal (x ± 0.5)", "Diferencia"});
        for (int x = desde; x <= hasta; x++) {
            double pb = bin.probability(x);
            double pn = nor.cumulativeProbability(x + 0.5) - nor.cumulativeProbability(x - 0.5);
            (x == k ? barraK : barras).add(x, pb);
            tabla.addRow(new Object[]{x == k ? x + "  ← k" : String.valueOf(x),
                String.format("%.6f", pb), String.format("%.6f", pn), String.format("%.6f", Math.abs(pb - pn))});
        }

        XYSeries curva = new XYSeries("Normal N(μ=" + fmt(mu) + ", σ=" + fmt(sigma) + ")");
        double a = desde - 1.0;
        double b = hasta + 1.0;
        for (int i = 0; i <= 300; i++) {
            double x = a + i * (b - a) / 300;
            curva.add(x, nor.density(x));
        }
        XYSeries area = new XYSeries("Corrección [k − 0.5, k + 0.5]");
        for (int i = 0; i <= 60; i++) {
            double x = k - 0.5 + i / 60.0;
            area.add(x, nor.density(x));
        }

        XYSeriesCollection dsBarras = new XYSeriesCollection();
        dsBarras.addSeries(barras);
        dsBarras.addSeries(barraK);
        dsBarras.setIntervalWidth(0.9);

        JFreeChart chart = ChartFactory.createXYLineChart(
                "B(" + n + ", " + fmt(p) + ") vs Normal  ·  k = " + k, "x", "Probabilidad",
                dsBarras, PlotOrientation.VERTICAL, true, true, false);
        Color fondo = new Color(0x28, 0x2A, 0x36);
        Color texto = new Color(0xF8, 0xF8, 0xF2);
        Color rejilla = new Color(0x62, 0x72, 0xA4);
        chart.setBackgroundPaint(fondo);
        chart.getTitle().setPaint(texto);
        chart.getLegend().setBackgroundPaint(fondo);
        chart.getLegend().setItemPaint(texto);

        XYPlot plot = chart.getXYPlot();
        plot.setBackgroundPaint(fondo);
        plot.setDomainGridlinePaint(rejilla);
        plot.setRangeGridlinePaint(rejilla);
        plot.getDomainAxis().setTickLabelPaint(texto);
        plot.getDomainAxis().setLabelPaint(texto);
        plot.getRangeAxis().setTickLabelPaint(texto);
        plot.getRangeAxis().setLabelPaint(texto);
        if (hasta - desde <= 40) plot.getDomainAxis().setStandardTickUnits(NumberAxis.createIntegerTickUnits());

        XYBarRenderer rBarras = new XYBarRenderer();
        rBarras.setBarPainter(new StandardXYBarPainter());
        rBarras.setShadowVisible(false);
        rBarras.setSeriesPaint(0, new Color(0x8B, 0xE9, 0xFD, 170));
        rBarras.setSeriesPaint(1, new Color(0xFF, 0xB8, 0x6C));
        plot.setRenderer(0, rBarras);

        plot.setDataset(1, new XYSeriesCollection(area));
        XYAreaRenderer rArea = new XYAreaRenderer();
        rArea.setSeriesPaint(0, new Color(0xFF, 0x79, 0xC6, 110));
        plot.setRenderer(1, rArea);

        plot.setDataset(2, new XYSeriesCollection(curva));
        XYLineAndShapeRenderer rCurva = new XYLineAndShapeRenderer(true, false);
        rCurva.setSeriesPaint(0, new Color(0x50, 0xFA, 0x7B));
        rCurva.setSeriesStroke(0, new BasicStroke(2.2f));
        plot.setRenderer(2, rCurva);
        plot.setDatasetRenderingOrder(DatasetRenderingOrder.FORWARD);

        ChartPanel cp = new ChartPanel(chart);
        cp.setBackground(fondo);
        return new Resultado(cp, tabla);
    }

    private static String fmt(double v) {
        return String.valueOf(Math.round(v * 10000) / 10000.0);
    }
}
