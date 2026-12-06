# Sistema Judicial: árboles y grafos

Actividad de aprendizaje de la Unidad 4 (examen final) de Estructuras de Datos, Universidad de Cartagena.
Caso 14: Sistema Judicial.

- Estudiante: Carlos Andrés Núñez Vargas, código 7502510027
- Docente: John Carlos Arrieta Arrieta
- Programa: Ingeniería de Software, grupo A1

## El problema

La aplicación organiza el Distrito Judicial de Cartagena y las relaciones entre los procesos.

- **Árbol (jerarquía judicial):** Distrito > Juzgado > Proceso > Expediente > Actuación > Documento.
  Cada elemento pertenece a un solo padre, por eso es un árbol. Es un árbol general porque un juzgado
  puede tener muchos procesos y un proceso varios expedientes.
- **Grafo (red de vínculos):** procesos, personas y evidencias unidos por vínculos como demandante,
  testigo, apoderado, evidencia aportada o proceso conexo. Una persona puede estar en varios procesos y
  un proceso tiene muchas personas, así que no hay una jerarquía: es un grafo no dirigido y no ponderado.
- **Integración:** cada proceso registrado en el árbol también es un vértice del grafo (el mismo objeto).
  Si se elimina del árbol, sale de la red con sus vínculos.

## Estructura del proyecto

```
src/judicial
├── Main.java                      punto de entrada
├── modelo/                        entidades: ElementoJudicial, Persona, Evidencia, tipos
├── arbol/                         NodoArbol<T> y ArbolGeneral<T> (implementación propia)
├── grafo/                         Arista<T> y GrafoNoDirigido<T> (lista de adyacencia propia)
├── servicio/SistemaJudicial.java  une el árbol y el grafo
├── datos/DatosPrueba.java         23 nodos, 21 vértices y 24 vínculos
├── ui/                            Consola y MenuJudicial
└── pruebas/PruebasSistema.java    61 pruebas automáticas
```

## Operaciones

Árbol: registrar, buscar, modificar, eliminar (solo elementos sin dependientes), trasladar un proceso a
otro juzgado, hijos, padre, nivel, altura, recorridos preorden, postorden y por niveles, y dibujo en texto.

Grafo: registrar personas y evidencias, crear y eliminar vínculos, ver vínculos y grado, verificar vínculo
directo, eliminar un elemento con sus vínculos, BFS (cola), DFS (recursivo), ruta de vinculación más corta
(BFS) y redes de casos vinculados (componentes conexos).

## Cómo ejecutar (Java 17 o superior)

```
# Linux / macOS
javac -encoding UTF-8 -d out $(find src -name "*.java")

# Windows
dir /s /b src\*.java > fuentes.txt && javac -encoding UTF-8 -d out @fuentes.txt

java -cp out judicial.Main                      # aplicación
java -cp out judicial.pruebas.PruebasSistema    # pruebas
```

En VS Code basta con abrir la carpeta y usar **Run** sobre `Main.java`.

## Video de sustentación

https://youtu.be/t1d12B-NNcA

## Informe

[Informe del proyecto (PDF)](docs/Informe_U4_Sistema_Judicial.pdf)

## Diagramas

Jerarquía judicial (datos de prueba):

![Árbol](docs/arbol-jerarquia.png)

Red de vínculos (datos de prueba):

![Grafo](docs/grafo-red-vinculos.png)

Diagrama de clases:

![Clases](docs/diagrama-clases.png)
