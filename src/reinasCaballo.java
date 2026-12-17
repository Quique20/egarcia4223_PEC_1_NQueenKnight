import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import Classes.Posicion;

public class reinasCaballo {

    public static final int _tamanyoTablero = 8;
    private static Set<Integer> _cols; // Columnas usadas por las reina
    private static Set<Integer> _negDiag; // (r - c) Diagonal negativa de las reinas
    private static Set<Integer> _posDiag; // (r + c ) Diagonal positiva de las reinas
    private static Set<Posicion> _knightPos; // Posiciones precalculadas del caballo
    private static Posicion _caballo;
    private static List<Posicion> reinas = new ArrayList<Posicion>();

    private static int count = 0;

    // Opciones de ejecución
    private static boolean _traza = false;
    private static boolean _grafico = false;
    private static PrintWriter _salida;

    public static void main(String args[]) {
        boolean ayuda = false;
        String ficheroEntrada = null;
        String ficheroSalida = null;

        for (String arg : args) {
            if (arg.equals("-t")) {
                _traza = true;
            } else if (arg.equals("-h")) {
                ayuda = true;
            } else if (arg.equals("-g")) {
                _grafico = true;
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

        String posicionCaballoStr;
        try {
            posicionCaballoStr = leerPosicionCaballo(ficheroEntrada);
            _caballo = parsePosition(posicionCaballoStr);
        } catch (IOException e) {
            System.err.println("Error al leer el fichero de entrada '" + ficheroEntrada + "': " + e.getMessage());
            System.exit(1);
            return;
        } catch (IllegalArgumentException e) {
            System.err.println("Error en los datos de entrada: " + e.getMessage());
            System.exit(1);
            return;
        }

        if (ficheroSalida != null) {
            File archivoSalida = resolverFichero(ficheroSalida);
            if (archivoSalida.exists()) {
                System.err.println("Error: El fichero de salida ya existe: " + archivoSalida.getPath());
                System.exit(1);
                return;
            }
            try {
                _salida = new PrintWriter(
                        new OutputStreamWriter(new FileOutputStream(archivoSalida), StandardCharsets.UTF_8));
            } catch (IOException e) {
                System.err.println("Error al crear el fichero de salida '" + archivoSalida.getPath() + "': " + e.getMessage());
                System.exit(1);
                return;
            }
        } else {
            _salida = new PrintWriter(new OutputStreamWriter(System.out, StandardCharsets.UTF_8), true);
        }

        try {
            // Inicializamos las restricciones
            _cols = new HashSet<Integer>();
            _negDiag = new HashSet<Integer>();
            _posDiag = new HashSet<Integer>();
            reinas = new ArrayList<Posicion>();
            count = 0;
            _knightPos = PrecalcularPosicionesCaballo(_caballo);

            if (_traza) {
                trazar("Inicio del algoritmo de Vuelta Atrás.");
                trazar("Caballo fijo en: " + _caballo.toCoordenada() + " (entrada: " + posicionCaballoStr + ")");
            }

            // Comienza el algoritmo
            SolveNQueens(0, 0);

            if (count == 0) {
                _salida.println("No se encontraron soluciones.");
            } else {
                _salida.println("Total de soluciones: " + count);
            }
            _salida.flush();

            if (_traza) {
                trazar("Fin del algoritmo. Total de soluciones encontradas: " + count);
            }
        } finally {
            if (ficheroSalida != null && _salida != null) {
                _salida.close();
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

    private static File obtenerDirectorioEjecutable() {
        try {
            File ubicacion = new File(
                    reinasCaballo.class.getProtectionDomain().getCodeSource().getLocation().toURI());
            if (ubicacion.isFile()) {
                return ubicacion.getParentFile();
            }
            return ubicacion;
        } catch (Exception e) {
            return new File(System.getProperty("user.dir"));
        }
    }

    private static File resolverFichero(String ruta) {
        File archivo = new File(ruta);
        if (archivo.isAbsolute()) {
            return archivo;
        }
        return new File(obtenerDirectorioEjecutable(), ruta);
    }

    private static String leerPosicionCaballo(String rutaFichero) throws IOException {
        File archivo = resolverFichero(rutaFichero);
        if (!archivo.exists() || !archivo.isFile()) {
            throw new IOException("El fichero no existe o no es un archivo válido (" + archivo.getPath() + ").");
        }

        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(new FileInputStream(archivo), StandardCharsets.UTF_8))) {
            String linea;
            while ((linea = br.readLine()) != null) {
                linea = linea.trim();
                if (!linea.isEmpty()) {
                    return linea;
                }
            }
        }

        throw new IllegalArgumentException("El fichero de entrada está vacío.");
    }

    private static void trazar(String mensaje) {
        System.out.println("[TRAZA] " + mensaje);
    }

    private static void SolveNQueens(int fila, int reinasColocadas) {
        // Ya hemos recorrido las 8 filas
        if (fila == _tamanyoTablero) {
            if (reinasColocadas == 7) {
                count++;
                if (_traza) {
                    trazar("¡Solución " + count + " encontrada!");
                }
                imprimirSolucion();
            }
            return;
        }

        // Podamos si ya no es posible colocar 7 reinas
        if (reinasColocadas > 7
                || reinasColocadas + (_tamanyoTablero - fila) < 7) {
            if (_traza) {
                trazar("Poda en fila " + (fila + 1) + " con " + reinasColocadas
                        + " reinas colocadas: no es posible completar 7 reinas.");
            }
            return;
        }

        // Opción 1: dejar esta fila sin reina
        if (_traza) {
            trazar("Fila " + (fila + 1) + ": probando dejar la fila sin reina (reinas colocadas: "
                    + reinasColocadas + ").");
        }
        SolveNQueens(fila + 1, reinasColocadas);

        for (int j = 0; j < _tamanyoTablero; j++) {
            // Hay una reina que vulnera, continua
            if (esVulnerable(fila, j)) {
                if (_traza) {
                    trazar("Fila " + (fila + 1) + ", casilla " + new Posicion(fila, j).toCoordenada()
                            + ": descartada (posición vulnerable).");
                }
                continue;
            }

            if (_traza) {
                trazar("Fila " + (fila + 1) + ", casilla " + new Posicion(fila, j).toCoordenada()
                        + ": colocando reina (" + (reinasColocadas + 1) + "/7).");
            }

            _cols.add(j);
            _negDiag.add(fila - j);
            _posDiag.add(fila + j);
            reinas.add(new Posicion(fila, j));

            SolveNQueens(fila + 1, reinasColocadas + 1);
            // Backtracking - quitamos los valores
            if (_traza) {
                trazar("Vuelta atrás: retirando reina de " + new Posicion(fila, j).toCoordenada() + ".");
            }
            reinas.remove(reinas.size() - 1);
            _cols.remove(j);
            _negDiag.remove(fila - j);
            _posDiag.remove(fila + j);
        }
    }

    private static Set<Posicion> PrecalcularPosicionesCaballo(Posicion caballo) {

        Set<Posicion> posiciones = new HashSet<>();
        int[] df = { -2, -2, -1, -1, 1, 1, 2, 2 };
        int[] dc = { -1, 1, -2, 2, -2, 2, -1, 1 };
        for (int i = 0; i < 8; i++) {
            int fila = caballo.getFila() + df[i];
            int columna = caballo.getCol() + dc[i];
            if (fila >= 0 && fila < _tamanyoTablero
                    && columna >= 0 && columna < _tamanyoTablero) {
                posiciones.add(new Posicion(fila, columna));
            }
        }
        return posiciones;
    }

    private static Posicion parsePosition(String input) {
        input = input.trim().toLowerCase();

        if (input.length() != 2) {
            throw new IllegalArgumentException(
                    "Formato inválido. Ejemplo: 1e");
        }

        int fila = Character.getNumericValue(input.charAt(0)) - 1;
        int columna = input.charAt(1) - 'a';

        if (fila < 0 || fila >= _tamanyoTablero
                || columna < 0 || columna >= _tamanyoTablero) {
            throw new IllegalArgumentException(
                    "Posición fuera del tablero: " + input);
        }

        return new Posicion(fila, columna);
    }

    private static void imprimirSolucion() {
        if (_grafico) {
            _salida.println("Solución " + count + ":");
            imprimirTablero();
        } else {
            imprimirCoordenadas();
        }
    }

    private static void imprimirCoordenadas() {
        List<Posicion> reinasOrdenadas = new ArrayList<Posicion>(reinas);
        reinasOrdenadas.sort(Comparator.comparingInt(Posicion::getCol));

        StringBuilder sb = new StringBuilder();
        sb.append(count).append(": ").append(_caballo.toCoordenada());
        for (Posicion reina : reinasOrdenadas) {
            sb.append(' ').append(reina.toCoordenada());
        }
        _salida.println(sb.toString());
    }

    private static void imprimirTablero() {
        String separador = "  ---------------------------------";
        _salida.println(separador);
        for (int f = _tamanyoTablero - 1; f >= 0; f--) {
            _salida.print((f + 1) + " |");
            for (int c = 0; c < _tamanyoTablero; c++) {
                if (f == _caballo.getFila()
                        && c == _caballo.getCol()) {
                    _salida.print(" C |");
                } else if (reinas.contains(new Posicion(f, c))) {
                    _salida.print(" R |");
                } else {
                    _salida.print("   |");
                }
            }
            _salida.println();
            _salida.println(separador);
        }
        _salida.println("    a   b   c   d   e   f   g   h");
        _salida.println();
    }

    private static boolean esVulnerable(int fila, int j){
        return (_cols.contains(j)
                    || _negDiag.contains(fila - j)
                    || _posDiag.contains(fila + j)
                    || _knightPos.contains(new Posicion(fila, j))
                    || j == _caballo.getCol()
                    || fila == _caballo.getFila()
                    || Math.abs(fila - _caballo.getFila()) == Math.abs(j - _caballo.getCol()));
    }
}
