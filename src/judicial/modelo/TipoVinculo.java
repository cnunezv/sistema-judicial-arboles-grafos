package judicial.modelo;

/**
 * Significado de una arista de la red. Cada tipo de vínculo solo puede unir ciertos tipos de vértice;
 * por ejemplo, "Demandante" une una persona con un proceso y "Conexo" une dos procesos.
 * Todos los vínculos son simétricos: si Ana es demandada en un proceso, ese proceso tiene a Ana
 * como demandada. Por eso el grafo es no dirigido.
 */
public enum TipoVinculo {
    DEMANDANTE("Demandante en", TipoVertice.PERSONA, TipoVertice.PROCESO),
    DEMANDADO("Demandado en", TipoVertice.PERSONA, TipoVertice.PROCESO),
    PROCESADO("Procesado en", TipoVertice.PERSONA, TipoVertice.PROCESO),
    VICTIMA("Víctima en", TipoVertice.PERSONA, TipoVertice.PROCESO),
    TESTIGO("Testigo en", TipoVertice.PERSONA, TipoVertice.PROCESO),
    APODERADO("Apoderado en", TipoVertice.PERSONA, TipoVertice.PROCESO),
    PERITO("Perito en", TipoVertice.PERSONA, TipoVertice.PROCESO),
    APORTADA_EN("Aportada en", TipoVertice.EVIDENCIA, TipoVertice.PROCESO),
    MENCIONA("Menciona a", TipoVertice.EVIDENCIA, TipoVertice.PERSONA),
    CONEXO("Conexo con", TipoVertice.PROCESO, TipoVertice.PROCESO),
    RELACION_PERSONAL("Relación personal con", TipoVertice.PERSONA, TipoVertice.PERSONA);

    private final String etiqueta;
    private final TipoVertice tipoA;
    private final TipoVertice tipoB;

    TipoVinculo(String etiqueta, TipoVertice tipoA, TipoVertice tipoB) {
        this.etiqueta = etiqueta;
        this.tipoA = tipoA;
        this.tipoB = tipoB;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    /** Verifica que el vínculo una los tipos de vértice correctos, en cualquier orden. */
    public boolean admite(TipoVertice uno, TipoVertice otro) {
        return (uno == tipoA && otro == tipoB) || (uno == tipoB && otro == tipoA);
    }

    public String descripcionTipos() {
        return tipoA.getDescripcion() + " - " + tipoB.getDescripcion();
    }

    public static TipoVinculo desdeTexto(String texto) {
        if (texto == null) {
            throw new IllegalArgumentException("El tipo de vínculo es obligatorio");
        }
        String t = texto.trim().toUpperCase().replace(' ', '_').replace('Í', 'I');
        for (TipoVinculo v : values()) {
            if (v.name().equals(t)) {
                return v;
            }
        }
        throw new IllegalArgumentException("Tipo de vínculo no válido: " + texto);
    }
}
