@echo off
echo ================================================
echo  Proyecto III - Matriz Ortogonal de Vehiculos
echo ================================================
echo Compilando...
mkdir out 2>nul
javac -d out src\Nodo.java src\MatrizOrtogonal.java src\VentanaPrincipal.java Main.java
if %errorlevel% == 0 (
    echo Compilacion exitosa. Iniciando...
    java -cp out Main
) else (
    echo ERROR: Verifique que tenga JDK instalado.
    pause
)
