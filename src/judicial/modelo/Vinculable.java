package judicial.modelo;

/**
 * Objeto que puede ser vértice de la red de vínculos: procesos, personas y evidencias.
 */
public interface Vinculable extends Identificable {

    TipoVertice getTipoVertice();
}
