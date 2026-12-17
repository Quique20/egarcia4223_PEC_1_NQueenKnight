package Classes;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;

public class GestorFicheros {

    private final File _directorioBase;

    public GestorFicheros(Class<?> clasePrincipal) {
        this._directorioBase = obtenerDirectorioEjecutable(clasePrincipal);
    }

    private static File obtenerDirectorioEjecutable(Class<?> clasePrincipal) {
        try {
            File ubicacion = new File(
                    clasePrincipal.getProtectionDomain().getCodeSource().getLocation().toURI());
            if (ubicacion.isFile()) {
                return ubicacion.getParentFile();
            }
            return ubicacion;
        } catch (Exception e) {
            return new File(System.getProperty("user.dir"));
        }
    }

    public File resolverFichero(String ruta) {
        File archivo = new File(ruta);
        if (archivo.isAbsolute()) {
            return archivo;
        }
        return new File(_directorioBase, ruta);
    }

    public String leerPosicionCaballo(String rutaFichero) throws IOException {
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

    public PrintWriter abrirSalida(String rutaFicheroSalida) throws IOException {
        if (rutaFicheroSalida == null) {
            return new PrintWriter(new OutputStreamWriter(System.out, StandardCharsets.UTF_8), true);
        }

        File archivoSalida = resolverFichero(rutaFicheroSalida);
        if (archivoSalida.exists()) {
            throw new IOException("El fichero de salida ya existe: " + archivoSalida.getPath());
        }

        return new PrintWriter(
                new OutputStreamWriter(new FileOutputStream(archivoSalida), StandardCharsets.UTF_8));
    }
}
