package judicial.arbol;

import java.util.ArrayList;
import java.util.List;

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
