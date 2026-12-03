package com.mycompany.proyecto.java.logica;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.poi.hwpf.HWPFDocument;
import org.apache.poi.hwpf.usermodel.Paragraph;
import org.apache.poi.hwpf.usermodel.Range;
import org.apache.poi.hwpf.usermodel.Table;
import org.apache.poi.hwpf.usermodel.TableCell;
import org.apache.poi.hwpf.usermodel.TableRow;
import org.apache.poi.xwpf.usermodel.IBodyElement;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFTable;
import org.apache.poi.xwpf.usermodel.XWPFTableCell;
import org.apache.poi.xwpf.usermodel.XWPFTableRow;

/**
 * Lee documentos Word (.docx, .doc) y PDF como una lista ordenada de bloques: párrafos y tablas.
 */
public final class LectorDocumento {

    private LectorDocumento() {
    }

    /** Un bloque del documento: un párrafo de texto o una tabla. */
    public sealed interface Bloque permits Parrafo, Tabla {
    }

    public record Parrafo(String texto) implements Bloque {
    }

    public record Tabla(List<List<String>> filas) implements Bloque {
        public int columnas() {
            int max = 0;
            for (List<String> f : filas) max = Math.max(max, f.size());
            return max;
        }
    }

    public static List<Bloque> leer(File archivo) throws Exception {
        String n = archivo.getName().toLowerCase(Locale.ROOT);
        if (n.endsWith(".docx")) return leerDocx(archivo);
        if (n.endsWith(".doc")) return leerDoc(archivo);
        if (n.endsWith(".pdf")) return leerPdf(archivo);
        throw new IllegalArgumentException("Formato no compatible: " + archivo.getName());
    }

    private static List<Bloque> leerDocx(File archivo) throws Exception {
        List<Bloque> bloques = new ArrayList<>();
        try (InputStream in = new FileInputStream(archivo); XWPFDocument doc = new XWPFDocument(in)) {
            for (IBodyElement el : doc.getBodyElements()) {
                if (el instanceof XWPFParagraph p) {
                    agregarParrafo(bloques, p.getText());
                } else if (el instanceof XWPFTable t) {
                    List<List<String>> filas = new ArrayList<>();
                    for (XWPFTableRow r : t.getRows()) {
                        List<String> fila = new ArrayList<>();
                        for (XWPFTableCell c : r.getTableCells()) fila.add(limpiar(c.getText()));
                        filas.add(fila);
                    }
                    agregarTabla(bloques, filas);
                }
            }
        }
        return bloques;
    }

    private static List<Bloque> leerDoc(File archivo) throws Exception {
        List<Bloque> bloques = new ArrayList<>();
        try (InputStream in = new FileInputStream(archivo); HWPFDocument doc = new HWPFDocument(in)) {
            Range rango = doc.getRange();
            int i = 0;
            while (i < rango.numParagraphs()) {
                Paragraph p = rango.getParagraph(i);
                if (p.isInTable()) {
                    Table t = rango.getTable(p);
                    List<List<String>> filas = new ArrayList<>();
                    for (int r = 0; r < t.numRows(); r++) {
                        TableRow tr = t.getRow(r);
                        List<String> fila = new ArrayList<>();
                        for (int c = 0; c < tr.numCells(); c++) {
                            TableCell celda = tr.getCell(c);
                            fila.add(limpiar(celda.text()));
                        }
                        filas.add(fila);
                    }
                    agregarTabla(bloques, filas);
                    int salto = Math.max(1, t.numParagraphs());
                    i += salto;
                } else {
                    agregarParrafo(bloques, p.text());
                    i++;
                }
            }
        }
        return bloques;
    }

    private static List<Bloque> leerPdf(File archivo) throws Exception {
        String texto;
        try (PDDocument doc = Loader.loadPDF(archivo)) {
            PDFTextStripper stripper = new PDFTextStripper();
            stripper.setSortByPosition(true);
            texto = stripper.getText(doc);
        }
        return separarTablasDeTexto(texto.split("\r?\n"));
    }

    /**
     * El PDF no guarda tablas como tales: se considera tabla a 2 o más líneas seguidas con la misma
     * cantidad de columnas (2+) donde predominan los números; la línea anterior se toma como encabezado
     * si tiene esa misma cantidad de columnas.
     */
    static List<Bloque> separarTablasDeTexto(String[] lineas) {
        List<Bloque> bloques = new ArrayList<>();
        StringBuilder parrafo = new StringBuilder();
        int i = 0;
        while (i < lineas.length) {
            String[] celdas = celdasDeLinea(lineas[i]);
            int fin = i;
            if (celdas.length >= 2 && esFilaNumerica(celdas)) {
                while (fin + 1 < lineas.length) {
                    String[] sig = celdasDeLinea(lineas[fin + 1]);
                    if (sig.length == celdas.length && esFilaNumerica(sig)) fin++; else break;
                }
            }
            if (fin > i) {
                List<List<String>> filas = new ArrayList<>();
                int inicio = i;
                // ¿La última línea del párrafo acumulado es el encabezado?
                String ultima = ultimaLinea(parrafo);
                if (ultima != null && celdasDeLinea(ultima).length == celdas.length) {
                    quitarUltimaLinea(parrafo);
                    filas.add(List.of(celdasDeLinea(ultima)));
                }
                cerrarParrafo(bloques, parrafo);
                for (int k = inicio; k <= fin; k++) filas.add(List.of(celdasDeLinea(lineas[k])));
                agregarTabla(bloques, filas);
                i = fin + 1;
                continue;
            }
            String l = lineas[i].trim();
            if (l.isEmpty()) {
                cerrarParrafo(bloques, parrafo);
            } else {
                if (parrafo.length() > 0) parrafo.append('\n');
                parrafo.append(l);
            }
            i++;
        }
        cerrarParrafo(bloques, parrafo);
        return bloques;
    }

    private static String[] celdasDeLinea(String linea) {
        String l = linea.trim();
        if (l.isEmpty()) return new String[0];
        // Columnas separadas por tabulador o 2+ espacios; si no hay, por espacio simple.
        String[] porHueco = l.split("\\t+|\\s{2,}");
        return porHueco.length >= 2 ? porHueco : l.split("\\s+");
    }

    private static boolean esFilaNumerica(String[] celdas) {
        int nums = 0;
        for (String c : celdas) if (LectorExcel.parsearNumero(c) != null) nums++;
        return nums >= 2 && nums * 2 >= celdas.length;
    }

    private static String ultimaLinea(StringBuilder sb) {
        if (sb.length() == 0) return null;
        int k = sb.lastIndexOf("\n");
        return sb.substring(k + 1);
    }

    private static void quitarUltimaLinea(StringBuilder sb) {
        int k = sb.lastIndexOf("\n");
        sb.setLength(Math.max(0, k));
    }

    private static void cerrarParrafo(List<Bloque> bloques, StringBuilder sb) {
        agregarParrafo(bloques, sb.toString());
        sb.setLength(0);
    }

    private static void agregarParrafo(List<Bloque> bloques, String texto) {
        String t = limpiar(texto);
        if (!t.isEmpty()) bloques.add(new Parrafo(t));
    }

    private static void agregarTabla(List<Bloque> bloques, List<List<String>> filas) {
        boolean hayContenido = filas.stream().anyMatch(f -> f.stream().anyMatch(c -> !c.isEmpty()));
        if (hayContenido) bloques.add(new Tabla(filas));
    }

    private static String limpiar(String s) {
        if (s == null) return "";
        // \u0007 marca fin de celda en .doc; \r y caracteres de control de Word se normalizan.
        return s.replace('\u0007', ' ').replace('\r', '\n').replaceAll("[\\x00-\\x08\\x0B\\x0C\\x0E-\\x1F]", "")
                .replaceAll("[ \\t\\u00A0]+", " ").replaceAll(" *\n *", "\n").trim();
    }
}
