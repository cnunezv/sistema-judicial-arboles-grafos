package judicial.modelo;

/** Clases de elementos que participan en la red de vínculos (el grafo). */
public enum TipoVertice {
    PROCESO("Proceso"),
    PERSONA("Persona"),
    EVIDENCIA("Evidencia");

    private final String descripcion;

    TipoVertice(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getDescripcion() {
        return descripcion;
    }
}
