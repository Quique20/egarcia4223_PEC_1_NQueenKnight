import java.io.IOException;
import java.io.PrintWriter;

import Classes.GestorFicheros;
import Classes.Posicion;
import Classes.ResolvedorReinasCaballo;

public class reinasCaballo {

    public static void main(String args[]) {
        boolean traza = false;
        boolean ayuda = false;
        boolean grafico = false;
        String ficheroEntrada = null;
        String ficheroSalida = null;

        for (String arg : args) {
            if (arg.equals("-t")) {
                traza = true;
            } else if (arg.equals("-h")) {
                ayuda = true;
            } else if (arg.equals("-g")) {
                grafico = true;
            } else if (arg.startsWith("-")) {
                System.err.println("Error: Opción desconocida '" + arg + "'.");
                mostrarAyuda();
                System.exit(1);
            } else if (ficheroEntrada == null) {
                ficheroEntrada = arg;
            } else if (ficheroSalida == null) {
                ficheroSalida = arg;
            } else {
                System.err.println("Error: Demasiados argumentos.");
                mostrarAyuda();
                System.exit(1);
            }
        }

        if (ayuda) {
            mostrarAyuda();
            return;
        }

        if (ficheroEntrada == null) {
            System.err.println("Error: Debe especificar un fichero de entrada.");
            mostrarAyuda();
            System.exit(1);
        }

        GestorFicheros gestor = new GestorFicheros(reinasCaballo.class);
        Posicion caballo;
        try {
            String posicionCaballoStr = gestor.leerPosicionCaballo(ficheroEntrada);
            caballo = Posicion.parsePosition(posicionCaballoStr, ResolvedorReinasCaballo.TAMANYO_TABLERO);
            if (!caballo.esBorde(ResolvedorReinasCaballo.TAMANYO_TABLERO)) {
                throw new IllegalArgumentException(
                        "El caballo debe estar en el borde del tablero: " + posicionCaballoStr);
            }
        } catch (IOException e) {
            System.err.println("Error al leer el fichero de entrada '" + ficheroEntrada + "': " + e.getMessage());
            System.exit(1);
            return;
        } catch (IllegalArgumentException e) {
            System.err.println("Error en los datos de entrada: " + e.getMessage());
            System.exit(1);
            return;
        }

        PrintWriter salida;
        try {
            salida = gestor.abrirSalida(ficheroSalida);
        } catch (IOException e) {
            System.err.println("Error en el fichero de salida: " + e.getMessage());
            System.exit(1);
            return;
        }

        try {
            ResolvedorReinasCaballo resolvedor = new ResolvedorReinasCaballo(caballo, traza, grafico, salida);
            resolvedor.resolver();
        } finally {
            if (ficheroSalida != null && salida != null) {
                salida.close();
            }
        }
    }

    private static void mostrarAyuda() {
        System.out.println("SINTAXIS: reinasCaballo [-t][-h] [-g] [fichero entrada] [fichero salida]");
        System.out.println("    -t                  Traza cada paso");
        System.out.println("    -h                  Muestra esta ayuda");
        System.out.println("    -g                  Modo salida gráfica");
        System.out.println("    [fichero entrada]   Posición del caballo (filacolumna)");
        System.out.println("    [fichero salida]    Posiciones del caballo y de las reinas, o tablero gráfico");
    }
}
