package judicial.arbol;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Nodo de un árbol general. Guarda un dato, una referencia a su padre y la lista de sus hijos.
 * Se usa una lista porque un juzgado puede tener muchos procesos, un proceso varios expedientes,
 * etc.: no hay un límite de dos hijos como en un árbol binario.
 */
public class NodoArbol<T> {

    private T dato;
    private NodoArbol<T> padre;
    private final List<NodoArbol<T>> hijos = new ArrayList<>();

    public NodoArbol(T dato) {
        if (dato == null) {
            throw new IllegalArgumentException("El nodo necesita un dato");
        }
        this.dato = dato;
    }

    public T getDato() {
        return dato;
    }

    public void setDato(T dato) {
        if (dato == null) {
            throw new IllegalArgumentException("El nodo necesita un dato");
        }
        this.dato = dato;
    }

    public NodoArbol<T> getPadre() {
        return padre;
    }

    /** Hijos en solo lectura: los cambios se hacen con agregarHijo y quitarHijo. */
    public List<NodoArbol<T>> getHijos() {
        return Collections.unmodifiableList(hijos);
    }

    /** Conecta el hijo en las dos direcciones: padre -> hijo y hijo -> padre. */
    public void agregarHijo(NodoArbol<T> hijo) {
        hijos.add(hijo);
        hijo.padre = this;
    }

    /** Desconecta el hijo en las dos direcciones. */
    public boolean quitarHijo(NodoArbol<T> hijo) {
        boolean quitado = hijos.remove(hijo);
        if (quitado) {
            hijo.padre = null;
        }
        return quitado;
    }

    public boolean esRaiz() {
        return padre == null;
    }

    public boolean esHoja() {
        return hijos.isEmpty();
    }

    @Override
    public String toString() {
        return String.valueOf(dato);
    }
}
