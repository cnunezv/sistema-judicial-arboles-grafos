package judicial.servicio;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import judicial.arbol.ArbolGeneral;
import judicial.arbol.NodoArbol;
import judicial.grafo.Arista;
import judicial.grafo.GrafoNoDirigido;
import judicial.modelo.ElementoJudicial;
import judicial.modelo.Evidencia;
import judicial.modelo.Persona;
import judicial.modelo.TipoElemento;
import judicial.modelo.TipoVertice;
import judicial.modelo.TipoVinculo;
import judicial.modelo.Vinculable;

/**
 * Lógica del sistema judicial. Une las dos estructuras:
 *  - jerarquia (árbol general): distrito > juzgados > procesos > expedientes > actuaciones > documentos.
 *  - red (grafo no dirigido): vínculos entre procesos, personas y evidencias.
 *
 * La integración está en los procesos: cada proceso que se registra en el árbol se agrega
 * también como vértice de la red. Es el mismo objeto en las dos estructuras, así que si se cambia
 * su nombre en la jerarquía, la red muestra el nombre nuevo; y si se elimina el proceso del árbol,
 * también se elimina de la red con todos sus vínculos.
 *
 * El menú solo llama a esta clase; nunca modifica el árbol o el grafo directamente.
 */
public class SistemaJudicial {

    private final ArbolGeneral<ElementoJudicial> jerarquia = new ArbolGeneral<>();
    private final GrafoNoDirigido<Vinculable> red = new GrafoNoDirigido<>();

    // ================================================================== JERARQUÍA (ÁRBOL)

    public ElementoJudicial crearDistrito(String codigo, String nombre, String descripcion) {
        ElementoJudicial distrito = new ElementoJudicial(codigo, TipoElemento.DISTRITO, nombre, descripcion, null);
        jerarquia.crearRaiz(distrito);
        return distrito;
    }

    /**
     * Registra un elemento debajo de su padre. El tipo no lo escoge el usuario: lo determina el
     * padre (bajo un juzgado solo pueden ir procesos, bajo un proceso solo expedientes, etc.).
     */
    public ElementoJudicial registrarElemento(String codigoPadre, String codigo, String nombre,
                                              String descripcion, LocalDate fecha) {
        ElementoJudicial padre = jerarquia.buscarObligatorio(codigoPadre).getDato();
        TipoElemento tipo = padre.getTipo().tipoHijo();
        if (tipo == null) {
            throw new IllegalArgumentException("Un " + padre.getTipo().getDescripcion().toLowerCase()
                    + " es el último nivel de la jerarquía y no puede contener elementos");
        }
        ElementoJudicial nuevo = new ElementoJudicial(codigo, tipo, nombre, descripcion, fecha);
        validarCodigoLibre(nuevo.getCodigo());
        jerarquia.insertar(padre.getCodigo(), nuevo);
        if (tipo == TipoElemento.PROCESO) {
            red.agregarVertice(nuevo);   // integración: el proceso también es vértice de la red
        }
        return nuevo;
    }

    public ElementoJudicial buscarElemento(String codigo) {
        NodoArbol<ElementoJudicial> nodo = jerarquia.buscar(codigo);
        return nodo == null ? null : nodo.getDato();
    }

    public ElementoJudicial obtenerElemento(String codigo) {
        return jerarquia.buscarObligatorio(codigo).getDato();
    }

    /** Cambia los datos del elemento sin tocar el nodo, así que no se pierden sus relaciones. */
    public void modificarElemento(String codigo, String nuevoNombre, String nuevaDescripcion, LocalDate nuevaFecha) {
        ElementoJudicial e = obtenerElemento(codigo);
        if (nuevoNombre != null && !nuevoNombre.isBlank()) {
            e.setNombre(nuevoNombre);
        }
        if (nuevaDescripcion != null && !nuevaDescripcion.isBlank()) {
            e.setDescripcion(nuevaDescripcion);
        }
        if (nuevaFecha != null) {
            e.setFecha(nuevaFecha);
        }
    }

    /**
     * Elimina un elemento de la jerarquía (solo si no tiene dependientes, ver ArbolGeneral.eliminar).
     * Si es un proceso, también sale de la red con todos sus vínculos.
     * Retorna la cantidad de vínculos que se eliminaron de la red (0 si no era proceso).
     */
    public int eliminarElemento(String codigo) {
        ElementoJudicial eliminado = jerarquia.eliminar(codigo);
        if (eliminado.getTipo() == TipoElemento.PROCESO) {
            return red.eliminarVertice(eliminado.getCodigo());
        }
        return 0;
    }

    /** Traslada un proceso con todo su contenido a otro juzgado (por ejemplo, por competencia). */
    public void trasladarProceso(String codigoProceso, String codigoJuzgadoDestino) {
        ElementoJudicial proceso = obtenerElemento(codigoProceso);
        ElementoJudicial juzgado = obtenerElemento(codigoJuzgadoDestino);
        if (proceso.getTipo() != TipoElemento.PROCESO) {
            throw new IllegalArgumentException(proceso.getCodigo() + " no es un proceso");
        }
        if (juzgado.getTipo() != TipoElemento.JUZGADO) {
            throw new IllegalArgumentException(juzgado.getCodigo() + " no es un juzgado");
        }
        jerarquia.mover(proceso.getCodigo(), juzgado.getCodigo());
    }

    public List<ElementoJudicial> hijosDe(String codigo) {
        return jerarquia.hijosDe(codigo);
    }

    public ElementoJudicial padreDe(String codigo) {
        return jerarquia.padreDe(codigo);
    }

    public int nivelDe(String codigo) {
        return jerarquia.nivelDe(codigo);
    }

    public int alturaJerarquia() {
        return jerarquia.altura();
    }

    public int alturaSubarbol(String codigo) {
        return jerarquia.alturaSubarbol(codigo);
    }

    public List<ElementoJudicial> recorridoPreorden() {
        return jerarquia.preorden();
    }

    public List<ElementoJudicial> recorridoPostorden() {
        return jerarquia.postorden();
    }

    public List<List<ElementoJudicial>> recorridoPorNiveles() {
        return jerarquia.porNiveles();
    }

    public List<ElementoJudicial> rutaEnJerarquia(String codigo) {
        return jerarquia.rutaDesdeRaiz(codigo);
    }

    public String dibujarJerarquia() {
        return jerarquia.dibujar(SistemaJudicial::etiquetaArbol);
    }

    public String dibujarJerarquia(String codigo) {
        return jerarquia.dibujar(codigo, SistemaJudicial::etiquetaArbol);
    }

    private static String etiquetaArbol(ElementoJudicial e) {
        return e.getCodigo() + " " + e.getNombre() + "  [" + e.getTipo().getDescripcion() + "]";
    }

    public int totalElementosJerarquia() {
        return jerarquia.tamano();
    }

    // ================================================================== RED DE VÍNCULOS (GRAFO)

    public Persona registrarPersona(String codigo, String nombre, String documento) {
        Persona p = new Persona(codigo, nombre, documento);
        validarCodigoLibre(p.getCodigo());
        red.agregarVertice(p);
        return p;
    }

    public Evidencia registrarEvidencia(String codigo, String nombre, String clase) {
        Evidencia ev = new Evidencia(codigo, nombre, clase);
        validarCodigoLibre(ev.getCodigo());
        red.agregarVertice(ev);
        return ev;
    }

    /**
     * Elimina una persona o evidencia de la red, junto con todos sus vínculos.
     * Los procesos no se eliminan aquí sino desde la jerarquía, para no dejar un proceso en el
     * árbol que ya no exista en la red.
     */
    public int eliminarDeLaRed(String codigo) {
        Vinculable v = red.obtener(codigo);
        if (v.getTipoVertice() == TipoVertice.PROCESO) {
            throw new IllegalArgumentException("Los procesos se eliminan desde la jerarquía judicial (opción Eliminar elemento)");
        }
        return red.eliminarVertice(v.getCodigo());
    }

    public void vincular(String codigoA, String codigoB, TipoVinculo tipo) {
        red.agregarArista(codigoA, codigoB, tipo);
    }

    public boolean desvincular(String codigoA, String codigoB) {
        return red.eliminarArista(codigoA, codigoB);
    }

    public Vinculable buscarEnRed(String codigo) {
        return red.buscar(codigo);
    }

    public List<Arista<Vinculable>> vinculosDe(String codigo) {
        return red.conexionesDe(codigo);
    }

    public int gradoDe(String codigo) {
        return red.grado(codigo);
    }

    public boolean existeVinculoDirecto(String codigoA, String codigoB) {
        return red.existeConexion(codigoA, codigoB);
    }

    public TipoVinculo tipoVinculo(String codigoA, String codigoB) {
        return red.tipoConexion(codigoA, codigoB);
    }

    public List<List<Vinculable>> bfs(String codigoInicio) {
        return red.bfs(codigoInicio);
    }

    public List<Vinculable> dfs(String codigoInicio) {
        return red.dfs(codigoInicio);
    }

    public List<Vinculable> rutaDeVinculacion(String codigoOrigen, String codigoDestino) {
        return red.rutaMasCorta(codigoOrigen, codigoDestino);
    }

    public List<List<Vinculable>> redesDeCasos() {
        return red.componentesConexos();
    }

    public List<Vinculable> elementosDeLaRed() {
        return red.vertices();
    }

    public int totalVertices() {
        return red.cantidadVertices();
    }

    public int totalVinculos() {
        return red.cantidadAristas();
    }

    // ================================================================== INTEGRACIÓN

    /** Para un proceso de la red, dice en qué juzgado y distrito está según la jerarquía. */
    public String ubicacionEnJerarquia(Vinculable v) {
        if (!(v instanceof ElementoJudicial)) {
            return "(no pertenece a la jerarquía)";
        }
        List<String> partes = new ArrayList<>();
        for (ElementoJudicial e : jerarquia.rutaDesdeRaiz(v.getCodigo())) {
            partes.add(e.getCodigo());
        }
        return String.join(" > ", partes);
    }

    /** Procesos que están en la jerarquía: deben ser los mismos que hay en la red. */
    public List<String> verificarIntegracion() {
        List<String> problemas = new ArrayList<>();
        for (ElementoJudicial e : jerarquia.preorden()) {
            if (e.getTipo() == TipoElemento.PROCESO && red.buscar(e.getCodigo()) != e) {
                problemas.add("El proceso " + e.getCodigo() + " está en el árbol pero no en la red");
            }
        }
        for (Vinculable v : red.vertices()) {
            if (v.getTipoVertice() == TipoVertice.PROCESO && jerarquia.buscar(v.getCodigo()) == null) {
                problemas.add("El proceso " + v.getCodigo() + " está en la red pero no en el árbol");
            }
        }
        return problemas;
    }

    /** Un código no puede repetirse ni en el árbol ni en la red, porque los procesos están en ambos. */
    private void validarCodigoLibre(String codigo) {
        if (jerarquia.existe(codigo) || red.contiene(codigo)) {
            throw new IllegalArgumentException("El código " + codigo + " ya está en uso");
        }
    }
}
