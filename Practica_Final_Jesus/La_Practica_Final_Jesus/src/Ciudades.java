import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/**
 * Clase ciudades, que implementa un método para leer las ciudades desde el csv y añadirlas a un ArrayList de ciudades.
 */
public class Ciudades {
    static ArrayList<Ciudad> listaCiudades = new ArrayList<>();
    public static ArrayList<Ciudad> getListaCiudades() {
        return listaCiudades;
    }

    /**
     * En este caso controlo exepciones.
     * creo una lista de String con las líneas leídas, después hago un for, creo un array de la linea en concreto con un split a la , en el csv.
     * Si este Array su longitud es equivalente a 3 (Al nombre, la latitud y la longitud ), procedo a convertir cada posición en una variable, inclidos
     * los double haciendo un parsedouble a cada uno, para después añadirlo a la lista jugadores.
     * Además compruebo que no esté metiendo la primera línea, ya que contiene (Nombre,Latitud,Longitud).
     */
    public static void addCiudadesFichero(){
        Path archivo = Paths.get("data/ciudades.csv");
        try {
            if (!Files.exists(archivo)) {
                Files.createDirectories(archivo);
            }

            List<String> lineas = Files.readAllLines(archivo);

            for (String linea : lineas) {
                if (!linea.contains("Nombre")) {
                    String[] listasplit = linea.split(",");
                    if (listasplit.length == 3) {
                        String nombre = listasplit[0];
                        double latitud = Double.parseDouble(listasplit[1]);
                        double longitud = Double.parseDouble(listasplit[2]);

                        listaCiudades.add(new Ciudad(nombre, latitud, longitud));
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("ERROR: "+e.getMessage());
        }
    }
}
