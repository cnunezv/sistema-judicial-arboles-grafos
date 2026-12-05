package judicial.modelo;

/**
 * Niveles de la jerarquía judicial. El orden de las constantes es el orden de la jerarquía:
 * un distrito contiene juzgados, un juzgado contiene procesos, y así hasta los documentos.
 */
public enum TipoElemento {
    DISTRITO("Distrito judicial"),
    JUZGADO("Juzgado"),
    PROCESO("Proceso"),
    EXPEDIENTE("Expediente"),
    ACTUACION("Actuación"),
    DOCUMENTO("Documento");

    private final String descripcion;

    TipoElemento(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getDescripcion() {
        return descripcion;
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
