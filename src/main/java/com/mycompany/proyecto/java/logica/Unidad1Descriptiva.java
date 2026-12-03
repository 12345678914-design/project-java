package com.mycompany.proyecto.java.logica;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.table.DefaultTableModel;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.PiePlot;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.general.DefaultPieDataset;

/**
 * Funciones adicionales de la Unidad I: Depuración/Codificación, Posición (Q, D, P),
 * Dispersión y CV, Gráficos adicionales y Reporte Integrado.
 */
public final class Unidad1Descriptiva {

    private Unidad1Descriptiva() {
    }

    public record ResultadoDepuracion(
            int totalOriginal,
            int validos,
            int vaciosONulos,
            int categoriasUnicas,
            DefaultTableModel tablaCodificacion,
            String resumen) {
    }

    public record ResultadoPosicion(
            double q1,
            double q2Mediana,
            double q3,
            double rIntercuartilico,
            double decil,
            int numDecil,
            double percentil,
            int numPercentil) {
    }

    public record ResultadoDispersion(
            int n,
            double media,
            double rango,
            double varianzaMuestral,
            double varianzaPoblacional,
            double desvMuestral,
            double desvPoblacional,
            double coefVariacionPct) {
    }

    /**
     * 1.2 Depuración y codificación de datos crudos.
     */
    public static ResultadoDepuracion depurarYCodificar(String[] crudos) {
        int total = (crudos == null) ? 0 : crudos.length;
        int vacios = 0;
        List<String> limpios = new ArrayList<>();
        Map<String, Integer> freq = new LinkedHashMap<>();

        if (crudos != null) {
            for (String s : crudos) {
                if (s == null || s.trim().isEmpty()) {
                    vacios++;
                } else {
                    String t = s.trim();
                    limpios.add(t);
                    freq.merge(t, 1, Integer::sum);
                }
            }
        }

        DefaultTableModel modelo = LectorExcel.crearModeloNoEditable(
                new String[]{"Código", "Categoría / Valor", "Frecuencia", "Porcentaje (%)"});
        int codigo = 1;
        for (Map.Entry<String, Integer> e : freq.entrySet()) {
            double pct = limpios.isEmpty() ? 0.0 : (e.getValue() * 100.0 / limpios.size());
            modelo.addRow(new Object[]{codigo++, e.getKey(), e.getValue(), String.format("%.2f%%", pct)});
        }

        String resumen = "=== DEPURACIÓN Y CODIFICACIÓN (1.2) ===\n"
                + "• Registros totales leídos: " + total + "\n"
                + "• Registros válidos: " + limpios.size() + "\n"
                + "• Vacíos o nulos depurados: " + vacios + "\n"
                + "• Categorías únicas codificadas: " + freq.size();
        return new ResultadoDepuracion(total, limpios.size(), vacios, freq.size(), modelo, resumen);
    }

    /**
     * 1.4 Medidas de posición: Cuartiles, Deciles y Percentiles.
     */
    public static ResultadoPosicion calcularPosicion(double[] datos, int decilK, int percentilK) {
        if (datos == null || datos.length == 0) {
            throw new IllegalArgumentException("Ingresa al menos un dato numérico.");
        }
        int d = Math.max(1, Math.min(9, decilK));
        int p = Math.max(1, Math.min(99, percentilK));
        double[] ord = datos.clone();
        Arrays.sort(ord);

        double q1 = percentilLineal(ord, 25.0);
        double q2 = percentilLineal(ord, 50.0);
        double q3 = percentilLineal(ord, 75.0);
        double decilVal = percentilLineal(ord, d * 10.0);
        double percVal = percentilLineal(ord, p);

        return new ResultadoPosicion(q1, q2, q3, q3 - q1, decilVal, d, percVal, p);
    }

    public static String formatearPosicion(ResultadoPosicion r) {
        return "=== MEDIDAS DE POSICIÓN (1.4) ===\n"
                + String.format("• Q1 (25%%): %.4f\n", r.q1())
                + String.format("• Q2 / Mediana (50%%): %.4f\n", r.q2Mediana())
                + String.format("• Q3 (75%%): %.4f\n", r.q3())
                + String.format("• Rango intercuartílico (RIC = Q3 - Q1): %.4f\n", r.rIntercuartilico())
                + String.format("• Decil D%d (%d%%): %.4f\n", r.numDecil(), r.numDecil() * 10, r.decil())
                + String.format("• Percentil P%d (%d%%): %.4f", r.numPercentil(), r.numPercentil(), r.percentil());
    }

    /**
     * 1.5 Medidas de dispersión y comparación de variabilidad.
     */
    public static ResultadoDispersion calcularDispersion(double[] datos) {
        if (datos == null || datos.length < 2) {
            throw new IllegalArgumentException("Se requieren al menos 2 datos numéricos para dispersión.");
        }
        double[] ord = datos.clone();
        Arrays.sort(ord);
        int n = ord.length;
        double rango = ord[n - 1] - ord[0];
        double suma = 0;
        for (double v : ord) suma += v;
        double media = suma / n;

        double sc = 0;
        for (double v : ord) sc += Math.pow(v - media, 2);
        double varM = sc / (n - 1);
        double varP = sc / n;
        double desvM = Math.sqrt(varM);
        double desvP = Math.sqrt(varP);
        double cv = (media == 0) ? 0.0 : (desvM / Math.abs(media)) * 100.0;

        return new ResultadoDispersion(n, media, rango, varM, varP, desvM, desvP, cv);
    }

    public static String compararVariabilidad(double[] grupoA, double[] grupoB) {
        ResultadoDispersion a = calcularDispersion(grupoA);
        ResultadoDispersion b = calcularDispersion(grupoB);
        String masHomogeneo = (a.coefVariacionPct() < b.coefVariacionPct())
                ? "El Grupo A es más homogéneo (menor CV%)."
                : (b.coefVariacionPct() < a.coefVariacionPct()
                        ? "El Grupo B es más homogéneo (menor CV%)."
                        : "Ambos grupos presentan la misma variabilidad relativa.");
        return "=== MEDIDAS DE DISPERSIÓN Y COMPARACIÓN (1.5) ===\n"
                + String.format("Grupo A (n=%d): Media=%.4f | Rango=%.4f | Var(s²)=%.4f | DE(s)=%.4f | CV=%.2f%%\n",
                        a.n(), a.media(), a.rango(), a.varianzaMuestral(), a.desvMuestral(), a.coefVariacionPct())
                + String.format("Grupo B (n=%d): Media=%.4f | Rango=%.4f | Var(s²)=%.4f | DE(s)=%.4f | CV=%.2f%%\n",
                        b.n(), b.media(), b.rango(), b.varianzaMuestral(), b.desvMuestral(), b.coefVariacionPct())
                + "• Comparación: " + masHomogeneo;
    }

    /**
     * 1.3 Gráficos estadísticos adicionales (Sectores, Polígono de frecuencias, Líneas).
     */
    public static ChartPanel crearGraficoSegunTipo(String tipoGrafico, double[] datos, int intervalos) {
        if ("Sectores (Pastel)".equals(tipoGrafico)) {
            DefaultTableModel t = Tema2FrecuenciasMedidas.generarTablaFrecuencias(datos, intervalos);
            DefaultPieDataset ds = new DefaultPieDataset();
            for (int i = 0; i < t.getRowCount() - 1; i++) {
                ds.setValue(t.getValueAt(i, 0).toString(), Integer.parseInt(t.getValueAt(i, 2).toString()));
            }
            JFreeChart ch = ChartFactory.createPieChart("Gráfico de Sectores por Intervalo", ds, true, true, false);
            estilizarPie(ch);
            return crearChartPanel(ch);
        } else if ("Polígono de Frecuencias".equals(tipoGrafico)) {
            DefaultTableModel t = Tema2FrecuenciasMedidas.generarTablaFrecuencias(datos, intervalos);
            DefaultCategoryDataset ds = new DefaultCategoryDataset();
            for (int i = 0; i < t.getRowCount() - 1; i++) {
                ds.addValue(Integer.parseInt(t.getValueAt(i, 2).toString()),
                        "Frecuencia (fi)", t.getValueAt(i, 1).toString());
            }
            JFreeChart ch = ChartFactory.createLineChart(
                    "Polígono de Frecuencias", "Marca de Clase (Xi)", "Frecuencia (fi)",
                    ds, PlotOrientation.VERTICAL, false, true, false);
            estilizarCategoria(ch);
            return crearChartPanel(ch);
        } else if ("Líneas (Serie)".equals(tipoGrafico)) {
            DefaultCategoryDataset ds = new DefaultCategoryDataset();
            int lim = Math.min(datos.length, 60);
            for (int i = 0; i < lim; i++) {
                ds.addValue(datos[i], "Observación", String.valueOf(i + 1));
            }
            JFreeChart ch = ChartFactory.createLineChart(
                    "Gráfico de Líneas (Secuencia)", "Observación", "Valor",
                    ds, PlotOrientation.VERTICAL, false, true, false);
            estilizarCategoria(ch);
            return crearChartPanel(ch);
        }
        return Tema2FrecuenciasMedidas.crearHistograma(datos, intervalos);
    }

    /**
     * 1.7 Reporte integrador completo de Unidad I.
     */
    public static String generarReporteIntegrador(double[] datos, int intervalos) {
        var desc = Tema2FrecuenciasMedidas.calcularResumen(datos);
        var pos = calcularPosicion(datos, 5, 90);
        var disp = calcularDispersion(datos);
        String interpCV = disp.coefVariacionPct() < 15 ? "Baja variabilidad (datos muy homogéneos)"
                : (disp.coefVariacionPct() <= 30 ? "Variabilidad moderada" : "Alta variabilidad (datos heterogéneos)");
        return Tema2FrecuenciasMedidas.formatearResumen(desc) + "\n\n"
                + formatearPosicion(pos) + "\n\n"
                + String.format("=== DISPERSIÓN E INTERPRETACIÓN (1.7) ===\n• Varianza muestral (s²): %.4f | Poblacional (σ²): %.4f\n• Desv. Estándar (s): %.4f | Coef. Variación: %.2f%% (%s)\n• Técnica recomendada: %s",
                        disp.varianzaMuestral(), disp.varianzaPoblacional(), disp.desvMuestral(), disp.coefVariacionPct(), interpCV,
                        (disp.coefVariacionPct() > 30 ? "Usar mediana y RIC por posible asimetría." : "Media y desviación estándar son representativas."));
    }

    private static double percentilLineal(double[] ord, double p) {
        if (ord.length == 1) return ord[0];
        double pos = (p / 100.0) * (ord.length - 1);
        int idx = (int) Math.floor(pos);
        double frac = pos - idx;
        if (idx + 1 >= ord.length) return ord[ord.length - 1];
        return ord[idx] + frac * (ord[idx + 1] - ord[idx]);
    }

    private static void estilizarCategoria(JFreeChart ch) {
        Color fondo = new Color(0x28, 0x2A, 0x36);
        Color texto = new Color(0xF8, 0xF8, 0xF2);
        ch.setBackgroundPaint(fondo);
        ch.getTitle().setPaint(texto);
        CategoryPlot plot = ch.getCategoryPlot();
        plot.setBackgroundPaint(fondo);
        plot.setRangeGridlinePaint(new Color(0x62, 0x72, 0xA4));
        plot.getDomainAxis().setTickLabelPaint(texto);
        plot.getDomainAxis().setLabelPaint(texto);
        plot.getRangeAxis().setTickLabelPaint(texto);
        plot.getRangeAxis().setLabelPaint(texto);
    }

    private static void estilizarPie(JFreeChart ch) {
        Color fondo = new Color(0x28, 0x2A, 0x36);
        Color texto = new Color(0xF8, 0xF8, 0xF2);
        ch.setBackgroundPaint(fondo);
        ch.getTitle().setPaint(texto);
        if (ch.getLegend() != null) {
            ch.getLegend().setBackgroundPaint(fondo);
            ch.getLegend().setItemPaint(texto);
        }
        PiePlot p = (PiePlot) ch.getPlot();
        p.setBackgroundPaint(fondo);
        p.setLabelPaint(texto);
        p.setLabelBackgroundPaint(null);
        p.setShadowPaint(null);
    }

    private static ChartPanel crearChartPanel(JFreeChart ch) {
        ChartPanel cp = new ChartPanel(ch);
        cp.setBackground(new Color(0x28, 0x2A, 0x36));
        return cp;
    }
}
