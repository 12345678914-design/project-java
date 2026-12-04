package com.mycompany.proyecto.java.logica;

import java.math.BigInteger;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.table.DefaultTableModel;

/**
 * Unidad III (3.1 - 3.3): Análisis Combinatorio (Suma, Multiplicación, Permutaciones y Combinaciones).
 */
public final class Tema4Combinatoria {

    private Tema4Combinatoria() {
    }

    public static BigInteger principioMultiplicacion(int[] alternativas) {
        if (alternativas == null || alternativas.length == 0) {
            throw new IllegalArgumentException("Ingresa al menos una alternativa.");
        }
        BigInteger total = BigInteger.ONE;
        for (int a : alternativas) {
            if (a < 0) throw new IllegalArgumentException("Las alternativas no pueden ser negativas.");
            total = total.multiply(BigInteger.valueOf(a));
        }
        return total;
    }

    public static BigInteger principioSuma(int[] alternativas) {
        if (alternativas == null || alternativas.length == 0) {
            throw new IllegalArgumentException("Ingresa al menos una alternativa.");
        }
        BigInteger total = BigInteger.ZERO;
        for (int a : alternativas) {
            if (a < 0) throw new IllegalArgumentException("Las alternativas no pueden ser negativas.");
            total = total.add(BigInteger.valueOf(a));
        }
        return total;
    }

    /**
     * Principio de multiplicación CON repetición: r cifras (posiciones) y en cada una se puede
     * usar cualquiera de los n elementos → n · n · … · n = n^r.
     */
    public static BigInteger principioMultiplicacionConRepeticion(int n, int r) {
        validarCifras(n, r);
        return BigInteger.valueOf(n).pow(r);
    }

    /**
     * Principio de multiplicación SIN repetición: r cifras con n elementos sin repetir
     * → n · (n − 1) · … · (n − r + 1) = n! / (n − r)!.
     */
    public static BigInteger principioMultiplicacionSinRepeticion(int n, int r) {
        validarCifras(n, r);
        if (r > n) {
            throw new IllegalArgumentException("Sin repetición no se pueden ordenar " + r + " cifras con solo " + n + " elementos (r debe ser ≤ n).");
        }
        return permutaciones(n, r);
    }

    private static void validarCifras(int n, int r) {
        if (n < 1) throw new IllegalArgumentException("Los elementos disponibles (n) deben ser ≥ 1.");
        if (r < 1) throw new IllegalArgumentException("El número de cifras a ordenar (r) debe ser ≥ 1.");
    }

    public static BigInteger factorial(int n) {
        if (n < 0) throw new IllegalArgumentException("n debe ser >= 0.");
        BigInteger res = BigInteger.ONE;
        for (int i = 2; i <= n; i++) {
            res = res.multiply(BigInteger.valueOf(i));
        }
        return res;
    }

    public static BigInteger permutacionesCirculares(int n) {
        if (n < 1) throw new IllegalArgumentException("Para permutación circular se requiere n >= 1.");
        return factorial(n - 1);
    }

    public static BigInteger permutacionesConRepeticion(int n, int[] repeticiones) {
        if (n < 0) throw new IllegalArgumentException("n debe ser >= 0.");
        BigInteger denom = BigInteger.ONE;
        int sumaRep = 0;
        if (repeticiones != null) {
            for (int r : repeticiones) {
                if (r < 0) throw new IllegalArgumentException("Las repeticiones deben ser >= 0.");
                sumaRep += r;
                denom = denom.multiply(factorial(r));
            }
        }
        if (sumaRep > n) {
            throw new IllegalArgumentException("La suma de repeticiones no puede superar n.");
        }
        return factorial(n).divide(denom);
    }

    public static BigInteger permutaciones(int n, int k) {
        if (n < 0 || k < 0 || k > n) {
            throw new IllegalArgumentException("Debe cumplirse 0 <= k <= n.");
        }
        BigInteger res = BigInteger.ONE;
        for (int i = 0; i < k; i++) {
            res = res.multiply(BigInteger.valueOf(n - i));
        }
        return res;
    }

    public static BigInteger combinaciones(int n, int k) {
        if (n < 0 || k < 0 || k > n) {
            throw new IllegalArgumentException("Debe cumplirse 0 <= k <= n.");
        }
        int kEff = Math.min(k, n - k);
        BigInteger num = BigInteger.ONE;
        BigInteger den = BigInteger.ONE;
        for (int i = 1; i <= kEff; i++) {
            num = num.multiply(BigInteger.valueOf(n - kEff + i));
            den = den.multiply(BigInteger.valueOf(i));
        }
        return num.divide(den);
    }

    public static BigInteger permutacionesConRepeticionPalabra(String palabra) {
        if (palabra == null || palabra.trim().isEmpty()) {
            throw new IllegalArgumentException("Ingresa una palabra.");
        }
        String limpia = palabra.trim().toUpperCase();
        Map<Character, Integer> conteo = new LinkedHashMap<>();
        for (char c : limpia.toCharArray()) {
            if (!Character.isWhitespace(c)) {
                conteo.merge(c, 1, Integer::sum);
            }
        }
        int totalLetras = conteo.values().stream().mapToInt(Integer::intValue).sum();
        int[] reps = conteo.values().stream().mapToInt(Integer::intValue).toArray();
        return permutacionesConRepeticion(totalLetras, reps);
    }

    public static BigInteger equiposConMinimos(int[] disponibles, int[] minimos, int tamanoEquipo) {
        if (disponibles == null || minimos == null || disponibles.length != minimos.length) {
            throw new IllegalArgumentException("Los arreglos de grupos y mínimos deben coincidir.");
        }
        int sumaMin = 0;
        for (int i = 0; i < disponibles.length; i++) {
            if (minimos[i] < 0 || minimos[i] > disponibles[i]) {
                throw new IllegalArgumentException("Mínimo inválido en el grupo " + (i + 1));
            }
            sumaMin += minimos[i];
        }
        if (sumaMin > tamanoEquipo) {
            throw new IllegalArgumentException("La suma de mínimos supera el tamaño del equipo.");
        }
        return contarCasosDisjuntos(disponibles, minimos, 0, tamanoEquipo);
    }

    private static BigInteger contarCasosDisjuntos(int[] disp, int[] min, int idx, int restante) {
        if (idx == disp.length - 1) {
            if (restante < min[idx] || restante > disp[idx]) {
                return BigInteger.ZERO;
            }
            return combinaciones(disp[idx], restante);
        }
        int minResto = 0;
        int maxResto = 0;
        for (int j = idx + 1; j < disp.length; j++) {
            minResto += min[j];
            maxResto += disp[j];
        }
        int desde = Math.max(min[idx], restante - maxResto);
        int hasta = Math.min(disp[idx], restante - minResto);
        BigInteger total = BigInteger.ZERO;
        for (int elegidos = desde; elegidos <= hasta; elegidos++) {
            BigInteger actual = combinaciones(disp[idx], elegidos);
            total = total.add(actual.multiply(contarCasosDisjuntos(disp, min, idx + 1, restante - elegidos)));
        }
        return total;
    }

    public static DefaultTableModel generarTablaResumen(
            int[] alternativas, String palabra, int n, int k, int[] grupos, int[] minimos, int tamEquipo) {
        DefaultTableModel modelo = LectorExcel.crearModeloNoEditable(
                new String[]{"Operación", "Fórmula", "Resultado"});

        modelo.addRow(new Object[]{"Principio de multiplicación", "Producto de alternativas", principioMultiplicacion(alternativas)});
        modelo.addRow(new Object[]{"Principio de suma", "Suma de alternativas", principioSuma(alternativas)});
        modelo.addRow(new Object[]{"Permutaciones simples", n + "!", factorial(n)});
        if (n >= 1) {
            modelo.addRow(new Object[]{"Permutaciones circulares", "(" + n + " - 1)!", permutacionesCirculares(n)});
        }
        if (palabra != null && !palabra.trim().isEmpty()) {
            modelo.addRow(new Object[]{"Permutaciones con repetición (" + palabra.trim() + ")", "n! / (r1!·r2!...)", permutacionesConRepeticionPalabra(palabra)});
        }
        if (k <= n) {
            modelo.addRow(new Object[]{"Combinaciones C(n,k)", "C(" + n + "," + k + ")", combinaciones(n, k)});
            modelo.addRow(new Object[]{"Permutaciones P(n,k)", "P(" + n + "," + k + ")", permutaciones(n, k)});
        }
        if (grupos != null && minimos != null && grupos.length == minimos.length && grupos.length > 0) {
            modelo.addRow(new Object[]{"Equipos con mínimos por especialidad", "Suma de casos disjuntos", equiposConMinimos(grupos, minimos, tamEquipo)});
        }
        return modelo;
    }
}
