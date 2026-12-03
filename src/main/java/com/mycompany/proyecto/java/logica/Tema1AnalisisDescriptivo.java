package com.mycompany.proyecto.java.logica;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import javax.swing.table.DefaultTableModel;

/**
 * Tema 1: Introducción al Análisis Descriptivo (Sesión N° 1).
 */
public final class Tema1AnalisisDescriptivo {

    private Tema1AnalisisDescriptivo() {
    }

    public enum TipoVariable {
        CUALITATIVA_NOMINAL("Cualitativa Nominal", "Cualitativa", "Nominal"),
        CUALITATIVA_ORDINAL("Cualitativa Ordinal", "Cualitativa", "Ordinal"),
        CUANTITATIVA_DISCRETA("Cuantitativa Discreta", "Cuantitativa", "Discreta"),
        CUANTITATIVA_CONTINUA("Cuantitativa Continua", "Cuantitativa", "Continua");

        private final String etiqueta;
        private final String categoria;
        private final String escala;

        TipoVariable(String etiqueta, String categoria, String escala) {
            this.etiqueta = etiqueta;
            this.categoria = categoria;
            this.escala = escala;
        }

        public String getEtiqueta() { return etiqueta; }
        public String getCategoria() { return categoria; }
        public String getEscala() { return escala; }
    }

    public record FichaEstadistica(
            String poblacion,
            String marcoMuestral,
            String muestra,
            String unidadObservacion,
            String unidadMuestreo,
            boolean coincidenUnidades,
            boolean esRepresentativa,
            int tamanoMuestra) {
    }

    public record ResultadoClasificacion(
            TipoVariable tipoDetectado,
            int validos,
            int unicos,
            String[] muestraValores,
            String observacion) {
    }

    public static ResultadoClasificacion clasificarValores(String[] valores, boolean esOrdenable) {
        if (valores == null || valores.length == 0) {
            return new ResultadoClasificacion(
                    esOrdenable ? TipoVariable.CUALITATIVA_ORDINAL : TipoVariable.CUALITATIVA_NOMINAL,
                    0, 0, new String[0], "No se ingresaron valores."
            );
        }
        List<String> limpios = new ArrayList<>();
        Set<String> unicos = new LinkedHashSet<>();
        boolean todosNumericos = true;
        boolean tieneDecimales = false;

        for (String raw : valores) {
            if (raw == null || raw.trim().isEmpty()) {
                continue;
            }
            String v = raw.trim();
            limpios.add(v);
            unicos.add(v);
            Double num = LectorExcel.parsearNumero(v);
            if (num == null) {
                todosNumericos = false;
            } else if (Math.rint(num) != num) {
                tieneDecimales = true;
            }
        }

        if (limpios.isEmpty()) {
            return new ResultadoClasificacion(
                    esOrdenable ? TipoVariable.CUALITATIVA_ORDINAL : TipoVariable.CUALITATIVA_NOMINAL,
                    0, 0, new String[0], "Todos los valores están vacíos."
            );
        }

        TipoVariable tipo;
        String obs;
        if (todosNumericos) {
            tipo = tieneDecimales ? TipoVariable.CUANTITATIVA_CONTINUA : TipoVariable.CUANTITATIVA_DISCRETA;
            obs = tieneDecimales
                    ? "Valores numéricos con decimales (dominio continuo)."
                    : "Valores numéricos enteros (dominio discreto).";
        } else {
            tipo = esOrdenable ? TipoVariable.CUALITATIVA_ORDINAL : TipoVariable.CUALITATIVA_NOMINAL;
            obs = esOrdenable
                    ? "Categorías de texto con orden jerárquico (ordinal)."
                    : "Categorías de clasificación sin orden numérico (nominal).";
        }

        String[] muestra = unicos.stream().limit(6).toArray(String[]::new);
        return new ResultadoClasificacion(tipo, limpios.size(), unicos.size(), muestra, obs);
    }

    public static FichaEstadistica crearFichaEstudio(
            String poblacion, String marcoMuestral, String muestra,
            String unidadObs, String unidadMuestreo, boolean esRepresentativa, int tamanoMuestra) {
        String p = seguro(poblacion, "No especificada");
        String m = seguro(marcoMuestral, "No especificado");
        String mu = seguro(muestra, "No especificada");
        String uo = seguro(unidadObs, "No especificada");
        String um = seguro(unidadMuestreo, "No especificada");
        boolean coinciden = !uo.equals("No especificada") && uo.equalsIgnoreCase(um);
        return new FichaEstadistica(p, m, mu, uo, um, coinciden, esRepresentativa, Math.max(0, tamanoMuestra));
    }

    public static String generarResumenConceptual(FichaEstadistica f) {
        return "=== FICHA DE ANÁLISIS DESCRIPTIVO (SESIÓN 1) ===\n"
                + "• Población: " + f.poblacion() + "\n"
                + "• Marco muestral: " + f.marcoMuestral() + "\n"
                + "• Muestra (n = " + f.tamanoMuestra() + "): " + f.muestra() + "\n"
                + "• Unidad de observación: " + f.unidadObservacion() + "\n"
                + "• Unidad de muestreo: " + f.unidadMuestreo() + "\n\n"
                + "--- Diagnóstico ---\n"
                + "1. Representatividad: " + (f.esRepresentativa()
                        ? "Lícito generalizar resultados a toda la población."
                        : "Sin representatividad no se puede generalizar.") + "\n"
                + "2. Unidades: " + (f.coincidenUnidades()
                        ? "Unidad de observación y muestreo coinciden."
                        : "Unidad de observación y muestreo difieren.");
    }

    public static DefaultTableModel obtenerGuiaSesion1() {
        DefaultTableModel modelo = LectorExcel.crearModeloNoEditable(
                new String[]{"Concepto", "Definición (Sesión N° 1)", "Ejemplo / Criterio"});
        Object[][] filas = {
            {"Población (Universo)", "Conjunto de elementos con una característica común predefinida.", "Todos los clientes del mes."},
            {"Marco muestral", "Criterios estrictos que delimitan qué elementos pertenecen a la población.", "Registros válidos en horario laboral."},
            {"Muestra", "Subconjunto representativo de la población para generalizar hallazgos.", "40 tiempos de atención medidos."},
            {"Unidad de observación", "Elemento de la población sobre el que se miden las variables.", "Menor / estudiante / equipo."},
            {"Unidad de muestreo", "Elemento usado para seleccionar la muestra (puede diferir de la de observación).", "Hogar / sucursal."},
            {"Variable Nominal", "Cualitativa que clasifica sin orden.", "Ácido / Base, Orgánico / Inorgánico."},
            {"Variable Ordinal", "Cualitativa cuyo dominio se puede ordenar.", "Bajo, Medio, Alto."},
            {"Variable Discreta", "Cuantitativa que solo acepta números enteros.", "Número de personas afectadas."},
            {"Variable Continua", "Cuantitativa que asume números con decimales.", "pH, densidad, tiempo."}
        };
        for (Object[] fila : filas) {
            modelo.addRow(fila);
        }
        return modelo;
    }

    private static String seguro(String s, String def) {
        return (s == null || s.trim().isEmpty()) ? def : s.trim();
    }
}
