package judicial.modelo;

/**
 * Persona natural o jurídica que aparece en los procesos: partes, apoderados, testigos, peritos.
 * Es un vértice de la red de vínculos.
 */
public class Persona implements Vinculable {

    private final String codigo;
    private String nombre;
    private String documento;

    public Persona(String codigo, String nombre, String documento) {
        this.codigo = ElementoJudicial.normalizarCodigo(codigo);
        setNombre(nombre);
        setDocumento(documento);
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
            throw new IllegalArgumentException("El nombre de la persona es obligatorio");
        }
        this.nombre = nombre.trim();
    }

    public String getDocumento() {
        return documento;
    }

    public void setDocumento(String documento) {
        if (documento == null || !documento.trim().matches("[0-9]{5,12}")) {
            throw new IllegalArgumentException("El documento debe tener entre 5 y 12 dígitos");
        }
        this.documento = documento.trim();
    }

    @Override
    public TipoVertice getTipoVertice() {
        return TipoVertice.PERSONA;
    }

    @Override
    public boolean equals(Object otro) {
        if (this == otro) {
            return true;
        }
        if (!(otro instanceof Persona)) {
            return false;
        }
        return codigo.equals(((Persona) otro).codigo);
    }

    @Override
    public int hashCode() {
        return codigo.hashCode();
    }

    @Override
    public String toString() {
        return "[Persona] " + codigo + " - " + nombre + " (doc. " + documento + ")";
    }
}
