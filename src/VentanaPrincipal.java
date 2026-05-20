package src;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

/**
 * Ventana principal — versión simplificada.
 *
 * Layout:
 *   NORTH  → barra de botones
 *   CENTER → CardLayout  (cuadrícula | insertar | buscar | eliminar | resultados)
 *   SOUTH  → barra de estado
 */
public class VentanaPrincipal extends JFrame {

    // ── Colores de botones: fondos pastel, texto NEGRO siempre ────
    private static final Color BTN_VER      = new Color(200, 220, 255); // azul claro
    private static final Color BTN_LISTAR   = new Color(210, 210, 210); // gris
    private static final Color BTN_INSERTAR = new Color(180, 230, 180); // verde claro
    private static final Color BTN_BUSCAR   = new Color(255, 230, 150); // amarillo
    private static final Color BTN_ELIMINAR = new Color(255, 185, 185); // rojo claro
    private static final Color BTN_REINICIAR= new Color(220, 200, 255); // violeta claro
    private static final Color BTN_CANCELAR = new Color(210, 210, 210); // gris

    // Cuadrícula
    private static final Color CELDA_OCUPADA = new Color(100, 149, 237); // azul medio
    private static final Color CELDA_VACIA   = new Color(238, 240, 245); // gris muy claro

    // Fondo general blanco simple
    private static final Color FONDO        = new Color(250, 250, 252);
    private static final Color BORDE_COLOR  = new Color(190, 195, 210);

    // Fuentes
    private static final Font F_BTN   = new Font("Dialog", Font.BOLD,  12);
    private static final Font F_LABEL = new Font("Dialog", Font.BOLD,  12);
    private static final Font F_CAMPO = new Font("Dialog", Font.PLAIN, 12);
    private static final Font F_SMALL = new Font("Dialog", Font.PLAIN, 11);
    private static final Font F_TITULO= new Font("Dialog", Font.BOLD,  13);

    // ── Datos ─────────────────────────────────────────────────────
    private final MatrizOrtogonal matriz = new MatrizOrtogonal();

    // ── Widgets compartidos ───────────────────────────────────────
    private CardLayout        cards;
    private JPanel            cardPanel;
    private JLabel            lblEstado;
    private JLabel            lblContador;
    private JButton[][]       celdas;
    private DefaultTableModel modeloTabla;
    private JTable            tablaResultados;
    private JLabel            lblTituloRes;

    // ─────────────────────────────────────────────────────────────
    public VentanaPrincipal() {
        super("Registro de Vehículos — Matriz Ortogonal");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(860, 580);
        setMinimumSize(new Dimension(780, 500));
        setLocationRelativeTo(null);
        getContentPane().setBackground(FONDO);
        setLayout(new BorderLayout(0, 0));

        add(crearToolbar(),   BorderLayout.NORTH);
        add(crearCentro(),    BorderLayout.CENTER);
        add(crearStatusBar(), BorderLayout.SOUTH);

        cargarDatosPrueba();
        mostrarCarta("GRID");
        setEstado("Listo — " + matriz.contarNodos() + " vehículos cargados.");
    }

    // ═════════════════════════════════════════════════════════════
    //  BARRA DE BOTONES SUPERIOR
    // ═════════════════════════════════════════════════════════════
    private JPanel crearToolbar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(new Color(240, 242, 248));
        bar.setBorder(BorderFactory.createCompoundBorder(
                new MatteBorder(0, 0, 1, 0, BORDE_COLOR),
                new EmptyBorder(6, 8, 6, 10)));

        // Título
        JLabel titulo = new JLabel("Matriz Ortogonal de Vehículos");
        titulo.setFont(F_TITULO);
        titulo.setForeground(new Color(40, 50, 75));

        // Botones de acción
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        btnPanel.setOpaque(false);

        btnPanel.add(boton("Ver Matriz",  BTN_VER,      () -> mostrarCarta("GRID")));
        btnPanel.add(boton("Listar Todo", BTN_LISTAR,   this::mostrarTodos));
        btnPanel.add(sep());
        btnPanel.add(boton("Insertar",    BTN_INSERTAR, () -> mostrarCarta("INSERTAR")));
        btnPanel.add(boton("Buscar",      BTN_BUSCAR,   () -> mostrarCarta("BUSCAR")));
        btnPanel.add(boton("Eliminar",    BTN_ELIMINAR, () -> mostrarCarta("ELIMINAR")));
        btnPanel.add(sep());
        btnPanel.add(boton("Reiniciar",   BTN_REINICIAR,this::reiniciar));

        // Contador de celdas (esquina derecha)
        lblContador = new JLabel();
        lblContador.setFont(F_SMALL);
        lblContador.setForeground(new Color(90, 100, 125));
        actualizarContador();

        bar.add(titulo,    BorderLayout.WEST);
        bar.add(btnPanel,  BorderLayout.CENTER);
        bar.add(lblContador, BorderLayout.EAST);
        return bar;
    }

    /** Botón con fondo pastel y texto negro, siempre legible. */
    private JButton boton(String texto, Color fondo, Runnable accion) {
        JButton b = new JButton(texto);
        b.setFont(F_BTN);
        b.setForeground(Color.BLACK);          // texto negro fijo
        b.setBackground(fondo);
        b.setOpaque(true);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(fondo.darker().darker(), 1),
                new EmptyBorder(4, 10, 4, 10)));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { b.setBackground(fondo.darker()); }
            public void mouseExited (MouseEvent e) { b.setBackground(fondo); }
        });
        b.addActionListener(e -> accion.run());
        return b;
    }

    private Component sep() {
        JSeparator s = new JSeparator(SwingConstants.VERTICAL);
        s.setPreferredSize(new Dimension(1, 22));
        s.setForeground(BORDE_COLOR);
        return s;
    }

    // ═════════════════════════════════════════════════════════════
    //  PANEL CENTRAL — CardLayout
    // ═════════════════════════════════════════════════════════════
    private JPanel crearCentro() {
        cards     = new CardLayout();
        cardPanel = new JPanel(cards);
        cardPanel.setBackground(FONDO);
        cardPanel.add(panelGrid(),       "GRID");
        cardPanel.add(panelInsertar(),   "INSERTAR");
        cardPanel.add(panelBuscar(),     "BUSCAR");
        cardPanel.add(panelEliminar(),   "ELIMINAR");
        cardPanel.add(panelResultados(), "RESULTADOS");
        return cardPanel;
    }

    // ─────────────────────────────────────────────────────────────
    //  CUADRÍCULA 10 × 10
    // ─────────────────────────────────────────────────────────────
    private JPanel panelGrid() {
        JPanel outer = new JPanel(new BorderLayout(0, 6));
        outer.setBackground(FONDO);
        outer.setBorder(new EmptyBorder(10, 12, 8, 12));

        JLabel lbl = new JLabel("Cuadrícula 10 × 10  —  haga clic en una celda ocupada para ver detalles");
        lbl.setFont(F_LABEL);
        lbl.setForeground(new Color(50, 60, 85));
        outer.add(lbl, BorderLayout.NORTH);

        // GridLayout: 1 fila encabezado + 10 filas, 1 col encabezado + 10 cols
        JPanel grid = new JPanel(new GridLayout(
                MatrizOrtogonal.MAX_FILAS + 1,
                MatrizOrtogonal.MAX_COLS  + 1, 2, 2));
        grid.setBackground(new Color(180, 185, 200));
        grid.setBorder(BorderFactory.createLineBorder(BORDE_COLOR));

        // Fila de encabezado de columnas
        grid.add(cabecera(""));
        for (int j = 0; j < MatrizOrtogonal.MAX_COLS; j++)
            grid.add(cabecera("C" + j));

        // Filas de datos
        celdas = new JButton[MatrizOrtogonal.MAX_FILAS][MatrizOrtogonal.MAX_COLS];
        for (int i = 0; i < MatrizOrtogonal.MAX_FILAS; i++) {
            grid.add(cabecera("F" + i));
            for (int j = 0; j < MatrizOrtogonal.MAX_COLS; j++) {
                final int fi = i, fj = j;
                JButton btn = new JButton();
                btn.setFont(new Font("Dialog", Font.PLAIN, 9));
                btn.setOpaque(true);
                btn.setFocusPainted(false);
                btn.setBorderPainted(false);
                btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                btn.addActionListener(e -> verDetalle(fi, fj));
                celdas[i][j] = btn;
                grid.add(btn);
            }
        }

        outer.add(grid, BorderLayout.CENTER);

        // Leyenda
        JPanel ley = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 2));
        ley.setBackground(FONDO);
        ley.add(leyenda(CELDA_OCUPADA, "Ocupada (clic = detalles)"));
        ley.add(leyenda(CELDA_VACIA,   "Vacía"));
        outer.add(ley, BorderLayout.SOUTH);

        return outer;
    }

    private JLabel cabecera(String txt) {
        JLabel l = new JLabel(txt, SwingConstants.CENTER);
        l.setFont(new Font("Dialog", Font.BOLD, 10));
        l.setOpaque(true);
        l.setBackground(new Color(60, 80, 115));
        l.setForeground(Color.WHITE);
        l.setBorder(new EmptyBorder(3, 1, 3, 1));
        return l;
    }

    private JPanel leyenda(Color color, String desc) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        p.setBackground(FONDO);
        JLabel ic = new JLabel("   ");
        ic.setOpaque(true);
        ic.setBackground(color);
        ic.setBorder(BorderFactory.createLineBorder(color.darker()));
        p.add(ic);
        JLabel tx = new JLabel(desc);
        tx.setFont(F_SMALL);
        p.add(tx);
        return p;
    }

    // ─────────────────────────────────────────────────────────────
    //  FORMULARIO INSERTAR
    // ─────────────────────────────────────────────────────────────
    private JPanel panelInsertar() {
        JPanel outer = formulario("Insertar vehículo");

        JTextField tFila  = campo(), tCol   = campo();
        JTextField tPlaca = campo(), tColor = campo();
        JTextField tLinea = campo(), tMod   = campo();
        JTextField tProp  = campo();

        outer.add(grilla(
            new String[]{"Fila (0-9)", "Columna (0-9)", "Placa",
                         "Color", "Línea", "Año", "Propietario"},
            new JComponent[]{tFila, tCol, tPlaca, tColor, tLinea, tMod, tProp}
        ), BorderLayout.CENTER);

        JButton btnGuardar  = boton("Guardar",  BTN_INSERTAR, () -> {});
        JButton btnCancelar = boton("Cancelar", BTN_CANCELAR, () -> mostrarCarta("GRID"));

        btnGuardar.addActionListener(e -> {
            try {
                int fi  = Integer.parseInt(tFila.getText().trim());
                int co  = Integer.parseInt(tCol.getText().trim());
                String placa = tPlaca.getText().trim().toUpperCase();
                String color = tColor.getText().trim();
                String linea = tLinea.getText().trim();
                int    mod   = Integer.parseInt(tMod.getText().trim());
                String prop  = tProp.getText().trim();

                if (placa.isEmpty() || color.isEmpty() || linea.isEmpty() || prop.isEmpty()) {
                    aviso("Complete todos los campos.", "Campos incompletos"); return;
                }
                if (matriz.insertar(fi, co, placa, color, linea, mod, prop)) {
                    setEstado("Vehículo " + placa + " insertado en [" + fi + "][" + co + "].");
                    refrescarGrid();
                    limpiar(tFila, tCol, tPlaca, tColor, tLinea, tMod, tProp);
                    mostrarCarta("GRID");
                } else {
                    aviso("Posición inválida o ya está ocupada.", "Error");
                }
            } catch (NumberFormatException ex) {
                aviso("Fila, columna y año deben ser números enteros.", "Dato inválido");
            }
        });

        outer.add(baraBotones(btnCancelar, btnGuardar), BorderLayout.SOUTH);
        return outer;
    }

    // ─────────────────────────────────────────────────────────────
    //  FORMULARIO BUSCAR
    // ─────────────────────────────────────────────────────────────
    private JPanel panelBuscar() {
        JPanel outer = formulario("Buscar vehículo");

        JLabel hint = new JLabel("Llene uno o más campos. Se muestran resultados que coincidan con cualquier campo (OR).");
        hint.setFont(F_SMALL);
        hint.setForeground(new Color(90, 95, 115));

        JTextField tPlaca = campo(), tColor = campo();
        JTextField tLinea = campo(), tMod   = campo();
        JTextField tProp  = campo();

        JPanel centro = new JPanel(new BorderLayout(0, 8));
        centro.setBackground(FONDO);
        centro.add(hint, BorderLayout.NORTH);
        centro.add(grilla(
            new String[]{"Placa", "Color", "Línea", "Año", "Propietario"},
            new JComponent[]{tPlaca, tColor, tLinea, tMod, tProp}
        ), BorderLayout.CENTER);
        outer.add(centro, BorderLayout.CENTER);

        JButton btnBuscar   = boton("Buscar",   BTN_BUSCAR,   () -> {});
        JButton btnCancelar = boton("Cancelar", BTN_CANCELAR, () -> mostrarCarta("GRID"));

        btnBuscar.addActionListener(e -> {
            List<Nodo> res = matriz.buscar(
                    nulo(tPlaca.getText()), nulo(tColor.getText()),
                    nulo(tLinea.getText()), parseMod(tMod.getText()),
                    nulo(tProp.getText()));
            setEstado("Búsqueda: " + res.size() + " resultado(s).");
            mostrarResultados(res, "Resultados de búsqueda");
        });

        outer.add(baraBotones(btnCancelar, btnBuscar), BorderLayout.SOUTH);
        return outer;
    }

    // ─────────────────────────────────────────────────────────────
    //  FORMULARIO ELIMINAR  (2 pestañas)
    // ─────────────────────────────────────────────────────────────
    private JPanel panelEliminar() {
        JPanel outer = formulario("Eliminar vehículo");

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(F_CAMPO);
        tabs.setBackground(FONDO);

        // ── Pestaña 1: por posición ──────────────────────────────
        JPanel tPos = new JPanel(new BorderLayout(0, 8));
        tPos.setBackground(FONDO);
        tPos.setBorder(new EmptyBorder(10, 0, 0, 0));

        JTextField tF = campo(), tC = campo();
        tPos.add(grilla(
            new String[]{"Fila (0-9)", "Columna (0-9)"},
            new JComponent[]{tF, tC}
        ), BorderLayout.CENTER);

        JButton btnElimPos = boton("Eliminar", BTN_ELIMINAR, () -> {});
        btnElimPos.addActionListener(e -> {
            try {
                int fi = Integer.parseInt(tF.getText().trim());
                int co = Integer.parseInt(tC.getText().trim());
                Nodo n = matriz.buscarPorPosicion(fi, co);
                if (n == null) { aviso("No hay vehículo en [" + fi + "][" + co + "].", "No encontrado"); return; }
                int r = JOptionPane.showConfirmDialog(this,
                        "¿Eliminar: " + n.placa + " — " + n.propietario + "?",
                        "Confirmar", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
                if (r == JOptionPane.YES_OPTION) {
                    matriz.eliminarPorPosicion(fi, co);
                    setEstado("Vehículo [" + fi + "][" + co + "] eliminado.");
                    refrescarGrid(); limpiar(tF, tC); mostrarCarta("GRID");
                }
            } catch (NumberFormatException ex) { aviso("Ingrese números válidos.", "Error"); }
        });

        JPanel bPos = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 4));
        bPos.setBackground(FONDO); bPos.add(btnElimPos);
        tPos.add(bPos, BorderLayout.SOUTH);
        tabs.addTab("Por Posición", tPos);

        // ── Pestaña 2: por criterio ──────────────────────────────
        JPanel tCrit = new JPanel(new BorderLayout(0, 8));
        tCrit.setBackground(FONDO);
        tCrit.setBorder(new EmptyBorder(10, 0, 0, 0));

        JTextField tPl = campo(), tCo = campo(), tLi = campo(), tMo = campo(), tPr = campo();
        tCrit.add(grilla(
            new String[]{"Placa", "Color", "Línea", "Año", "Propietario"},
            new JComponent[]{tPl, tCo, tLi, tMo, tPr}
        ), BorderLayout.CENTER);

        JButton btnElimCrit = boton("Eliminar coincidencias", BTN_ELIMINAR, () -> {});
        btnElimCrit.addActionListener(e -> {
            List<Nodo> prev = matriz.buscar(nulo(tPl.getText()), nulo(tCo.getText()),
                    nulo(tLi.getText()), parseMod(tMo.getText()), nulo(tPr.getText()));
            if (prev.isEmpty()) { aviso("No se encontraron vehículos con esos criterios.", "Sin resultados"); return; }
            int r = JOptionPane.showConfirmDialog(this,
                    "Se eliminarán " + prev.size() + " vehículo(s). ¿Confirmar?",
                    "Confirmar", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (r == JOptionPane.YES_OPTION) {
                int qty = matriz.eliminarPorCriterio(nulo(tPl.getText()), nulo(tCo.getText()),
                        nulo(tLi.getText()), parseMod(tMo.getText()), nulo(tPr.getText()));
                setEstado(qty + " vehículo(s) eliminado(s).");
                refrescarGrid(); limpiar(tPl, tCo, tLi, tMo, tPr); mostrarCarta("GRID");
            }
        });

        JPanel bCrit = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 4));
        bCrit.setBackground(FONDO); bCrit.add(btnElimCrit);
        tCrit.add(bCrit, BorderLayout.SOUTH);
        tabs.addTab("Por Criterio", tCrit);

        outer.add(tabs, BorderLayout.CENTER);

        JButton btnCancelar = boton("Cancelar", BTN_CANCELAR, () -> mostrarCarta("GRID"));
        JPanel bot = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 4));
        bot.setBackground(FONDO); bot.add(btnCancelar);
        outer.add(bot, BorderLayout.SOUTH);
        return outer;
    }

    // ─────────────────────────────────────────────────────────────
    //  PANEL RESULTADOS (tabla)
    // ─────────────────────────────────────────────────────────────
    private JPanel panelResultados() {
        JPanel outer = new JPanel(new BorderLayout(0, 8));
        outer.setBackground(FONDO);
        outer.setBorder(new EmptyBorder(10, 12, 8, 12));

        lblTituloRes = new JLabel("Resultados");
        lblTituloRes.setFont(F_LABEL);
        lblTituloRes.setForeground(new Color(40, 55, 80));
        outer.add(lblTituloRes, BorderLayout.NORTH);

        String[] cols = {"Fila", "Col", "Placa", "Color", "Línea", "Año", "Propietario"};
        modeloTabla = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        JTable tabla = new JTable(modeloTabla);
        tabla.setFont(F_CAMPO);
        tabla.setRowHeight(22);
        tabla.setGridColor(new Color(210, 215, 228));
        tabla.setShowGrid(true);
        tabla.setSelectionBackground(new Color(180, 210, 255));
        tabla.setSelectionForeground(Color.BLACK);

        JTableHeader th = tabla.getTableHeader();
        th.setFont(F_LABEL);
        th.setBackground(new Color(60, 80, 115));
        th.setForeground(Color.WHITE);
        th.setReorderingAllowed(false);

        // Filas alternas
        tabla.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v,
                    boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, v, sel, foc, row, col);
                setForeground(Color.BLACK);
                setBackground(sel ? new Color(180, 210, 255)
                        : (row % 2 == 0 ? Color.WHITE : new Color(243, 245, 252)));
                return this;
            }
        });

        outer.add(new JScrollPane(tabla), BorderLayout.CENTER);

        JButton btnVolver = boton("Volver a la Matriz", BTN_VER, () -> mostrarCarta("GRID"));
        JPanel bot = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 4));
        bot.setBackground(FONDO); bot.add(btnVolver);
        outer.add(bot, BorderLayout.SOUTH);

        this.tablaResultados = tabla;   // guardar referencia para mostrarResultados()
        return outer;
    }

    // ═════════════════════════════════════════════════════════════
    //  BARRA DE ESTADO
    // ═════════════════════════════════════════════════════════════
    private JPanel crearStatusBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(new Color(240, 242, 248));
        bar.setBorder(new MatteBorder(1, 0, 0, 0, BORDE_COLOR));
        lblEstado = new JLabel("Listo");
        lblEstado.setFont(F_SMALL);
        lblEstado.setForeground(new Color(60, 70, 100));
        lblEstado.setBorder(new EmptyBorder(3, 10, 3, 10));
        bar.add(lblEstado, BorderLayout.WEST);
        return bar;
    }

    // ═════════════════════════════════════════════════════════════
    //  LÓGICA DE NAVEGACIÓN
    // ═════════════════════════════════════════════════════════════
    private void mostrarCarta(String nombre) {
        cards.show(cardPanel, nombre);
        if ("GRID".equals(nombre)) refrescarGrid();
    }

    /** Actualiza color y etiqueta de cada celda de la cuadrícula. */
    public void refrescarGrid() {
        for (int i = 0; i < MatrizOrtogonal.MAX_FILAS; i++) {
            for (int j = 0; j < MatrizOrtogonal.MAX_COLS; j++) {
                Nodo n    = matriz.buscarPorPosicion(i, j);
                JButton b = celdas[i][j];
                if (n != null) {
                    String tag = n.placa.length() > 7 ? n.placa.substring(0, 7) : n.placa;
                    b.setText("<html><center>" + tag + "</center></html>");
                    b.setBackground(CELDA_OCUPADA);
                    b.setForeground(Color.WHITE);
                    b.setToolTipText(n.placa + "  |  " + n.linea + " " + n.modelo + "  |  " + n.propietario);
                } else {
                    b.setText("");
                    b.setBackground(CELDA_VACIA);
                    b.setToolTipText("Vacía [" + i + "][" + j + "]");
                }
            }
        }
        actualizarContador();
    }

    private void verDetalle(int fi, int fj) {
        Nodo n = matriz.buscarPorPosicion(fi, fj);
        if (n == null) { setEstado("Celda [" + fi + "][" + fj + "] está vacía."); return; }
        JOptionPane.showMessageDialog(this,
            "<html><table cellpadding=5>" +
            "<tr><td><b>Posición</b></td><td>[" + fi + "][" + fj + "]</td></tr>" +
            "<tr><td><b>Placa</b></td><td>"       + n.placa       + "</td></tr>" +
            "<tr><td><b>Color</b></td><td>"        + n.color       + "</td></tr>" +
            "<tr><td><b>Línea</b></td><td>"        + n.linea       + "</td></tr>" +
            "<tr><td><b>Año</b></td><td>"          + n.modelo      + "</td></tr>" +
            "<tr><td><b>Propietario</b></td><td>"  + n.propietario + "</td></tr>" +
            "</table></html>",
            "Detalle del vehículo", JOptionPane.INFORMATION_MESSAGE);
    }

    private void mostrarResultados(List<Nodo> lista, String titulo) {
        modeloTabla.setRowCount(0);
        for (Nodo n : lista)
            modeloTabla.addRow(new Object[]{
                n.fila, n.columna, n.placa, n.color, n.linea, n.modelo, n.propietario});
        lblTituloRes.setText(titulo + " — " + lista.size() + " registro(s)");
        mostrarCarta("RESULTADOS");
    }

    private void mostrarTodos() {
        List<Nodo> todos = matriz.obtenerTodos();
        setEstado("Total: " + todos.size() + " vehículo(s).");
        mostrarResultados(todos, "Todos los vehículos");
    }

    private void reiniciar() {
        int r = JOptionPane.showConfirmDialog(this,
                "¿Reiniciar la matriz con los datos de prueba originales?",
                "Confirmar reinicio", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (r != JOptionPane.YES_OPTION) return;
        for (Nodo n : matriz.obtenerTodos()) matriz.eliminarPorPosicion(n.fila, n.columna);
        cargarDatosPrueba();
        refrescarGrid();
        setEstado("Matriz reiniciada.");
        mostrarCarta("GRID");
    }

    private void actualizarContador() {
        int ocu = matriz.contarNodos();
        lblContador.setText("Ocupadas: " + ocu + " / 100  ");
    }

    private void setEstado(String msg) { lblEstado.setText(msg); }

    // ═════════════════════════════════════════════════════════════
    //  HELPERS DE LAYOUT
    // ═════════════════════════════════════════════════════════════

    /** Panel base de formulario con título. */
    private JPanel formulario(String titulo) {
        JPanel p = new JPanel(new BorderLayout(0, 10));
        p.setBackground(FONDO);
        p.setBorder(new EmptyBorder(14, 22, 12, 22));
        JLabel lbl = new JLabel(titulo);
        lbl.setFont(F_TITULO);
        lbl.setForeground(new Color(40, 55, 80));
        lbl.setBorder(new EmptyBorder(0, 0, 4, 0));
        p.add(lbl, BorderLayout.NORTH);
        return p;
    }

    /** Grilla de etiqueta:campo usando GridBagLayout. */
    private JPanel grilla(String[] labels, JComponent[] fields) {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(FONDO);
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 4, 4, 8);
        g.anchor = GridBagConstraints.WEST;
        for (int i = 0; i < labels.length; i++) {
            g.gridx = 0; g.gridy = i; g.fill = GridBagConstraints.NONE; g.weightx = 0;
            JLabel l = new JLabel(labels[i] + ":"); l.setFont(F_LABEL);
            p.add(l, g);
            g.gridx = 1; g.fill = GridBagConstraints.HORIZONTAL; g.weightx = 1;
            p.add(fields[i], g);
        }
        return p;
    }

    private JTextField campo() {
        JTextField f = new JTextField(20);
        f.setFont(F_CAMPO);
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDE_COLOR),
                new EmptyBorder(3, 5, 3, 5)));
        return f;
    }

    private JPanel baraBotones(JButton... botones) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 6));
        p.setBackground(FONDO);
        for (JButton b : botones) p.add(b);
        return p;
    }

    // ═════════════════════════════════════════════════════════════
    //  UTILIDADES
    // ═════════════════════════════════════════════════════════════
    private String nulo(String s)   { s = s.trim(); return s.isEmpty() ? null : s; }
    private int parseMod(String s)  { try { return Integer.parseInt(s.trim()); } catch (Exception e) { return -1; } }
    private void limpiar(JTextField... fs) { for (JTextField f : fs) f.setText(""); }
    private void aviso(String msg, String titulo) {
        JOptionPane.showMessageDialog(this, msg, titulo, JOptionPane.WARNING_MESSAGE);
    }

    // ═════════════════════════════════════════════════════════════
    //  DATOS DE PRUEBA
    // ═════════════════════════════════════════════════════════════
    private void cargarDatosPrueba() {
        matriz.insertar(0, 0, "P001ABC", "Rojo",     "Corolla",   2019, "Carlos Gómez");
        matriz.insertar(0, 3, "P002XYZ", "Azul",     "Civic",     2021, "María López");
        matriz.insertar(0, 7, "P003QRS", "Negro",    "Hilux",     2020, "Pedro Ruiz");
        matriz.insertar(1, 1, "P004LMN", "Blanco",   "Tucson",    2022, "Ana García");
        matriz.insertar(1, 5, "P005DEF", "Gris",     "Ranger",    2018, "Luis Pérez");
        matriz.insertar(2, 2, "P006GHI", "Verde",    "CRV",       2023, "Sofía Torres");
        matriz.insertar(3, 4, "P007JKL", "Plateado", "Forester",  2017, "Diego Soto");
        matriz.insertar(4, 0, "P008MNO", "Rojo",     "Outlander", 2020, "Valeria Díaz");
        matriz.insertar(5, 6, "P009PQR", "Azul",     "Corolla",   2021, "Andrés Vega");
        matriz.insertar(6, 2, "P010STU", "Negro",    "Elantra",   2019, "Carmen Ríos");
        matriz.insertar(6, 8, "P011VWX", "Blanco",   "Hilux",     2022, "Roberto Mora");
        matriz.insertar(7, 3, "P012YZA", "Gris",     "Civic",     2020, "Isabel Fuentes");
        matriz.insertar(8, 1, "P013BCD", "Verde",    "RAV4",      2023, "Miguel Herrera");
        matriz.insertar(8, 7, "P014EFG", "Plateado", "Tucson",    2018, "Laura Jiménez");
        matriz.insertar(9, 5, "P015HIJ", "Rojo",     "Ranger",    2021, "Jorge Castillo");
    }
}
