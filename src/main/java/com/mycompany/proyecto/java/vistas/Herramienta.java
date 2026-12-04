package com.mycompany.proyecto.java.vistas;

import java.util.List;
import java.util.Map;
import javax.swing.JComponent;

/**
 * Una fórmula del temario presentada como herramienta: qué datos necesita (parámetros)
 * y cómo calcula el resultado con las funciones de la capa lógica.
 */
final class Herramienta {

    /** Qué clase de dato pide cada parámetro y, por tanto, qué selector se muestra. */
    enum Tipo {
        /** Número decimal tomado de una variable. */
        NUM,
        /** Número entero tomado de una variable. */
        ENTERO,
        /** Probabilidad: acepta 0.3, 30% o 30. */
        PROB,
        /** Columna numérica de una tabla. */
        SERIE,
        /** Columna de probabilidades de una tabla. */
        SERIE_PROB,
        /** Columna de texto (categorías) de una tabla. */
        SERIE_TEXTO,
        /** Varias columnas numéricas (regresión múltiple). */
        SERIES,
        /** Texto libre. */
        TEXTO,
        /** Una opción de una lista fija. */
        OPCION,
        /** Sí / No. */
        BOOL
    }

    /**
     * @param clave identificador interno
     * @param etiqueta texto que ve el usuario
     * @param porDefecto valor inicial (solo para entradas que no salen del documento: intervalos, decil…)
     * @param alias nombres con los que suele aparecer en un enunciado, para preseleccionar la variable
     * @param opcional si puede quedar vacío
     */
    record Param(String clave, String etiqueta, Tipo tipo, String porDefecto, List<String> alias, List<String> opciones, boolean opcional) {
    }

    record Pestana(String titulo, JComponent contenido) {
    }

    /**
     * @param resultadoEnTabla si es true, la primera pestaña es el resultado principal (una tabla)
     *                         y se muestra primero, antes del resumen de texto.
     */
    record Salida(String texto, List<Pestana> pestanas, boolean resultadoEnTabla) {
    }

    @FunctionalInterface
    interface Calculo {
        Salida calcular(Entradas e) throws Exception;
    }

    /** Valores ya resueltos de cada parámetro. */
    record Entradas(Map<String, Object> valores) {
        double num(String k) {
            return (Double) valores.get(k);
        }

        int entero(String k) {
            return (Integer) valores.get(k);
        }

        double[] serie(String k) {
            return (double[]) valores.get(k);
        }

        String[] textos(String k) {
            return (String[]) valores.get(k);
        }

        double[][] series(String k) {
            return (double[][]) valores.get(k);
        }

        String texto(String k) {
            Object v = valores.get(k);
            return v == null ? "" : v.toString();
        }

        boolean bool(String k) {
            return Boolean.TRUE.equals(valores.get(k));
        }

        boolean tiene(String k) {
            Object v = valores.get(k);
            return v != null && !(v instanceof String s && s.isBlank());
        }
    }

    final String unidad;
    final String nombre;
    final String descripcion;
    final List<Param> params;
    final Calculo calculo;
    /** Datos que solo se muestran (y se piden) con ciertas opciones de otro dato tipo OPCION. */
    final java.util.Map<String, Condicion> condiciones = new java.util.HashMap<>();

    record Condicion(String claveOpcion, java.util.Set<String> valores) {
    }

    /** El dato {@code clave} solo aparece cuando la opción {@code claveOpcion} vale alguno de {@code valores}. */
    Herramienta mostrarSi(String clave, String claveOpcion, String... valores) {
        condiciones.put(clave, new Condicion(claveOpcion, java.util.Set.of(valores)));
        return this;
    }

    Herramienta(String unidad, String nombre, String descripcion, List<Param> params, Calculo calculo) {
        this.unidad = unidad;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.params = params;
        this.calculo = calculo;
    }

    // ---- atajos para declarar parámetros ----

    static Param num(String clave, String etiqueta, String... alias) {
        return new Param(clave, etiqueta, Tipo.NUM, null, List.of(alias), List.of(), false);
    }

    static Param numOpcional(String clave, String etiqueta, String... alias) {
        return new Param(clave, etiqueta, Tipo.NUM, null, List.of(alias), List.of(), true);
    }

    static Param entero(String clave, String etiqueta, String... alias) {
        return new Param(clave, etiqueta, Tipo.ENTERO, null, List.of(alias), List.of(), false);
    }

    static Param enteroDef(String clave, String etiqueta, String porDefecto) {
        return new Param(clave, etiqueta, Tipo.ENTERO, porDefecto, List.of(), List.of(), false);
    }

    static Param prob(String clave, String etiqueta, String... alias) {
        return new Param(clave, etiqueta, Tipo.PROB, null, List.of(alias), List.of(), false);
    }

    static Param serie(String clave, String etiqueta, String... alias) {
        return new Param(clave, etiqueta, Tipo.SERIE, null, List.of(alias), List.of(), false);
    }

    static Param serieProb(String clave, String etiqueta, String... alias) {
        return new Param(clave, etiqueta, Tipo.SERIE_PROB, null, List.of(alias), List.of(), false);
    }

    static Param serieTexto(String clave, String etiqueta, String... alias) {
        return new Param(clave, etiqueta, Tipo.SERIE_TEXTO, null, List.of(alias), List.of(), false);
    }

    static Param series(String clave, String etiqueta) {
        return new Param(clave, etiqueta, Tipo.SERIES, null, List.of(), List.of(), false);
    }

    static Param texto(String clave, String etiqueta, String porDefecto, boolean opcional) {
        return new Param(clave, etiqueta, Tipo.TEXTO, porDefecto, List.of(), List.of(), opcional);
    }

    static Param opcion(String clave, String etiqueta, String... opciones) {
        return new Param(clave, etiqueta, Tipo.OPCION, opciones[0], List.of(), List.of(opciones), false);
    }

    static Param bool(String clave, String etiqueta) {
        return new Param(clave, etiqueta, Tipo.BOOL, null, List.of(), List.of(), true);
    }

    static Salida salida(String texto, Pestana... pestanas) {
        return new Salida(texto, List.of(pestanas), false);
    }

    /** Salida cuyo resultado principal es la primera pestaña (tabla). */
    static Salida salidaEnTabla(String texto, Pestana... pestanas) {
        return new Salida(texto, List.of(pestanas), true);
    }
}
