package com.mycompany.proyecto.java.logica;

import java.awt.Color;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.table.DefaultTableModel;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.data.category.DefaultCategoryDataset;

/**
 * Tema 2: Estadística Descriptiva (Medidas de tendencia central, dispersión y tablas de frecuencias).
 */
public final class Tema2FrecuenciasMedidas {

    private Tema2FrecuenciasMedidas() {
    }

    public record ResumenDescriptivo(
            int conteo,
            double minimo,
            double maximo,
            double rango,
            double mediaAritmetica,
            double mediaArmonica,
            double mediana,
            String modaTexto,
            double desviacionEstandar) {
    }

    public static ResumenDescriptivo calcularResumen(double[] datos) {
        if (datos == null || datos.length == 0) {
            throw new IllegalArgumentException("Ingresa al menos un dato numérico.");
        }
        double[] ord = datos.clone();
        Arrays.sort(ord);
        int n = ord.length;
        double min = ord[0];
        double max = ord[n - 1];
        double rango = max - min;

        double suma = 0;
        double sumaInv = 0;
        boolean todosPositivos = true;
        Map<Double, Integer> freq = new LinkedHashMap<>();

        for (double v : ord) {
            suma += v;
            if (v <= 0) {
                todosPositivos = false;
            } else {
                sumaInv += 1.0 / v;
            }
            freq.merge(v, 1, Integer::sum);
        }

        double media = suma / n;
        double mediaArmonica = todosPositivos ? (n / sumaInv) : Double.NaN;
        double mediana = (n % 2 == 1) ? ord[n / 2] : (ord[n / 2 - 1] + ord[n / 2]) / 2.0;

        int maxF = 0;
        for (int c : freq.values()) {
            if (c > maxF) maxF = c;
        }
        String modaTexto;
        if (maxF <= 1) {
            modaTexto = "Amodal (sin repeticiones)";
        } else {
            StringBuilder sb = new StringBuilder();
            for (Map.Entry<Double, Integer> e : freq.entrySet()) {
                if (e.getValue() == maxF) {
                    if (sb.length() > 0) sb.append(", ");
                    sb.append(formatearNumero(e.getKey()));
                }
            }
            modaTexto = sb + " (f=" + maxF + ")";
        }

        double sumaCuad = 0;
        for (double v : ord) {
            sumaCuad += Math.pow(v - media, 2);
        }
        double desv = (n > 1) ? Math.sqrt(sumaCuad / (n - 1)) : 0.0;

        return new ResumenDescriptivo(n, min, max, rango, media, mediaArmonica, mediana, modaTexto, desv);
    }

    public static String formatearResumen(ResumenDescriptivo r) {
        String armonica = Double.isNaN(r.mediaArmonica()) ? "N/A (hay valores <= 0)" : String.format("%.4f", r.mediaArmonica());
        return "=== MEDIDAS DESCRIPTIVAS ===\n"
                + "• Cantidad de observaciones (n): " + r.conteo() + "\n"
                + "• Valor mínimo: " + formatearNumero(r.minimo()) + "\n"
                + "• Valor máximo: " + formatearNumero(r.maximo()) + "\n"
                + "• Rango: " + formatearNumero(r.rango()) + "\n"
                + "• Media aritmética: " + String.format("%.4f", r.mediaAritmetica()) + "\n"
                + "• Media armónica (HARMEAN): " + armonica + "\n"
                + "• Mediana: " + String.format("%.4f", r.mediana()) + "\n"
                + "• Moda: " + r.modaTexto() + "\n"
                + "• Desviación estándar muestral: " + String.format("%.4f", r.desviacionEstandar());
    }

    public static DefaultTableModel generarTablaFrecuencias(double[] datos, int intervalos) {
        if (datos == null || datos.length == 0) {
            throw new IllegalArgumentException("No hay datos para construir la tabla.");
        }
        int k = Math.max(1, intervalos);
        double[] ord = datos.clone();
        Arrays.sort(ord);
        int n = ord.length;
        double min = ord[0];
        double max = ord[n - 1];
        double ancho = (max == min) ? 1.0 : (max - min) / k;

        DefaultTableModel modelo = LectorExcel.crearModeloNoEditable(new String[]{
            "Intervalo", "Marca (Xi)", "fi", "Fi", "hi", "Hi", "pi (%)", "Pi (%)"
        });

        int acum = 0;
        double relAcum = 0;

        for (int i = 0; i < k; i++) {
            double li = min + i * ancho;
            double ls = (i == k - 1) ? max : (min + (i + 1) * ancho);
            double xi = (li + ls) / 2.0;

            int fi = 0;
            for (double v : ord) {
                if (i == k - 1) {
                    if (v >= li && v <= ls + 1e-9) fi++;
                } else {
                    if (v >= li && v < ls) fi++;
                }
            }
            acum += fi;
            double hi = (double) fi / n;
            relAcum += hi;
            double pi = hi * 100.0;
            double pAcum = relAcum * 100.0;

            String rangoTxt = String.format("[%.2f - %.2f%s", li, ls, (i == k - 1 ? "]" : ")"));
            modelo.addRow(new Object[]{
                rangoTxt,
                String.format("%.2f", xi),
                fi,
                acum,
                String.format("%.4f", hi),
                String.format("%.4f", relAcum),
                String.format("%.2f%%", pi),
                String.format("%.2f%%", pAcum)
            });
        }
        modelo.addRow(new Object[]{"TOTAL", "-", n, "-", "1.0000", "-", "100.00%", "-"});
        return modelo;
    }

    public static ChartPanel crearHistograma(double[] datos, int intervalos) {
        DefaultTableModel tabla = generarTablaFrecuencias(datos, intervalos);
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        for (int i = 0; i < tabla.getRowCount() - 1; i++) {
            String intervalo = tabla.getValueAt(i, 0).toString();
            int fi = Integer.parseInt(tabla.getValueAt(i, 2).toString());
            dataset.addValue(fi, "Frecuencia absoluta", intervalo);
        }
        JFreeChart chart = ChartFactory.createBarChart(
                "Distribución de Frecuencias", "Intervalos", "Frecuencia (fi)",
                dataset, PlotOrientation.VERTICAL, false, true, false);

        Color fondo = new Color(0x28, 0x2A, 0x36);
        Color texto = new Color(0xF8, 0xF8, 0xF2);
        chart.setBackgroundPaint(fondo);
        chart.getTitle().setPaint(texto);
        CategoryPlot plot = chart.getCategoryPlot();
        plot.setBackgroundPaint(fondo);
        plot.setRangeGridlinePaint(new Color(0x62, 0x72, 0xA4));
        plot.getDomainAxis().setTickLabelPaint(texto);
        plot.getDomainAxis().setLabelPaint(texto);
        plot.getRangeAxis().setTickLabelPaint(texto);
        plot.getRangeAxis().setLabelPaint(texto);
        ((BarRenderer) plot.getRenderer()).setSeriesPaint(0, new Color(0x8B, 0xE9, 0xFD));

        ChartPanel cp = new ChartPanel(chart);
        cp.setBackground(fondo);
        return cp;
    }

    private static String formatearNumero(double v) {
        return (Math.rint(v) == v) ? String.valueOf((long) v) : String.format("%.4f", v);
    }
}
