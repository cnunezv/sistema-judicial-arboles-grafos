package judicial.grafo;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;

import judicial.modelo.TipoVinculo;
import judicial.modelo.Vinculable;

/**
 * Grafo no dirigido y no ponderado implementado con lista de adyacencia.
 *
 * adyacencias: a cada vértice le corresponde la lista de aristas que salen de él.
 * Como el grafo es no dirigido, cada vínculo A - B se guarda dos veces: en la lista de A
 * (hacia B) y en la lista de B (hacia A).
 *
 * Se usa LinkedHashMap para que los vértices se recorran en el orden en que se registraron
 * y los resultados de BFS y DFS sean siempre los mismos.
 */
public class GrafoNoDirigido<T extends Vinculable> {

    private final Map<T, List<Arista<T>>> adyacencias = new LinkedHashMap<>();
    private final Map<String, T> verticesPorCodigo = new LinkedHashMap<>();

    // ------------------------------------------------------------------ vértices

    public void agregarVertice(T vertice) {
        if (vertice == null || vertice.getTipoVertice() == null) {
            throw new IllegalArgumentException("Solo procesos, personas y evidencias pueden estar en la red");
        }
        if (verticesPorCodigo.containsKey(vertice.getCodigo())) {
            throw new IllegalArgumentException("Ya existe en la red un elemento con el código " + vertice.getCodigo());
        }
        adyacencias.put(vertice, new ArrayList<>());
        verticesPorCodigo.put(vertice.getCodigo(), vertice);
    }

    /**
     * Elimina el vértice y todas las conexiones que dependen de él: se borra su lista
     * y se quita la arista que apunta hacia él en la lista de cada vecino.
     * Retorna cuántas conexiones se eliminaron.
     */
    public int eliminarVertice(String codigo) {
        T vertice = obtener(codigo);
        List<Arista<T>> propias = adyacencias.remove(vertice);
        for (Arista<T> arista : propias) {
            adyacencias.get(arista.getDestino()).removeIf(a -> a.getDestino().equals(vertice));
        }
        verticesPorCodigo.remove(vertice.getCodigo());
        return propias.size();
    }

    public T buscar(String codigo) {
        return codigo == null ? null : verticesPorCodigo.get(codigo.trim().toUpperCase());
    }

    public T obtener(String codigo) {
        T vertice = buscar(codigo);
        if (vertice == null) {
            throw new IllegalArgumentException("No existe en la red un elemento con el código " + codigo);
        }
        return vertice;
    }

    public boolean contiene(String codigo) {
        return buscar(codigo) != null;
    }

    // ------------------------------------------------------------------ aristas

    /** Crea el vínculo en las dos listas, porque el grafo es no dirigido. */
    public void agregarArista(String codigoA, String codigoB, TipoVinculo tipo) {
        T a = obtener(codigoA);
        T b = obtener(codigoB);
        if (a.equals(b)) {
            throw new IllegalArgumentException("Un elemento no se puede vincular consigo mismo");
        }
        if (tipo == null || !tipo.admite(a.getTipoVertice(), b.getTipoVertice())) {
            throw new IllegalArgumentException("El vínculo " + (tipo == null ? "(vacío)" : tipo.getEtiqueta())
                    + " no puede unir " + a.getTipoVertice().getDescripcion() + " con " + b.getTipoVertice().getDescripcion()
                    + (tipo == null ? "" : ". Este vínculo une " + tipo.descripcionTipos()));
        }
        if (existeConexion(codigoA, codigoB)) {
            throw new IllegalArgumentException("Ya existe un vínculo entre " + a.getCodigo() + " y " + b.getCodigo());
        }
        adyacencias.get(a).add(new Arista<>(b, tipo));
        adyacencias.get(b).add(new Arista<>(a, tipo));
    }

    /** Quita el vínculo de las dos listas. Retorna false si no existía. */
    public boolean eliminarArista(String codigoA, String codigoB) {
        T a = obtener(codigoA);
        T b = obtener(codigoB);
        boolean quitadoAB = adyacencias.get(a).removeIf(arista -> arista.getDestino().equals(b));
        boolean quitadoBA = adyacencias.get(b).removeIf(arista -> arista.getDestino().equals(a));
        return quitadoAB && quitadoBA;
    }

    /** Verifica si hay una arista directa entre los dos vértices (sin intermediarios). */
    public boolean existeConexion(String codigoA, String codigoB) {
        T a = obtener(codigoA);
        T b = obtener(codigoB);
        for (Arista<T> arista : adyacencias.get(a)) {
            if (arista.getDestino().equals(b)) {
                return true;
            }
        }
        return false;
    }

    /** Tipo del vínculo directo entre dos vértices, o null si no están conectados. */
    public TipoVinculo tipoConexion(String codigoA, String codigoB) {
        T a = obtener(codigoA);
        T b = obtener(codigoB);
        for (Arista<T> arista : adyacencias.get(a)) {
            if (arista.getDestino().equals(b)) {
                return arista.getTipo();
            }
        }
        return null;
    }

    /** Vecinos directos de un vértice, en el orden en que se crearon los vínculos. */
    public List<Arista<T>> conexionesDe(String codigo) {
        return Collections.unmodifiableList(adyacencias.get(obtener(codigo)));
    }

    /** Grado = número de vínculos del vértice. En un grafo no dirigido no hay entrada ni salida. */
    public int grado(String codigo) {
        return adyacencias.get(obtener(codigo)).size();
    }

    // ------------------------------------------------------------------ recorrido BFS

    /**
     * Búsqueda en anchura (BFS) desde un vértice.
     * Usa una COLA: primero salen todos los vecinos directos (nivel 1), después los vecinos de
     * esos vecinos (nivel 2), etc. El conjunto visitados evita repetir vértices cuando hay ciclos.
     * Retorna una lista por nivel; el nivel 0 es el vértice inicial.
     */
    public List<List<T>> bfs(String codigoInicio) {
        T inicio = obtener(codigoInicio);
        List<List<T>> niveles = new ArrayList<>();
        Set<T> visitados = new HashSet<>();
        Queue<T> cola = new ArrayDeque<>();
        visitados.add(inicio);
        cola.offer(inicio);
        while (!cola.isEmpty()) {
            int cantidadEnEsteNivel = cola.size();
            List<T> nivel = new ArrayList<>();
            for (int i = 0; i < cantidadEnEsteNivel; i++) {
                T actual = cola.poll();
                nivel.add(actual);
                for (Arista<T> arista : adyacencias.get(actual)) {
                    T vecino = arista.getDestino();
                    if (!visitados.contains(vecino)) {
                        visitados.add(vecino);   // se marca al encolar para no encolarlo dos veces
                        cola.offer(vecino);
                    }
                }
            }
            niveles.add(nivel);
        }
        return niveles;
    }

    // ------------------------------------------------------------------ recorrido DFS

    /**
     * Búsqueda en profundidad (DFS) desde un vértice, con recursividad.
     * Desde cada vértice se entra al primer vecino no visitado y se sigue avanzando por esa rama
     * hasta que no hay más vecinos nuevos; solo entonces se regresa (la pila de llamadas hace el
     * papel de la pila) y se prueba con el siguiente vecino.
     */
    public List<T> dfs(String codigoInicio) {
        T inicio = obtener(codigoInicio);
        List<T> orden = new ArrayList<>();
        dfs(inicio, new HashSet<>(), orden);
        return orden;
    }

    private void dfs(T actual, Set<T> visitados, List<T> orden) {
        visitados.add(actual);
        orden.add(actual);
        for (Arista<T> arista : adyacencias.get(actual)) {
            T vecino = arista.getDestino();
            if (!visitados.contains(vecino)) {
                dfs(vecino, visitados, orden);
            }
        }
    }

    // ------------------------------------------------------------------ problemas sobre la red

    /**
     * Ruta más corta (en cantidad de vínculos) entre dos vértices, usando BFS.
     * Como BFS visita por niveles, la primera vez que llega al destino lo hace por el camino
     * con menos saltos. El mapa anterior guarda desde qué vértice se llegó a cada uno, y al final
     * se reconstruye el camino del destino hacia el origen.
     * Retorna una lista vacía si no existe ningún camino.
     */
    public List<T> rutaMasCorta(String codigoOrigen, String codigoDestino) {
        T origen = obtener(codigoOrigen);
        T destino = obtener(codigoDestino);
        Map<T, T> anterior = new HashMap<>();
        Set<T> visitados = new HashSet<>();
        Queue<T> cola = new ArrayDeque<>();
        visitados.add(origen);
        cola.offer(origen);
        while (!cola.isEmpty()) {
            T actual = cola.poll();
            if (actual.equals(destino)) {
                List<T> ruta = new ArrayList<>();
                for (T paso = destino; paso != null; paso = anterior.get(paso)) {
                    ruta.add(0, paso);
                }
                return ruta;
            }
            for (Arista<T> arista : adyacencias.get(actual)) {
                T vecino = arista.getDestino();
                if (!visitados.contains(vecino)) {
                    visitados.add(vecino);
                    anterior.put(vecino, actual);
                    cola.offer(vecino);
                }
            }
        }
        return new ArrayList<>();
    }

    public boolean existeCamino(String codigoOrigen, String codigoDestino) {
        return !rutaMasCorta(codigoOrigen, codigoDestino).isEmpty();
    }

    /**
     * Componentes conexos: grupos de vértices que están vinculados entre sí, directa o
     * indirectamente. Se lanza un DFS desde cada vértice que todavía no se haya visitado;
     * todo lo que alcanza ese DFS forma un grupo.
     */
    public List<List<T>> componentesConexos() {
        List<List<T>> componentes = new ArrayList<>();
        Set<T> visitados = new HashSet<>();
        for (T vertice : adyacencias.keySet()) {
            if (!visitados.contains(vertice)) {
                List<T> grupo = new ArrayList<>();
                dfs(vertice, visitados, grupo);
                componentes.add(grupo);
            }
        }
        return componentes;
    }

    // ------------------------------------------------------------------ datos generales

    public List<T> vertices() {
        return new ArrayList<>(adyacencias.keySet());
    }

    public int cantidadVertices() {
        return adyacencias.size();
    }

    /** Cada vínculo aparece en dos listas, por eso se divide entre 2. */
    public int cantidadAristas() {
        int total = 0;
        for (List<Arista<T>> lista : adyacencias.values()) {
            total += lista.size();
        }
        return total / 2;
    }
}
