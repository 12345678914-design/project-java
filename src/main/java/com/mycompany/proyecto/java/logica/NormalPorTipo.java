package com.mycompany.proyecto.java.logica;

import java.awt.BasicStroke;
import java.awt.Color;
import javax.swing.table.DefaultTableModel;
import org.apache.commons.math3.distribution.NormalDistribution;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.plot.XYPlot;
import org.jfree.chart.renderer.xy.XYAreaRenderer;
import org.jfree.chart.renderer.xy.XYLineAndShapeRenderer;
import org.jfree.data.xy.XYSeries;
import org.jfree.data.xy.XYSeriesCollection;

/**
 * Distribución normal (4.6) por tipo de cálculo: P(X ≤ x), P(X ≥ x) o P(x1 ≤ X ≤ x2).
 * Devuelve los resultados en una tabla y un gráfico con el área sombreada.
 * Complementa a {@link Unidad4Distribuciones#calcularNormal}, que no se modifica.
 */
public final class NormalPorTipo {

    private NormalPorTipo() {
    }

    public enum Tipo {
        MENOR("P(X ≤ x)  ·  menor que x"),
        MAYOR("P(X ≥ x)  ·  mayor que x"),
        ENTRE("P(x1 ≤ X ≤ x2)  ·  entre x1 y x2");

        private final String etiqueta;

        Tipo(String etiqueta) {
            this.etiqueta = etiqueta;
        }

        public String getEtiqueta() {
            return etiqueta;
        }

        public static Tipo desdeEtiqueta(String etiqueta) {
            for (Tipo t : values()) if (t.etiqueta.equals(etiqueta)) return t;
            throw new IllegalArgumentException("Tipo de cálculo desconocido: " + etiqueta);
        }
    }

    public record Resultado(Tipo tipo, double probabilidad, DefaultTableModel tabla, ChartPanel grafico) {
    }

    /**
     * @param x2 solo se usa en {@link Tipo#ENTRE}; si x1 > x2 se intercambian.
     */
    public static Resultado calcular(double mu, double sigma, Tipo tipo, double x1, Double x2) {
        if (sigma <= 0) throw new IllegalArgumentException("La desviación estándar σ debe ser > 0.");
        if (tipo == Tipo.ENTRE && x2 == null) throw new IllegalArgumentException("Para «entre» falta el valor x2.");
        NormalDistribution dist = new NormalDistribution(mu, sigma);
        DefaultTableModel t = LectorExcel.crearModeloNoEditable(new String[]{"Concepto", "Valor"});
        t.addRow(new Object[]{"Media μ", num(mu)});
        t.addRow(new Object[]{"Desviación estándar σ", num(sigma)});

        double prob;
        double desde;
        double hasta;
        switch (tipo) {
            case MENOR -> {
                double z = (x1 - mu) / sigma;
                prob = dist.cumulativeProbability(x1);
                t.addRow(new Object[]{"x", num(x1)});
                t.addRow(new Object[]{"Z = (x − μ) / σ", fmt(z)});
                t.addRow(new Object[]{"P(X ≤ " + num(x1) + ")", fmt(prob)});
                t.addRow(new Object[]{"Porcentaje", pct(prob)});
                t.addRow(new Object[]{"Complemento P(X > " + num(x1) + ")", fmt(1 - prob)});
                desde = mu - 4 * sigma;
                hasta = x1;
            }
            case MAYOR -> {
                double z = (x1 - mu) / sigma;
                prob = 1.0 - dist.cumulativeProbability(x1);
                t.addRow(new Object[]{"x", num(x1)});
                t.addRow(new Object[]{"Z = (x − μ) / σ", fmt(z)});
                t.addRow(new Object[]{"P(X ≥ " + num(x1) + ") = 1 − P(X ≤ x)", fmt(prob)});
                t.addRow(new Object[]{"Porcentaje", pct(prob)});
                t.addRow(new Object[]{"Complemento P(X < " + num(x1) + ")", fmt(1 - prob)});
                desde = x1;
                hasta = mu + 4 * sigma;
            }
            default -> {
                double lo = Math.min(x1, x2);
                double hi = Math.max(x1, x2);
                double f1 = dist.cumulativeProbability(lo);
                double f2 = dist.cumulativeProbability(hi);
                prob = f2 - f1;
                t.addRow(new Object[]{"x1", num(lo)});
                t.addRow(new Object[]{"x2", num(hi)});
                t.addRow(new Object[]{"Z1 = (x1 − μ) / σ", fmt((lo - mu) / sigma)});
                t.addRow(new Object[]{"Z2 = (x2 − μ) / σ", fmt((hi - mu) / sigma)});
                t.addRow(new Object[]{"P(X ≤ x1)", fmt(f1)});
                t.addRow(new Object[]{"P(X ≤ x2)", fmt(f2)});
                t.addRow(new Object[]{"P(" + num(lo) + " ≤ X ≤ " + num(hi) + ") = P(X ≤ x2) − P(X ≤ x1)", fmt(prob)});
                t.addRow(new Object[]{"Porcentaje", pct(prob)});
                t.addRow(new Object[]{"Fuera del intervalo", fmt(1 - prob)});
                desde = lo;
                hasta = hi;
            }
        }
        t.addRow(new Object[]{"Nota (variable continua)", "P(X < x) = P(X ≤ x)"});
        return new Resultado(tipo, prob, t, grafico(dist, mu, sigma, desde, hasta, tipo));
    }

    private static ChartPanel grafico(NormalDistribution dist, double mu, double sigma, double desde, double hasta, Tipo tipo) {
        double inicio = Math.min(mu - 4 * sigma, desde);
        double fin = Math.max(mu + 4 * sigma, hasta);
        XYSeries curva = new XYSeries("Curva normal");
        XYSeries area = new XYSeries("Área calculada");
        int pasos = 240;
        for (int i = 0; i <= pasos; i++) {
            double x = inicio + i * (fin - inicio) / pasos;
            curva.add(x, dist.density(x));
        }
        double a = Math.max(inicio, desde);
        double b = Math.min(fin, hasta);
        if (b > a) {
            for (int i = 0; i <= 120; i++) {
                double x = a + i * (b - a) / 120;
                area.add(x, dist.density(x));
            }
        }
        String titulo = String.format("Normal N(μ=%s, σ=%s) · %s", num(mu), num(sigma), tipo.getEtiqueta().split("·")[0].trim());
        JFreeChart chart = ChartFactory.createXYLineChart(titulo, "x", "f(x)",
                new XYSeriesCollection(curva), PlotOrientation.VERTICAL, true, true, false);
        Color fondo = new Color(0x28, 0x2A, 0x36);
        Color texto = new Color(0xF8, 0xF8, 0xF2);
        chart.setBackgroundPaint(fondo);
        chart.getTitle().setPaint(texto);
        chart.getLegend().setBackgroundPaint(fondo);
        chart.getLegend().setItemPaint(texto);
        XYPlot plot = chart.getXYPlot();
        plot.setBackgroundPaint(fondo);
        plot.setDomainGridlinePaint(new Color(0x62, 0x72, 0xA4));
        plot.setRangeGridlinePaint(new Color(0x62, 0x72, 0xA4));
        plot.getDomainAxis().setTickLabelPaint(texto);
        plot.getDomainAxis().setLabelPaint(texto);
        plot.getRangeAxis().setTickLabelPaint(texto);
        plot.getRangeAxis().setLabelPaint(texto);
        XYLineAndShapeRenderer linea = new XYLineAndShapeRenderer(true, false);
        linea.setSeriesPaint(0, new Color(0x50, 0xFA, 0x7B));
        linea.setSeriesStroke(0, new BasicStroke(2.2f));
        plot.setRenderer(0, linea);
        plot.setDataset(1, new XYSeriesCollection(area));
        XYAreaRenderer relleno = new XYAreaRenderer();
        relleno.setSeriesPaint(0, new Color(0xFF, 0xB8, 0x6C, 150));
        plot.setRenderer(1, relleno);
        ChartPanel cp = new ChartPanel(chart);
        cp.setBackground(fondo);
        return cp;
    }

    /** Probabilidades con 6 decimales. */
    private static String fmt(double v) {
        return String.format("%.6f", v);
    }

    private static String pct(double v) {
        return String.format("%.4f %%", v * 100);
    }

    /** Datos de entrada sin ceros de más (15 → "15", 12.5 → "12.5"). */
    private static String num(double v) {
        return (Math.rint(v) == v && Math.abs(v) < 1e15) ? String.valueOf((long) v)
                : String.valueOf(Math.round(v * 1e6) / 1e6);
    }
}
