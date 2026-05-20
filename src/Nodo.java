package src;

/**
 * Nodo de la Matriz Ortogonal.
 *
 * <p>Cada instancia representa una celda ocupada en la matriz dinámica.
 * Contiene los datos de un vehículo y dos punteros que lo integran
 * simultáneamente en la lista enlazada de su fila y en la lista
 * enlazada de su columna.</p>
 *
 * <pre>
 *   ... ← [nodo] → ...    (eje horizontal / fila)
 *            ↕
 *          [nodo]          (eje vertical / columna)
 * </pre>
 */
public class Nodo {

    // ── Datos del vehículo ────────────────────────────────────────
    /** Número de placa del vehículo (identificador único sugerido). */
    public String placa;
    /** Color predominante del vehículo. */
    public String color;
    /** Línea / modelo comercial (ej. Corolla, Hilux). */
    public String linea;
    /** Año de fabricación del vehículo. */
    public int    modelo;
    /** Nombre completo del propietario registrado. */
    public String propietario;

    // ── Posición en la matriz ─────────────────────────────────────
    /** Índice de fila dentro de la matriz (0 … MAX_FILAS-1). */
    public int fila;
    /** Índice de columna dentro de la matriz (0 … MAX_COLS-1). */
    public int columna;

    // ── Punteros ortogonales ──────────────────────────────────────
    /** Siguiente nodo en la misma fila (mayor columna). */
    public Nodo derecha;
    /** Siguiente nodo en la misma columna (mayor fila). */
    public Nodo abajo;

    /**
     * Constructor completo.
     *
     * @param fila        posición de fila
     * @param columna     posición de columna
     * @param placa       placa del vehículo
     * @param color       color del vehículo
     * @param linea       línea / nombre comercial
     * @param modelo      año del vehículo
     * @param propietario nombre del propietario
     */
    public Nodo(int fila, int columna,
                String placa, String color,
                String linea, int modelo, String propietario) {
        this.fila        = fila;
        this.columna     = columna;
        this.placa       = placa;
        this.color       = color;
        this.linea       = linea;
        this.modelo      = modelo;
        this.propietario = propietario;
        this.derecha     = null;
        this.abajo       = null;
    }

    /** Representación corta para tablas y listas. */
    @Override
    public String toString() {
        return "[" + fila + "][" + columna + "] " + placa +
               " | " + linea + " " + modelo +
               " | " + propietario;
    }
}
