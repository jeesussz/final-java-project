import java.nio.file.*;
import java.util.*;

/**
 * Clase Ranking. La cual cuenta con cuatro métodos. Uno para guardar la información del rank., otro para leerla en el main, y otro para cargar los jugadores al principio.
 * Esta clase cuenta con rutas relativas para que se pueda ejecutar en cualquier dispositivo.
 * El "ranking.txt" está en el directoerio "data". que habrá un String Statico de la ruta con el que se creará un estático del path.
 */
public class Ranking {
    static String ruta = "data/ranking.txt";
    static Map <String, Integer> mapRanking = new HashMap<>();
    static  Path archivo = Paths.get(ruta);
    /**
     * se controla que se cree el ranking en caso de no existir
     * se rellena el map del ranking con los puntos totales y el nombre del humano, he utilizado un map antes, ya que con el list directamente
     * tendría que usar todos los atributos de humano y solo quiero poner 2 de los tres.
     * Una vez rellenado el Map se le pasan los valores del Map a un List y se ordena con el sort y el comparator.
     * Después creamos un list de String para introducir lo que vamos a poner en cada línea.
     * Y por último se útiliza un write con el path y las lineas.
     */
    public static void guardarRanking(){
        try {
            if (!Files.exists(archivo)) {
                Files.createDirectories(archivo);
            }
            for (Humano humano: Jugadores.getListaJugadores()){
                mapRanking.put(humano.nombre,humano.puntosTotal);
            }
            List <Map.Entry<String, Integer>> listaRankingOrdenada=new ArrayList<>(mapRanking.entrySet());
            listaRankingOrdenada.sort(Comparator.comparing(Map.Entry<String, Integer>::getValue).reversed());

            List<String> lineas = new ArrayList<>();
            for (Map.Entry<String, Integer> entry : listaRankingOrdenada){
                lineas.add(entry.getKey()+" "+entry.getValue());
            }

            Files.write(archivo,lineas);
            System.out.println("Ranking guardado...");



        } catch (Exception e) {
            System.err.println("ERROR: "+e.getMessage());
        }
    }

    /**
     * En caso de estar vacío mostrará que no tiene jugadores, y además controlará exepciones.
     * Después creará un list String lineas, como el del método anterior pero que lee el txt y hace que la información leida iguale
     * a la informacion que ha de ser imprimida en el ranking.
     */
    public static void leerRanking (){
        System.out.println("----RANKING----");
        if (!Files.exists(archivo)) {
            System.out.println("Ranking sin jugadores");
        }else {

            try {
                List<String> lineas = Files.readAllLines(archivo);
                for (String linea : lineas) {
                    System.out.println(linea);
                }
            } catch (Exception e) {
                System.err.println("ERROR: "+e.getMessage());
            }
        }
    }


    /**
     * En primer lugar controla como en los anteriores métodos, que si no existe que se mande un mensaje.
     * Después hago un List de las lineas con el readAllLines. Con el for recorro lineas y con partes consido dos strings gracias al split.
     * Después hago que el nombre sea la posición o índice primero (el 0) del array partes y la posición 1 la paso a int con el parseInt.
     * Después con estos datos creo un Humano que aádo a lista jugadores.
     */
    public static void cargarRankingJugadores(){
        if (!Files.exists(archivo)) {
            System.out.println("No hay ranking guardado aún.");

        }else {
            try {
                List<String> lineas = Files.readAllLines(archivo);
                for (String linea : lineas) {
                    String[] partes = linea.split(" ");
                    if (partes.length >= 2) {
                        String nombre = partes[0];
                        int puntos = Integer.parseInt(partes[1]);
                        Humano jugador = new Humano(nombre, 0,puntos );
                        Jugadores.ListaJugadores.add(jugador);
                    }
                }
                System.out.println("Jugadores cargados desde el ranking");
            } catch (Exception e) {
                System.err.println("ERROR: "+e.getMessage());
            }
        }
    }

    /**
     *En este caso la dinámica principal es la misma que las enteriores.
     * Creamos como antes el List de lineas más otro llamado nuevas líneas que es igual al de líneas solo que con el jugador a eliminar.
     * lo que estamos haciendo es pasar como parámetro el nombre del jugador en Jugadores, y dentro del for, en un if con un split de lineas con la posición 0
     *comprobamos que el jugador humano que estamos añadiendo al nuevasLineas no sea el que hemos pasado como parámetro.
     * Por último con el Filis.write sobreescribimos el archivo entero con el list de nuevasLineas, que es lo mismo que antes solo que sin el jugador pasado como parámetro.
     */
    public static void eliminarJugadorDeRanking (String nombre) {
        if (!Files.exists(archivo)) {
            System.out.println("El archivo de ranking no existe.");
            return;
        }
        try{
            List<String> lineas = Files.readAllLines(archivo);
            List<String> nuevasLineas = new ArrayList<>();

            for (String linea : lineas) {
                if (!linea.split(" ")[0].equalsIgnoreCase(nombre)) {
                    nuevasLineas.add(linea);
                }
            }

            Files.write(archivo, nuevasLineas);
        }catch (Exception e){
            System.err.println("ERROR: "+e.getMessage());
        }
    }
}