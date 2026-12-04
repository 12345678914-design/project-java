package com.mycompany.proyecto.java.logica;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import javax.swing.table.DefaultTableModel;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.FormulaEvaluator;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.apache.poi.ss.util.CellReference;

/**
 * Lector simplificado de archivos Excel (.xlsx, .xls) y CSV usando Apache POI.
 */
public final class LectorExcel {

    private LectorExcel() {
    }

    public record ColumnaDetectada(int indice, String etiqueta, int filaInicioDatos) {
        @Override
        public String toString() {
            return etiqueta;
        }
    }

    public static List<String> listarHojas(File archivo) throws Exception {
        if (esCsv(archivo)) {
            return List.of("CSV");
        }
        try (Workbook wb = WorkbookFactory.create(archivo, null, true)) {
            List<String> hojas = new ArrayList<>();
            for (int i = 0; i < wb.getNumberOfSheets(); i++) {
                hojas.add(wb.getSheetName(i));
            }
            return hojas;
        }
    }

    public static List<List<String>> leerHoja(File archivo, String nombreHoja) throws Exception {
        if (esCsv(archivo)) {
            return leerCsv(archivo);
        }
        try (Workbook wb = WorkbookFactory.create(archivo, null, true)) {
            Sheet sheet = wb.getSheet(nombreHoja);
            if (sheet == null) {
                throw new IllegalArgumentException("No existe la hoja: " + nombreHoja);
            }
            FormulaEvaluator eval = wb.getCreationHelper().createFormulaEvaluator();
            DataFormatter fmt = new DataFormatter();
            List<List<String>> filas = new ArrayList<>();
            int maxCols = 0;
            int lastRow = sheet.getLastRowNum();

            for (int r = 0; r <= lastRow; r++) {
                Row row = sheet.getRow(r);
                List<String> fila = new ArrayList<>();
                if (row != null) {
                    int lastCol = Math.max(0, row.getLastCellNum());
                    for (int c = 0; c < lastCol; c++) {
                        Cell cell = row.getCell(c);
                        fila.add(formatearCelda(cell, eval, fmt));
                    }
                    if (lastCol > maxCols) {
                        maxCols = lastCol;
                    }
                }
                filas.add(fila);
            }
            for (List<String> f : filas) {
                while (f.size() < maxCols) {
                    f.add("");
                }
            }
            return filas;
        }
    }

    /**
     * Detecta columnas con nombres legibles ("Col B — Encabezado") y la primera fila con datos.
     */
    public static List<ColumnaDetectada> detectarColumnas(List<List<String>> filas) {
        int maxCols = 0;
        for (List<String> f : filas) {
            if (f.size() > maxCols) maxCols = f.size();
        }
        List<ColumnaDetectada> lista = new ArrayList<>();
        for (int c = 0; c < maxCols; c++) {
            String letra = CellReference.convertNumToColString(c);
            String encabezado = "";
            int primeraFilaTexto = -1;
            int primeraFilaNum = -1;

            for (int r = 0; r < filas.size(); r++) {
                String val = c < filas.get(r).size() ? filas.get(r).get(c).trim() : "";
                if (val.isEmpty()) continue;
                if (primeraFilaTexto == -1) {
                    primeraFilaTexto = r;
                    encabezado = val;
                }
                if (parsearNumero(val) != null && primeraFilaNum == -1) {
                    primeraFilaNum = r;
                    break;
                }
            }

            if (primeraFilaTexto == -1) continue;
            int filaInicio = (primeraFilaNum != -1) ? primeraFilaNum : primeraFilaTexto;
            String tituloCorto = encabezado.length() > 36 ? encabezado.substring(0, 33) + "..." : encabezado;
            String etiqueta = (primeraFilaNum == primeraFilaTexto)
                    ? "Col " + letra + " (datos desde fila " + (filaInicio + 1) + ")"
                    : "Col " + letra + " — " + tituloCorto;
            lista.add(new ColumnaDetectada(c, etiqueta, filaInicio));
        }
        return lista;
    }

    public static double[] extraerColumnaNumerica(List<List<String>> filas, int colIndex, int filaInicio) {
        List<Double> nums = new ArrayList<>();
        for (int r = Math.max(0, filaInicio); r < filas.size(); r++) {
            List<String> fila = filas.get(r);
            if (colIndex >= 0 && colIndex < fila.size()) {
                Double val = parsearNumero(fila.get(colIndex));
                if (val != null) nums.add(val);
            }
        }
        return aPrimitivo(nums);
    }

    public static String[] extraerColumnaTexto(List<List<String>> filas, int colIndex, int filaInicio) {
        List<String> textos = new ArrayList<>();
        for (int r = Math.max(0, filaInicio); r < filas.size(); r++) {
            List<String> fila = filas.get(r);
            if (colIndex >= 0 && colIndex < fila.size()) {
                String val = fila.get(colIndex);
                if (val != null && !val.trim().isEmpty()) {
                    textos.add(val.trim());
                }
            }
        }
        return textos.toArray(new String[0]);
    }

    public static double[][] extraerParesNumericos(List<List<String>> filas, int colX, int colY, int filaInicio) {
        List<Double> xs = new ArrayList<>();
        List<Double> ys = new ArrayList<>();
        for (int r = Math.max(0, filaInicio); r < filas.size(); r++) {
            List<String> fila = filas.get(r);
            if (colX >= 0 && colX < fila.size() && colY >= 0 && colY < fila.size()) {
                Double x = parsearNumero(fila.get(colX));
                Double y = parsearNumero(fila.get(colY));
                if (x != null && y != null) {
                    xs.add(x);
                    ys.add(y);
                }
            }
        }
        return new double[][]{aPrimitivo(xs), aPrimitivo(ys)};
    }

    public static DefaultTableModel generarPreviewTabla(List<List<String>> filas) {
        int cols = 0;
        for (List<String> f : filas) {
            if (f.size() > cols) cols = f.size();
        }
        String[] headers = new String[cols + 1];
        headers[0] = "Fila";
        for (int c = 0; c < cols; c++) {
            headers[c + 1] = "Col " + CellReference.convertNumToColString(c);
        }
        DefaultTableModel modelo = crearModeloNoEditable(headers);
        int limit = Math.min(filas.size(), 150);
        for (int r = 0; r < limit; r++) {
            Object[] rowData = new Object[cols + 1];
            rowData[0] = r + 1;
            List<String> f = filas.get(r);
            for (int c = 0; c < cols; c++) {
                rowData[c + 1] = c < f.size() ? f.get(c) : "";
            }
            modelo.addRow(rowData);
        }
        return modelo;
    }

    /**
     * Parsea números aceptando punto, coma decimal simple y porcentajes (ej. "98%" -> 0.98).
     */
    public static Double parsearNumero(String texto) {
        if (texto == null) return null;
        String limpio = texto.trim();
        if (limpio.isEmpty()) return null;

        boolean esPorcentaje = limpio.endsWith("%");
        if (esPorcentaje) {
            limpio = limpio.substring(0, limpio.length() - 1).trim();
        }
        Double base = parsearBase(limpio);
        if (base == null) return null;
        return esPorcentaje ? base / 100.0 : base;
    }

    /**
     * Parsea probabilidades: acepta "0.95", "95%" o "95" (si está en (1, 100] lo interpreta como porcentaje).
     */
    public static double parsearNumeroRequerido(String texto, String campo) {
        Double val = parsearNumero(texto);
        if (val == null) {
            throw new IllegalArgumentException("Ingresa un número válido en: " + campo);
        }
        return val;
    }

    public static double parsearProbabilidad(String texto) {
        if (texto == null || texto.trim().isEmpty()) {
            throw new IllegalArgumentException("Ingresa un valor de probabilidad válido.");
        }
        String t = texto.trim();
        boolean tienePct = t.endsWith("%");
        Double val = parsearNumero(t);
        if (val == null) {
            throw new IllegalArgumentException("Probabilidad inválida: " + texto);
        }
        if (!tienePct && val > 1.0 && val <= 100.0) {
            val = val / 100.0;
        }
        return val;
    }

    public static double[] parsearArregloManual(String texto) {
        if (texto == null || texto.trim().isEmpty()) return new double[0];
        String[] tokens = texto.trim().split("[,;\\t\\s\\n]+");
        List<Double> lista = new ArrayList<>();
        for (String t : tokens) {
            Double num = parsearNumero(t);
            if (num != null) lista.add(num);
        }
        return aPrimitivo(lista);
    }

    public static DefaultTableModel crearModeloNoEditable(String[] columnas) {
        return new DefaultTableModel(new Object[0][0], columnas) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private static String formatearCelda(Cell cell, FormulaEvaluator eval, DataFormatter fmt) {
        if (cell == null) return "";
        try {
            CellType tipo = cell.getCellType();
            if (tipo == CellType.FORMULA) {
                var cv = eval.evaluate(cell);
                if (cv == null) return "";
                if (cv.getCellType() == CellType.NUMERIC) {
                    return String.valueOf(cv.getNumberValue());
                }
                if (cv.getCellType() == CellType.BOOLEAN) {
                    return String.valueOf(cv.getBooleanValue());
                }
                return cv.getStringValue() == null ? "" : cv.getStringValue().trim();
            }
            if (tipo == CellType.NUMERIC) {
                double num = cell.getNumericCellValue();
                return (Math.rint(num) == num) ? String.valueOf((long) num) : String.valueOf(num);
            }
            return fmt.formatCellValue(cell).trim();
        } catch (Exception ex) {
            return valorGuardado(cell, fmt);
        }
    }

    /** Si POI no puede evaluar la fórmula (función no soportada), usa el resultado que guardó Excel. */
    private static String valorGuardado(Cell cell, DataFormatter fmt) {
        try {
            if (cell.getCellType() == CellType.FORMULA) {
                switch (cell.getCachedFormulaResultType()) {
                    case NUMERIC -> {
                        double num = cell.getNumericCellValue();
                        return (Math.rint(num) == num) ? String.valueOf((long) num) : String.valueOf(num);
                    }
                    case STRING -> {
                        return cell.getStringCellValue().trim();
                    }
                    case BOOLEAN -> {
                        return String.valueOf(cell.getBooleanCellValue());
                    }
                    default -> {
                        return "";
                    }
                }
            }
        } catch (Exception ignorado) {
            // cae al formato de texto
        }
        return fmt.formatCellValue(cell).trim();
    }

    private static Double parsearBase(String limpio) {
        try {
            double v = Double.parseDouble(limpio);
            return Double.isFinite(v) ? v : null;
        } catch (NumberFormatException ignored) {
            if (limpio.matches("[+-]?\\d+,\\d+")) {
                try {
                    double v = Double.parseDouble(limpio.replace(',', '.'));
                    return Double.isFinite(v) ? v : null;
                } catch (NumberFormatException ignored2) {
                    return null;
                }
            }
            return null;
        }
    }

    private static boolean esCsv(File f) {
        return f.getName().toLowerCase().endsWith(".csv");
    }

    private static List<List<String>> leerCsv(File file) throws Exception {
        List<String> lines = Files.readAllLines(file.toPath(), StandardCharsets.UTF_8);
        List<List<String>> filas = new ArrayList<>();
        int maxCols = 0;
        for (String line : lines) {
            String sep = line.contains(";") ? ";" : (line.contains("\t") ? "\t" : ",");
            String[] parts = line.split(sep, -1);
            List<String> f = new ArrayList<>();
            for (String p : parts) f.add(p.trim());
            maxCols = Math.max(maxCols, f.size());
            filas.add(f);
        }
        for (List<String> f : filas) {
            while (f.size() < maxCols) f.add("");
        }
        return filas;
    }

    private static double[] aPrimitivo(List<Double> lista) {
        double[] res = new double[lista.size()];
        for (int i = 0; i < lista.size(); i++) res[i] = lista.get(i);
        return res;
    }
}
