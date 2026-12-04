package com.mycompany.proyecto.java.vistas;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.imageio.ImageIO;
import javax.swing.JComponent;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.TableModel;
import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.VerticalAlignment;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFCell;
import org.apache.poi.xssf.usermodel.XSSFCellStyle;
import org.apache.poi.xssf.usermodel.XSSFClientAnchor;
import org.apache.poi.xssf.usermodel.XSSFColor;
import org.apache.poi.xssf.usermodel.XSSFDrawing;
import org.apache.poi.xssf.usermodel.XSSFFont;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.jfree.chart.ChartPanel;

/**
 * Exporta el resultado de una herramienta a Excel, ordenado en cuadros (como el formato de
 * referencia: encabezado gris #EDEDED, valor centrado) con bordes, sangría interna y espacios
 * distintos entre cuadros. Al final, una caja por cada interpretación escrita por el usuario.
 */
final class ExportadorExcel {

    /** Lo último que se calculó en un PanelFormula. */
    record Calculado(List<TablaResultado.Fila> filas, List<Herramienta.Pestana> pestanas,
            List<String[]> datos, Map<String, Object> valores) {
    }

    // Columnas: A es margen izquierdo; el contenido empieza en B.
    private static final int COL0 = 1;
    private static final int ANCHO_MARGEN = 3;
    private static final int[] ANCHOS = {34, 26, 46};
    private static final int ANCHO_EXTRA = 16;

    // Espacios (alto en puntos de la fila vacía) según lo que viene después.
    private static final float ESPACIO_TRAS_TITULO = 14f;
    private static final float ESPACIO_ENTRE_CUADROS = 20f;
    private static final float ESPACIO_ANTES_INTERPRETACION = 30f;

    private final XSSFWorkbook wb = new XSSFWorkbook();
    private final XSSFSheet hoja;
    private final Map<String, XSSFCellStyle> estilos = new HashMap<>();
    private int fila = 0;
    private int maxCol = COL0 + 2;

    private ExportadorExcel(String nombreHoja) {
        hoja = wb.createSheet(nombreHoja);
        hoja.setDisplayGridlines(false);
        hoja.setFitToPage(true);
        hoja.getPrintSetup().setFitWidth((short) 1);
        hoja.getPrintSetup().setFitHeight((short) 0);
    }

    static void exportar(File destino, Herramienta h, String documento, Calculado c, List<String> interpretaciones) throws Exception {
        ExportadorExcel x = new ExportadorExcel(nombreHoja(h.nombre));
        x.escribir(h, documento, c, interpretaciones);
        try (FileOutputStream out = new FileOutputStream(destino)) {
            x.wb.write(out);
        }
        x.wb.close();
    }

    static String nombreHoja(String s) {
        String n = s.replaceAll("[\\\\/?*\\[\\]:]", " ").trim();
        return n.length() > 31 ? n.substring(0, 31) : n;
    }

    private void escribir(Herramienta h, String documento, Calculado c, List<String> interpretaciones) {
        // ---- Encabezado
        espacio(8f);
        XSSFRow r = nuevaFila(24f);
        celda(r, COL0, "XProcess  ·  " + h.nombre.toUpperCase(), "titulo");
        r = nuevaFila(16f);
        celda(r, COL0, h.unidad + "   ·   Documento: " + (documento == null ? "—" : documento) + "   ·   "
                + LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")), "subtitulo");
        espacio(ESPACIO_TRAS_TITULO);

        // ---- Datos utilizados
        tituloCuadro("Datos utilizados");
        encabezado(List.of("Dato", "Valor", "Origen"), false);
        for (String[] d : c.datos()) {
            Object v = c.valores().get(d[0]);
            filaDatos(d[1], v, d[2]);
        }
        espacio(ESPACIO_ENTRE_CUADROS);

        // ---- Series de datos (columnas usadas)
        List<String> titulos = new ArrayList<>();
        List<List<String>> series = new ArrayList<>();
        for (String[] d : c.datos()) {
            Object v = c.valores().get(d[0]);
            if (v instanceof double[] arr) {
                titulos.add(d[1]);
                List<String> l = new ArrayList<>();
                for (double x : arr) l.add(numeroTexto(x));
                series.add(l);
            } else if (v instanceof String[] arr) {
                titulos.add(d[1]);
                series.add(List.of(arr));
            } else if (v instanceof double[][] m) {
                for (int j = 0; j < m.length; j++) {
                    titulos.add(d[1] + " · " + (j + 1));
                    List<String> l = new ArrayList<>();
                    for (double x : m[j]) l.add(numeroTexto(x));
                    series.add(l);
                }
            }
        }
        if (!series.isEmpty()) {
            tituloCuadro("Series de datos");
            List<String> cab = new ArrayList<>();
            cab.add("#");
            cab.addAll(titulos);
            encabezado(cab, true);
            int largo = series.stream().mapToInt(List::size).max().orElse(0);
            for (int i = 0; i < largo; i++) {
                List<String> f = new ArrayList<>();
                f.add(String.valueOf(i + 1));
                for (List<String> s : series) f.add(i < s.size() ? s.get(i) : "");
                filaTabla(f);
            }
            espacio(ESPACIO_ENTRE_CUADROS);
        }

        // ---- Resultados
        tituloCuadro("Resultados");
        encabezado(List.of("Concepto", "Valor"), false);
        for (TablaResultado.Fila f : c.filas()) {
            if (f.concepto().equals("Datos usados") && f.seccion()) break; // ya están en «Datos utilizados»
            if (f.seccion()) seccion(f.concepto());
            else filaConceptoValor(f.concepto(), f.valor());
        }
        espacio(ESPACIO_ENTRE_CUADROS);

        // ---- Tablas y gráficos de las demás pestañas
        for (Herramienta.Pestana p : c.pestanas()) {
            TableModel m = tablaDe(p.contenido());
            if (m != null) {
                tituloCuadro(p.titulo());
                List<String> cab = new ArrayList<>();
                for (int j = 0; j < m.getColumnCount(); j++) cab.add(m.getColumnName(j));
                encabezado(cab, true);
                for (int i = 0; i < m.getRowCount(); i++) {
                    List<String> f = new ArrayList<>();
                    for (int j = 0; j < m.getColumnCount(); j++) f.add(m.getValueAt(i, j) == null ? "" : m.getValueAt(i, j).toString());
                    filaTabla(f);
                }
                espacio(ESPACIO_ENTRE_CUADROS);
            } else if (p.contenido() instanceof ChartPanel cp && cp.getChart() != null) {
                tituloCuadro("Gráfico: " + p.titulo());
                imagen(cp.getChart().createBufferedImage(760, 420));
                espacio(ESPACIO_ENTRE_CUADROS);
            }
        }

        // ---- Fórmulas
        FormulasHerramientas.Ficha ficha = FormulasHerramientas.de(h.nombre);
        if (ficha != null) {
            tituloCuadro("Fórmulas utilizadas");
            encabezado(List.of("Qué calcula", "Fórmula"), false);
            for (FormulasHerramientas.Formula f : ficha.formulas()) filaConceptoValor(f.nombre(), f.expresion(), "formula");
            if (ficha.nota() != null) filaConceptoValor("Nota", ficha.nota());
        }

        // ---- Interpretaciones
        int k = 1;
        boolean primera = true;
        for (String texto : interpretaciones) {
            if (texto == null || texto.isBlank()) continue;
            espacio(primera ? ESPACIO_ANTES_INTERPRETACION : ESPACIO_ENTRE_CUADROS);
            primera = false;
            interpretacion(interpretaciones.stream().filter(t -> t != null && !t.isBlank()).count() > 1 ? "Interpretación " + k++ : "Interpretación", texto.strip());
        }

        // ---- Anchos de columna
        hoja.setColumnWidth(0, ANCHO_MARGEN * 256);
        for (int j = 0; j < ANCHOS.length; j++) hoja.setColumnWidth(COL0 + j, ANCHOS[j] * 256);
        for (int j = COL0 + ANCHOS.length; j <= maxCol; j++) hoja.setColumnWidth(j, ANCHO_EXTRA * 256);
        hoja.setColumnWidth(maxCol + 1, ANCHO_MARGEN * 256);
    }

    // ------------------------------------------------------------------ bloques

    private void tituloCuadro(String texto) {
        XSSFRow r = nuevaFila(20f);
        celda(r, COL0, texto, "tituloCuadro");
    }

    /** Fila de encabezado gris. Con {@code tabla} cada columna ocupa una celda; si no, 2 columnas → Concepto | Valor (C:D) y 3 → B, C, D. */
    private void encabezado(List<String> cab, boolean tabla) {
        XSSFRow r = nuevaFila(22f);
        if (tabla || cab.size() == 3) {
            for (int j = 0; j < cab.size(); j++) celda(r, COL0 + j, cab.get(j), j == 0 ? "encabezado" : "encabezadoCentro");
            maxCol = Math.max(maxCol, COL0 + cab.size() - 1);
        } else {
            celda(r, COL0, cab.get(0), "encabezado");
            celda(r, COL0 + 1, cab.get(1), "encabezadoCentro");
            celda(r, COL0 + 2, "", "encabezado");
            combinar(r.getRowNum(), COL0 + 1, COL0 + 2);
        }
    }

    private void seccion(String texto) {
        XSSFRow r = nuevaFila(20f);
        celda(r, COL0, texto, "seccion");
        celda(r, COL0 + 1, "", "seccion");
        celda(r, COL0 + 2, "", "seccion");
        combinar(r.getRowNum(), COL0, COL0 + 2);
    }

    private void filaConceptoValor(String concepto, String valor) {
        filaConceptoValor(concepto, valor, null);
    }

    private void filaConceptoValor(String concepto, String valor, String estiloValor) {
        XSSFRow r = nuevaFila(alto(List.of(concepto, valor), new int[]{ANCHOS[0], ANCHOS[1] + ANCHOS[2]}));
        celda(r, COL0, concepto, "celda");
        if (estiloValor != null) celda(r, COL0 + 1, valor, estiloValor);
        else valor(r, COL0 + 1, valor);
        celda(r, COL0 + 2, "", "celda");
        combinar(r.getRowNum(), COL0 + 1, COL0 + 2);
    }

    private void filaDatos(String dato, Object v, String origen) {
        String texto = switch (v) {
            case null -> "";
            case Boolean b -> b ? "Sí" : "No";
            case double[] a -> a.length + (a.length == 1 ? " dato" : " datos");
            case String[] a -> a.length + (a.length == 1 ? " valor" : " valores");
            case double[][] m -> m.length + " columnas";
            case Double d -> numeroTexto(d);
            default -> v.toString();
        };
        XSSFRow r = nuevaFila(alto(List.of(dato, texto, origen), ANCHOS));
        celda(r, COL0, dato, "celda");
        valor(r, COL0 + 1, texto);
        celda(r, COL0 + 2, origen, "celda");
    }

    private void filaTabla(List<String> f) {
        int[] anchos = new int[f.size()];
        for (int j = 0; j < f.size(); j++) anchos[j] = j < ANCHOS.length ? ANCHOS[j] : ANCHO_EXTRA;
        XSSFRow r = nuevaFila(alto(f, anchos));
        for (int j = 0; j < f.size(); j++) {
            if (j == 0 && !f.get(0).strip().matches("-?\\d+(\\.\\d+)?")) celda(r, COL0, f.get(0), "celda");
            else valor(r, COL0 + j, f.get(j));
        }
        maxCol = Math.max(maxCol, COL0 + f.size() - 1);
    }

    private void interpretacion(String titulo, String texto) {
        XSSFRow r = nuevaFila(22f);
        celda(r, COL0, titulo, "encabezado");
        celda(r, COL0 + 1, "", "encabezado");
        celda(r, COL0 + 2, "", "encabezado");
        combinar(r.getRowNum(), COL0, COL0 + 2);
        r = nuevaFila(alto(List.of(texto), new int[]{ANCHOS[0] + ANCHOS[1] + ANCHOS[2]}) + 10f);
        celda(r, COL0, texto, "interpretacion");
        celda(r, COL0 + 1, "", "interpretacion");
        celda(r, COL0 + 2, "", "interpretacion");
        combinar(r.getRowNum(), COL0, COL0 + 2);
    }

    private void imagen(BufferedImage img) {
        try {
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            ImageIO.write(img, "png", bytes);
            int idx = wb.addPicture(bytes.toByteArray(), XSSFWorkbook.PICTURE_TYPE_PNG);
            int filas = 16;
            int inicio = fila;
            for (int i = 0; i < filas; i++) nuevaFila(20f);
            XSSFDrawing dib = hoja.createDrawingPatriarch();
            XSSFClientAnchor anc = wb.getCreationHelper().createClientAnchor();
            anc.setCol1(COL0);
            anc.setRow1(inicio);
            anc.setCol2(COL0 + 3);
            anc.setRow2(inicio + filas);
            dib.createPicture(anc, idx);
        } catch (Exception ex) {
            filaConceptoValor("Gráfico", "No se pudo exportar el gráfico: " + ex.getMessage());
        }
    }

    // ------------------------------------------------------------------ celdas

    private XSSFRow nuevaFila(float alto) {
        XSSFRow r = hoja.createRow(fila++);
        r.setHeightInPoints(alto);
        return r;
    }

    private void espacio(float alto) {
        nuevaFila(alto);
    }

    /** Combina celdas de una fila; el borde gris lo pone el estilo de cada celda combinada. */
    private void combinar(int r, int c1, int c2) {
        hoja.addMergedRegion(new CellRangeAddress(r, r, c1, c2));
    }

    private void celda(XSSFRow r, int col, String texto, String estilo) {
        XSSFCell c = r.createCell(col);
        c.setCellValue(texto == null ? "" : texto);
        c.setCellStyle(estilo(estilo, null));
    }

    /** Escribe un valor: número (con los mismos decimales), porcentaje o texto. */
    private void valor(XSSFRow r, int col, String texto) {
        XSSFCell c = r.createCell(col);
        String t = texto == null ? "" : texto.strip();
        if (t.matches("-?\\d+(\\.\\d+)?")) {
            c.setCellValue(Double.parseDouble(t));
            c.setCellStyle(estilo("numero", formato(t, false)));
        } else if (t.matches("-?\\d+(\\.\\d+)?\\s?%")) {
            String n = t.replace("%", "").strip();
            c.setCellValue(Double.parseDouble(n) / 100.0);
            c.setCellStyle(estilo("numero", formato(n, true)));
        } else {
            c.setCellValue(t);
            c.setCellStyle(estilo("celdaCentro", null));
        }
    }

    private static String formato(String numero, boolean porcentaje) {
        int i = numero.indexOf('.');
        int dec = i < 0 ? 0 : numero.length() - i - 1;
        String base = dec == 0 ? "0" : "0." + "0".repeat(Math.min(dec, 10));
        return porcentaje ? base + "%" : base;
    }

    private static String numeroTexto(double v) {
        if (Math.rint(v) == v && Math.abs(v) < 1e15) return String.valueOf((long) v);
        return new java.math.BigDecimal(v).setScale(10, java.math.RoundingMode.HALF_UP).stripTrailingZeros().toPlainString();
    }

    /** Alto de fila según el texto más largo, estimando caracteres por línea con el ancho de cada columna. */
    private static float alto(List<String> textos, int[] anchosCaracteres) {
        int lineas = 1;
        for (int j = 0; j < textos.size(); j++) {
            String t = textos.get(j) == null ? "" : textos.get(j);
            int ancho = Math.max(8, (j < anchosCaracteres.length ? anchosCaracteres[j] : ANCHO_EXTRA) - 3);
            int l = 0;
            for (String parte : t.split("\n")) l += Math.max(1, (int) Math.ceil(parte.length() / (double) ancho));
            lineas = Math.max(lineas, l);
        }
        return Math.max(20f, lineas * 15f + 6f);
    }

    private XSSFCellStyle estilo(String nombre, String formato) {
        String clave = nombre + "|" + formato;
        XSSFCellStyle st = estilos.get(clave);
        if (st != null) return st;
        st = wb.createCellStyle();
        XSSFFont f = wb.createFont();
        f.setFontName("Arial");
        f.setFontHeightInPoints((short) 11);
        st.setVerticalAlignment(VerticalAlignment.CENTER);
        boolean borde = true;
        switch (nombre) {
            case "titulo" -> {
                f.setFontHeightInPoints((short) 15);
                f.setBold(true);
                f.setColor(new XSSFColor(new byte[]{0x1F, 0x38, 0x64}, null));
                borde = false;
            }
            case "subtitulo" -> {
                f.setFontHeightInPoints((short) 10);
                f.setItalic(true);
                f.setColor(new XSSFColor(new byte[]{0x59, 0x59, 0x59}, null));
                borde = false;
            }
            case "tituloCuadro" -> {
                f.setBold(true);
                f.setFontHeightInPoints((short) 12);
                f.setColor(new XSSFColor(new byte[]{0x2F, 0x54, (byte) 0x96}, null));
                st.setVerticalAlignment(VerticalAlignment.BOTTOM);
                borde = false;
            }
            case "encabezado", "encabezadoCentro" -> {
                f.setBold(true);
                relleno(st, 0xED, 0xED, 0xED);
                if (nombre.equals("encabezadoCentro")) st.setAlignment(HorizontalAlignment.CENTER);
                st.setIndention((short) 1);
            }
            case "seccion" -> {
                f.setBold(true);
                f.setColor(new XSSFColor(new byte[]{0x2F, 0x54, (byte) 0x96}, null));
                relleno(st, 0xF3, 0xF6, 0xFB);
                st.setIndention((short) 1);
            }
            case "numero", "celdaCentro" -> {
                st.setAlignment(HorizontalAlignment.CENTER);
                st.setWrapText(true);
            }
            case "formula" -> {
                f.setFontName("Consolas");
                st.setWrapText(true);
                st.setIndention((short) 1);
            }
            case "interpretacion" -> {
                st.setWrapText(true);
                st.setVerticalAlignment(VerticalAlignment.TOP);
                st.setIndention((short) 1);
            }
            default -> {
                st.setWrapText(true);
                st.setIndention((short) 1);
            }
        }
        st.setFont(f);
        if (formato != null) st.setDataFormat(wb.createDataFormat().getFormat(formato));
        if (borde) {
            st.setBorderTop(BorderStyle.THIN);
            st.setBorderBottom(BorderStyle.THIN);
            st.setBorderLeft(BorderStyle.THIN);
            st.setBorderRight(BorderStyle.THIN);
            XSSFColor gris = new XSSFColor(new byte[]{(byte) 0xBF, (byte) 0xBF, (byte) 0xBF}, null);
            st.setTopBorderColor(gris);
            st.setBottomBorderColor(gris);
            st.setLeftBorderColor(gris);
            st.setRightBorderColor(gris);
        }
        estilos.put(clave, st);
        return st;
    }

    private static void relleno(XSSFCellStyle st, int r, int g, int b) {
        st.setFillForegroundColor(new XSSFColor(new byte[]{(byte) r, (byte) g, (byte) b}, null));
        st.setFillPattern(FillPatternType.SOLID_FOREGROUND);
    }

    /** Modelo de la tabla si la pestaña es una tabla. */
    static TableModel tablaDe(JComponent c) {
        if (c instanceof JScrollPane sp && sp.getViewport().getView() instanceof JTable t) return t.getModel();
        return null;
    }
}
