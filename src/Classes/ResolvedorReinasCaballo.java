package Classes;

import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class ResolvedorReinasCaballo {

    public static final int TAMANYO_TABLERO = 8;

    private final Set<Integer> _cols; // Columnas usadas por las reinas
    private final Set<Integer> _negDiag; // (r - c) Diagonal negativa de las reinas
    private final Set<Integer> _posDiag; // (r + c) Diagonal positiva de las reinas
    private final Set<Posicion> _knightPos; // Posiciones precalculadas del caballo
    private final Posicion _caballo;
    private final List<Posicion> _reinas;

    private final boolean _traza;
    private final boolean _grafico;
    private final PrintWriter _salida;

    private int _count;

    public ResolvedorReinasCaballo(Posicion caballo, boolean traza, boolean grafico, PrintWriter salida) {
        if (caballo == null) {
            throw new IllegalArgumentException("La posición del caballo no puede ser nula.");
        }
        if (!caballo.esBorde(TAMANYO_TABLERO)) {
            throw new IllegalArgumentException(
                    "El caballo debe estar en el borde del tablero: " + caballo.toCoordenada());
        }

        this._caballo = caballo;
        this._traza = traza;
        this._grafico = grafico;
        this._salida = salida;

        this._cols = new HashSet<Integer>();
        this._negDiag = new HashSet<Integer>();
        this._posDiag = new HashSet<Integer>();
        this._reinas = new ArrayList<Posicion>();
        this._knightPos = Posicion.PrecalcularPosicionesCaballo(_caballo, TAMANYO_TABLERO);
        this._count = 0;
    }

    public int resolver() {
        _cols.clear();
        _negDiag.clear();
        _posDiag.clear();
        _reinas.clear();
        _count = 0;

        if (_traza) {
            trazar("Inicio del algoritmo de Vuelta Atrás.");
            trazar("Caballo fijo en: " + _caballo.toCoordenada());
        }

        SolveNQueens(0, 0);

        if (_count == 0) {
            _salida.println("No se encontraron soluciones.");
        } else {
            _salida.println("Total de soluciones: " + _count);
        }
        _salida.flush();

        if (_traza) {
            trazar("Fin del algoritmo. Total de soluciones encontradas: " + _count);
        }

        return _count;
    }

    private void SolveNQueens(int fila, int reinasColocadas) {
        // Ya hemos recorrido las 8 filas
        if (fila == TAMANYO_TABLERO) {
            if (reinasColocadas == 7) {
                _count++;
                if (_traza) {
                    trazar("¡Solución " + _count + " encontrada!");
                }
                imprimirSolucion();
            }
            return;
        }

        // Podamos si ya no es posible colocar 7 reinas
        if (reinasColocadas > 7
                || reinasColocadas + (TAMANYO_TABLERO - fila) < 7) {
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

        for (int j = 0; j < TAMANYO_TABLERO; j++) {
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
            _reinas.add(new Posicion(fila, j));

            SolveNQueens(fila + 1, reinasColocadas + 1);
            // Backtracking - quitamos los valores
            if (_traza) {
                trazar("Vuelta atrás: retirando reina de " + new Posicion(fila, j).toCoordenada() + ".");
            }
            _reinas.remove(_reinas.size() - 1);
            _cols.remove(j);
            _negDiag.remove(fila - j);
            _posDiag.remove(fila + j);
        }
    }

    private boolean esVulnerable(int fila, int j) {
        return (_cols.contains(j)
                || _negDiag.contains(fila - j)
                || _posDiag.contains(fila + j)
                || _knightPos.contains(new Posicion(fila, j))
                || j == _caballo.getCol()
                || fila == _caballo.getFila()
                || Math.abs(fila - _caballo.getFila()) == Math.abs(j - _caballo.getCol()));
    }

    private void imprimirSolucion() {
        if (_grafico) {
            _salida.println("Solución " + _count + ":");
            imprimirTablero();
        } else {
            imprimirCoordenadas();
        }
    }

    private void imprimirCoordenadas() {
        List<Posicion> reinasOrdenadas = new ArrayList<Posicion>(_reinas);
        reinasOrdenadas.sort(Comparator.comparingInt(Posicion::getCol));

        StringBuilder sb = new StringBuilder();
        sb.append(_count).append(": ").append(_caballo.toCoordenada());
        for (Posicion reina : reinasOrdenadas) {
            sb.append(' ').append(reina.toCoordenada());
        }
        _salida.println(sb.toString());
    }

    private void imprimirTablero() {
        String separador = "  ---------------------------------";
        _salida.println(separador);
        for (int f = TAMANYO_TABLERO - 1; f >= 0; f--) {
            _salida.print((f + 1) + " |");
            for (int c = 0; c < TAMANYO_TABLERO; c++) {
                if (f == _caballo.getFila()
                        && c == _caballo.getCol()) {
                    _salida.print(" C |");
                } else if (_reinas.contains(new Posicion(f, c))) {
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

    private void trazar(String mensaje) {
        System.out.println("[TRAZA] " + mensaje);
    }
}
