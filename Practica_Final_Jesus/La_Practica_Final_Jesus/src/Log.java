
import java.nio.file.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class Log {
    private static final String rutaLog = "data/salida.log";
    private static Path archivoLog = Paths.get(rutaLog);
    private static final DateTimeFormatter formatoFecha = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter formatoHora = DateTimeFormatter.ofPattern("HH:mm:ss");

    /**
     * Método para escribir una línea en el archivo de log.
     * Este método es llamdo en cada acción que queramos registrar en el log.
     * Si el archivo no existe, lo crea. Si ya existe, añade la línea al final.
     */
    public static void escribirLog(String accion) {
        try {
            if (!Files.exists(archivoLog)) {
                Files.createDirectories(archivoLog);
            }
            String fecha = LocalDate.now().format(formatoFecha);
            String hora = LocalTime.now().format(formatoHora);
            String linea = "[" + fecha + "][" + hora + "]: " + accion;
            Files.write(archivoLog, List.of(linea), StandardOpenOption.CREATE, StandardOpenOption.APPEND);

        } catch (Exception e) {
            System.err.println("ERROR: " + e.getMessage());
        }
    }
}
