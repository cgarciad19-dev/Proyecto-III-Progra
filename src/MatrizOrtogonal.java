package src;

import java.util.ArrayList;
import java.util.List;

/**
 * Matriz Ortogonal implementada con listas enlazadas.
 *
 * <p>Internamente mantiene dos arreglos de nodos centinela:
 * {@code cabezasFila[i]} apunta al primer nodo real de la fila {@code i},
 * y {@code cabezasCol[j]} apunta al primer nodo real de la columna {@code j}.
 * Cada nodo real pertenece simultáneamente a una lista de fila y a una
 * lista de columna, por lo que se enlaza en orden ascendente en ambos ejes.</p>
 *
 * <p>Complejidad de inserción / eliminación por posición: O(n+m)
 * donde n = nodos en la fila y m = nodos en la columna.</p>
 */
public class MatrizOrtogonal {

    /** Dimensión máxima de filas. */
    public static final int MAX_FILAS = 10;
    /** Dimensión máxima de columnas. */
    public static final int MAX_COLS  = 10;

    /** Cabeceras centinela de cada fila (columna = -1, sin datos). */
    private final Nodo[] cabezasFila;
    /** Cabeceras centinela de cada columna (fila = -1, sin datos). */
    private final Nodo[] cabezasCol;

    // ─────────────────────────────────────────────────────────────
    //  Constructor
    // ─────────────────────────────────────────────────────────────

    /** Inicializa la matriz vacía creando los nodos centinela. */
    public MatrizOrtogonal() {
        cabezasFila = new Nodo[MAX_FILAS];
        cabezasCol  = new Nodo[MAX_COLS];

        for (int i = 0; i < MAX_FILAS; i++)
            cabezasFila[i] = new Nodo(i, -1, null, null, null, 0, null);

        for (int j = 0; j < MAX_COLS; j++)
            cabezasCol[j]  = new Nodo(-1, j, null, null, null, 0, null);
    }

    // ─────────────────────────────────────────────────────────────
    //  INSERTAR
    // ─────────────────────────────────────────────────────────────

    /**
     * Inserta un vehículo en la posición (fila, columna).
     *
     * <p>El nodo se enlaza en orden ascendente tanto en la lista de su fila
     * como en la lista de su columna.</p>
     *
     * @return {@code true} si la inserción fue exitosa;
     *         {@code false} si la posición está fuera de rango o ya ocupada.
     */
    public boolean insertar(int fila, int columna,
                            String placa, String color,
                            String linea, int modelo, String propietario) {

        if (!posValida(fila, columna)) return false;
        if (buscarPorPosicion(fila, columna) != null) return false;

        Nodo nuevo = new Nodo(fila, columna, placa, color, linea, modelo, propietario);

        // Enlazar en lista de fila (orden por columna)
        Nodo p = cabezasFila[fila];
        while (p.derecha != null && p.derecha.columna < columna) p = p.derecha;
        nuevo.derecha = p.derecha;
        p.derecha     = nuevo;

        // Enlazar en lista de columna (orden por fila)
        Nodo q = cabezasCol[columna];
        while (q.abajo != null && q.abajo.fila < fila) q = q.abajo;
        nuevo.abajo = q.abajo;
        q.abajo     = nuevo;

        return true;
    }

    // ─────────────────────────────────────────────────────────────
    //  BUSCAR
    // ─────────────────────────────────────────────────────────────

    /**
     * Busca el nodo exactamente en (fila, columna).
     *
     * @return el nodo encontrado, o {@code null} si no existe.
     */
    public Nodo buscarPorPosicion(int fila, int columna) {
        if (!posValida(fila, columna)) return null;
        Nodo a = cabezasFila[fila].derecha;
        while (a != null) {
            if (a.columna == columna) return a;
            a = a.derecha;
        }
        return null;
    }

    /**
     * Búsqueda multi-criterio (OR): devuelve todos los nodos que coincidan
     * con <em>al menos uno</em> de los criterios no nulos proporcionados.
     *
     * @param placa       placa exacta (ignorado si {@code null})
     * @param color       color exacto (ignorado si {@code null})
     * @param linea       línea exacta (ignorado si {@code null})
     * @param modelo      año exacto (-1 para ignorar)
     * @param propietario propietario exacto (ignorado si {@code null})
     * @return lista (posiblemente vacía) de nodos coincidentes.
     */
    public List<Nodo> buscar(String placa, String color,
                             String linea, int modelo, String propietario) {
        List<Nodo> res = new ArrayList<>();
        for (int i = 0; i < MAX_FILAS; i++) {
            Nodo a = cabezasFila[i].derecha;
            while (a != null) {
                if (coincide(a, placa, color, linea, modelo, propietario))
                    res.add(a);
                a = a.derecha;
            }
        }
        return res;
    }

    // ─────────────────────────────────────────────────────────────
    //  ELIMINAR
    // ─────────────────────────────────────────────────────────────

    /**
     * Elimina el nodo en la posición (fila, columna).
     *
     * @return {@code true} si el nodo existía y fue eliminado.
     */
    public boolean eliminarPorPosicion(int fila, int columna) {
        if (!posValida(fila, columna)) return false;

        // Desenlazar de fila
        Nodo p = cabezasFila[fila];
        while (p.derecha != null && p.derecha.columna != columna) p = p.derecha;
        if (p.derecha == null) return false;
        Nodo objetivo = p.derecha;
        p.derecha = objetivo.derecha;

        // Desenlazar de columna
        Nodo q = cabezasCol[columna];
        while (q.abajo != null && q.abajo.fila != fila) q = q.abajo;
        if (q.abajo != null) q.abajo = objetivo.abajo;

        return true;
    }

    /**
     * Elimina todos los nodos que coincidan con los criterios dados.
     *
     * @return cantidad de nodos eliminados.
     */
    public int eliminarPorCriterio(String placa, String color,
                                   String linea, int modelo, String propietario) {
        List<Nodo> encontrados = buscar(placa, color, linea, modelo, propietario);
        int count = 0;
        for (Nodo n : encontrados)
            if (eliminarPorPosicion(n.fila, n.columna)) count++;
        return count;
    }

    // ─────────────────────────────────────────────────────────────
    //  UTILIDADES
    // ─────────────────────────────────────────────────────────────

    /** Devuelve todos los nodos registrados en orden fila-columna. */
    public List<Nodo> obtenerTodos() {
        List<Nodo> lista = new ArrayList<>();
        for (int i = 0; i < MAX_FILAS; i++) {
            Nodo a = cabezasFila[i].derecha;
            while (a != null) { lista.add(a); a = a.derecha; }
        }
        return lista;
    }

    /** Cantidad de nodos actualmente en la matriz. */
    public int contarNodos() {
        int c = 0;
        for (int i = 0; i < MAX_FILAS; i++) {
            Nodo a = cabezasFila[i].derecha;
            while (a != null) { c++; a = a.derecha; }
        }
        return c;
    }

    /** Indica si la posición está dentro del rango válido. */
    public boolean posValida(int fila, int columna) {
        return fila >= 0 && fila < MAX_FILAS &&
               columna >= 0 && columna < MAX_COLS;
    }

    /**
     * Lógica de coincidencia OR entre los campos de un nodo y los criterios.
     * Sólo participan los criterios no nulos / no -1.
     */
    private boolean coincide(Nodo n,
                              String placa, String color,
                              String linea, int modelo, String propietario) {
        boolean alguno = false, match = false;

        if (placa != null) {
            alguno = true;
            if (n.placa != null && n.placa.equalsIgnoreCase(placa)) match = true;
        }
        if (color != null) {
            alguno = true;
            if (n.color != null && n.color.equalsIgnoreCase(color)) match = true;
        }
        if (linea != null) {
            alguno = true;
            if (n.linea != null && n.linea.equalsIgnoreCase(linea)) match = true;
        }
        if (modelo != -1) {
            alguno = true;
            if (n.modelo == modelo) match = true;
        }
        if (propietario != null) {
            alguno = true;
            if (n.propietario != null &&
                n.propietario.equalsIgnoreCase(propietario)) match = true;
        }
        return alguno && match;
    }
}
