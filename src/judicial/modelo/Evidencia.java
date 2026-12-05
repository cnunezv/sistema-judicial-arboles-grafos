package judicial.modelo;

/**
 * Evidencia o prueba (un video, un contrato, un informe técnico). Es un vértice de la red de
 * vínculos porque una misma evidencia puede servir en varios procesos y mencionar a varias personas.
 */
public class Evidencia implements Vinculable {

    private final String codigo;
    private String nombre;
    private String clase;

    public Evidencia(String codigo, String nombre, String clase) {
        this.codigo = ElementoJudicial.normalizarCodigo(codigo);
        setNombre(nombre);
        setClase(clase);
    }

    @Override
    public String getCodigo() {
        return codigo;
    }

    @Override
    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre de la evidencia es obligatorio");
        }
        this.nombre = nombre.trim();
    }

    public String getClase() {
        return clase;
    }

    public void setClase(String clase) {
        this.clase = clase == null || clase.isBlank() ? "Sin clasificar" : clase.trim();
    }

    @Override
    public TipoVertice getTipoVertice() {
        return TipoVertice.EVIDENCIA;
    }

    @Override
    public boolean equals(Object otro) {
        if (this == otro) {
            return true;
        }
        if (!(otro instanceof Evidencia)) {
            return false;
        }
        return codigo.equals(((Evidencia) otro).codigo);
    }

    @Override
    public int hashCode() {
        return codigo.hashCode();
    }

    @Override
    public String toString() {
        return "[Evidencia] " + codigo + " - " + nombre + " (" + clase + ")";
    }
}
