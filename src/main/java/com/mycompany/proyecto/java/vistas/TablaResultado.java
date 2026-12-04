package com.mycompany.proyecto.java.vistas;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.TableCellRenderer;

/**
 * Convierte el resumen que devuelven las fórmulas (líneas "concepto: valor", "concepto = valor",
 * varias separadas por " | ", títulos "=== … ===" y secciones "--- … ---") en una tabla
 * Concepto | Valor. Así ningún resultado se muestra como texto corrido.
 */
final class TablaResultado {

    /** Una fila de la tabla; si {@code seccion} es true, es un título de sección. */
    record Fila(String concepto, String valor, boolean seccion) {
    }

    private static final Color FONDO_SECCION = new Color(0x34, 0x37, 0x46);
    private static final Color FONDO_ALTERNO = new Color(0x2C, 0x2E, 0x3A);

    private TablaResultado() {
    }

    // ------------------------------------------------------------------ conversión

    static List<Fila> convertir(String texto) {
        List<Fila> filas = new ArrayList<>();
        for (String linea : texto.split("\n")) {
            String l = linea.strip();
            if (l.isEmpty()) continue;
            if (l.startsWith("===") && l.endsWith("===")) {
                filas.add(new Fila(l.replaceAll("^=+\\s*|\\s*=+$", ""), "", true));
            } else if (l.startsWith("---") && l.endsWith("---")) {
                filas.add(new Fila(l.replaceAll("^-+\\s*|\\s*-+$", ""), "", true));
            } else {
                linea(l.replaceFirst("^[•·\\-*]\\s*", ""), filas);
            }
        }
        return filas;
    }

    private static void linea(String l, List<Fila> filas) {
        if (fuera(l, " | ", 0) < 0) {
            elemento(null, l, filas);
            return;
        }
        // "Grupo A (n=5): Media=3 | Rango=4" → el texto antes de ":" es el contexto de cada elemento.
        String contexto = null;
        String cuerpo = l;
        int c = fuera(l, ": ", 0);
        if (c > 0 && c < fuera(l, " | ", 0)) {
            String resto = l.substring(c + 2);
            String primero = partir(resto).get(0);
            if (fuera(primero, " = ", 0) > 0 || fuera(primero, "=", 0) > 0) {
                contexto = l.substring(0, c).strip();
                cuerpo = resto;
            }
        }
        for (String e : partir(cuerpo)) elemento(contexto, e.strip(), filas);
    }

    /** Parte por " | " solo fuera de paréntesis: P(A | B) no se corta. */
    private static List<String> partir(String l) {
        List<String> r = new ArrayList<>();
        int desde = 0;
        int i;
        while ((i = fuera(l, " | ", desde)) >= 0) {
            r.add(l.substring(desde, i));
            desde = i + 3;
        }
        r.add(l.substring(desde));
        return r;
    }

    /**
     * Posición de {@code sep} fuera de paréntesis y corchetes, desde {@code desde}; -1 si no está.
     * Para "=" se ignoran los signos de comparación (<=, >=, !=, ==).
     */
    static int fuera(String s, String sep, int desde) {
        int nivel = 0;
        for (int i = 0; i < s.length(); i++) {
            char ch = s.charAt(i);
            if (ch == '(' || ch == '[') nivel++;
            else if ((ch == ')' || ch == ']') && nivel > 0) nivel--;
            if (i < desde || nivel != 0 || !s.startsWith(sep, i)) continue;
            if (sep.equals("=")) {
                char antes = i > 0 ? s.charAt(i - 1) : ' ';
                char despues = i + 1 < s.length() ? s.charAt(i + 1) : ' ';
                if ("<>!=".indexOf(antes) >= 0 || despues == '=') continue;
            }
            return i;
        }
        return -1;
    }

    private static void elemento(String contexto, String e, List<Fila> filas) {
        int flecha = e.indexOf(" -> ");
        if (flecha > 0) {
            elemento(contexto, e.substring(0, flecha), filas);
            String resto = e.substring(flecha + 4).strip();
            if (separar(resto) != null) elemento(contexto, resto, filas);
            else filas.add(new Fila(contexto == null ? "Conclusión" : contexto + " · conclusión", resto, false));
            return;
        }
        String[] kv = separar(e);
        if (kv == null) {
            filas.add(new Fila(contexto == null ? "Observación" : contexto, e, false));
        } else {
            filas.add(new Fila(contexto == null ? kv[0] : contexto + " · " + kv[0], kv[1], false));
        }
    }

    /** Concepto y valor; prioridad ": ", luego " = ", luego "=". null si no hay separador. */
    private static String[] separar(String e) {
        for (String sep : new String[]{": ", " = ", "="}) {
            int i = fuera(e, sep, 0);
            if (i > 0 && i + sep.length() < e.length()) {
                return new String[]{e.substring(0, i).strip(), e.substring(i + sep.length()).strip()};
            }
        }
        return null;
    }

    // ------------------------------------------------------------------ vista

    /** Tabla lista para una pestaña. Con {@code error} los valores se pintan en rojo. */
    static JScrollPane crear(List<Fila> filas, boolean error) {
        Modelo modelo = new Modelo(filas);
        JTable tabla = new JTable(modelo);
        tabla.setRowHeight(26);
        tabla.setShowVerticalLines(true);
        tabla.setFillsViewportHeight(true);
        tabla.getTableHeader().setReorderingAllowed(false);
        tabla.getColumnModel().getColumn(0).setPreferredWidth(260);
        tabla.getColumnModel().getColumn(1).setPreferredWidth(320);
        Renderizador r = new Renderizador(modelo, error);
        tabla.getColumnModel().getColumn(0).setCellRenderer(r);
        tabla.getColumnModel().getColumn(1).setCellRenderer(r);
        JScrollPane sp = new JScrollPane(tabla);
        sp.setBorder(BorderFactory.createEmptyBorder());
        return sp;
    }

    static final class Modelo extends AbstractTableModel {
        private final List<Fila> filas;

        Modelo(List<Fila> filas) {
            this.filas = List.copyOf(filas);
        }

        Fila fila(int i) {
            return filas.get(i);
        }

        @Override
        public int getRowCount() {
            return filas.size();
        }

        @Override
        public int getColumnCount() {
            return 2;
        }

        @Override
        public String getColumnName(int c) {
            return c == 0 ? "Concepto" : "Valor";
        }

        @Override
        public Object getValueAt(int f, int c) {
            Fila x = filas.get(f);
            return c == 0 ? x.concepto() : x.valor();
        }
    }

    /** Ajusta el texto largo en varias líneas y agranda la fila; las secciones van resaltadas. */
    private static final class Renderizador extends JTextArea implements TableCellRenderer {
        private final Modelo modelo;
        private final boolean error;

        Renderizador(Modelo modelo, boolean error) {
            this.modelo = modelo;
            this.error = error;
            setLineWrap(true);
            setWrapStyleWord(true);
            setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        }

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foco, int f, int c) {
            Fila fila = modelo.fila(f);
            setText(v == null ? "" : v.toString());
            setFont(t.getFont().deriveFont(fila.seccion() ? Font.BOLD : Font.PLAIN));
            if (sel) {
                setBackground(t.getSelectionBackground());
                setForeground(t.getSelectionForeground());
            } else if (fila.seccion()) {
                setBackground(FONDO_SECCION);
                setForeground(VentanaInicio.ACENTO);
            } else {
                setBackground(f % 2 == 0 ? t.getBackground() : FONDO_ALTERNO);
                setForeground(error && c == 1 ? VentanaInicio.COLOR_ERROR : VentanaInicio.TEXTO);
            }
            // Alto de fila según el texto más largo de las dos columnas.
            int ancho = t.getColumnModel().getColumn(c).getWidth();
            if (ancho > 0) {
                setSize(ancho, Short.MAX_VALUE);
                int alto = Math.max(26, getPreferredSize().height);
                if (c == 1 || alto > t.getRowHeight(f)) {
                    int otro = alto;
                    if (c == 1) {
                        setSize(t.getColumnModel().getColumn(0).getWidth(), Short.MAX_VALUE);
                        String propio = getText();
                        setText(String.valueOf(modelo.getValueAt(f, 0)));
                        otro = Math.max(alto, Math.max(26, getPreferredSize().height));
                        setText(propio);
                        setSize(ancho, Short.MAX_VALUE);
                    }
                    if (t.getRowHeight(f) != otro) t.setRowHeight(f, otro);
                }
            }
            return this;
        }
    }
}
