import java.nio.file.*;
import java.util.*;

/**
 * Clase del históprico.
 * Muestra las paridas en orden cronológico, mosyrando primero las más antiguas.
 * Lo guarda y lo muestra.
 */
public class Historico {
    static String ruta = "data/historico.txt";
    static  Path archivo = Paths.get(ruta);
    /**
     * Guarda la partida actual en el archivo "data/historico.txt".
     * Cada línea representa una partida con los nombres y puntos de los jugadores.
     */
    public static void guardarHistorico() {
        try {
            if (!Files.exists(archivo)) {
                Files.createDirectories(archivo);
            }
            String linea = "";
            for (Jugador jugador : JugarPartida.getListaPartida()) {
                linea = linea + jugador.nombre + " " + jugador.puntosPartida + " ";
            }
            linea = linea.trim();
            List<String> lineas = new ArrayList<>();
            lineas.add(linea);
            Files.write(archivo, lineas, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
            System.out.println("Partida registrada en el histórico...");
        } catch (Exception e) {
            System.err.println("ERROR: " + e.getMessage());
        }
    }

    /**
     *El método usa un list para leer de forma ordenada el histórico.
     */
    public static void leerHistorico() {
        System.out.println("---- HISTÓRICO DE PARTIDAS ----");
        if (!Files.exists(archivo)) {
            System.out.println("No hay partidas registradas aún.");
            return;
        }
        try {
            List<String> lineas = Files.readAllLines(archivo);
            if (lineas.isEmpty()) {
                System.out.println("No hay partidas registradas aún.");
                return;
            }
            for (String linea : lineas) {
                if (!linea.trim().isEmpty()) {
                    System.out.println(linea);
                }
            }
        } catch (Exception e) {
            System.err.println("ERROR: " + e.getMessage());
        }
    }
}
