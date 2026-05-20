# Manual Técnico
## Matriz Ortogonal de Vehículos
**Programación III – Proyecto III**

---

## Tabla de Contenidos

1. [Descripción General](#1-descripción-general)
2. [Tecnologías y Entorno](#2-tecnologías-y-entorno)
3. [Arquitectura del Proyecto](#3-arquitectura-del-proyecto)
4. [Estructura de Archivos](#4-estructura-de-archivos)
5. [Estructura de Datos: Matriz Ortogonal](#5-estructura-de-datos-matriz-ortogonal)
6. [Documentación de Clases](#6-documentación-de-clases)
7. [Algoritmos Principales](#7-algoritmos-principales)
8. [Capa de Presentación (Swing)](#8-capa-de-presentación-swing)
9. [Flujo de Datos](#9-flujo-de-datos)
10. [Compilación y Empaquetado](#10-compilación-y-empaquetado)
11. [Posibles Mejoras Futuras](#11-posibles-mejoras-futuras)

---

## 1. Descripción General

El proyecto implementa una **matriz ortogonal** (también denominada lista ortogonal o lista cruzada), que es una estructura de datos que permite representar matrices dispersas de forma eficiente mediante listas enlazadas.

En lugar de reservar memoria para todos los elementos posibles de una matriz N×M, la lista ortogonal **solo asigna nodos para los elementos no vacíos**, vinculando cada nodo simultáneamente a la lista enlazada de su fila y a la lista enlazada de su columna.

**Problema que resuelve:**

> Una matriz de 10×10 reserva 100 espacios de memoria. Si solo 15 están ocupados, 85 espacios son desperdicio. Con listas ortogonales solo se usan 15 nodos.

---

## 2. Tecnologías y Entorno

| Elemento | Detalle |
|---|---|
| Lenguaje | Java 11+ |
| Interfaz gráfica | Java Swing (javax.swing) |
| Gestión de layout | BorderLayout, CardLayout, GridBagLayout, GridLayout, BoxLayout |
| Herramienta de compilación | `javac` (JDK) |
| Paradigma | Orientado a Objetos |
| Estilo de código | Javadoc en todas las clases públicas |

---

## 3. Arquitectura del Proyecto

El proyecto sigue una separación en dos capas:

```
┌────────────────────────────────┐
│   CAPA DE PRESENTACIÓN         │
│   VentanaPrincipal.java        │  ← Swing UI
└─────────────┬──────────────────┘
              │  usa
┌─────────────▼──────────────────┐
│   CAPA DE DATOS / LÓGICA       │
│   MatrizOrtogonal.java         │  ← Operaciones CRUD
│   Nodo.java                    │  ← Estructura del nodo
└────────────────────────────────┘
```

`VentanaPrincipal` conoce a `MatrizOrtogonal` pero **no accede directamente a los nodos internos** salvo en lectura (para mostrarlos). Toda modificación de la estructura pasa por los métodos públicos de `MatrizOrtogonal`.

---

## 4. Estructura de Archivos

```
ProyectoIII/
│
├── Main.java                    ← Punto de entrada; lanza el EDT de Swing
│
├── src/
│   ├── Nodo.java                ← Clase del nodo (datos + punteros)
│   ├── MatrizOrtogonal.java     ← Estructura ortogonal (insertar/buscar/eliminar)
│   └── VentanaPrincipal.java    ← Ventana Swing principal (UI completa)
│
├── MANUAL_USUARIO.md            ← Documentación para el usuario final
├── MANUAL_TECNICO.md            ← Este documento
├── compilar_windows.bat
└── compilar_linux.sh
```

---

## 5. Estructura de Datos: Matriz Ortogonal

### 5.1 Representación interna

La clase `MatrizOrtogonal` mantiene dos arreglos de nodos **centinela**:

```
cabezasFila[0]  →  Nodo(0,1)  →  Nodo(0,4)  →  Nodo(0,7)  →  null
cabezasFila[1]  →  Nodo(1,2)  →  Nodo(1,6)  →  null
...
cabezasFila[9]  →  null

cabezasCol[0]   →  Nodo(0,0)  →  Nodo(3,0)  →  Nodo(8,0)  →  null
cabezasCol[1]   →  Nodo(1,1)  →  null
...
```

Cada nodo real aparece **dos veces en las listas**: una vez en la lista de su fila y otra en la lista de su columna. No se duplican datos; el mismo objeto está enlazado por ambos lados.

### 5.2 Campos de un Nodo

```
┌─────────────────────────────────┐
│  fila, columna  (posición)      │
│  placa, color, linea            │
│  modelo, propietario            │  ← Datos del vehículo
├─────────────────────────────────┤
│  →  derecha  (mismo fila)       │
│  ↓  abajo    (misma columna)    │  ← Punteros ortogonales
└─────────────────────────────────┘
```

### 5.3 Complejidades

| Operación | Complejidad promedio |
|---|---|
| Insertar | O(n\_fila + n\_col) |
| Buscar por posición | O(n\_fila) |
| Buscar multi-criterio | O(N) donde N = nodos totales |
| Eliminar por posición | O(n\_fila + n\_col) |
| Eliminar por criterio | O(N) |

Donde `n_fila` y `n_col` son los nodos en la fila/columna objetivo, y `N` es el total de nodos en la matriz. En el peor caso N = MAX_FILAS × MAX_COLS = 100.

---

## 6. Documentación de Clases

### 6.1 `Nodo`

**Paquete:** `src`

Representa un elemento de la matriz ortogonal. Es la unidad mínima de almacenamiento.

#### Atributos

| Atributo | Tipo | Descripción |
|---|---|---|
| `placa` | `String` | Número de placa del vehículo |
| `color` | `String` | Color del vehículo |
| `linea` | `String` | Línea / nombre comercial |
| `modelo` | `int` | Año de fabricación |
| `propietario` | `String` | Nombre del propietario |
| `fila` | `int` | Índice de fila en la matriz |
| `columna` | `int` | Índice de columna en la matriz |
| `derecha` | `Nodo` | Puntero al siguiente nodo en la misma fila |
| `abajo` | `Nodo` | Puntero al siguiente nodo en la misma columna |

#### Constructor

```java
public Nodo(int fila, int columna, String placa, String color,
            String linea, int modelo, String propietario)
```

---

### 6.2 `MatrizOrtogonal`

**Paquete:** `src`

Implementa la estructura de lista ortogonal. Expone las operaciones CRUD sobre los nodos.

#### Constantes

| Constante | Valor | Descripción |
|---|---|---|
| `MAX_FILAS` | 10 | Número máximo de filas |
| `MAX_COLS` | 10 | Número máximo de columnas |

#### Métodos públicos

```java
boolean insertar(int fila, int columna, String placa, String color,
                 String linea, int modelo, String propietario)
```
Inserta un nodo. Retorna `false` si la posición es inválida o ya está ocupada.

---

```java
Nodo buscarPorPosicion(int fila, int columna)
```
Retorna el nodo en (fila, columna) o `null` si no existe.

---

```java
List<Nodo> buscar(String placa, String color, String linea,
                  int modelo, String propietario)
```
Búsqueda OR multi-criterio. Los parámetros `null` o `-1` se ignoran. Recorre todos los nodos de la estructura.

---

```java
boolean eliminarPorPosicion(int fila, int columna)
```
Desenlaza el nodo de ambas listas (fila y columna). Retorna `false` si no existe.

---

```java
int eliminarPorCriterio(String placa, String color, String linea,
                        int modelo, String propietario)
```
Llama a `buscar()` y luego elimina cada resultado. Retorna la cantidad eliminada.

---

```java
List<Nodo> obtenerTodos()
```
Recorre todas las listas de fila y devuelve todos los nodos en orden fila-columna.

---

```java
int contarNodos()
```
Retorna el total de nodos actualmente en la estructura.

---

```java
boolean posValida(int fila, int columna)
```
Valida que la posición esté dentro del rango [0, MAX_FILAS) × [0, MAX_COLS).

---

### 6.3 `VentanaPrincipal`

**Paquete:** `src`  
**Extiende:** `javax.swing.JFrame`

Ventana Swing principal. Contiene todos los sub-paneles de la UI y coordina las interacciones del usuario con `MatrizOrtogonal`.

#### Layout general

```
JFrame (BorderLayout)
├── NORTH  → crearHeader()         JPanel con título y contador
├── WEST   → crearSidebar()        JPanel con botones de menú (BoxLayout vertical)
├── CENTER → crearCentro()         JPanel con CardLayout
│   ├── "GRID"       → crearPanelGrid()        Cuadrícula 10×10
│   ├── "INSERTAR"   → crearPanelInsertar()    Formulario de inserción
│   ├── "BUSCAR"     → crearPanelBuscar()      Formulario de búsqueda
│   ├── "ELIMINAR"   → crearPanelEliminar()    Formulario con JTabbedPane
│   └── "RESULTADOS" → crearPanelResultados()  JTable con resultados
└── SOUTH  → crearStatusBar()      Barra de estado
```

#### Métodos relevantes

| Método | Responsabilidad |
|---|---|
| `refrescarGrid()` | Actualiza colores y texto de cada celda de la cuadrícula |
| `mostrarCarta(String)` | Cambia el panel visible usando `CardLayout` |
| `mostrarResultados(List, String)` | Carga datos en `DefaultTableModel` y muestra la tabla |
| `infoNodo(int, int)` | Muestra `JOptionPane` con detalle del vehículo en esa celda |
| `cargarDatosPrueba()` | Inserta 15 vehículos iniciales en la matriz |
| `setEstado(String, boolean)` | Actualiza texto y color de la barra de estado |

---

### 6.4 `Main`

**Clase principal** (paquete raíz).

```java
public static void main(String[] args) {
    UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
    SwingUtilities.invokeLater(() -> new VentanaPrincipal().setVisible(true));
}
```

Configura el Look & Feel nativo y lanza la ventana en el **Event Dispatch Thread (EDT)**, que es el hilo de Swing. Es obligatorio iniciar la UI desde el EDT para evitar condiciones de carrera.

---

## 7. Algoritmos Principales

### 7.1 Inserción

```
insertar(fila, col, datos):
  1. Validar rango de posición
  2. Verificar que (fila, col) esté vacía
  3. Crear nuevo Nodo
  4. Recorrer cabezasFila[fila].derecha mientras col_actual < col
     → Insertar nuevo entre p y p.derecha
  5. Recorrer cabezasCol[col].abajo mientras fila_actual < fila
     → Insertar nuevo entre q y q.abajo
```

### 7.2 Búsqueda por posición

```
buscarPorPosicion(fila, col):
  1. Iniciar en cabezasFila[fila].derecha
  2. Recorrer hasta encontrar columna == col
  3. Retornar nodo o null
```

### 7.3 Eliminación por posición

```
eliminarPorPosicion(fila, col):
  1. Recorrer lista de fila hasta el nodo previo (col_previo.derecha.columna == col)
  2. Desenlazar: previo.derecha = objetivo.derecha
  3. Recorrer lista de columna hasta el nodo previo (fila_previo.abajo.fila == fila)
  4. Desenlazar: previo.abajo = objetivo.abajo
```

### 7.4 Búsqueda multi-criterio (OR)

```
buscar(placa, color, linea, modelo, propietario):
  resultado = []
  para cada fila i de 0 a MAX_FILAS-1:
    nodo = cabezasFila[i].derecha
    mientras nodo != null:
      si coincide(nodo, criterios): agregar nodo a resultado
      nodo = nodo.derecha
  retornar resultado

coincide(nodo, criterios):
  alguno_activo = false
  para cada criterio no nulo:
    alguno_activo = true
    si nodo.campo == criterio: retornar true
  retornar false (ninguno coincidió)
```

---

## 8. Capa de Presentación (Swing)

### Paleta de colores

| Constante | Color (hex) | Uso |
|---|---|---|
| `C_SIDEBAR` | `#283750` | Fondo del menú lateral y header |
| `C_ACENTO` | `#4378D2` | Botones primarios, celdas ocupadas |
| `C_FONDO` | `#F5F6FA` | Fondo general de los formularios |
| `C_VERDE` | `#2EA050` | Botón Insertar |
| `C_ROJO` | `#C83737` | Botones Eliminar |
| `C_VACIO` | `#E6E8F0` | Celdas vacías en la cuadrícula |

### Tipografía

| Constante | Descripción |
|---|---|
| `F_TITULO` | Segoe UI Bold 13 – etiquetas de formulario, encabezados de tabla |
| `F_NORMAL` | Segoe UI Plain 12 – campos de texto, contenido general |
| `F_SMALL` | Segoe UI Plain 11 – barra de estado, leyenda, hints |

### Patrón CardLayout

El panel central usa `CardLayout` con cinco cartas nombradas. El método `mostrarCarta(String nombre)` centraliza todos los cambios de vista:

```java
cards.show(cardPanel, "GRID");       // Cuadrícula
cards.show(cardPanel, "INSERTAR");   // Formulario insertar
cards.show(cardPanel, "BUSCAR");     // Formulario buscar
cards.show(cardPanel, "ELIMINAR");   // Formulario eliminar
cards.show(cardPanel, "RESULTADOS"); // Tabla de resultados
```

---

## 9. Flujo de Datos

### Insertar

```
Usuario llena formulario
  → btnOk.actionListener
    → validar campos
      → MatrizOrtogonal.insertar(...)
        → nodo creado y enlazado en lista-fila y lista-columna
      → VentanaPrincipal.refrescarGrid()
        → celda[i][j] cambia color y texto
      → setEstado("✔ Insertado")
```

### Buscar

```
Usuario ingresa criterios
  → btnBuscar.actionListener
    → MatrizOrtogonal.buscar(...)
      → recorre todas las listas de fila
      → retorna List<Nodo>
    → mostrarResultados(lista, titulo)
      → modeloTabla.addRow(...)  para cada nodo
      → CardLayout muestra "RESULTADOS"
```

### Eliminar por criterio

```
Usuario ingresa criterios
  → btnElimCrit.actionListener
    → MatrizOrtogonal.buscar(...)  ← vista previa
    → JOptionPane confirmación
    → MatrizOrtogonal.eliminarPorCriterio(...)
      → llama buscar() internamente
      → eliminarPorPosicion() para cada resultado
    → refrescarGrid()
```

---

## 10. Compilación y Empaquetado

### Compilación manual

```bash
mkdir out
javac -d out src/Nodo.java src/MatrizOrtogonal.java src/VentanaPrincipal.java Main.java
java -cp out Main
```

### Scripts incluidos

**`compilar_windows.bat`**
```bat
@echo off
mkdir out 2>nul
javac -d out src\Nodo.java src\MatrizOrtogonal.java src\VentanaPrincipal.java Main.java
java -cp out Main
```

**`compilar_linux.sh`**
```bash
#!/bin/bash
mkdir -p out
javac -d out src/Nodo.java src/MatrizOrtogonal.java src/VentanaPrincipal.java Main.java
java -cp out Main
```

### Generar JAR ejecutable (opcional)

```bash
# Después de compilar:
echo "Main-Class: Main" > manifest.txt
jar cfm ProyectoIII.jar manifest.txt -C out .
java -jar ProyectoIII.jar
```

---

## 11. Posibles Mejoras Futuras

| Mejora | Descripción |
|---|---|
| Persistencia | Serialización a JSON/XML o base de datos SQLite para guardar datos entre sesiones |
| Placa única | Validar que no existan dos nodos con la misma placa |
| Búsqueda parcial | Usar `contains()` o expresiones regulares en lugar de `equalsIgnoreCase()` |
| Redimensionamiento | Permitir matrices de dimensión variable en lugar de fija 10×10 |
| Exportar | Generar reportes en PDF o CSV con los datos actuales |
| Pruebas unitarias | Agregar JUnit 5 para cubrir los métodos de `MatrizOrtogonal` |
| Historial de operaciones | Pila (stack) para deshacer inserciones y eliminaciones |

---

## Referencias

- Weiss, M. A. (2012). *Data Structures and Algorithm Analysis in Java* (3.ª ed.). Pearson.
- Oracle. (2024). *Java Swing Tutorial*. https://docs.oracle.com/javase/tutorial/uiswing/
- Wikipedia. (s.f.). *Sparse matrix*. https://en.wikipedia.org/wiki/Sparse_matrix

---

*Manual Técnico – Proyecto III, Programación III*
