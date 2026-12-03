package com.mycompany.proyecto.java.logica;

import java.awt.Color;
import java.util.Random;
import javax.swing.table.DefaultTableModel;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.data.category.DefaultCategoryDataset;

/**
 * Unidad III (3.4 - 3.7): Probabilidad Clásica, Reglas, Teorema de Bayes y Simulación.
 */
public final class Tema5ProbabilidadSimulacion {

    private Tema5ProbabilidadSimulacion() {
    }

    public record ResultadoContingencia(
            int total,
            int soloA,
            int soloB,
            int ambos,
            int ninguno,
            double pA,
            double pB,
            double pInterseccion,
            double pUnion,
            double pComplementoA,
            double pNinguno,
            double pADadoB,
            double pAPorPB,
            boolean independientes) {
    }

    public record ResultadoBayes(
            double probabilidadTotalA,
            double[] posteriores,
            DefaultTableModel tabla,
            String resumen) {
    }

    public record ResultadoSimulacion(
            DefaultTableModel tablaComparativa,
            DefaultTableModel tablaPruebas,
            ChartPanel grafico,
            String resumenTexto) {
    }

    public static String probabilidadClasica(int favorables, int posibles) {
        if (posibles <= 0 || favorables < 0 || favorables > posibles) {
            throw new IllegalArgumentException("Debe cumplirse 0 <= favorables <= posibles y posibles > 0.");
        }
        double p = (double) favorables / posibles;
        return String.format("=== PROBABILIDAD CLÁSICA (3.4) ===\n• Casos favorables n(E) = %d | Espacio muestral n(S) = %d\n• P(E) = %d / %d = %.6f (%.2f%%)\n• Complemento P(E') = 1 - P(E) = %.6f (%.2f%%)",
                favorables, posibles, favorables, posibles, p, p * 100, 1.0 - p, (1.0 - p) * 100);
    }

    public static ResultadoContingencia analizarContingencia(int total, int eventoA, int eventoB, int ambos) {
        if (total <= 0 || eventoA < 0 || eventoB < 0 || ambos < 0) {
            throw new IllegalArgumentException("Las cantidades no pueden ser negativas y el total debe ser > 0.");
        }
        if (ambos > eventoA || ambos > eventoB || (eventoA + eventoB - ambos) > total) {
            throw new IllegalArgumentException("Datos inconsistentes en la tabla de contingencia.");
        }
        int soloA = eventoA - ambos;
        int soloB = eventoB - ambos;
        int ninguno = total - (soloA + soloB + ambos);

        double pA = (double) eventoA / total;
        double pB = (double) eventoB / total;
        double pInter = (double) ambos / total;
        double pUnion = pA + pB - pInter;
        double pCompA = 1.0 - pA;
        double pNing = 1.0 - pUnion;
        double pADadoB = (pB == 0) ? 0.0 : pInter / pB;
        double pAxPB = pA * pB;
        boolean indep = Math.abs(pInter - pAxPB) < 1e-9;

        return new ResultadoContingencia(
                total, soloA, soloB, ambos, ninguno,
                pA, pB, pInter, pUnion, pCompA, pNing, pADadoB, pAxPB, indep);
    }

    public static DefaultTableModel generarTablaDobleEntrada(ResultadoContingencia c) {
        DefaultTableModel m = LectorExcel.crearModeloNoEditable(new String[]{"Evento", "B", "No B", "Total"});
        m.addRow(new Object[]{"A", c.ambos(), c.soloA(), c.ambos() + c.soloA()});
        m.addRow(new Object[]{"No A", c.soloB(), c.ninguno(), c.soloB() + c.ninguno()});
        m.addRow(new Object[]{"Total", c.ambos() + c.soloB(), c.soloA() + c.ninguno(), c.total()});
        return m;
    }

    public static String formatearContingencia(ResultadoContingencia c) {
        return "=== REGLAS DE PROBABILIDAD E INDEPENDENCIA (3.5) ===\n"
                + String.format("• P(A) = %.4f (%.2f%%)\n", c.pA(), c.pA() * 100)
                + String.format("• P(B) = %.4f (%.2f%%)\n", c.pB(), c.pB() * 100)
                + String.format("• P(A ∩ B) intersección = %.4f (%.2f%%)\n", c.pInterseccion(), c.pInterseccion() * 100)
                + String.format("• P(A ∪ B) unión = %.4f (%.2f%%)\n", c.pUnion(), c.pUnion() * 100)
                + String.format("• P(A') complemento = %.4f (%.2f%%)\n", c.pComplementoA(), c.pComplementoA() * 100)
                + String.format("• P(Ninguno) = %.4f (%.2f%%)\n", c.pNinguno(), c.pNinguno() * 100)
                + String.format("• P(A | B) condicional = %.4f (%.2f%%)\n", c.pADadoB(), c.pADadoB() * 100)
                + String.format("• P(A) × P(B) = %.4f vs P(A ∩ B) = %.4f\n", c.pAPorPB(), c.pInterseccion())
                + "• ¿Son independientes?: " + (c.independientes() ? "SÍ" : "NO");
    }

    /**
     * 3.6 Teorema de Bayes y Probabilidad Total.
     */
    public static ResultadoBayes calcularTeoremaBayes(double[] previos, double[] verosimilitudes) {
        if (previos == null || verosimilitudes == null || previos.length != verosimilitudes.length || previos.length == 0) {
            throw new IllegalArgumentException("P(Bi) y P(A|Bi) deben tener la misma cantidad de elementos.");
        }
        double sumaPrev = 0;
        for (int i = 0; i < previos.length; i++) {
            if (previos[i] < 0 || previos[i] > 1 || verosimilitudes[i] < 0 || verosimilitudes[i] > 1) {
                throw new IllegalArgumentException("Todas las probabilidades deben estar entre 0 y 1.");
            }
            sumaPrev += previos[i];
        }
        if (Math.abs(sumaPrev - 1.0) > 0.02) {
            throw new IllegalArgumentException("La suma de probabilidades a priori P(Bi) debe ser 1 (actual: " + String.format("%.4f", sumaPrev) + ").");
        }

        double[] conjuntas = new double[previos.length];
        double pTotalA = 0;
        for (int i = 0; i < previos.length; i++) {
            conjuntas[i] = previos[i] * verosimilitudes[i];
            pTotalA += conjuntas[i];
        }
        if (pTotalA == 0) {
            throw new IllegalArgumentException("La probabilidad total P(A) es 0; no se puede actualizar por Bayes.");
        }

        double[] posteriores = new double[previos.length];
        DefaultTableModel modelo = LectorExcel.crearModeloNoEditable(new String[]{
            "Hipótesis Bi", "P(Bi) Priori", "P(A|Bi)", "P(Bi ∩ A)", "P(Bi|A) Posteriori"
        });
        StringBuilder sb = new StringBuilder("=== TEOREMA DE BAYES Y PROBABILIDAD TOTAL (3.6) ===\n");
        sb.append(String.format("• Probabilidad Total P(A) = %.6f (%.2f%%)\n", pTotalA, pTotalA * 100));

        for (int i = 0; i < previos.length; i++) {
            posteriores[i] = conjuntas[i] / pTotalA;
            modelo.addRow(new Object[]{
                "B" + (i + 1),
                String.format("%.4f", previos[i]),
                String.format("%.4f", verosimilitudes[i]),
                String.format("%.6f", conjuntas[i]),
                String.format("%.6f (%.2f%%)", posteriores[i], posteriores[i] * 100)
            });
            sb.append(String.format("• P(B%d | A) = %.6f (%.2f%%)\n", i + 1, posteriores[i], posteriores[i] * 100));
        }

        return new ResultadoBayes(pTotalA, posteriores, modelo, sb.toString());
    }

    public static ResultadoSimulacion simularServidores(double[] probDisponibilidad, int nPruebas) {
        if (probDisponibilidad == null || probDisponibilidad.length == 0 || probDisponibilidad.length > 10) {
            throw new IllegalArgumentException("Indica entre 1 y 10 servidores.");
        }
        for (double p : probDisponibilidad) {
            if (p < 0 || p > 1) {
                throw new IllegalArgumentException("Cada disponibilidad debe estar entre 0 y 1.");
            }
        }
        int trials = Math.max(1, nPruebas);
        int k = probDisponibilidad.length;

        double[] probFallasTeorica = new double[k + 1];
        probFallasTeorica[0] = 1.0;
        for (double disp : probDisponibilidad) {
            double falla = 1.0 - disp;
            for (int f = k; f >= 0; f--) {
                double stay = probFallasTeorica[f] * disp;
                double addFail = (f > 0) ? probFallasTeorica[f - 1] * falla : 0.0;
                probFallasTeorica[f] = stay + addFail;
            }
        }

        Random rng = new Random();
        int[] conteoFallas = new int[k + 1];
        String[] colsPruebas = new String[k + 3];
        colsPruebas[0] = "Prueba";
        for (int s = 0; s < k; s++) colsPruebas[s + 1] = "Serv " + (char) ('A' + s);
        colsPruebas[k + 1] = "Fallas";
        colsPruebas[k + 2] = "Estado";
        DefaultTableModel tablaPruebas = LectorExcel.crearModeloNoEditable(colsPruebas);

        int continuidadSim = 0;
        for (int t = 1; t <= trials; t++) {
            int fallas = 0;
            Object[] row = new Object[k + 3];
            row[0] = t;
            for (int s = 0; s < k; s++) {
                boolean ok = rng.nextDouble() < probDisponibilidad[s];
                row[s + 1] = ok ? "Operativo" : "Fallido";
                if (!ok) fallas++;
            }
            conteoFallas[fallas]++;
            if (fallas < k) continuidadSim++;
            row[k + 1] = fallas;
            row[k + 2] = (fallas == 0) ? "Todos OK" : (fallas == k ? "Caído" : "Con fallas");
            if (t <= 200) tablaPruebas.addRow(row);
        }

        DefaultTableModel comparativa = LectorExcel.crearModeloNoEditable(
                new String[]{"N° Fallas", "Prob. Teórica", "Frec. Simulada", "Diferencia"});
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();

        for (int f = 0; f <= k; f++) {
            double sim = (double) conteoFallas[f] / trials;
            double teo = probFallasTeorica[f];
            comparativa.addRow(new Object[]{
                f + " falla(s)",
                String.format("%.5f", teo),
                String.format("%.5f", sim),
                String.format("%.5f", Math.abs(sim - teo))
            });
            dataset.addValue(teo, "Teórico", f + " fallas");
            dataset.addValue(sim, "Simulado", f + " fallas");
        }

        JFreeChart chart = ChartFactory.createBarChart(
                "Probabilidad Teórica vs Simulada (" + trials + " pruebas)",
                "Cantidad de fallas", "Probabilidad",
                dataset, PlotOrientation.VERTICAL, true, true, false);
        Color fondo = new Color(0x28, 0x2A, 0x36);
        Color texto = new Color(0xF8, 0xF8, 0xF2);
        chart.setBackgroundPaint(fondo);
        chart.getTitle().setPaint(texto);
        if (chart.getLegend() != null) {
            chart.getLegend().setBackgroundPaint(fondo);
            chart.getLegend().setItemPaint(texto);
        }
        CategoryPlot plot = chart.getCategoryPlot();
        plot.setBackgroundPaint(fondo);
        plot.getDomainAxis().setTickLabelPaint(texto);
        plot.getDomainAxis().setLabelPaint(texto);
        plot.getRangeAxis().setTickLabelPaint(texto);
        plot.getRangeAxis().setLabelPaint(texto);
        ChartPanel cp = new ChartPanel(chart);
        cp.setBackground(fondo);

        double pTodosOk = probFallasTeorica[0];
        double pTodosFallan = probFallasTeorica[k];
        double pAlMenosUnoOk = 1.0 - pTodosFallan;
        String resumen = "=== DISPONIBILIDAD Y SIMULACIÓN (" + trials + " escenarios) ===\n"
                + String.format("• Teórico - Todos operativos (serie): %.5f (%.3f%%)\n", pTodosOk, pTodosOk * 100)
                + String.format("• Teórico - Al menos 1 operativo (paralelo): %.5f (%.3f%%)\n", pAlMenosUnoOk, pAlMenosUnoOk * 100)
                + String.format("• Teórico - Todos fallan: %.6f (%.4f%%)\n", pTodosFallan, pTodosFallan * 100)
                + String.format("• Simulado - Continuidad (>=1 operativo): %.4f (%.2f%%)",
                        (double) continuidadSim / trials, ((double) continuidadSim / trials) * 100);

        return new ResultadoSimulacion(comparativa, tablaPruebas, cp, resumen);
    }
}
