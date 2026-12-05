package judicial.grafo;

import judicial.modelo.TipoVinculo;

/**
 * Una entrada de la lista de adyacencia: hacia qué vértice va la conexión y qué significa.
 * El grafo no usa pesos, pero cada arista guarda el tipo de vínculo (demandante, testigo...).
 */
public class Arista<T> {

    private final T destino;
    private final TipoVinculo tipo;

    public Arista(T destino, TipoVinculo tipo) {
        this.destino = destino;
        this.tipo = tipo;
    }

    public T getDestino() {
        return destino;
    }

    public TipoVinculo getTipo() {
        return tipo;
    }

    @Override
    public String toString() {
        return tipo.getEtiqueta() + " -> " + destino;
    }
}
