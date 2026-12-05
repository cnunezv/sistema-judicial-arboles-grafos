package judicial.modelo;

/**
 * Niveles de la jerarquía judicial. El orden de las constantes es el orden de la jerarquía:
 * un distrito contiene juzgados, un juzgado contiene procesos, y así hasta los documentos.
 */
public enum TipoElemento {
    DISTRITO("Distrito judicial", "distritos judiciales"),
    JUZGADO("Juzgado", "juzgados"),
    PROCESO("Proceso", "procesos"),
    EXPEDIENTE("Expediente", "expedientes"),
    ACTUACION("Actuación", "actuaciones"),
    DOCUMENTO("Documento", "documentos");

    private final String descripcion;
    private final String plural;

    TipoElemento(String descripcion, String plural) {
        this.descripcion = descripcion;
        this.plural = plural;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public String getPlural() {
        return plural;
    }

    /** Un elemento solo puede contener elementos del nivel inmediatamente inferior. */
    public boolean puedeContener(TipoElemento hijo) {
        return hijo != null && hijo.ordinal() == this.ordinal() + 1;
    }

    /** Tipo que deben tener los hijos de este elemento, o null si es el último nivel. */
    public TipoElemento tipoHijo() {
        TipoElemento[] tipos = values();
        return ordinal() + 1 < tipos.length ? tipos[ordinal() + 1] : null;
    }

    public static TipoElemento desdeTexto(String texto) {
        if (texto == null) {
            throw new IllegalArgumentException("El tipo es obligatorio");
        }
        String t = texto.trim().toUpperCase()
                .replace('Ó', 'O').replace('Á', 'A').replace('É', 'E').replace('Í', 'I').replace('Ú', 'U');
        for (TipoElemento tipo : values()) {
            if (tipo.name().equals(t)) {
                return tipo;
            }
        }
        throw new IllegalArgumentException("Tipo no válido: " + texto);
    }
}
