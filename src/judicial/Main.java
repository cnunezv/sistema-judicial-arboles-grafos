package judicial;

import judicial.datos.DatosPrueba;
import judicial.servicio.SistemaJudicial;
import judicial.ui.Consola;
import judicial.ui.MenuJudicial;

/** Punto de entrada: carga los datos de prueba y abre el menú. */
public class Main {

    public static void main(String[] args) {
        SistemaJudicial sistema = new SistemaJudicial();
        Consola consola = new Consola();
        System.out.println("Sistema Judicial - árboles y grafos (Estructuras de Datos, Unidad 4)");
        try {
            if (consola.confirmar("¿Cargar los datos de prueba del Distrito Judicial de Cartagena?")) {
                DatosPrueba.cargar(sistema);
                System.out.println("Datos cargados: " + sistema.totalElementosJerarquia() + " elementos en la jerarquía, "
                        + sistema.totalVertices() + " elementos y " + sistema.totalVinculos() + " vínculos en la red.");
            } else {
                String codigo = consola.leerTexto("Código del distrito judicial (raíz del árbol): ");
                String nombre = consola.leerTexto("Nombre del distrito: ");
                sistema.crearDistrito(codigo, nombre, "");
            }
            System.out.println();
            new MenuJudicial(sistema, consola).iniciar();
        } catch (Consola.FinDeEntrada e) {
            System.out.println();
            System.out.println("Fin del programa.");
        }
    }
}
