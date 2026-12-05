package judicial.pruebas;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import judicial.arbol.ArbolGeneral;
import judicial.datos.DatosPrueba;
import judicial.modelo.ElementoJudicial;
import judicial.modelo.TipoElemento;
import judicial.modelo.TipoVinculo;
import judicial.modelo.Vinculable;
import judicial.servicio.SistemaJudicial;

/**
 * Pruebas automáticas sin librerías externas. Cada prueba arranca con los datos de prueba
 * recién cargados, para que no dependa de lo que hizo la anterior.
 */
public class PruebasSistema {

    private static int ok;
    private static int fallos;

    public static void main(String[] args) {
        System.out.println("=============== PRUEBAS DEL SISTEMA JUDICIAL ===============");
        System.out.println("--- Árbol (jerarquía judicial) ---");
        pruebasArbol();
        System.out.println("--- Grafo (red de vínculos) ---");
        pruebasGrafo();
        System.out.println("--- Integración árbol - grafo ---");
        pruebasIntegracion();
        System.out.println("------------------------------------------------------------");
        System.out.println("Resultado: " + ok + " pruebas OK, " + fallos + " fallidas");
        if (fallos > 0) {
            System.exit(1);
        }
    }

    private static SistemaJudicial nuevo() {
        SistemaJudicial s = new SistemaJudicial();
        DatosPrueba.cargar(s);
        return s;
    }

    // ------------------------------------------------------------------ árbol

    private static void pruebasArbol() {
        SistemaJudicial s = nuevo();
        verificar("La jerarquía tiene 23 elementos", s.totalElementosJerarquia() == 23);
        verificar("La altura de la jerarquía es 5", s.alturaJerarquia() == 5);
        verificar("La raíz DJ-CTG está en el nivel 0", s.nivelDe("DJ-CTG") == 0);
        verificar("Un juzgado está en el nivel 1", s.nivelDe("JZ-PEN1") == 1);
        verificar("Un documento está en el nivel 5", s.nivelDe("DOC-101-1") == 5);
        verificar("El padre de PR-101 es JZ-PEN1", s.padreDe("PR-101").getCodigo().equals("JZ-PEN1"));
        verificar("La raíz no tiene padre", s.padreDe("DJ-CTG") == null);
        verificar("Hijos de JZ-PEN1 = PR-101, PR-102", codigosE(s.hijosDe("JZ-PEN1")).equals(Arrays.asList("PR-101", "PR-102")));
        verificar("La altura del subárbol de PR-101 es 3", s.alturaSubarbol("PR-101") == 3);
        verificar("Una hoja tiene altura de subárbol 0", s.alturaSubarbol("DOC-101-1") == 0);
        verificar("Buscar un código inexistente retorna null", s.buscarElemento("PR-999") == null);
        verificar("La búsqueda no distingue mayúsculas", s.buscarElemento("ex-101a") != null);

        ElementoJudicial ex = s.registrarElemento("PR-202", "EX-202A", "Cuaderno principal PR-202", "", null);
        verificar("Bajo un proceso se registra un EXPEDIENTE", ex.getTipo() == TipoElemento.EXPEDIENTE);
        verificar("El expediente nuevo queda en el nivel 3", s.nivelDe("EX-202A") == 3);
        ElementoJudicial pr = s.registrarElemento("JZ-CIV2", "PR-203", "Proceso verbal", "", null);
        verificar("Bajo un juzgado se registra un PROCESO", pr.getTipo() == TipoElemento.PROCESO);
        verificar("No se puede registrar bajo un documento", lanza(() -> s.registrarElemento("DOC-101-1", "X-1", "x", "", null)));
        verificar("No se puede repetir un código", lanza(() -> s.registrarElemento("JZ-PEN1", "PR-101", "x", "", null)));
        verificar("No se puede usar un código de la red", lanza(() -> s.registrarElemento("JZ-PEN1", "PE-01", "x", "", null)));

        s.modificarElemento("PR-101", "Hurto calificado y agravado", null, null);
        verificar("Modificar cambia el nombre", s.obtenerElemento("PR-101").getNombre().equals("Hurto calificado y agravado"));
        verificar("Modificar no cambia el padre ni los hijos", s.padreDe("PR-101").getCodigo().equals("JZ-PEN1")
                && s.hijosDe("PR-101").size() == 2);

        verificar("No se puede eliminar un elemento con hijos", lanza(() -> s.eliminarElemento("PR-101")));
        verificar("No se puede eliminar la raíz", lanza(() -> s.eliminarElemento("DJ-CTG")));
        s.eliminarElemento("DOC-101-3");
        verificar("Se elimina una hoja y desaparece", s.buscarElemento("DOC-101-3") == null && s.hijosDe("AC-101-2").isEmpty());

        s.trasladarProceso("PR-302", "JZ-CIV2");
        verificar("Trasladar cambia el padre del proceso", s.padreDe("PR-302").getCodigo().equals("JZ-CIV2"));
        verificar("Trasladar no se permite hacia algo que no es juzgado", lanza(() -> s.trasladarProceso("PR-301", "PR-101")));

        SistemaJudicial t = nuevo();
        verificar("Preorden empieza DJ-CTG, JZ-PEN1, PR-101, EX-101A",
                codigosE(t.recorridoPreorden()).subList(0, 4).equals(Arrays.asList("DJ-CTG", "JZ-PEN1", "PR-101", "EX-101A")));
        List<String> post = codigosE(t.recorridoPostorden());
        verificar("Postorden empieza en DOC-101-1 y termina en la raíz", post.get(0).equals("DOC-101-1") && post.get(post.size() - 1).equals("DJ-CTG"));
        List<Integer> tamanos = new ArrayList<>();
        for (List<ElementoJudicial> nivel : t.recorridoPorNiveles()) {
            tamanos.add(nivel.size());
        }
        verificar("Por niveles: 1, 3, 6, 5, 4, 4 elementos", tamanos.equals(Arrays.asList(1, 3, 6, 5, 4, 4)));

        ArbolGeneral<ElementoJudicial> a = new ArbolGeneral<>();
        a.crearRaiz(new ElementoJudicial("R-1", TipoElemento.DISTRITO, "Raíz", "", null));
        a.insertar("R-1", new ElementoJudicial("A-1", TipoElemento.JUZGADO, "A", "", null));
        a.insertar("A-1", new ElementoJudicial("B-1", TipoElemento.PROCESO, "B", "", null));
        verificar("No se puede mover un nodo dentro de su descendiente", lanza(() -> a.mover("A-1", "B-1")));
    }

    // ------------------------------------------------------------------ grafo

    private static void pruebasGrafo() {
        SistemaJudicial s = nuevo();
        verificar("La red tiene 21 elementos y 24 vínculos", s.totalVertices() == 21 && s.totalVinculos() == 24);
        verificar("El vínculo se ve desde los dos lados (no dirigido)", s.existeVinculoDirecto("PE-01", "PR-101") && s.existeVinculoDirecto("PR-101", "PE-01"));
        verificar("PE-06 y PE-09 no tienen vínculo directo", !s.existeVinculoDirecto("PE-06", "PE-09"));
        verificar("Grado de PR-101 = 5", s.gradoDe("PR-101") == 5);
        verificar("PE-12 está aislado (grado 0)", s.gradoDe("PE-12") == 0);
        verificar("No se acepta un tipo de vínculo incorrecto", lanza(() -> s.vincular("PE-01", "PE-02", TipoVinculo.DEMANDANTE)));
        verificar("No se acepta un vínculo repetido", lanza(() -> s.vincular("PR-101", "PE-01", TipoVinculo.TESTIGO)));
        verificar("No se acepta un vínculo consigo mismo", lanza(() -> s.vincular("PE-01", "PE-01", TipoVinculo.RELACION_PERSONAL)));

        s.vincular("PE-09", "PE-07", TipoVinculo.RELACION_PERSONAL);
        verificar("Crear un vínculo sube el grado de los dos", s.gradoDe("PE-09") == 2 && s.gradoDe("PE-07") == 2);
        verificar("Eliminar el vínculo lo quita de las dos listas", s.desvincular("PE-07", "PE-09") && !s.existeVinculoDirecto("PE-09", "PE-07")
                && s.gradoDe("PE-09") == 1);
        verificar("Eliminar un vínculo que no existe retorna false", !s.desvincular("PE-06", "PE-09"));

        List<List<Vinculable>> bfs = s.bfs("PR-101");
        verificar("BFS nivel 1 desde PR-101 = vecinos directos", codigosV(bfs.get(1)).equals(Arrays.asList("PE-01", "PE-02", "PE-03", "EV-01", "PR-102")));
        verificar("BFS desde PR-101 tiene 6 niveles", bfs.size() == 6);
        List<String> ordenBfs = new ArrayList<>();
        for (List<Vinculable> n : bfs) {
            ordenBfs.addAll(codigosV(n));
        }
        List<String> ordenDfs = codigosV(s.dfs("PR-101"));
        verificar("DFS alcanza los mismos 17 elementos que BFS", ordenDfs.size() == 17 && ordenBfs.size() == 17);
        verificar("DFS y BFS producen órdenes diferentes", !ordenDfs.equals(ordenBfs));
        verificar("DFS va primero en profundidad: PR-101, PE-01, EV-01", ordenDfs.subList(0, 3).equals(Arrays.asList("PR-101", "PE-01", "EV-01")));

        List<Vinculable> ruta = s.rutaDeVinculacion("PE-06", "PE-09");
        verificar("Ruta PE-06 -> PE-09 tiene 8 vínculos", ruta.size() == 9);
        verificar("La ruta empieza en PE-06 y termina en PE-09", ruta.get(0).getCodigo().equals("PE-06") && ruta.get(8).getCodigo().equals("PE-09"));
        verificar("No hay ruta hacia un elemento aislado", s.rutaDeVinculacion("PE-12", "PE-11").isEmpty());
        verificar("Hay 3 redes de casos", s.redesDeCasos().size() == 3);

        s.vincular("PE-12", "PR-302", TipoVinculo.PERITO);
        verificar("Al vincular a la perito quedan 2 redes", s.redesDeCasos().size() == 2);
        verificar("Ruta PE-12 -> PE-11 = PE-12, PR-302, PE-11", codigosV(s.rutaDeVinculacion("PE-12", "PE-11")).equals(Arrays.asList("PE-12", "PR-302", "PE-11")));

        int quitados = s.eliminarDeLaRed("PE-02");
        verificar("Eliminar a PE-02 borra sus 3 vínculos", quitados == 3 && s.buscarEnRed("PE-02") == null);
        verificar("Ningún vecino conserva vínculos hacia PE-02", !codigosAristas(s, "PR-101").contains("PE-02") && !codigosAristas(s, "PR-201").contains("PE-02"));
        verificar("Los procesos no se eliminan desde la red", lanza(() -> s.eliminarDeLaRed("PR-101")));
    }

    // ------------------------------------------------------------------ integración

    private static void pruebasIntegracion() {
        SistemaJudicial s = nuevo();
        verificar("Cada proceso del árbol es el mismo objeto en la red", s.verificarIntegracion().isEmpty()
                && s.buscarEnRed("PR-101") == s.buscarElemento("PR-101"));
        s.registrarElemento("JZ-LAB1", "PR-303", "Proceso ejecutivo laboral", "", null);
        verificar("Un proceso nuevo en el árbol aparece en la red", s.buscarEnRed("PR-303") != null && s.gradoDe("PR-303") == 0);
        verificar("Un expediente no entra a la red", s.buscarEnRed("EX-101A") == null);
        s.modificarElemento("PR-202", "Responsabilidad civil por accidente", null, null);
        verificar("El nombre cambiado en el árbol se ve en la red", s.buscarEnRed("PR-202").getNombre().equals("Responsabilidad civil por accidente"));
        int vinculos = s.eliminarElemento("PR-202");
        verificar("Eliminar PR-202 del árbol borra sus 4 vínculos de la red", vinculos == 4 && s.buscarEnRed("PR-202") == null);
        verificar("Después de eliminar, árbol y red siguen integrados", s.verificarIntegracion().isEmpty());
        verificar("La ubicación de un proceso sale del árbol", s.ubicacionEnJerarquia(s.buscarEnRed("PR-301")).equals("DJ-CTG > JZ-LAB1 > PR-301"));
    }

    // ------------------------------------------------------------------ utilidades

    private static void verificar(String nombre, boolean condicion) {
        if (condicion) {
            ok++;
            System.out.println("[OK]    " + nombre);
        } else {
            fallos++;
            System.out.println("[FALLA] " + nombre);
        }
    }

    private static boolean lanza(Runnable accion) {
        try {
            accion.run();
            return false;
        } catch (IllegalArgumentException | IllegalStateException e) {
            return true;
        }
    }

    private static List<String> codigosE(List<ElementoJudicial> lista) {
        List<String> r = new ArrayList<>();
        for (ElementoJudicial e : lista) {
            r.add(e.getCodigo());
        }
        return r;
    }

    private static List<String> codigosV(List<Vinculable> lista) {
        List<String> r = new ArrayList<>();
        for (Vinculable v : lista) {
            r.add(v.getCodigo());
        }
        return r;
    }

    private static List<String> codigosAristas(SistemaJudicial s, String codigo) {
        List<String> r = new ArrayList<>();
        s.vinculosDe(codigo).forEach(a -> r.add(a.getDestino().getCodigo()));
        return r;
    }
}
