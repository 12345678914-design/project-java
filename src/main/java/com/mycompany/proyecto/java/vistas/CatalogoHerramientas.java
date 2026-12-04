package com.mycompany.proyecto.java.vistas;

import static com.mycompany.proyecto.java.vistas.Herramienta.bool;
import static com.mycompany.proyecto.java.vistas.Herramienta.entero;
import static com.mycompany.proyecto.java.vistas.Herramienta.enteroDef;
import static com.mycompany.proyecto.java.vistas.Herramienta.num;
import static com.mycompany.proyecto.java.vistas.Herramienta.numOpcional;
import static com.mycompany.proyecto.java.vistas.Herramienta.opcion;
import static com.mycompany.proyecto.java.vistas.Herramienta.prob;
import static com.mycompany.proyecto.java.vistas.Herramienta.salida;
import static com.mycompany.proyecto.java.vistas.Herramienta.salidaEnTabla;
import static com.mycompany.proyecto.java.vistas.Herramienta.serie;
import static com.mycompany.proyecto.java.vistas.Herramienta.serieProb;
import static com.mycompany.proyecto.java.vistas.Herramienta.serieTexto;
import static com.mycompany.proyecto.java.vistas.Herramienta.series;
import static com.mycompany.proyecto.java.vistas.Herramienta.texto;

import com.mycompany.proyecto.java.logica.LectorExcel;
import com.mycompany.proyecto.java.logica.NormalPorTipo;
import com.mycompany.proyecto.java.logica.AproximacionNormalGrafico;
import com.mycompany.proyecto.java.logica.Tema1AnalisisDescriptivo;
import com.mycompany.proyecto.java.logica.Tema2FrecuenciasMedidas;
import com.mycompany.proyecto.java.logica.Tema3RegresionLineal;
import com.mycompany.proyecto.java.logica.Tema4Combinatoria;
import com.mycompany.proyecto.java.logica.Tema5ProbabilidadSimulacion;
import com.mycompany.proyecto.java.logica.Unidad1Descriptiva;
import com.mycompany.proyecto.java.logica.Unidad4Distribuciones;
import com.mycompany.proyecto.java.vistas.Herramienta.Pestana;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JComponent;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

/**
 * Todas las fórmulas del proyecto (Unidades I a IV) como herramientas.
 * Cada cálculo llama a las funciones existentes de la capa lógica, sin cambiarlas.
 */
final class CatalogoHerramientas {

    static final String U1 = "Unidad I: Análisis descriptivo";
    static final String U2 = "Unidad II: Regresión";
    static final String U3 = "Unidad III: Combinatoria y probabilidad";
    static final String U4 = "Unidad IV: Distribuciones";

    private CatalogoHerramientas() {
    }

    static List<Herramienta> todas() {
        List<Herramienta> h = new ArrayList<>();

        // ================= UNIDAD I =================
        h.add(new Herramienta(U1, "Clasificación de variable",
                "Detecta si una variable es nominal, ordinal, discreta o continua.",
                List.of(serieTexto("valores", "Valores de la variable"), bool("ordenable", "Las categorías tienen orden (ordinal)")),
                e -> {
                    var r = Tema1AnalisisDescriptivo.clasificarValores(e.textos("valores"), e.bool("ordenable"));
                    return salida("=== CLASIFICACIÓN DE LA VARIABLE (1.1) ===\n"
                            + "• Tipo: " + r.tipoDetectado().getEtiqueta() + "\n"
                            + "• Categoría: " + r.tipoDetectado().getCategoria() + " | Escala: " + r.tipoDetectado().getEscala() + "\n"
                            + "• Valores válidos: " + r.validos() + " | Distintos: " + r.unicos() + "\n"
                            + "• Ejemplos: " + String.join(", ", r.muestraValores()) + "\n"
                            + "• " + r.observacion());
                }));
        h.add(new Herramienta(U1, "Ficha de estudio",
                "Población, marco muestral, muestra y unidades del estudio.",
                List.of(texto("poblacion", "Población", "", true), texto("marco", "Marco muestral", "", true),
                        texto("muestra", "Muestra", "", true), texto("uo", "Unidad de observación", "", true),
                        texto("um", "Unidad de muestreo", "", true), entero("n", "Tamaño de muestra (n)", "n", "muestra", "tamaño"),
                        bool("representativa", "La muestra es representativa")),
                e -> {
                    var f = Tema1AnalisisDescriptivo.crearFichaEstudio(e.texto("poblacion"), e.texto("marco"), e.texto("muestra"),
                            e.texto("uo"), e.texto("um"), e.bool("representativa"), e.entero("n"));
                    return salida(Tema1AnalisisDescriptivo.generarResumenConceptual(f),
                            new Pestana("Guía de conceptos", tabla(Tema1AnalisisDescriptivo.obtenerGuiaSesion1())));
                }));
        h.add(new Herramienta(U1, "Depuración y codificación",
                "Quita vacíos y asigna un código a cada categoría con su frecuencia.",
                List.of(serieTexto("valores", "Datos crudos")),
                e -> {
                    var r = Unidad1Descriptiva.depurarYCodificar(e.textos("valores"));
                    return salida(r.resumen(), new Pestana("Codificación", tabla(r.tablaCodificacion())));
                }));
        h.add(new Herramienta(U1, "Tabla de frecuencias",
                "Intervalos con Xi, fi, Fi, hi, Hi, pi% y Pi%, e histograma.",
                List.of(serie("datos", "Datos", "datos", "valores"), enteroDef("k", "Número de intervalos (k)", "5")),
                e -> salida("=== TABLA DE FRECUENCIAS (1.2) ===\n• n = " + e.serie("datos").length + " | k = " + e.entero("k"),
                        new Pestana("Tabla de frecuencias", tabla(Tema2FrecuenciasMedidas.generarTablaFrecuencias(e.serie("datos"), e.entero("k")))),
                        new Pestana("Histograma", Tema2FrecuenciasMedidas.crearHistograma(e.serie("datos"), e.entero("k"))))));
        h.add(new Herramienta(U1, "Gráficos estadísticos",
                "Histograma, sectores, polígono de frecuencias o líneas.",
                List.of(serie("datos", "Datos", "datos", "valores"), enteroDef("k", "Número de intervalos (k)", "5"),
                        opcion("tipo", "Tipo de gráfico", "Histograma", "Sectores (Pastel)", "Polígono de Frecuencias", "Líneas (Serie)")),
                e -> salida("=== GRÁFICO: " + e.texto("tipo").toUpperCase() + " (1.3) ===\n• n = " + e.serie("datos").length,
                        new Pestana(e.texto("tipo"), Unidad1Descriptiva.crearGraficoSegunTipo(e.texto("tipo"), e.serie("datos"), e.entero("k"))))));
        h.add(new Herramienta(U1, "Medidas de tendencia central",
                "Media, mediana, moda, media armónica, mínimo, máximo, rango y desviación.",
                List.of(serie("datos", "Datos", "datos", "valores")),
                e -> salida(Tema2FrecuenciasMedidas.formatearResumen(Tema2FrecuenciasMedidas.calcularResumen(e.serie("datos"))))));
        h.add(new Herramienta(U1, "Medidas de posición",
                "Cuartiles Q1, Q2, Q3, rango intercuartílico, un decil y un percentil.",
                List.of(serie("datos", "Datos", "datos", "valores"), enteroDef("decil", "Decil a calcular (1-9)", "5"),
                        enteroDef("percentil", "Percentil a calcular (1-99)", "90")),
                e -> salida(Unidad1Descriptiva.formatearPosicion(
                        Unidad1Descriptiva.calcularPosicion(e.serie("datos"), e.entero("decil"), e.entero("percentil"))))));
        h.add(new Herramienta(U1, "Medidas de dispersión",
                "Rango, varianza y desviación (muestral y poblacional) y coeficiente de variación.",
                List.of(serie("datos", "Datos", "datos", "valores")),
                e -> {
                    var d = Unidad1Descriptiva.calcularDispersion(e.serie("datos"));
                    return salida(String.format("=== MEDIDAS DE DISPERSIÓN (1.5) ===\n• n = %d | Media = %.4f | Rango = %.4f\n"
                            + "• Varianza muestral s² = %.4f | Poblacional σ² = %.4f\n"
                            + "• Desviación muestral s = %.4f | Poblacional σ = %.4f\n• Coeficiente de variación CV = %.2f%%",
                            d.n(), d.media(), d.rango(), d.varianzaMuestral(), d.varianzaPoblacional(),
                            d.desvMuestral(), d.desvPoblacional(), d.coefVariacionPct()));
                }));
        h.add(new Herramienta(U1, "Comparar variabilidad",
                "Compara dos grupos y dice cuál es más homogéneo (menor CV%).",
                List.of(serie("a", "Grupo A"), serie("b", "Grupo B")),
                e -> salida(Unidad1Descriptiva.compararVariabilidad(e.serie("a"), e.serie("b")))));
        h.add(new Herramienta(U1, "Reporte integrador",
                "Todo el análisis descriptivo con su interpretación.",
                List.of(serie("datos", "Datos", "datos", "valores"), enteroDef("k", "Número de intervalos (k)", "5")),
                e -> salida(Unidad1Descriptiva.generarReporteIntegrador(e.serie("datos"), e.entero("k")),
                        new Pestana("Tabla de frecuencias", tabla(Tema2FrecuenciasMedidas.generarTablaFrecuencias(e.serie("datos"), e.entero("k")))),
                        new Pestana("Histograma", Tema2FrecuenciasMedidas.crearHistograma(e.serie("datos"), e.entero("k"))))));

        // ================= UNIDAD II =================
        h.add(new Herramienta(U2, "Regresión lineal simple",
                "Pendiente, intersección, ecuación, r de Pearson, R² y error estándar.",
                List.of(serie("x", "Variable X (independiente)", "x"), serie("y", "Variable Y (dependiente)", "y")),
                e -> {
                    double[] x = e.serie("x"), y = e.serie("y");
                    igualLargo(x, y);
                    return salida(Tema3RegresionLineal.formatearResumen(Tema3RegresionLineal.calcular(x, y)),
                            new Pestana("Desarrollo", tabla(Tema3RegresionLineal.generarTablaDesarrollo(x, y))),
                            new Pestana("Dispersión y recta", Tema3RegresionLineal.crearGraficoDispersionYRecta(x, y)));
                }));
        h.add(new Herramienta(U2, "Predicción con regresión",
                "Estima Y para un nuevo X e indica si es interpolación o extrapolación.",
                List.of(serie("x", "Variable X (independiente)", "x"), serie("y", "Variable Y (dependiente)", "y"),
                        num("xNuevo", "Nuevo valor de X", "nuevo", "estimar", "predecir")),
                e -> {
                    double[] x = e.serie("x"), y = e.serie("y");
                    igualLargo(x, y);
                    var r = Tema3RegresionLineal.calcular(x, y);
                    return salida("=== ESTIMACIÓN Y PREDICCIÓN (2.4) ===\n• Ecuación: " + r.ecuacion() + "\n• "
                            + Tema3RegresionLineal.predecir(r, x, e.num("xNuevo")),
                            new Pestana("Dispersión y recta", Tema3RegresionLineal.crearGraficoDispersionYRecta(x, y)));
                }));
        h.add(new Herramienta(U2, "Análisis de residuos",
                "Residuos (Y − Ŷ) de la recta ajustada para evaluar el modelo.",
                List.of(serie("x", "Variable X (independiente)", "x"), serie("y", "Variable Y (dependiente)", "y")),
                e -> {
                    double[] x = e.serie("x"), y = e.serie("y");
                    igualLargo(x, y);
                    var r = Tema3RegresionLineal.calcular(x, y);
                    return salida("=== EVALUACIÓN DEL MODELO (2.5) ===\n• Ecuación: " + r.ecuacion()
                            + String.format("\n• R² = %.6f | Error estándar Se = %.6f", r.rCuadrado(), r.errorEstandar()),
                            new Pestana("Residuos", Tema3RegresionLineal.crearGraficoResiduos(x, y)),
                            new Pestana("Desarrollo", tabla(Tema3RegresionLineal.generarTablaDesarrollo(x, y))));
                }));
        h.add(new Herramienta(U2, "Regresión múltiple",
                "Coeficientes, R², R² ajustado y error estándar con varias X.",
                List.of(series("xs", "Variables X (elige 2 o más columnas)"), serie("y", "Variable Y (dependiente)", "y"),
                        texto("xNuevo", "Valores de X para predecir (opcional, separados por coma)", "", true)),
                e -> {
                    double[][] columnas = e.series("xs");
                    double[] y = e.serie("y");
                    for (double[] c : columnas) igualLargo(c, y);
                    double[][] filas = new double[y.length][columnas.length];
                    for (int i = 0; i < y.length; i++) for (int j = 0; j < columnas.length; j++) filas[i][j] = columnas[j][i];
                    var r = Tema3RegresionLineal.calcularRegresionMultiple(filas, y);
                    StringBuilder sb = new StringBuilder("=== REGRESIÓN MÚLTIPLE (2.6) ===\n");
                    sb.append("• Observaciones n = ").append(r.n()).append(" | Predictores p = ").append(r.p()).append('\n');
                    sb.append("• Ecuación: ").append(r.ecuacion()).append('\n');
                    sb.append(String.format("• R² = %.6f | R² ajustado = %.6f | Error estándar = %.6f", r.rCuadrado(), r.rCuadradoAjustado(), r.errorEstandar()));
                    if (e.tiene("xNuevo")) {
                        double[] xn = LectorExcel.parsearArregloManual(e.texto("xNuevo"));
                        sb.append(String.format("\n• Predicción Ŷ = %.4f", Tema3RegresionLineal.predecirMultiple(r.coeficientes(), xn)));
                    }
                    return salida(sb.toString(), new Pestana("Ŷ y residuos", tabla(r.tablaPredicciones())));
                }));

        // ================= UNIDAD III =================
        h.add(new Herramienta(U3, "Principio de multiplicación",
                "Ordenar r cifras con n elementos, con o sin repetición; o multiplicar las alternativas de cada etapa.",
                List.of(opcion("tipo", "Tipo", CON_REPETICION, SIN_REPETICION, POR_ETAPAS),
                        entero("n", "Elementos disponibles (n)", "n", "elementos", "digitos", "dígitos", "total"),
                        texto("r", "Número de cifras a ordenar (r)", "", false),
                        serie("alt", "Alternativas por etapa")),
                CatalogoHerramientas::principioMultiplicacion)
                .mostrarSi("n", "tipo", CON_REPETICION, SIN_REPETICION)
                .mostrarSi("r", "tipo", CON_REPETICION, SIN_REPETICION)
                .mostrarSi("alt", "tipo", POR_ETAPAS));
        h.add(new Herramienta(U3, "Principio de suma",
                "Total de formas = suma de las alternativas excluyentes.",
                List.of(serie("alt", "Alternativas excluyentes")),
                e -> salida("=== PRINCIPIO DE SUMA (3.1) ===\n• Total = " + Tema4Combinatoria.principioSuma(enteros(e.serie("alt"))))));
        h.add(new Herramienta(U3, "Factorial n!",
                "Permutaciones simples de n elementos.",
                List.of(entero("n", "n", "n", "elementos")),
                e -> salida("=== FACTORIAL (3.2) ===\n• " + e.entero("n") + "! = " + Tema4Combinatoria.factorial(e.entero("n")))));
        h.add(new Herramienta(U3, "Permutaciones P(n,k)",
                "Ordenaciones de k elementos tomados de n.",
                List.of(entero("n", "n (total)", "n", "total"), entero("k", "k (se eligen)", "k", "r")),
                e -> salida("=== PERMUTACIONES (3.2) ===\n• P(" + e.entero("n") + "," + e.entero("k") + ") = "
                        + Tema4Combinatoria.permutaciones(e.entero("n"), e.entero("k")))));
        h.add(new Herramienta(U3, "Permutación circular",
                "Ordenaciones alrededor de un círculo: (n − 1)!",
                List.of(entero("n", "n", "n", "personas")),
                e -> salida("=== PERMUTACIÓN CIRCULAR (3.2) ===\n• (" + e.entero("n") + " − 1)! = "
                        + Tema4Combinatoria.permutacionesCirculares(e.entero("n")))));
        h.add(new Herramienta(U3, "Permutación con repetición",
                "Ordenaciones de las letras de una palabra: n! / (r1!·r2!…)",
                List.of(texto("palabra", "Palabra", "", false)),
                e -> salida("=== PERMUTACIÓN CON REPETICIÓN (3.2) ===\n• Palabra: " + e.texto("palabra").trim()
                        + "\n• Total = " + Tema4Combinatoria.permutacionesConRepeticionPalabra(e.texto("palabra")))));
        h.add(new Herramienta(U3, "Combinaciones C(n,k)",
                "Grupos de k elementos tomados de n, sin importar el orden.",
                List.of(entero("n", "n (total)", "n", "total"), entero("k", "k (se eligen)", "k", "r")),
                e -> salida("=== COMBINACIONES (3.3) ===\n• C(" + e.entero("n") + "," + e.entero("k") + ") = "
                        + Tema4Combinatoria.combinaciones(e.entero("n"), e.entero("k")))));
        h.add(new Herramienta(U3, "Equipos con mínimos",
                "Formas de armar un equipo con un mínimo por grupo (casos disjuntos).",
                List.of(serie("disp", "Disponibles por grupo"), serie("min", "Mínimo por grupo"),
                        entero("tam", "Tamaño del equipo", "equipo", "tamaño")),
                e -> {
                    BigInteger r = Tema4Combinatoria.equiposConMinimos(enteros(e.serie("disp")), enteros(e.serie("min")), e.entero("tam"));
                    return salida("=== EQUIPOS CON MÍNIMOS (3.3) ===\n• Formas posibles = " + r);
                }));
        h.add(new Herramienta(U3, "Probabilidad clásica",
                "P(E) = casos favorables / casos posibles, y su complemento.",
                List.of(entero("fav", "Casos favorables", "favorables"), entero("pos", "Casos posibles", "posibles", "total")),
                e -> salida(Tema5ProbabilidadSimulacion.probabilidadClasica(e.entero("fav"), e.entero("pos")))));
        h.add(new Herramienta(U3, "Reglas de probabilidad",
                "Unión, intersección, complemento, condicional e independencia.",
                List.of(entero("total", "Total de casos", "total"), entero("a", "Casos con A"), entero("b", "Casos con B"),
                        entero("ambos", "Casos con A y B", "ambos")),
                e -> {
                    var c = Tema5ProbabilidadSimulacion.analizarContingencia(e.entero("total"), e.entero("a"), e.entero("b"), e.entero("ambos"));
                    return salida(Tema5ProbabilidadSimulacion.formatearContingencia(c),
                            new Pestana("Tabla de doble entrada", tabla(Tema5ProbabilidadSimulacion.generarTablaDobleEntrada(c))));
                }));
        h.add(new Herramienta(U3, "Teorema de Bayes",
                "Probabilidad total y probabilidades a posteriori P(Bi | A).",
                List.of(serieProb("previos", "P(Bi) a priori"), serieProb("verosim", "P(A | Bi)")),
                e -> {
                    var r = Tema5ProbabilidadSimulacion.calcularTeoremaBayes(e.serie("previos"), e.serie("verosim"));
                    return salida(r.resumen(), new Pestana("Tabla de Bayes", tabla(r.tabla())));
                }));
        h.add(new Herramienta(U3, "Simulación de servidores",
                "Disponibilidad teórica (serie / paralelo) frente a la simulada.",
                List.of(serieProb("disp", "Disponibilidad de cada servidor"), enteroDef("pruebas", "Número de pruebas", "1000")),
                e -> {
                    var r = Tema5ProbabilidadSimulacion.simularServidores(e.serie("disp"), e.entero("pruebas"));
                    return salida(r.resumenTexto(), new Pestana("Teórico vs simulado", tabla(r.tablaComparativa())),
                            new Pestana("Gráfico", r.grafico()), new Pestana("Pruebas", tabla(r.tablaPruebas())));
                }));

        // ================= UNIDAD IV =================
        h.add(new Herramienta(U4, "Variable aleatoria discreta",
                "P(x), F(x), valor esperado E(X), varianza y desviación.",
                List.of(serie("x", "Valores x", "x"), serieProb("p", "Probabilidades P(x)", "p")),
                e -> {
                    igualLargo(e.serie("x"), e.serie("p"));
                    var r = Unidad4Distribuciones.analizarDiscreta(e.serie("x"), e.serie("p"));
                    return salida(r.resumen(), new Pestana("Distribución", tabla(r.tabla())), new Pestana("Gráfico", r.grafico()));
                }));
        h.add(new Herramienta(U4, "Distribución binomial",
                "P(X = k), P(X ≤ k), P(X ≥ k), media y varianza.",
                List.of(entero("n", "n (ensayos)", "n", "ensayos"), prob("p", "p (probabilidad de éxito)", "p", "exito", "probabilidad"),
                        entero("k", "k (éxitos)", "k", "exitos")),
                e -> distribucion(Unidad4Distribuciones.calcularBinomial(e.entero("n"), e.num("p"), e.entero("k")))));
        h.add(new Herramienta(U4, "Distribución de Poisson",
                "P(X = k), P(X ≤ k), P(X ≥ k) con tasa λ.",
                List.of(num("lambda", "λ (promedio por intervalo)", "lambda", "λ", "promedio", "tasa"), entero("k", "k", "k")),
                e -> distribucion(Unidad4Distribuciones.calcularPoisson(e.num("lambda"), e.entero("k")))));
        h.add(new Herramienta(U4, "Binomial vs Poisson",
                "Compara la binomial con su aproximación de Poisson (λ = np).",
                List.of(entero("n", "n (ensayos)", "n", "ensayos"), prob("p", "p (probabilidad de éxito)", "p", "exito"),
                        entero("k", "k", "k")),
                e -> distribucion(Unidad4Distribuciones.compararBinomialYPoisson(e.entero("n"), e.num("p"), e.entero("k")))));
        h.add(new Herramienta(U4, "Distribución uniforme continua",
                "f(x), P(c ≤ X ≤ d), media y varianza en [a, b].",
                List.of(num("a", "a (mínimo)", "a", "minimo"), num("b", "b (máximo)", "b", "maximo"),
                        num("c", "c (desde)", "c", "desde"), num("d", "d (hasta)", "d", "hasta")),
                e -> distribucion(Unidad4Distribuciones.calcularUniformeContinua(e.num("a"), e.num("b"), e.num("c"), e.num("d")))));
        h.add(new Herramienta(U4, "Distribución normal",
                "Probabilidad menor que x, mayor que x o entre x1 y x2, con valores Z. Resultado en tabla.",
                List.of(num("mu", "μ (media)", "media", "μ", "mu", "promedio"),
                        num("sigma", "σ (desviación estándar)", "desviacion estandar", "desviacion", "σ", "sigma"),
                        opcion("tipo", "Tipo de cálculo", NormalPorTipo.Tipo.MENOR.getEtiqueta(),
                                NormalPorTipo.Tipo.MAYOR.getEtiqueta(), NormalPorTipo.Tipo.ENTRE.getEtiqueta()),
                        num("x1", "x  (en «entre» es el límite inferior x1)", "x1", "x"),
                        numOpcional("x2", "x2  (límite superior, solo para «entre»)", "x2")),
                e -> {
                    NormalPorTipo.Tipo tipo = NormalPorTipo.Tipo.desdeEtiqueta(e.texto("tipo"));
                    Double x2 = e.tiene("x2") ? e.num("x2") : null;
                    var r = NormalPorTipo.calcular(e.num("mu"), e.num("sigma"), tipo, e.num("x1"), x2);
                    return salidaEnTabla(String.format("=== DISTRIBUCIÓN NORMAL (4.6) ===\n• Cálculo: %s\n• Probabilidad = %.6f (%.4f%%)",
                            tipo.getEtiqueta(), r.probabilidad(), r.probabilidad() * 100),
                            new Pestana("Resultados", tabla(r.tabla())), new Pestana("Gráfico", r.grafico()));
                }));
        h.add(new Herramienta(U4, "Aproximación normal a la binomial",
                "Corrección de continuidad (±0.5) y criterio np ≥ 5 y n(1−p) ≥ 5.",
                List.of(entero("n", "n (ensayos)", "n", "ensayos"), prob("p", "p (probabilidad de éxito)", "p", "exito"),
                        entero("k", "k", "k")),
                e -> {
                    String resumen = Unidad4Distribuciones.aproximacionNormalABinomial(e.entero("n"), e.num("p"), e.entero("k"));
                    var g = AproximacionNormalGrafico.crear(e.entero("n"), e.num("p"), e.entero("k"));
                    return salida(resumen, new Pestana("Gráfico", g.grafico()), new Pestana("Comparación por x", tabla(g.comparacion())));
                }));
        return h;
    }

    // ---- utilidades ----

    static final String CON_REPETICION = "Con repetición (nʳ)";
    static final String SIN_REPETICION = "Sin repetición (n! / (n − r)!)";
    static final String POR_ETAPAS = "Por etapas (producto de alternativas)";

    /** Principio de multiplicación (3.1) con repetición, sin repetición o por etapas; resultado en tabla. */
    private static Herramienta.Salida principioMultiplicacion(Herramienta.Entradas e) {
        String tipo = e.texto("tipo");
        if (tipo.equals(POR_ETAPAS)) {
            int[] alt = enteros(e.serie("alt"));
            DefaultTableModel etapas = LectorExcel.crearModeloNoEditable(new String[]{"Etapa", "Alternativas"});
            StringBuilder prod = new StringBuilder();
            for (int i = 0; i < alt.length; i++) {
                etapas.addRow(new Object[]{i + 1, alt[i]});
                prod.append(i == 0 ? "" : " × ").append(alt[i]);
            }
            return salida("=== PRINCIPIO DE MULTIPLICACIÓN (3.1) ===\n• Tipo: Por etapas\n• Etapas: " + alt.length
                    + "\n• Desarrollo: " + prod + "\n• Total: " + Tema4Combinatoria.principioMultiplicacion(alt),
                    new Pestana("Etapas", tabla(etapas)));
        }
        int n = e.entero("n");
        int r;
        try {
            r = Integer.parseInt(e.texto("r").trim());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("El número de cifras a ordenar (r) debe ser un entero: «" + e.texto("r") + "».");
        }
        boolean con = tipo.equals(CON_REPETICION);
        java.math.BigInteger total = con ? Tema4Combinatoria.principioMultiplicacionConRepeticion(n, r)
                : Tema4Combinatoria.principioMultiplicacionSinRepeticion(n, r);
        DefaultTableModel pos = LectorExcel.crearModeloNoEditable(new String[]{"Cifra (posición)", "Opciones", "Acumulado"});
        StringBuilder desarrollo = new StringBuilder();
        java.math.BigInteger acumulado = java.math.BigInteger.ONE;
        for (int i = 1; i <= r; i++) {
            int opciones = con ? n : n - i + 1;
            acumulado = acumulado.multiply(java.math.BigInteger.valueOf(opciones));
            pos.addRow(new Object[]{i, opciones, acumulado});
            if (i <= 12) desarrollo.append(i == 1 ? "" : " × ").append(opciones);
            else if (i == 13) desarrollo.append(" × …");
        }
        String formula = con ? n + "^" + r : n + "! / (" + n + " − " + r + ")!";
        return salida("=== PRINCIPIO DE MULTIPLICACIÓN (3.1) ===\n• Tipo: " + (con ? "Con repetición" : "Sin repetición")
                + "\n• Elementos disponibles n: " + n + "\n• Cifras a ordenar r: " + r
                + "\n• Fórmula: " + formula + "\n• Desarrollo: " + desarrollo + "\n• Total de ordenaciones: " + total,
                new Pestana("Por cifra", tabla(pos)));
    }

    private static Herramienta.Salida distribucion(Unidad4Distribuciones.ResultadoDistribucion r) {
        return salida(r.resumen(), new Pestana("Tabla", tabla(r.tabla())), new Pestana("Gráfico", r.grafico()));
    }

    static JComponent tabla(DefaultTableModel modelo) {
        JTable t = new JTable(modelo);
        t.setRowHeight(24);
        t.setDefaultEditor(Object.class, null);
        t.getTableHeader().setReorderingAllowed(false);
        return new JScrollPane(t);
    }

    private static void igualLargo(double[] a, double[] b) {
        if (a.length != b.length) {
            throw new IllegalArgumentException("Las columnas elegidas tienen distinta cantidad de datos (" + a.length + " y " + b.length + ").");
        }
    }

    private static int[] enteros(double[] v) {
        int[] r = new int[v.length];
        for (int i = 0; i < v.length; i++) {
            if (Math.rint(v[i]) != v[i]) throw new IllegalArgumentException("Se esperaban números enteros y hay " + v[i] + ".");
            r[i] = (int) v[i];
        }
        return r;
    }
}
