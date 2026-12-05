package judicial.datos;

import java.time.LocalDate;

import judicial.modelo.TipoVinculo;
import judicial.servicio.SistemaJudicial;

/**
 * Datos de prueba del Distrito Judicial de Cartagena.
 *
 * Árbol: 23 elementos en 6 niveles (distrito, 3 juzgados, 6 procesos, 5 expedientes,
 * 4 actuaciones y 4 documentos). Altura 5.
 *
 * Red: 21 elementos (6 procesos, 12 personas y 3 evidencias) y 24 vínculos.
 * Tiene vértices con muchos vínculos (la abogada Carmen Ríos, Pedro Salas), rutas alternativas,
 * caminos largos (del Banco del Caribe a Luis Herrera), un grupo separado (el proceso de fuero
 * sindical) y una persona aislada (la perito Laura Torres).
 */
public final class DatosPrueba {

    private DatosPrueba() {
    }

    public static void cargar(SistemaJudicial s) {
        cargarJerarquia(s);
        cargarRed(s);
    }

    private static void cargarJerarquia(SistemaJudicial s) {
        s.crearDistrito("DJ-CTG", "Distrito Judicial de Cartagena", "Rama Judicial, Bolívar");

        s.registrarElemento("DJ-CTG", "JZ-PEN1", "Juzgado 1 Penal Municipal", "Control de garantías y conocimiento", null);
        s.registrarElemento("DJ-CTG", "JZ-CIV2", "Juzgado 2 Civil del Circuito", "Procesos civiles de mayor cuantía", null);
        s.registrarElemento("DJ-CTG", "JZ-LAB1", "Juzgado 1 Laboral del Circuito", "Procesos laborales", null);

        // Juzgado penal
        s.registrarElemento("JZ-PEN1", "PR-101", "Hurto agravado - Fiscalía vs. Julián Pérez", "Radicado 13001-60-01-2025-00101", LocalDate.of(2025, 2, 10));
        s.registrarElemento("PR-101", "EX-101A", "Cuaderno principal PR-101", "Actuaciones del juicio", null);
        s.registrarElemento("EX-101A", "AC-101-1", "Audiencia de imputación", "Se imputa el delito de hurto agravado", LocalDate.of(2025, 3, 12));
        s.registrarElemento("AC-101-1", "DOC-101-1", "Acta de audiencia de imputación", "Firmada por el juez", LocalDate.of(2025, 3, 12));
        s.registrarElemento("AC-101-1", "DOC-101-2", "Escrito de acusación", "Radicado por la Fiscalía", LocalDate.of(2025, 4, 2));
        s.registrarElemento("EX-101A", "AC-101-2", "Audiencia de juicio oral", "Práctica de pruebas", LocalDate.of(2025, 9, 4));
        s.registrarElemento("AC-101-2", "DOC-101-3", "Sentencia de primera instancia", "Sentencia condenatoria", LocalDate.of(2025, 10, 20));
        s.registrarElemento("PR-101", "EX-101B", "Cuaderno de medidas PR-101", "Medidas de aseguramiento", null);
        s.registrarElemento("JZ-PEN1", "PR-102", "Lesiones personales - Fiscalía vs. Mario Díaz", "Radicado 13001-60-01-2025-00102", LocalDate.of(2025, 2, 11));
        s.registrarElemento("PR-102", "EX-102A", "Cuaderno principal PR-102", "Actuaciones del juicio", null);
        s.registrarElemento("EX-102A", "AC-102-1", "Denuncia penal", "Denuncia de la víctima", LocalDate.of(2025, 2, 11));

        // Juzgado civil
        s.registrarElemento("JZ-CIV2", "PR-201", "Ejecutivo hipotecario - Banco del Caribe vs. Ana Gómez", "Radicado 13001-31-03-2025-00201", LocalDate.of(2025, 5, 6));
        s.registrarElemento("PR-201", "EX-201A", "Cuaderno principal PR-201", "Demanda y mandamiento", null);
        s.registrarElemento("EX-201A", "AC-201-1", "Mandamiento de pago", "Se libra mandamiento ejecutivo", LocalDate.of(2025, 5, 20));
        s.registrarElemento("AC-201-1", "DOC-201-1", "Auto que libra mandamiento de pago", "Notificado por estado", LocalDate.of(2025, 5, 20));
        s.registrarElemento("JZ-CIV2", "PR-202", "Responsabilidad civil - Rosa Méndez vs. Transportes del Sol", "Accidente de tránsito", LocalDate.of(2025, 7, 15));

        // Juzgado laboral
        s.registrarElemento("JZ-LAB1", "PR-301", "Ordinario laboral - Luis Herrera vs. Transportes del Sol", "Despido sin justa causa", LocalDate.of(2025, 8, 1));
        s.registrarElemento("PR-301", "EX-301A", "Cuaderno principal PR-301", "Demanda y contestación", null);
        s.registrarElemento("JZ-LAB1", "PR-302", "Fuero sindical - Sindicato Portuario vs. Puerto Bahía", "Permiso para despedir", LocalDate.of(2025, 9, 9));
    }

    private static void cargarRed(SistemaJudicial s) {
        s.registrarPersona("PE-01", "Julián Pérez Ruiz", "1047111222");
        s.registrarPersona("PE-02", "Carmen Ríos Lora (abogada)", "45333444");
        s.registrarPersona("PE-03", "Pedro Salas Ortiz", "73555666");
        s.registrarPersona("PE-04", "Mario Díaz Castro", "1050777888");
        s.registrarPersona("PE-05", "Ana Gómez Peña", "45999000");
        s.registrarPersona("PE-06", "Banco del Caribe S.A.", "890100200");
        s.registrarPersona("PE-07", "Rosa Méndez Vega", "1143222333");
        s.registrarPersona("PE-08", "Transportes del Sol S.A.S.", "900300400");
        s.registrarPersona("PE-09", "Luis Herrera Mora", "73444555");
        s.registrarPersona("PE-10", "Sindicato Portuario de Cartagena", "806500600");
        s.registrarPersona("PE-11", "Puerto Bahía S.A.", "900700800");
        s.registrarPersona("PE-12", "Laura Torres Gil (perito)", "1001888999");

        s.registrarEvidencia("EV-01", "Video de cámara de seguridad", "Audiovisual");
        s.registrarEvidencia("EV-02", "Contrato de hipoteca", "Documental");
        s.registrarEvidencia("EV-03", "Informe policial de accidente de tránsito", "Técnica");

        // Procesos penales (los hechos de PR-101 y PR-102 ocurrieron la misma noche: son conexos)
        s.vincular("PE-01", "PR-101", TipoVinculo.PROCESADO);
        s.vincular("PE-02", "PR-101", TipoVinculo.APODERADO);
        s.vincular("PE-03", "PR-101", TipoVinculo.TESTIGO);
        s.vincular("EV-01", "PR-101", TipoVinculo.APORTADA_EN);
        s.vincular("EV-01", "PE-01", TipoVinculo.MENCIONA);
        s.vincular("PR-101", "PR-102", TipoVinculo.CONEXO);
        s.vincular("PE-04", "PR-102", TipoVinculo.PROCESADO);
        s.vincular("PE-03", "PR-102", TipoVinculo.VICTIMA);
        s.vincular("PE-02", "PR-102", TipoVinculo.APODERADO);
        s.vincular("PE-01", "PE-04", TipoVinculo.RELACION_PERSONAL);

        // Proceso ejecutivo hipotecario
        s.vincular("PE-05", "PR-201", TipoVinculo.DEMANDADO);
        s.vincular("PE-06", "PR-201", TipoVinculo.DEMANDANTE);
        s.vincular("PE-02", "PR-201", TipoVinculo.APODERADO);
        s.vincular("EV-02", "PR-201", TipoVinculo.APORTADA_EN);
        s.vincular("EV-02", "PE-05", TipoVinculo.MENCIONA);

        // Accidente de tránsito y proceso laboral contra la misma empresa
        s.vincular("PE-07", "PR-202", TipoVinculo.DEMANDANTE);
        s.vincular("PE-08", "PR-202", TipoVinculo.DEMANDADO);
        s.vincular("EV-03", "PR-202", TipoVinculo.APORTADA_EN);
        s.vincular("EV-03", "PE-04", TipoVinculo.MENCIONA);
        s.vincular("PE-03", "PR-202", TipoVinculo.TESTIGO);
        s.vincular("PE-09", "PR-301", TipoVinculo.DEMANDANTE);
        s.vincular("PE-08", "PR-301", TipoVinculo.DEMANDADO);

        // Grupo separado: fuero sindical
        s.vincular("PE-10", "PR-302", TipoVinculo.DEMANDANTE);
        s.vincular("PE-11", "PR-302", TipoVinculo.DEMANDADO);
        // PE-12 (Laura Torres, perito) queda sin vínculos a propósito: es un vértice aislado.
    }
}
