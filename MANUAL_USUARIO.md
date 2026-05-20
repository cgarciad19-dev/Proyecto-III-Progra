# Manual de Usuario
## Matriz Ortogonal de Vehículos
**Programación III – Proyecto III**

---

## Tabla de Contenidos

1. [Introducción](#1-introducción)
2. [Requisitos del Sistema](#2-requisitos-del-sistema)
3. [Instalación y Ejecución](#3-instalación-y-ejecución)
4. [Interfaz Principal](#4-interfaz-principal)
5. [Insertar un Vehículo](#5-insertar-un-vehículo)
6. [Buscar Vehículos](#6-buscar-vehículos)
7. [Eliminar Vehículos](#7-eliminar-vehículos)
8. [Ver la Matriz](#8-ver-la-matriz)
9. [Listar Todos los Vehículos](#9-listar-todos-los-vehículos)
10. [Reiniciar el Sistema](#10-reiniciar-el-sistema)
11. [Preguntas Frecuentes](#11-preguntas-frecuentes)

---

## 1. Introducción

El **Sistema de Matriz Ortogonal de Vehículos** es una aplicación de escritorio que permite registrar, consultar y administrar vehículos dentro de una estructura de datos dinámica llamada **lista ortogonal** (o matriz ortogonal).

A diferencia de una matriz convencional, esta estructura **solo ocupa memoria para las celdas que tienen datos**, evitando el desperdicio de memoria que ocurre al reservar espacios que nunca se usan.

Cada posición de la matriz está identificada por una **fila** y una **columna** (ambas de 0 a 9), y puede contener los datos de un vehículo.

---

## 2. Requisitos del Sistema

| Componente | Requisito mínimo |
|---|---|
| Sistema Operativo | Windows 10/11, Linux, macOS 10.14+ |
| Java | JDK 23 o superior |
| Memoria RAM | 256 MB disponibles |
| Almacenamiento | 10 MB |
| Resolución | 1920 × 1080 o superior |

> Para verificar su versión de Java, ejecute en la terminal: `java -version`

---

## 3. Instalación y Ejecución

### Paso 1: Compilar

Abra una terminal en la carpeta `ProyectoIII/` y ejecute:

```bash
mkdir out
javac -d out src/Nodo.java src/MatrizOrtogonal.java src/VentanaPrincipal.java Main.java
```

### Paso 2: Ejecutar

```bash
java -cp out Main
```

### Acceso rápido (Windows)

Haga doble clic en el archivo `compilar_windows.bat` incluido en el proyecto.

### Acceso rápido (Linux / macOS)

```bash
./compilar_linux.sh
```

---

## 4. Interfaz Principal

Al iniciar la aplicación, verá la siguiente distribución:

```
┌─────────────────────────────────────────────────────────┐
│    Matriz Ortogonal de Vehículos      [contador]        │  ← Barra de título
├──────────────┬──────────────────────────────────────────┤
│              │                                          │
│  NAVEGACIÓN  │                                          │
│  Ver Matriz  │         Panel Central                    │
│    Listar    │    (Cuadrícula / Formularios /           │
│              │         Resultados)                      │
│  ACCIONES    │                                          │
│   Insertar   │                                          │
│   Buscar     │                                          │
│   Eliminar   │                                          │
│              │                                          │
│  SISTEMA     │                                          │
│  Reiniciar   │                                          │
├──────────────┴──────────────────────────────────────────┤
│  Barra de estado                                        │  ← Mensajes del sistema
└─────────────────────────────────────────────────────────┘
```

**Elementos de la interfaz:**

- **Barra de título (azul oscuro):** Muestra el nombre de la aplicación, el número de celdas ocupadas y la eficiencia de memoria.
- **Menú lateral (izquierda):** Botones de navegación. Al pasar el cursor, el botón se resalta.
- **Panel central:** Cambia según la opción seleccionada.
- **Barra de estado (inferior):** Mensajes de confirmación, errores y resultados.

---

## 5. Insertar un Vehículo

1. En el menú lateral, haga clic en **➕ Insertar**.
2. Complete el formulario con los siguientes datos:

| Campo | Descripción | Ejemplo |
|---|---|---|
| **Fila** | Número de fila (0 a 9) | `3` |
| **Columna** | Número de columna (0 a 9) | `5` |
| **Placa** | Número de placa del vehículo | `P020GTM` |
| **Color** | Color principal del vehículo | `Azul` |
| **Línea** | Nombre comercial / modelo | `Corolla` |
| **Año/Modelo** | Año de fabricación | `2022` |
| **Propietario** | Nombre completo del dueño | `Juan García` |

3. Haga clic en el botón **Insertar** (verde).

> **Nota:** Si la celda ya está ocupada o la posición está fuera del rango 0-9, aparecerá un mensaje de error y no se realizará la inserción.

---

## 6. Buscar Vehículos

1. En el menú lateral, haga clic en **Buscar**.
2. Ingrese uno o más criterios de búsqueda. Los campos vacíos se ignoran.
3. Haga clic en **Buscar**.

La búsqueda es **multi-criterio OR**: se mostrarán todos los vehículos que coincidan con **al menos uno** de los criterios ingresados.

**Ejemplos:**

- Buscar por color `Rojo` → devuelve todos los vehículos rojos.
- Buscar por propietario `García` + año `2022` → devuelve vehículos que pertenezcan a García **o** que sean del año 2022.

Los resultados se muestran en una tabla con columnas: Fila, Col, Placa, Color, Línea, Año, Propietario.

---

## 7. Eliminar Vehículos

Haga clic en **🗑 Eliminar** en el menú lateral. Hay dos formas de eliminar:

### 7.1 Por Posición

1. Seleccione la pestaña **Por Posición**.
2. Ingrese la **Fila** y la **Columna** del vehículo.
3. Haga clic en **Eliminar por posición**.
4. Se mostrará un cuadro de confirmación con los datos del vehículo. Confirme con **Sí**.

### 7.2 Por Criterio

1. Seleccione la pestaña **Por Criterio**.
2. Ingrese uno o más criterios (igual que en la búsqueda).
3. Haga clic en **Eliminar por criterio**.
4. Se mostrará la cantidad de vehículos a eliminar. Confirme con **Sí**.

>**La eliminación es irreversible.** Verifique los datos antes de confirmar.

---

## 8. Ver la Matriz

Haga clic en **🗺 Ver Matriz** para mostrar la cuadrícula 10 × 10.

- Las **celdas azules** contienen un vehículo (se muestra la placa).
- Las **celdas grises claras** están vacías.
- Al hacer **clic en una celda ocupada** se muestra un cuadro con todos los datos del vehículo.
- Al pasar el cursor sobre una celda ocupada, aparece un **tooltip** con información básica.

El contador en la barra de título se actualiza automáticamente mostrando cuántas celdas están ocupadas y el porcentaje de uso.

---

## 9. Listar Todos los Vehículos

Haga clic en **Listar Todo** para ver en una tabla completa todos los vehículos registrados, ordenados por posición (fila y columna).

---

## 10. Reiniciar el Sistema

Haga clic en **Reiniciar** para borrar todos los registros actuales y cargar nuevamente los 15 vehículos de prueba incluidos por defecto.

> Se pedirá confirmación antes de proceder.

---

## 11. Preguntas Frecuentes

**¿Puedo insertar dos vehículos en la misma posición?**
No. Cada celda solo puede contener un vehículo. Si intenta insertarlo, aparecerá un mensaje de error.

**¿La placa es única en todo el sistema?**
El sistema no fuerza unicidad de placa (podría haber errores de carga de datos), pero sí fuerza unicidad de posición.

**¿Qué pasa si no ingreso ningún criterio en la búsqueda?**
La búsqueda no arrojará resultados, ya que se requiere al menos un criterio.

**¿Los datos se guardan al cerrar la aplicación?**
No. Esta versión trabaja en memoria. Al cerrar, los datos se pierden.

**¿Qué significa el porcentaje de eficiencia?**
Indica qué porcentaje de las 100 celdas posibles está en uso. Una matriz ortogonal es especialmente eficiente cuando ese porcentaje es bajo.

---

*Manual de Usuario – Proyecto III, Programación III*
