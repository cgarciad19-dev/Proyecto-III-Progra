#!/bin/bash
echo "Compilando Proyecto III..."
mkdir -p out
javac -d out src/Nodo.java src/MatrizOrtogonal.java src/VentanaPrincipal.java Main.java
if [ $? -eq 0 ]; then
    echo "OK. Iniciando..."
    java -cp out Main
else
    echo "Error de compilacion."
fi
