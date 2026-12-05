package judicial.ui;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import judicial.grafo.Arista;
import judicial.modelo.ElementoJudicial;
import judicial.modelo.TipoElemento;
import judicial.modelo.TipoVertice;
import judicial.modelo.TipoVinculo;
import judicial.modelo.Vinculable;
import judicial.servicio.SistemaJudicial;

/** Menú de consola. Solo lee datos, llama al servicio y muestra resultados. */
public class MenuJudicial {

    private final SistemaJudicial sistema;
    private final Consola consola;

    public MenuJudicial(SistemaJudicial sistema, Consola consola) {
        this.sistema = sistema;
        this.consola = consola;
    }

    public void iniciar() {
        while (true) {
            mostrarMenu();
            int opcion = consola.leerEntero("Opción: ", 0, 20);
            if (opcion == 0) {
                System.out.println("Hasta luego.");
                return;
            }
            System.out.println();
            try {
                ejecutar(opcion);
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("ERROR: " + e.getMessage());
            }
            System.out.println();
        }
    }

    private void mostrarMenu() {
        System.out.println("============ SISTEMA JUDICIAL - DISTRITO JUDICIAL DE CARTAGENA ============");
        System.out.println(" JERARQUÍA JUDICIAL (árbol)");
        System.out.println("  1. Registrar elemento en la jerarquía (juzgado, proceso, expediente...)");
        System.out.println("  2. Ver la jerarquía judicial completa");
        System.out.println("  3. Buscar elemento por código");
        System.out.println("  4. Modificar datos de un elemento");
        System.out.println("  5. Eliminar elemento de la jerarquía");
        System.out.println("  6. Trasladar proceso a otro juzgado");
        System.out.println("  7. Consultar hijos y padre de un elemento");
        System.out.println("  8. Consultar nivel y altura");
        System.out.println("  9. Recorridos de la jerarquía (preorden, postorden y por niveles)");
        System.out.println(" RED DE VÍNCULOS (grafo)");
        System.out.println(" 10. Registrar persona o evidencia");
        System.out.println(" 11. Crear vínculo");
        System.out.println(" 12. Eliminar vínculo");
        System.out.println(" 13. Ver vínculos de un elemento");
        System.out.println(" 14. Verificar vínculo directo entre dos elementos");
        System.out.println(" 15. Eliminar persona o evidencia de la red");
        System.out.println(" 16. Recorrido BFS (por niveles de vínculo)");
        System.out.println(" 17. Recorrido DFS (en profundidad)");
        System.out.println(" 18. Ruta de vinculación más corta entre dos elementos");
        System.out.println(" 19. Redes de casos vinculados");
        System.out.println(" 20. Información completa del sistema");
        System.out.println("  0. Salir");
    }

    private void ejecutar(int opcion) {
        switch (opcion) {
            case 1: registrarElemento(); break;
            case 2: verJerarquia(); break;
            case 3: buscarElemento(); break;
            case 4: modificarElemento(); break;
            case 5: eliminarElemento(); break;
            case 6: trasladarProceso(); break;
            case 7: hijosYPadre(); break;
            case 8: nivelYAltura(); break;
            case 9: recorridosJerarquia(); break;
            case 10: registrarPersonaOEvidencia(); break;
            case 11: crearVinculo(); break;
            case 12: eliminarVinculo(); break;
            case 13: verVinculos(); break;
            case 14: verificarVinculo(); break;
            case 15: eliminarDeLaRed(); break;
            case 16: recorridoBfs(); break;
            case 17: recorridoDfs(); break;
            case 18: rutaMasCorta(); break;
            case 19: redesDeCasos(); break;
            case 20: informacionCompleta(); break;
            default: System.out.println("Opción no válida.");
        }
    }

    // ================================================================== JERARQUÍA

    private void registrarElemento() {
        String codigoPadre = consola.leerTexto("Código del elemento padre (por ejemplo JZ-PEN1): ");
        ElementoJudicial padre = sistema.obtenerElemento(codigoPadre);
        TipoElemento tipoHijo = padre.getTipo().tipoHijo();
        if (tipoHijo == null) {
            System.out.println("ERROR: " + padre.getCodigo() + " es un documento, el último nivel; no puede tener hijos.");
            return;
        }
        System.out.println("Padre: " + padre);
        System.out.println("El nuevo elemento será de tipo " + tipoHijo.getDescripcion().toUpperCase()
                + " (un " + padre.getTipo().getDescripcion().toLowerCase() + " solo contiene "
                + tipoHijo.getPlural() + ").");
        String codigo = consola.leerTexto("Código del nuevo elemento: ");
        String nombre = consola.leerTexto("Nombre: ");
        String descripcion = consola.leerOpcional("Descripción (opcional): ");
        LocalDate fecha = consola.leerFechaOpcional("Fecha AAAA-MM-DD (opcional): ");
        ElementoJudicial nuevo = sistema.registrarElemento(padre.getCodigo(), codigo, nombre, descripcion, fecha);
        System.out.println();
        System.out.println("Elemento registrado: " + nuevo);
        System.out.println("  Padre: " + padre.getCodigo() + "   Nivel: " + sistema.nivelDe(nuevo.getCodigo()));
        System.out.println("  Ruta : " + textoRuta(sistema.rutaEnJerarquia(nuevo.getCodigo())));
        if (nuevo.getTipo() == TipoElemento.PROCESO) {
            System.out.println("  Como es un proceso, también quedó como vértice de la red de vínculos (grado "
                    + sistema.gradoDe(nuevo.getCodigo()) + ").");
        }
        System.out.println("Así quedó el padre con sus hijos:");
        System.out.print(sistema.dibujarJerarquia(padre.getCodigo()));
    }

    private void verJerarquia() {
        System.out.println("Jerarquía judicial (" + sistema.totalElementosJerarquia() + " elementos, altura "
                + sistema.alturaJerarquia() + "):");
        System.out.print(sistema.dibujarJerarquia());
    }

    private void buscarElemento() {
        String codigo = consola.leerTexto("Código a buscar: ");
        ElementoJudicial e = sistema.buscarElemento(codigo);
        if (e == null) {
            System.out.println("No existe ningún elemento con el código " + codigo.toUpperCase()
                    + " en la jerarquía (se revisaron los " + sistema.totalElementosJerarquia() + " nodos).");
            return;
        }
        System.out.println("Encontrado: " + e);
        System.out.println("  Descripción : " + (e.getDescripcion().isEmpty() ? "-" : e.getDescripcion()));
        System.out.println("  Nivel       : " + sistema.nivelDe(e.getCodigo()));
        ElementoJudicial padre = sistema.padreDe(e.getCodigo());
        System.out.println("  Padre       : " + (padre == null ? "(es la raíz)" : padre.getCodigo() + " " + padre.getNombre()));
        System.out.println("  Hijos       : " + sistema.hijosDe(e.getCodigo()).size());
        System.out.println("  Ruta        : " + textoRuta(sistema.rutaEnJerarquia(e.getCodigo())));
        if (e.getTipo() == TipoElemento.PROCESO) {
            System.out.println("  En la red   : " + sistema.gradoDe(e.getCodigo()) + " vínculo(s)");
        }
    }

    private void modificarElemento() {
        String codigo = consola.leerTexto("Código del elemento a modificar: ");
        ElementoJudicial e = sistema.obtenerElemento(codigo);
        System.out.println("Datos actuales: " + e);
        System.out.println("Deje en blanco lo que no quiera cambiar.");
        String nombre = consola.leerOpcional("Nuevo nombre: ");
        String descripcion = consola.leerOpcional("Nueva descripción: ");
        LocalDate fecha = consola.leerFechaOpcional("Nueva fecha AAAA-MM-DD: ");
        sistema.modificarElemento(e.getCodigo(), nombre, descripcion, fecha);
        System.out.println("Datos nuevos   : " + e);
        System.out.println("El nodo no se movió: sigue con el mismo padre (" + sistema.padreDe(e.getCodigo()).getCodigo()
                + ") y los mismos " + sistema.hijosDe(e.getCodigo()).size() + " hijo(s).");
    }

    private void eliminarElemento() {
        String codigo = consola.leerTexto("Código del elemento a eliminar: ");
        ElementoJudicial e = sistema.obtenerElemento(codigo);
        int hijos = sistema.hijosDe(e.getCodigo()).size();
        System.out.println("Elemento: " + e + " - hijos: " + hijos);
        if (hijos > 0) {
            System.out.println("No se puede eliminar: tiene " + hijos + " elemento(s) dependiente(s).");
            System.out.println("Política del sistema: solo se eliminan elementos sin dependientes, para no perder");
            System.out.println("piezas del archivo judicial. Elimine o traslade primero sus hijos.");
            return;
        }
        if (!consola.confirmar("¿Confirma la eliminación?")) {
            System.out.println("No se eliminó nada.");
            return;
        }
        ElementoJudicial padre = sistema.padreDe(e.getCodigo());
        int vinculos = sistema.eliminarElemento(e.getCodigo());
        System.out.println("Se eliminó " + e.getCodigo() + " de la jerarquía.");
        if (e.getTipo() == TipoElemento.PROCESO) {
            System.out.println("Como era un proceso, también se eliminó de la red junto con sus " + vinculos + " vínculo(s).");
        }
        System.out.println("Así quedó su padre:");
        System.out.print(sistema.dibujarJerarquia(padre.getCodigo()));
    }

    private void trasladarProceso() {
        String proceso = consola.leerTexto("Código del proceso a trasladar: ");
        ElementoJudicial anterior = sistema.padreDe(proceso);
        String juzgado = consola.leerTexto("Código del juzgado de destino: ");
        sistema.trasladarProceso(proceso, juzgado);
        System.out.println("Proceso trasladado de " + anterior.getCodigo() + " a " + juzgado.toUpperCase()
                + " con todo su contenido.");
        System.out.println("Nueva ruta: " + textoRuta(sistema.rutaEnJerarquia(proceso)));
        System.out.print(sistema.dibujarJerarquia(juzgado));
    }

    private void hijosYPadre() {
        String codigo = consola.leerTexto("Código del elemento: ");
        ElementoJudicial e = sistema.obtenerElemento(codigo);
        ElementoJudicial padre = sistema.padreDe(e.getCodigo());
        System.out.println("Elemento: " + e);
        System.out.println("Padre   : " + (padre == null ? "(no tiene, es la raíz)" : padre.toString()));
        List<ElementoJudicial> hijos = sistema.hijosDe(e.getCodigo());
        System.out.println("Hijos directos (" + hijos.size() + "):");
        if (hijos.isEmpty()) {
            System.out.println("  (ninguno: es una hoja)");
        }
        for (ElementoJudicial h : hijos) {
            System.out.println("  - " + h);
        }
    }

    private void nivelYAltura() {
        String codigo = consola.leerTexto("Código del elemento: ");
        ElementoJudicial e = sistema.obtenerElemento(codigo);
        System.out.println("Elemento                : " + e);
        System.out.println("Nivel                   : " + sistema.nivelDe(e.getCodigo()) + "  (la raíz está en el nivel 0)");
        System.out.println("Altura de su subárbol   : " + sistema.alturaSubarbol(e.getCodigo()) + "  (una hoja tiene altura 0)");
        System.out.println("Altura de la jerarquía  : " + sistema.alturaJerarquia());
    }

    private void recorridosJerarquia() {
        System.out.println("PREORDEN (profundidad): cada elemento y luego todo su contenido, rama por rama");
        imprimirNumerado(sistema.recorridoPreorden());
        System.out.println();
        System.out.println("POSTORDEN: primero el contenido y al final el elemento que lo contiene");
        imprimirNumerado(sistema.recorridoPostorden());
        System.out.println();
        System.out.println("POR NIVELES (anchura, con cola): primero lo más cercano a la raíz");
        List<List<ElementoJudicial>> niveles = sistema.recorridoPorNiveles();
        for (int i = 0; i < niveles.size(); i++) {
            List<String> codigos = new ArrayList<>();
            for (ElementoJudicial e : niveles.get(i)) {
                codigos.add(e.getCodigo());
            }
            System.out.println("  Nivel " + i + ": " + String.join(", ", codigos));
        }
    }

    private void imprimirNumerado(List<ElementoJudicial> lista) {
        List<String> codigos = new ArrayList<>();
        for (ElementoJudicial e : lista) {
            codigos.add(e.getCodigo());
        }
        for (int i = 0; i < codigos.size(); i += 6) {
            System.out.println("  " + String.join(" -> ", codigos.subList(i, Math.min(i + 6, codigos.size()))));
        }
    }

    // ================================================================== RED DE VÍNCULOS

    private void registrarPersonaOEvidencia() {
        System.out.println("1. Persona   2. Evidencia");
        int tipo = consola.leerEntero("Tipo: ", 1, 2);
        String codigo = consola.leerTexto("Código (por ejemplo " + (tipo == 1 ? "PE-13" : "EV-04") + "): ");
        String nombre = consola.leerTexto("Nombre: ");
        Vinculable v;
        if (tipo == 1) {
            v = sistema.registrarPersona(codigo, nombre, consola.leerTexto("Documento: "));
        } else {
            v = sistema.registrarEvidencia(codigo, nombre, consola.leerOpcional("Clase (documental, técnica...): "));
        }
        System.out.println("Registrado en la red: " + v + ". Todavía no tiene vínculos (grado 0).");
        System.out.println("Elementos en la red: " + sistema.totalVertices());
    }

    private void crearVinculo() {
        Vinculable a = elementoDeRed(consola.leerTexto("Código del primer elemento: "));
        Vinculable b = elementoDeRed(consola.leerTexto("Código del segundo elemento: "));
        List<TipoVinculo> validos = new ArrayList<>();
        for (TipoVinculo t : TipoVinculo.values()) {
            if (t.admite(a.getTipoVertice(), b.getTipoVertice())) {
                validos.add(t);
            }
        }
        if (validos.isEmpty()) {
            System.out.println("ERROR: no hay vínculos posibles entre un(a) " + a.getTipoVertice().getDescripcion().toLowerCase()
                    + " y un(a) " + b.getTipoVertice().getDescripcion().toLowerCase() + ".");
            return;
        }
        System.out.println("Vínculos posibles entre " + a.getTipoVertice().getDescripcion() + " y " + b.getTipoVertice().getDescripcion() + ":");
        for (int i = 0; i < validos.size(); i++) {
            System.out.println("  " + (i + 1) + ". " + validos.get(i).getEtiqueta());
        }
        TipoVinculo tipo = validos.get(consola.leerEntero("Tipo de vínculo: ", 1, validos.size()) - 1);
        sistema.vincular(a.getCodigo(), b.getCodigo(), tipo);
        System.out.println("Vínculo creado: " + a.getCodigo() + " --[" + tipo.getEtiqueta() + "]-- " + b.getCodigo());
        System.out.println("Como el grafo es no dirigido, quedó en la lista de los dos: grado de " + a.getCodigo() + " = "
                + sistema.gradoDe(a.getCodigo()) + ", grado de " + b.getCodigo() + " = " + sistema.gradoDe(b.getCodigo()));
    }

    private void eliminarVinculo() {
        String a = consola.leerTexto("Código del primer elemento: ");
        String b = consola.leerTexto("Código del segundo elemento: ");
        TipoVinculo tipo = sistema.tipoVinculo(a, b);
        if (sistema.desvincular(a, b)) {
            System.out.println("Se eliminó el vínculo " + a.toUpperCase() + " --[" + tipo.getEtiqueta() + "]-- " + b.toUpperCase()
                    + " de las dos listas de adyacencia.");
            System.out.println("Grado de " + a.toUpperCase() + ": " + sistema.gradoDe(a) + "   Grado de " + b.toUpperCase() + ": " + sistema.gradoDe(b));
        } else {
            System.out.println("No había un vínculo directo entre " + a.toUpperCase() + " y " + b.toUpperCase() + ".");
        }
    }

    private void verVinculos() {
        Vinculable v = elementoDeRed(consola.leerTexto("Código del elemento: "));
        System.out.println(v);
        if (v.getTipoVertice() == TipoVertice.PROCESO) {
            System.out.println("Ubicación en la jerarquía: " + sistema.ubicacionEnJerarquia(v));
        }
        List<Arista<Vinculable>> vinculos = sistema.vinculosDe(v.getCodigo());
        System.out.println("Grado: " + vinculos.size() + " vínculo(s)");
        for (Arista<Vinculable> a : vinculos) {
            System.out.println("  --[" + a.getTipo().getEtiqueta() + "]-- " + a.getDestino().getCodigo() + " " + a.getDestino().getNombre());
        }
        if (vinculos.isEmpty()) {
            System.out.println("  (sin vínculos: es un elemento aislado)");
        }
    }

    private void verificarVinculo() {
        String a = consola.leerTexto("Código del primer elemento: ");
        String b = consola.leerTexto("Código del segundo elemento: ");
        if (sistema.existeVinculoDirecto(a, b)) {
            System.out.println("SÍ hay vínculo directo: " + a.toUpperCase() + " --[" + sistema.tipoVinculo(a, b).getEtiqueta()
                    + "]-- " + b.toUpperCase());
        } else {
            System.out.println("NO hay vínculo directo entre " + a.toUpperCase() + " y " + b.toUpperCase() + ".");
            List<Vinculable> ruta = sistema.rutaDeVinculacion(a, b);
            System.out.println(ruta.isEmpty() ? "Tampoco están conectados de forma indirecta."
                    : "Pero sí están conectados de forma indirecta, a " + (ruta.size() - 1) + " vínculos (opción 18).");
        }
    }

    private void eliminarDeLaRed() {
        Vinculable v = elementoDeRed(consola.leerTexto("Código de la persona o evidencia: "));
        System.out.println(v + " - grado " + sistema.gradoDe(v.getCodigo()));
        if (!consola.confirmar("¿Confirma la eliminación?")) {
            System.out.println("No se eliminó nada.");
            return;
        }
        int quitados = sistema.eliminarDeLaRed(v.getCodigo());
        System.out.println("Se eliminó " + v.getCodigo() + " y sus " + quitados + " vínculo(s); también se borró de la lista de cada vecino.");
        System.out.println("La red queda con " + sistema.totalVertices() + " elementos y " + sistema.totalVinculos() + " vínculos.");
    }

    private void recorridoBfs() {
        String inicio = consola.leerTexto("Código del elemento inicial: ");
        List<List<Vinculable>> niveles = sistema.bfs(inicio);
        System.out.println("BFS desde " + inicio.toUpperCase() + " (usa una cola; avanza por niveles de distancia):");
        int total = 0;
        for (int i = 0; i < niveles.size(); i++) {
            String titulo = i == 0 ? "inicio" : i == 1 ? "vínculos directos" : "a " + i + " vínculos";
            System.out.println("  Nivel " + i + " (" + titulo + "):");
            for (Vinculable v : niveles.get(i)) {
                System.out.println("      " + v.getCodigo() + " " + v.getNombre());
                total++;
            }
        }
        System.out.println("Elementos alcanzados: " + total + " de " + sistema.totalVertices());
    }

    private void recorridoDfs() {
        String inicio = consola.leerTexto("Código del elemento inicial: ");
        List<Vinculable> orden = sistema.dfs(inicio);
        System.out.println("DFS desde " + inicio.toUpperCase() + " (recursivo; sigue una rama hasta el fondo y luego regresa):");
        for (int i = 0; i < orden.size(); i++) {
            System.out.println(String.format("  %2d. %s %s", i + 1, orden.get(i).getCodigo(), orden.get(i).getNombre()));
        }
        System.out.println("Elementos alcanzados: " + orden.size() + " de " + sistema.totalVertices());
    }

    private void rutaMasCorta() {
        String origen = consola.leerTexto("Código de origen: ");
        String destino = consola.leerTexto("Código de destino: ");
        List<Vinculable> ruta = sistema.rutaDeVinculacion(origen, destino);
        if (ruta.isEmpty()) {
            System.out.println("No existe ninguna ruta entre " + origen.toUpperCase() + " y " + destino.toUpperCase()
                    + ": están en redes de casos separadas.");
            return;
        }
        System.out.println("Ruta más corta (" + (ruta.size() - 1) + " vínculos), encontrada con BFS:");
        System.out.println("  " + ruta.get(0).getCodigo() + " " + ruta.get(0).getNombre());
        for (int i = 1; i < ruta.size(); i++) {
            TipoVinculo t = sistema.tipoVinculo(ruta.get(i - 1).getCodigo(), ruta.get(i).getCodigo());
            System.out.println("    --[" + t.getEtiqueta() + "]--");
            System.out.println("  " + ruta.get(i).getCodigo() + " " + ruta.get(i).getNombre());
        }
    }

    private void redesDeCasos() {
        List<List<Vinculable>> redes = sistema.redesDeCasos();
        System.out.println("Redes de casos vinculados (componentes conexos): " + redes.size());
        for (int i = 0; i < redes.size(); i++) {
            List<String> codigos = new ArrayList<>();
            int procesos = 0;
            for (Vinculable v : redes.get(i)) {
                codigos.add(v.getCodigo());
                if (v.getTipoVertice() == TipoVertice.PROCESO) {
                    procesos++;
                }
            }
            System.out.println("  Red " + (i + 1) + " (" + codigos.size() + " elementos, " + procesos + " proceso(s)):");
            for (int j = 0; j < codigos.size(); j += 9) {
                System.out.println("     " + String.join(", ", codigos.subList(j, Math.min(j + 9, codigos.size()))));
            }
        }
    }

    private void informacionCompleta() {
        System.out.println("--- JERARQUÍA (árbol general) ---");
        System.out.println("Elementos: " + sistema.totalElementosJerarquia() + "   Altura: " + sistema.alturaJerarquia());
        System.out.print(sistema.dibujarJerarquia());
        System.out.println();
        System.out.println("--- RED DE VÍNCULOS (grafo no dirigido, lista de adyacencia) ---");
        System.out.println("Elementos: " + sistema.totalVertices() + "   Vínculos: " + sistema.totalVinculos());
        for (Vinculable v : sistema.elementosDeLaRed()) {
            List<String> vecinos = new ArrayList<>();
            for (Arista<Vinculable> a : sistema.vinculosDe(v.getCodigo())) {
                vecinos.add(a.getDestino().getCodigo());
            }
            System.out.println(String.format("  %-7s [%-9s] grado %d -> %s", v.getCodigo(), v.getTipoVertice().getDescripcion(),
                    vecinos.size(), vecinos.isEmpty() ? "(sin vínculos)" : String.join(", ", vecinos)));
        }
        System.out.println();
        System.out.println("Redes de casos vinculados: " + sistema.redesDeCasos().size());
        List<String> problemas = sistema.verificarIntegracion();
        System.out.println("Integración árbol-grafo: " + (problemas.isEmpty()
                ? "OK (cada proceso del árbol es el mismo vértice en la red)" : problemas));
    }

    // ================================================================== utilidades

    private Vinculable elementoDeRed(String codigo) {
        Vinculable v = sistema.buscarEnRed(codigo);
        if (v == null) {
            throw new IllegalArgumentException("No existe en la red un elemento con el código " + codigo.toUpperCase());
        }
        return v;
    }

    private String textoRuta(List<ElementoJudicial> ruta) {
        List<String> codigos = new ArrayList<>();
        for (ElementoJudicial e : ruta) {
            codigos.add(e.getCodigo());
        }
        return String.join(" > ", codigos);
    }
}
