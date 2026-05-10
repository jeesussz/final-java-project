package Config;
import java.io.InputStream;
import java.util.Properties;

/**
 * Clase Depuracion, que lee el text de properties y cuenta con un booleano estático que depediendo del archivo configuracion, lo
 * pone el true o false.
 * En true se activa y en false se desactiva.
 */
public class Depuracion {
    private static boolean depuracion;

    static {
        Properties prop = new Properties();
        try (InputStream input = Depuracion.class.getClassLoader().getResourceAsStream("Config/configuracion.properties")) {
            if (input == null) {
                System.err.println("No se encontró el archivo de configuración.");
            } else {
                prop.load(input);
                String depuracionStr = prop.getProperty("depuracion");
                depuracion = Boolean.parseBoolean(depuracionStr);
            }
        } catch (Exception e) {
            System.err.println("ERROR: " + e.getMessage());
        }
    }

    public static boolean isDepuracion() {
        return depuracion;
    }
}
