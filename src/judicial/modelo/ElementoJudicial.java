package judicial.modelo;

import java.time.LocalDate;

/**
 * Elemento de la jerarquía judicial: distrito, juzgado, proceso, expediente, actuación o documento.
 * Es el dato que guarda cada nodo del árbol. Los elementos de tipo PROCESO también son vértices
 * de la red de vínculos (el grafo): es el mismo objeto en las dos estructuras.
 */
public class ElementoJudicial implements Vinculable {

    private final String codigo;
    private final TipoElemento tipo;
    private String nombre;
    private String descripcion;
    private LocalDate fecha;

    public ElementoJudicial(String codigo, TipoElemento tipo, String nombre, String descripcion, LocalDate fecha) {
        this.codigo = normalizarCodigo(codigo);
        if (tipo == null) {
            throw new IllegalArgumentException("El tipo de elemento es obligatorio");
        }
        this.tipo = tipo;
        setNombre(nombre);
        setDescripcion(descripcion);
        this.fecha = fecha;
    }

    public static String normalizarCodigo(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("El código es obligatorio");
        }
        String c = codigo.trim().toUpperCase();
        if (!c.matches("[A-Z0-9-]{2,20}")) {
            throw new IllegalArgumentException("Código no válido: " + codigo + " (use letras, números y guiones)");
        }
        return c;
    }

    @Override
    public String getCodigo() {
        return codigo;
    }

    public TipoElemento getTipo() {
        return tipo;
    }

    @Override
    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre es obligatorio");
        }
        this.nombre = nombre.trim();
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion == null ? "" : descripcion.trim();
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    /** Solo los procesos participan en la red de vínculos. */
    @Override
    public TipoVertice getTipoVertice() {
        return tipo == TipoElemento.PROCESO ? TipoVertice.PROCESO : null;
    }

    @Override
    public boolean equals(Object otro) {
        if (this == otro) {
            return true;
        }
        if (!(otro instanceof ElementoJudicial)) {
            return false;
        }
        return codigo.equals(((ElementoJudicial) otro).codigo);
    }

    @Override
    public int hashCode() {
        return codigo.hashCode();
    }

    @Override
    public String toString() {
        return "[" + tipo.getDescripcion() + "] " + codigo + " - " + nombre + (fecha != null ? " (" + fecha + ")" : "");
    }
}
