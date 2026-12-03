package com.mycompany.proyecto.java.logica;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Detecta variables en el texto de un documento: cada número toma como nombre una o dos palabras
 * anteriores (saltando conectores como "de", "la", "es"). Las tablas se conservan como tablas.
 * El resultado es una propuesta: el usuario puede corregirla.
 */
public final class ExtractorVariables {

    private ExtractorVariables() {
    }

    /**
     * Variable detectada. {@code contexto} es el párrafo completo donde aparece y
     * [{@code inicio}, {@code fin}) la posición del número en él (-1 si se agregó a mano).
     */
    public record Variable(String nombre, String valor, String contexto, int inicio, int fin) {
        public Variable(String nombre, String valor) {
            this(nombre, valor, "", -1, -1);
        }

        public boolean tieneContexto() {
            return contexto != null && !contexto.isBlank();
        }
    }

    public record TablaVariable(String nombre, List<List<String>> filas) {
    }

    public record Resultado(List<Variable> variables, List<TablaVariable> tablas) {
    }

    /** Número: entero o decimal con punto o coma, signo opcional y % opcional. No toma dígitos pegados a letras (x1, B2). */
    public static final Pattern NUMERO = Pattern.compile("(?<![\\p{L}\\d.,])[-−]?\\d+(?:[.,]\\d+)*(?:\\s?%)?(?![\\d\\p{L}])");
    private static final Pattern PALABRA = Pattern.compile("[\\p{L}][\\p{L}\\p{M}'’_]*");
    /** Fin de frase: punto/;/?/! seguido de espacio o fin, o salto de línea. */
    private static final Pattern FIN_FRASE = Pattern.compile("[.;!?](?=\\s|$)|\\n");

    private static final Set<String> CONECTORES = Set.of(
            "de", "del", "la", "el", "los", "las", "lo", "un", "una", "unos", "unas", "y", "e", "o", "u", "a", "al",
            "en", "con", "por", "para", "que", "es", "son", "fue", "fueron", "era", "eran", "ser", "sera", "seran",
            "esta", "estan", "estuvo", "hay", "habia", "tiene", "tienen", "tuvo", "se", "su", "sus", "como", "sobre",
            "entre", "igual", "iguales", "aproximadamente", "aprox", "cerca", "solo", "solamente", "unicamente",
            "le", "les", "ha", "han", "sea", "dicho", "dicha", "cual", "cuyo", "cuya", "donde", "cuando",
            "of", "the", "is", "are", "and", "to", "in");

    public static Resultado extraer(List<LectorDocumento.Bloque> bloques) {
        List<Variable> variables = new ArrayList<>();
        List<TablaVariable> tablas = new ArrayList<>();
        Map<String, Integer> usados = new HashMap<>();
        for (LectorDocumento.Bloque b : bloques) {
            if (b instanceof LectorDocumento.Parrafo p) {
                extraerDeTexto(p.texto(), variables, usados);
            } else if (b instanceof LectorDocumento.Tabla t) {
                List<List<String>> copia = new ArrayList<>();
                for (List<String> f : t.filas()) copia.add(new ArrayList<>(f));
                tablas.add(new TablaVariable("Tabla " + (tablas.size() + 1), copia));
            }
        }
        return new Resultado(variables, tablas);
    }

    static void extraerDeTexto(String texto, List<Variable> salida, Map<String, Integer> usados) {
        Matcher m = NUMERO.matcher(texto);
        int finAnterior = 0;
        while (m.find()) {
            int inicioClausula = Math.max(finAnterior, inicioDeFrase(texto, m.start()));
            String antes = texto.substring(inicioClausula, m.start());
            String nombre = nombrar(antes);
            String unico = unico(nombre, usados);
            salida.add(new Variable(unico, m.group().replace('−', '-').replaceAll("\\s+%", "%"), texto, m.start(), m.end()));
            finAnterior = m.end();
        }
    }

    /** Elige 1 o 2 palabras antes del número: un símbolo corto (n, p, x, λ) va solo; si no, se une a la palabra previa si esta no es conector. */
    static String nombrar(String antes) {
        List<String> palabras = new ArrayList<>();
        Matcher w = PALABRA.matcher(antes);
        while (w.find()) palabras.add(w.group());
        int i = palabras.size() - 1;
        while (i >= 0 && esConector(palabras.get(i))) i--;
        if (i < 0) return "valor";
        String ultima = palabras.get(i);
        if (ultima.length() <= 2) return ultima;
        if (i - 1 >= 0 && !esConector(palabras.get(i - 1)) && palabras.get(i - 1).length() > 2) {
            return palabras.get(i - 1) + " " + ultima;
        }
        return ultima;
    }

    private static boolean esConector(String palabra) {
        String sinTilde = Normalizer.normalize(palabra.toLowerCase(Locale.ROOT), Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return CONECTORES.contains(sinTilde);
    }

    private static int inicioDeFrase(String texto, int pos) {
        int inicio = 0;
        Matcher f = FIN_FRASE.matcher(texto);
        while (f.find() && f.end() <= pos) inicio = f.end();
        return inicio;
    }

    private static String unico(String nombre, Map<String, Integer> usados) {
        String clave = nombre.toLowerCase(Locale.ROOT);
        int n = usados.merge(clave, 1, Integer::sum);
        return n == 1 ? nombre : nombre + " " + n;
    }
}
