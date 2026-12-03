package com.mycompany.proyecto.java.vistas;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Fórmulas de cada herramienta escritas según cómo el programa trata cada entrada.
 * Se muestran con el botón «Ver fórmulas» (ver {@link DialogoFormulas}).
 */
final class FormulasHerramientas {

    /** Cómo se usa una entrada: {@code clave} del dato, símbolo en las fórmulas y tratamiento. */
    record Entrada(String clave, String simbolo, String tratamiento) {
    }

    /** Qué se calcula y su expresión. */
    record Formula(String nombre, String expresion) {
    }

    record Ficha(List<Entrada> entradas, List<Formula> formulas, String nota) {
    }

    // Tratamientos comunes de las entradas (coinciden con PanelFormula y LectorExcel).
    private static final String COLUMNA = "Columna de una tabla: se toman sus celdas en orden, sin el encabezado y sin las vacías. "
            + "Cada celda debe ser número (acepta 3,5 o 3.5; «25%» = 0.25).";
    private static final String COLUMNA_TEXTO = "Columna de una tabla: cada celda no vacía es un valor (texto o número), sin el encabezado.";
    private static final String COLUMNA_PROB = "Columna de una tabla: cada celda es una probabilidad (0.25, 25% o 25; un valor entre 1 y 100 se toma como porcentaje).";
    private static final String NUMERO = "Variable elegida de la lista o número escrito (acepta 3,5 o 3.5).";
    private static final String ENTERO = "Variable elegida o número escrito; debe ser entero.";
    private static final String PROB = "Variable o número: 0.25, 25% o 25 (entre 1 y 100 se toma como porcentaje). Debe quedar entre 0 y 1.";
    private static final String ORDEN = "Los datos se ordenan de menor a mayor: x(1) ≤ x(2) ≤ … ≤ x(n).";

    private static final Map<String, Ficha> FICHAS = new LinkedHashMap<>();

    private FormulasHerramientas() {
    }

    static Ficha de(String herramienta) {
        return FICHAS.get(herramienta);
    }

    static Map<String, Ficha> todas() {
        return FICHAS;
    }

    private static void ficha(String herramienta, List<Entrada> entradas, List<Formula> formulas, String nota) {
        FICHAS.put(herramienta, new Ficha(entradas, formulas, nota));
    }

    private static Entrada e(String clave, String simbolo, String tratamiento) {
        return new Entrada(clave, simbolo, tratamiento);
    }

    private static Formula f(String nombre, String expresion) {
        return new Formula(nombre, expresion);
    }

    static {
        // ============================ Unidad I ============================
        ficha("Clasificación de variable",
                List.of(e("valores", "v₁, …, vₙ", COLUMNA_TEXTO),
                        e("ordenable", "orden", "Casilla: indica si las categorías de texto tienen un orden natural.")),
                List.of(f("Valores válidos", "n = cantidad de celdas no vacías"),
                        f("Distintos", "cantidad de valores diferentes entre v₁ … vₙ"),
                        f("Cuantitativa continua", "todos los vᵢ son números y alguno tiene decimales"),
                        f("Cuantitativa discreta", "todos los vᵢ son números enteros"),
                        f("Cualitativa ordinal", "hay texto y «orden» está marcado"),
                        f("Cualitativa nominal", "hay texto y «orden» no está marcado")),
                "La clasificación se decide con reglas, no con una fórmula numérica.");

        ficha("Ficha de estudio",
                List.of(e("poblacion", "Población", "Texto libre (opcional)."),
                        e("marco", "Marco", "Texto libre (opcional)."),
                        e("muestra", "Muestra", "Texto libre (opcional)."),
                        e("uo", "UO", "Texto libre: unidad de observación (opcional)."),
                        e("um", "UM", "Texto libre: unidad de muestreo (opcional)."),
                        e("n", "n", ENTERO),
                        e("representativa", "rep", "Casilla: la muestra es representativa de la población.")),
                List.of(f("Representatividad", "si rep está marcado → se puede generalizar; si no → no se puede generalizar"),
                        f("Unidades", "UO = UM (sin distinguir mayúsculas) → coinciden; si no → difieren"),
                        f("Campos vacíos", "se muestran como «No especificado(a)»")),
                "Ficha conceptual: el diagnóstico sale de reglas.");

        ficha("Depuración y codificación",
                List.of(e("valores", "v₁, …, vₙ", COLUMNA_TEXTO)),
                List.of(f("Registros válidos", "válidos = total − vacíos"),
                        f("Código", "1, 2, 3, … a cada categoría distinta, en orden de aparición"),
                        f("Frecuencia de la categoría c", "f꜀ = veces que aparece c"),
                        f("Porcentaje", "p꜀ = f꜀ / válidos × 100")),
                null);

        List<Formula> frecuencias = List.of(
                f("Amplitud", "A = (máx − mín) / k     (si máx = mín, A = 1)"),
                f("Límites del intervalo i", "Lᵢ = mín + (i − 1)·A ;  Lsᵢ = Lᵢ + A   (el último termina en máx)"),
                f("Marca de clase", "Xᵢ = (Lᵢ + Lsᵢ) / 2"),
                f("Frecuencia absoluta", "fᵢ = datos en [Lᵢ, Lsᵢ)   (el último intervalo es cerrado [Lᵢ, máx])"),
                f("Frecuencia acumulada", "Fᵢ = f₁ + f₂ + … + fᵢ"),
                f("Frecuencia relativa", "hᵢ = fᵢ / n"),
                f("Relativa acumulada", "Hᵢ = h₁ + … + hᵢ"),
                f("Porcentajes", "pᵢ% = hᵢ × 100 ;  Pᵢ% = Hᵢ × 100"));
        ficha("Tabla de frecuencias",
                List.of(e("datos", "x₁, …, xₙ", COLUMNA + " n = cantidad de datos."),
                        e("k", "k", ENTERO + " Si es menor que 1 se usa 1.")),
                frecuencias, null);

        ficha("Gráficos estadísticos",
                List.of(e("datos", "x₁, …, xₙ", COLUMNA),
                        e("k", "k", ENTERO + " Intervalos para sectores y polígono."),
                        e("tipo", "tipo", "Lista: histograma, sectores, polígono o líneas.")),
                List.of(f("Intervalos", "los mismos de la Tabla de frecuencias: A = (máx − mín) / k"),
                        f("Histograma", "una barra por intervalo con altura fᵢ"),
                        f("Sectores", "cada intervalo ocupa la fracción hᵢ = fᵢ / n del círculo (ángulo = hᵢ × 360°)"),
                        f("Polígono", "puntos (Xᵢ, fᵢ) unidos por líneas"),
                        f("Líneas", "punto (i, xᵢ) para cada observación en su orden")),
                null);

        ficha("Medidas de tendencia central",
                List.of(e("datos", "x₁, …, xₙ", COLUMNA + " " + ORDEN)),
                List.of(f("Rango", "R = máx − mín"),
                        f("Media aritmética", "x̄ = (x₁ + x₂ + … + xₙ) / n = Σxᵢ / n"),
                        f("Media armónica", "H = n / Σ(1 / xᵢ)     (solo si todos los xᵢ > 0)"),
                        f("Mediana (n impar)", "Me = x((n + 1) / 2)     (el dato del centro)"),
                        f("Mediana (n par)", "Me = [ x(n/2) + x(n/2 + 1) ] / 2"),
                        f("Moda", "valor(es) con mayor frecuencia; si ninguno se repite → amodal"),
                        f("Desviación estándar muestral", "s = √[ Σ(xᵢ − x̄)² / (n − 1) ]")),
                null);

        ficha("Medidas de posición",
                List.of(e("datos", "x₁, …, xₙ", COLUMNA + " " + ORDEN),
                        e("decil", "d", ENTERO + " Se limita a 1 … 9."),
                        e("percentil", "p", ENTERO + " Se limita a 1 … 99.")),
                List.of(f("Posición del percentil q", "L = 1 + (q / 100)·(n − 1)     (interpolación lineal)"),
                        f("Valor del percentil q", "Pq = x(i) + f·[ x(i + 1) − x(i) ],  con i = parte entera de L y f = L − i"),
                        f("Cuartiles", "Q1 = P25 ;  Q2 = P50 (mediana) ;  Q3 = P75"),
                        f("Rango intercuartílico", "RIC = Q3 − Q1"),
                        f("Decil d", "Dd = P(10·d)"),
                        f("Percentil p", "Pp con q = p")),
                null);

        List<Formula> dispersion = List.of(
                f("Rango", "R = máx − mín"),
                f("Media", "x̄ = Σxᵢ / n"),
                f("Varianza muestral", "s² = Σ(xᵢ − x̄)² / (n − 1)"),
                f("Varianza poblacional", "σ² = Σ(xᵢ − x̄)² / n"),
                f("Desviaciones", "s = √s² ;  σ = √σ²"),
                f("Coeficiente de variación", "CV = s / |x̄| × 100 %     (0 si x̄ = 0)"));
        ficha("Medidas de dispersión",
                List.of(e("datos", "x₁, …, xₙ", COLUMNA + " Se necesitan al menos 2 datos.")),
                dispersion, null);

        ficha("Comparar variabilidad",
                List.of(e("a", "Grupo A", COLUMNA + " Al menos 2 datos."),
                        e("b", "Grupo B", COLUMNA + " Al menos 2 datos.")),
                List.of(f("Para cada grupo", "x̄, R, s² = Σ(xᵢ − x̄)² / (n − 1), s = √s²"),
                        f("Coeficiente de variación", "CV = s / |x̄| × 100 %"),
                        f("Comparación", "el grupo con menor CV es más homogéneo; si CV_A = CV_B, igual variabilidad")),
                "Se compara el CV (variabilidad relativa) y no s, porque los grupos pueden tener medias distintas.");

        ficha("Reporte integrador",
                List.of(e("datos", "x₁, …, xₙ", COLUMNA + " " + ORDEN),
                        e("k", "k", ENTERO + " Intervalos de la tabla de frecuencias.")),
                List.of(f("Tendencia central", "x̄ = Σxᵢ / n ;  H = n / Σ(1/xᵢ) ;  Me ;  Mo"),
                        f("Posición", "Q1 = P25, Q2 = P50, Q3 = P75, RIC = Q3 − Q1, D5, P90 (interpolación lineal)"),
                        f("Dispersión", "s² = Σ(xᵢ − x̄)² / (n − 1) ;  σ² = Σ(xᵢ − x̄)² / n ;  s = √s²"),
                        f("Coeficiente de variación", "CV = s / |x̄| × 100 %"),
                        f("Interpretación del CV", "CV < 15 % baja ;  15 % ≤ CV ≤ 30 % moderada ;  CV > 30 % alta"),
                        f("Técnica recomendada", "CV > 30 % → mediana y RIC ;  si no → media y desviación estándar"),
                        f("Tabla de frecuencias", "A = (máx − mín) / k ;  fᵢ, Fᵢ, hᵢ = fᵢ / n, Hᵢ, pᵢ%")),
                null);

        // ============================ Unidad II ============================
        List<Entrada> xy = List.of(
                e("x", "x₁, …, xₙ", COLUMNA + " Variable independiente."),
                e("y", "y₁, …, yₙ", COLUMNA + " Variable dependiente; debe tener la misma cantidad de datos que X (pares en el mismo orden)."));
        List<Formula> regresion = List.of(
                f("Medias", "x̄ = Σxᵢ / n ;  ȳ = Σyᵢ / n"),
                f("Pendiente", "b₁ = Σ(xᵢ − x̄)(yᵢ − ȳ) / Σ(xᵢ − x̄)²"),
                f("Intersección", "b₀ = ȳ − b₁·x̄"),
                f("Recta", "ŷ = b₀ + b₁·x"),
                f("Correlación de Pearson", "r = Σ(xᵢ − x̄)(yᵢ − ȳ) / √[ Σ(xᵢ − x̄)² · Σ(yᵢ − ȳ)² ]"),
                f("Coef. de determinación", "R² = r²"),
                f("Error estándar de estimación", "Se = √[ Σ(yᵢ − ŷᵢ)² / (n − 2) ]"),
                f("Fuerza de r", "|r| ≥ 0.9 muy fuerte ; ≥ 0.7 fuerte ; ≥ 0.4 moderada ; ≥ 0.1 débil ; si no, nula"));
        ficha("Regresión lineal simple", xy, regresion, null);

        ficha("Predicción con regresión",
                List.of(xy.get(0), xy.get(1), e("xNuevo", "x₀", NUMERO)),
                List.of(f("Recta", "b₁ = Σ(xᵢ − x̄)(yᵢ − ȳ) / Σ(xᵢ − x̄)² ;  b₀ = ȳ − b₁·x̄"),
                        f("Predicción", "ŷ₀ = b₀ + b₁·x₀"),
                        f("Tipo", "mín(X) ≤ x₀ ≤ máx(X) → interpolación ;  fuera de ese rango → extrapolación")),
                "La extrapolación es menos confiable: la recta se ajustó solo dentro del rango de X.");

        ficha("Análisis de residuos", xy,
                List.of(f("Recta", "ŷᵢ = b₀ + b₁·xᵢ"),
                        f("Residuo", "eᵢ = yᵢ − ŷᵢ"),
                        f("Coef. de determinación", "R² = r²"),
                        f("Error estándar", "Se = √[ Σeᵢ² / (n − 2) ]")),
                "En el gráfico de residuos, puntos sin patrón alrededor de 0 indican que el modelo lineal es adecuado.");

        ficha("Regresión múltiple",
                List.of(e("xs", "X₁, …, Xₚ", "Dos o más columnas numéricas (cada una como en «Columna»); p = cantidad de columnas. Todas con n datos."),
                        e("y", "y₁, …, yₙ", COLUMNA),
                        e("xNuevo", "x₀₁, …, x₀ₚ", "Texto opcional: un valor por cada X, separados por coma, en el mismo orden de las columnas.")),
                List.of(f("Modelo", "Ŷ = β₀ + β₁X₁ + β₂X₂ + … + βₚXₚ"),
                        f("Coeficientes (mínimos cuadrados)", "β = (XᵀX)⁻¹ Xᵀy     (X lleva una columna de unos para β₀)"),
                        f("Sumas de cuadrados", "SSE = Σ(yᵢ − ŷᵢ)² ;  SST = Σ(yᵢ − ȳ)²"),
                        f("R²", "R² = 1 − SSE / SST"),
                        f("R² ajustado", "R²ₐⱼ = 1 − (1 − R²)·(n − 1) / (n − p − 1)"),
                        f("Error estándar", "Se = √[ SSE / (n − p − 1) ]"),
                        f("Predicción", "Ŷ₀ = β₀ + β₁x₀₁ + … + βₚx₀ₚ")),
                "Se necesita n > p + 1.");

        // ============================ Unidad III ============================
        ficha("Principio de multiplicación",
                List.of(e("tipo", "tipo", "Lista: con repetición, sin repetición o por etapas."),
                        e("n", "n", ENTERO + " Elementos disponibles (p. ej. 10 dígitos). Solo con/sin repetición."),
                        e("r", "r", "Campo de texto: número entero de cifras (posiciones) a ordenar. Solo con/sin repetición."),
                        e("alt", "a₁, …, aₘ", COLUMNA + " Cada celda es un entero ≥ 0. Solo por etapas.")),
                List.of(f("Con repetición", "N = n · n · … · n (r veces) = nʳ"),
                        f("Sin repetición", "N = n·(n − 1)·…·(n − r + 1) = n! / (n − r)!     (r ≤ n)"),
                        f("Por etapas", "N = a₁ · a₂ · … · aₘ")),
                "Con repetición un elemento puede usarse en varias cifras; sin repetición cada elemento se usa una sola vez.");

        ficha("Principio de suma",
                List.of(e("alt", "a₁, …, aₘ", COLUMNA + " Cada celda es un entero ≥ 0 (alternativas mutuamente excluyentes).")),
                List.of(f("Total", "N = a₁ + a₂ + … + aₘ")),
                "Se suma cuando se elige una opción u otra (no ambas).");

        ficha("Factorial n!",
                List.of(e("n", "n", ENTERO + " n ≥ 0.")),
                List.of(f("Factorial", "n! = n·(n − 1)·(n − 2)·…·2·1"),
                        f("Caso base", "0! = 1")),
                null);

        ficha("Permutaciones P(n,k)",
                List.of(e("n", "n", ENTERO + " Total de elementos."),
                        e("k", "k", ENTERO + " Elementos que se ordenan; 0 ≤ k ≤ n.")),
                List.of(f("Permutaciones", "P(n, k) = n! / (n − k)! = n·(n − 1)·…·(n − k + 1)")),
                "Importa el orden.");

        ficha("Permutación circular",
                List.of(e("n", "n", ENTERO + " n ≥ 1.")),
                List.of(f("Circular", "Pc(n) = (n − 1)!")),
                "Se fija un elemento y se ordenan los demás.");

        ficha("Permutación con repetición",
                List.of(e("palabra", "palabra", "Texto: se cuentan sus letras sin espacios y sin distinguir mayúsculas.")),
                List.of(f("Letras", "n = total de letras ;  n₁, n₂, … = veces que se repite cada letra"),
                        f("Permutaciones", "P = n! / (n₁! · n₂! · … · nₘ!)")),
                null);

        ficha("Combinaciones C(n,k)",
                List.of(e("n", "n", ENTERO + " Total de elementos."),
                        e("k", "k", ENTERO + " Elementos que se eligen; 0 ≤ k ≤ n.")),
                List.of(f("Combinaciones", "C(n, k) = n! / [ k!·(n − k)! ]")),
                "No importa el orden.");

        ficha("Equipos con mínimos",
                List.of(e("disp", "d₁, …, dₘ", COLUMNA + " Personas disponibles en cada grupo (enteros)."),
                        e("min", "m₁, …, mₘ", COLUMNA + " Mínimo exigido de cada grupo, en el mismo orden; 0 ≤ mᵢ ≤ dᵢ."),
                        e("tam", "t", ENTERO + " Tamaño del equipo.")),
                List.of(f("Casos", "todas las cantidades x₁, …, xₘ con mᵢ ≤ xᵢ ≤ dᵢ y x₁ + … + xₘ = t"),
                        f("Formas de cada caso", "C(d₁, x₁) · C(d₂, x₂) · … · C(dₘ, xₘ)"),
                        f("Total", "N = Σ (sobre todos los casos) Π C(dᵢ, xᵢ)")),
                "Requiere m₁ + … + mₘ ≤ t.");

        ficha("Probabilidad clásica",
                List.of(e("fav", "n(E)", ENTERO + " Casos favorables."),
                        e("pos", "n(S)", ENTERO + " Casos posibles (espacio muestral).")),
                List.of(f("Probabilidad", "P(E) = n(E) / n(S)"),
                        f("Complemento", "P(E') = 1 − P(E)"),
                        f("Porcentaje", "P(E) × 100 %")),
                "Supone que todos los casos son igualmente probables.");

        ficha("Reglas de probabilidad",
                List.of(e("total", "N", ENTERO + " Total de casos."),
                        e("a", "n(A)", ENTERO + " Casos con A."),
                        e("b", "n(B)", ENTERO + " Casos con B."),
                        e("ambos", "n(A∩B)", ENTERO + " Casos con A y B a la vez.")),
                List.of(f("Marginales", "P(A) = n(A) / N ;  P(B) = n(B) / N"),
                        f("Intersección", "P(A ∩ B) = n(A∩B) / N"),
                        f("Unión", "P(A ∪ B) = P(A) + P(B) − P(A ∩ B)"),
                        f("Complemento", "P(A') = 1 − P(A)"),
                        f("Ninguno", "P(ninguno) = 1 − P(A ∪ B)"),
                        f("Condicional", "P(A | B) = P(A ∩ B) / P(B)"),
                        f("Independencia", "A y B son independientes si P(A ∩ B) = P(A) · P(B)"),
                        f("Tabla de doble entrada", "solo A = n(A) − n(A∩B) ;  solo B = n(B) − n(A∩B) ;  ninguno = N − (solo A + solo B + ambos)")),
                null);

        ficha("Teorema de Bayes",
                List.of(e("previos", "P(B₁), …, P(Bₘ)", COLUMNA_PROB + " Probabilidad a priori de cada causa."),
                        e("verosim", "P(A | B₁), …", COLUMNA_PROB + " En el mismo orden que las causas.")),
                List.of(f("Probabilidad total", "P(A) = Σ P(Bᵢ) · P(A | Bᵢ)"),
                        f("Bayes", "P(Bᵢ | A) = P(Bᵢ) · P(A | Bᵢ) / P(A)")),
                null);

        ficha("Simulación de servidores",
                List.of(e("disp", "p₁, …, pₘ", COLUMNA_PROB + " Disponibilidad de cada servidor (1 a 10 servidores)."),
                        e("pruebas", "N", ENTERO + " Número de escenarios simulados (mínimo 1).")),
                List.of(f("Todos operativos (serie)", "P = p₁ · p₂ · … · pₘ"),
                        f("Todos fallan", "P = (1 − p₁)·(1 − p₂)·…·(1 − pₘ)"),
                        f("Al menos 1 operativo (paralelo)", "P = 1 − (1 − p₁)·…·(1 − pₘ)"),
                        f("Simulación", "en cada escenario el servidor i funciona si U < pᵢ, con U aleatorio en [0, 1)"),
                        f("Continuidad simulada", "P̂ = escenarios con al menos 1 operativo / N")),
                "Con más pruebas, el valor simulado se acerca al teórico.");

        // ============================ Unidad IV ============================
        ficha("Variable aleatoria discreta",
                List.of(e("x", "x₁, …, xₘ", COLUMNA + " Valores que toma X."),
                        e("p", "P(x₁), …", COLUMNA_PROB + " En el mismo orden que x; deben sumar 1 (±0.02).")),
                List.of(f("Condición", "Σ P(xᵢ) = 1"),
                        f("Acumulada", "F(xᵢ) = P(x₁) + … + P(xᵢ)"),
                        f("Valor esperado", "E(X) = μ = Σ xᵢ · P(xᵢ)"),
                        f("Varianza", "Var(X) = Σ (xᵢ − μ)² · P(xᵢ)"),
                        f("Desviación estándar", "σ = √Var(X)")),
                null);

        List<Formula> binomial = List.of(
                f("Probabilidad puntual", "P(X = k) = C(n, k) · pᵏ · (1 − p)ⁿ⁻ᵏ"),
                f("Acumulada", "P(X ≤ k) = Σᵢ₌₀ᵏ C(n, i) · pⁱ · (1 − p)ⁿ⁻ⁱ"),
                f("Cola superior", "P(X ≥ k) = 1 − P(X ≤ k − 1)"),
                f("Media y varianza", "μ = n·p ;  σ² = n·p·(1 − p) ;  σ = √σ²"));
        List<Entrada> nk = List.of(
                e("n", "n", ENTERO + " Número de ensayos."),
                e("p", "p", PROB + " Probabilidad de éxito en cada ensayo."),
                e("k", "k", ENTERO + " Número de éxitos; 0 ≤ k ≤ n."));
        ficha("Distribución binomial", nk, binomial, null);

        ficha("Distribución de Poisson",
                List.of(e("lambda", "λ", NUMERO + " Promedio de eventos por intervalo; λ > 0."),
                        e("k", "k", ENTERO + " Número de eventos; k ≥ 0.")),
                List.of(f("Probabilidad puntual", "P(X = k) = e^(−λ) · λᵏ / k!"),
                        f("Acumulada", "P(X ≤ k) = Σᵢ₌₀ᵏ e^(−λ) · λⁱ / i!"),
                        f("Cola superior", "P(X ≥ k) = 1 − P(X ≤ k − 1)"),
                        f("Media y varianza", "μ = σ² = λ ;  σ = √λ")),
                null);

        ficha("Binomial vs Poisson", nk,
                List.of(f("Parámetro de Poisson", "λ = n · p"),
                        f("Binomial", "P(X = k) = C(n, k) · pᵏ · (1 − p)ⁿ⁻ᵏ"),
                        f("Poisson", "P(X = k) ≈ e^(−λ) · λᵏ / k!"),
                        f("Diferencia", "|Binomial − Poisson| para cada k"),
                        f("Criterio", "n ≥ 20 y p ≤ 0.05 → la aproximación de Poisson es buena")),
                null);

        ficha("Distribución uniforme continua",
                List.of(e("a", "a", NUMERO + " Mínimo."),
                        e("b", "b", NUMERO + " Máximo; b > a."),
                        e("c", "c", NUMERO + " Desde."),
                        e("d", "d", NUMERO + " Hasta (si c > d se intercambian).")),
                List.of(f("Densidad", "f(x) = 1 / (b − a)   para a ≤ x ≤ b ;  0 fuera"),
                        f("Probabilidad", "P(c ≤ X ≤ d) = [ mín(b, d) − máx(a, c) ] / (b − a)   (0 si el tramo queda fuera)"),
                        f("Media", "μ = (a + b) / 2"),
                        f("Desviación estándar", "σ = (b − a) / √12")),
                null);

        ficha("Distribución normal",
                List.of(e("mu", "μ", NUMERO + " Media."),
                        e("sigma", "σ", NUMERO + " Desviación estándar; σ > 0."),
                        e("tipo", "tipo", "Lista: menor que x, mayor que x o entre x1 y x2."),
                        e("x1", "x (x₁)", NUMERO),
                        e("x2", "x₂", NUMERO + " Solo para «entre»; si x₁ > x₂ se intercambian.")),
                List.of(f("Estandarización", "Z = (x − μ) / σ"),
                        f("Menor que x", "P(X ≤ x) = Φ(Z)"),
                        f("Mayor que x", "P(X ≥ x) = 1 − Φ(Z)"),
                        f("Entre x₁ y x₂", "P(x₁ ≤ X ≤ x₂) = Φ(Z₂) − Φ(Z₁)"),
                        f("Complemento", "1 − (probabilidad calculada)")),
                "Φ es la función de distribución de la normal estándar N(0, 1). Al ser continua, P(X < x) = P(X ≤ x).");

        ficha("Aproximación normal a la binomial", nk,
                List.of(f("Parámetros", "μ = n·p ;  σ = √[ n·p·(1 − p) ]"),
                        f("Validez", "n·p ≥ 5  y  n·(1 − p) ≥ 5"),
                        f("Acumulada (corrección +0.5)", "P(X ≤ k) ≈ Φ( (k + 0.5 − μ) / σ )"),
                        f("Puntual (corrección ±0.5)", "P(X = k) ≈ Φ( (k + 0.5 − μ) / σ ) − Φ( (k − 0.5 − μ) / σ )"),
                        f("Exacta (para comparar)", "P(X = k) = C(n, k) · pᵏ · (1 − p)ⁿ⁻ᵏ")),
                "La corrección de continuidad (±0.5) ajusta una variable discreta a una curva continua.");
    }
}
