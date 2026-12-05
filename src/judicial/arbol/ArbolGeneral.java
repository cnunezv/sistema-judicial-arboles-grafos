package judicial.arbol;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import java.util.function.Function;

import judicial.modelo.Identificable;

/**
 * Árbol general (cada nodo puede tener cualquier cantidad de hijos).
 * Los nodos se identifican por el código de su dato, que no se puede repetir.
 */
public class ArbolGeneral<T extends Identificable> {

    private NodoArbol<T> raiz;
    private int tamano;

    // ------------------------------------------------------------------ creación e inserción

    public void crearRaiz(T dato) {
        if (raiz != null) {
            throw new IllegalStateException("El árbol ya tiene raíz: " + raiz.getDato().getCodigo());
        }
        raiz = new NodoArbol<>(dato);
        tamano = 1;
    }

    /**
     * Inserta un dato como hijo del nodo cuyo código es codigoPadre.
     * En un árbol general la posición la decide el padre, no un criterio de orden.
     */
    public NodoArbol<T> insertar(String codigoPadre, T dato) {
        if (raiz == null) {
            throw new IllegalStateException("Primero se debe crear la raíz");
        }
        NodoArbol<T> padre = buscarObligatorio(codigoPadre);
        if (buscar(dato.getCodigo()) != null) {
            throw new IllegalArgumentException("Ya existe un elemento con el código " + dato.getCodigo());
        }
        NodoArbol<T> nuevo = new NodoArbol<>(dato);
        padre.agregarHijo(nuevo);
        tamano++;
        return nuevo;
    }

    // ------------------------------------------------------------------ búsqueda

    /** Busca un nodo por código recorriendo el árbol en profundidad. Retorna null si no existe. */
    public NodoArbol<T> buscar(String codigo) {
        if (codigo == null || raiz == null) {
            return null;
        }
        return buscarDesde(raiz, codigo.trim().toUpperCase());
    }

    private NodoArbol<T> buscarDesde(NodoArbol<T> actual, String codigo) {
        if (actual.getDato().getCodigo().equals(codigo)) {
            return actual;
        }
        for (NodoArbol<T> hijo : actual.getHijos()) {
            NodoArbol<T> encontrado = buscarDesde(hijo, codigo);
            if (encontrado != null) {
                return encontrado;
            }
        }
        return null;
    }

    public NodoArbol<T> buscarObligatorio(String codigo) {
        NodoArbol<T> nodo = buscar(codigo);
        if (nodo == null) {
            throw new IllegalArgumentException("No existe un elemento con el código " + codigo);
        }
        return nodo;
    }

    public boolean existe(String codigo) {
        return buscar(codigo) != null;
    }

    // ------------------------------------------------------------------ consultas de relación

    public List<T> hijosDe(String codigo) {
        List<T> resultado = new ArrayList<>();
        for (NodoArbol<T> hijo : buscarObligatorio(codigo).getHijos()) {
            resultado.add(hijo.getDato());
        }
        return resultado;
    }

    /** Retorna el padre directo, o null si el código corresponde a la raíz. */
    public T padreDe(String codigo) {
        NodoArbol<T> padre = buscarObligatorio(codigo).getPadre();
        return padre == null ? null : padre.getDato();
    }

    /** Nivel = cantidad de saltos desde la raíz. La raíz está en el nivel 0. */
    public int nivelDe(String codigo) {
        int nivel = 0;
        NodoArbol<T> actual = buscarObligatorio(codigo);
        while (actual.getPadre() != null) {
            actual = actual.getPadre();
            nivel++;
        }
        return nivel;
    }

    /** Altura del árbol completo. Un árbol con solo la raíz tiene altura 0; vacío, -1. */
    public int altura() {
        return raiz == null ? -1 : alturaDe(raiz);
    }

    /** Altura del subárbol que empieza en el código dado. */
    public int alturaSubarbol(String codigo) {
        return alturaDe(buscarObligatorio(codigo));
    }

    private int alturaDe(NodoArbol<T> nodo) {
        int mayor = -1;
        for (NodoArbol<T> hijo : nodo.getHijos()) {
            mayor = Math.max(mayor, alturaDe(hijo));
        }
        return mayor + 1;   // una hoja da -1 + 1 = 0
    }

    // ------------------------------------------------------------------ eliminación y traslado

    /**
     * Política de eliminación: solo se eliminan nodos sin hijos.
     * En un sistema judicial no se puede borrar un proceso que todavía tiene expedientes o
     * documentos, porque se perderían piezas del archivo. Primero hay que eliminar o trasladar
     * sus descendientes.
     */
    public T eliminar(String codigo) {
        NodoArbol<T> nodo = buscarObligatorio(codigo);
        if (nodo.esRaiz()) {
            throw new IllegalStateException("No se puede eliminar la raíz del árbol");
        }
        if (!nodo.esHoja()) {
            throw new IllegalStateException("No se puede eliminar " + nodo.getDato().getCodigo() + ": tiene "
                    + nodo.getHijos().size() + " elemento(s) dependiente(s). Elimine o traslade primero sus hijos.");
        }
        nodo.getPadre().quitarHijo(nodo);
        tamano--;
        return nodo.getDato();
    }

    /**
     * Traslada un nodo, con todo su subárbol, para que quede bajo otro padre.
     * No se permite mover un nodo dentro de sus propios descendientes porque se formaría un ciclo.
     */
    public void mover(String codigo, String codigoNuevoPadre) {
        NodoArbol<T> nodo = buscarObligatorio(codigo);
        NodoArbol<T> nuevoPadre = buscarObligatorio(codigoNuevoPadre);
        if (nodo.esRaiz()) {
            throw new IllegalStateException("No se puede mover la raíz");
        }
        for (NodoArbol<T> n = nuevoPadre; n != null; n = n.getPadre()) {
            if (n == nodo) {
                throw new IllegalArgumentException("No se puede mover un elemento dentro de sí mismo o de sus descendientes");
            }
        }
        nodo.getPadre().quitarHijo(nodo);
        nuevoPadre.agregarHijo(nodo);
    }

    // ------------------------------------------------------------------ recorridos

    /**
     * Preorden (recorrido en profundidad): primero el nodo y después, de izquierda a derecha,
     * cada uno de sus subárboles completos. Sale en el orden en que se lee un expediente:
     * juzgado, su primer proceso con todo su contenido, luego el segundo proceso, etc.
     */
    public List<T> preorden() {
        List<T> resultado = new ArrayList<>();
        if (raiz != null) {
            preorden(raiz, resultado);
        }
        return resultado;
    }

    private void preorden(NodoArbol<T> nodo, List<T> resultado) {
        resultado.add(nodo.getDato());
        for (NodoArbol<T> hijo : nodo.getHijos()) {
            preorden(hijo, resultado);
        }
    }

    /**
     * Postorden: primero todos los hijos y al final el padre. Es el orden en que habría que
     * archivar o eliminar: los documentos antes que sus actuaciones, éstas antes que el expediente.
     */
    public List<T> postorden() {
        List<T> resultado = new ArrayList<>();
        if (raiz != null) {
            postorden(raiz, resultado);
        }
        return resultado;
    }

    private void postorden(NodoArbol<T> nodo, List<T> resultado) {
        for (NodoArbol<T> hijo : nodo.getHijos()) {
            postorden(hijo, resultado);
        }
        resultado.add(nodo.getDato());
    }

    /**
     * Recorrido por niveles (en anchura): usa una cola. Sale primero la raíz, después todos los
     * juzgados, después todos los procesos, y así. Cada lista del resultado es un nivel.
     */
    public List<List<T>> porNiveles() {
        List<List<T>> niveles = new ArrayList<>();
        if (raiz == null) {
            return niveles;
        }
        Queue<NodoArbol<T>> cola = new ArrayDeque<>();
        cola.offer(raiz);
        while (!cola.isEmpty()) {
            int cantidadEnEsteNivel = cola.size();
            List<T> nivel = new ArrayList<>();
            for (int i = 0; i < cantidadEnEsteNivel; i++) {
                NodoArbol<T> actual = cola.poll();
                nivel.add(actual.getDato());
                for (NodoArbol<T> hijo : actual.getHijos()) {
                    cola.offer(hijo);
                }
            }
            niveles.add(nivel);
        }
        return niveles;
    }

    /** Camino desde la raíz hasta el nodo, subiendo por las referencias al padre. */
    public List<T> rutaDesdeRaiz(String codigo) {
        List<T> ruta = new ArrayList<>();
        for (NodoArbol<T> n = buscarObligatorio(codigo); n != null; n = n.getPadre()) {
            ruta.add(0, n.getDato());
        }
        return ruta;
    }

    // ------------------------------------------------------------------ representación visual

    /** Dibuja el árbol en texto con líneas ├── └── │, empezando en la raíz. */
    public String dibujar(Function<T, String> etiqueta) {
        return raiz == null ? "(árbol vacío)" : dibujar(raiz.getDato().getCodigo(), etiqueta);
    }

    /** Dibuja solo el subárbol que empieza en el código dado. */
    public String dibujar(String codigo, Function<T, String> etiqueta) {
        NodoArbol<T> inicio = buscarObligatorio(codigo);
        StringBuilder sb = new StringBuilder(etiqueta.apply(inicio.getDato())).append('\n');
        List<NodoArbol<T>> hijos = inicio.getHijos();
        for (int i = 0; i < hijos.size(); i++) {
            dibujar(hijos.get(i), "", i == hijos.size() - 1, etiqueta, sb);
        }
        return sb.toString();
    }

    private void dibujar(NodoArbol<T> nodo, String prefijo, boolean esUltimo, Function<T, String> etiqueta, StringBuilder sb) {
        sb.append(prefijo).append(esUltimo ? "└── " : "├── ").append(etiqueta.apply(nodo.getDato())).append('\n');
        String prefijoHijos = prefijo + (esUltimo ? "    " : "│   ");
        List<NodoArbol<T>> hijos = nodo.getHijos();
        for (int i = 0; i < hijos.size(); i++) {
            dibujar(hijos.get(i), prefijoHijos, i == hijos.size() - 1, etiqueta, sb);
        }
    }

    // ------------------------------------------------------------------ datos generales

    public NodoArbol<T> getRaiz() {
        return raiz;
    }

    public int tamano() {
        return tamano;
    }

    public boolean estaVacio() {
        return raiz == null;
    }
}
