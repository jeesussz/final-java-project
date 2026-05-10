import java.util.ArrayList;
import java.util.InputMismatchException;
import java.util.Scanner;

/**
 * Clase jugadores que contiene un ArrayList de Humano, los que son creados son guardados en el ranking y se cargan
 * en el Main cada vez que son ejecutados.
 * Cuenta con distintos métodos la clase.
 */

public class Jugadores {
    protected static ArrayList <Humano> ListaJugadores = new ArrayList<>();
    static Scanner sc = new Scanner(System.in);
    public static ArrayList<Humano> getListaJugadores() {
        return ListaJugadores;
    }

    /**
     * En este métdodo se espera mostar el método menuJugadores.
     * Cuenta con un switch que según la entrada por teclado ejecuta un método u otro.
     */
    public static void interaccionesJugadores(){
        int op=0;
        boolean valido=false;
        do {
            menuJugadores();
            do {
                try {
                    op = sc.nextInt();
                    if (op >= 1 && op <= 4){
                        valido=true;
                    }
                }catch (InputMismatchException e){
                    System.err.println("ERROR: HAS INTRODUCIDO UN CARÁCTER NO VÁLIDO");
                    sc.nextLine();
                }
            }while (!valido);

            switch (op) {
                case 1:
                    mostrarJugadores();
                    break;
                case 2:
                    anadirJugador();
                    break;
                case 3:
                    eliminarJugador();
                    break;
                case 4:
                    System.out.println("De vuelta al menú principal...");
                    break;
                default:
                    System.out.println("COMANDO NO PERMITIDO");
            }
        }while (op!=4);
    }

    /**
     * Método que recorre la lista de jugadores humanos y los muestra.
     */
    public static void mostrarJugadores(){
        System.out.println("---MOSTRAR JUGADORES---");
        if (getListaJugadores().isEmpty()){
            System.out.println("***SIN JUGADORES***");
        }else {
            for (Humano j : getListaJugadores()) {
                System.out.println("- " + j.getNombre());
            }
        }
    }

    /**
     * Método para añadir jugadores dentro del Arraylist de Jugadores, registra esto en el log y lo guarda en el ranking.
     * Controla excepciones y que no haya nombres repetidos.
     */
    public static void anadirJugador() {
        System.out.println("--AÑADIR JUGADOR--");
        System.out.println("Introduce el nombre del jugador:");
        String nombre = null;
        int err;
        do {
            try {
                err=0;
                nombre = sc.next();

                if (nombre.contains(" ")) {
                    throw new Exception("EL NOMBRE NO PUEDE CONTENER ESPACIOS");
                }
                if (nombre.toLowerCase().startsWith("cpu")) {
                    throw new Exception("EL NOMBRE NO PUEDE COMENZAR POR LA PALABRA CPU");
                }
                boolean existe = false;
                for (Jugador j : getListaJugadores()) {
                    if (j.getNombre().equals(nombre)) {
                        existe = true;
                        break;
                    }
                }
                if (existe) {
                    throw new Exception("EL NOMBRE DEL JUGADOR ESTÁ REPETIDO");
                }

            } catch (Exception e) {
                System.err.println("ERROR: " + e.getMessage());
                err = 1;
                Log.escribirLog("ERROR. Se ha producido un error en la aplicación: "+e.getMessage());
                System.out.println("VUELVE A INTRODUCIR EL NOMBRE: ");
                sc.nextLine();
            }
        } while (err==1);
        getListaJugadores().add(new Humano(nombre,0,0));
        Ranking.guardarRanking();
        System.out.println("Jugador añadido con éxito");
        Log.escribirLog("Jugador añadido " + nombre);
    }

    /**
     * Método para eliminar jugadores del Arraylist y del ranking.
     * Nusca los jugadores y elimina los jugadores del ranking y del ArrayList.
     */
    public static void eliminarJugador(){
        System.out.println("---ELIMINAR JUGADOR---");
        String nombre=null;
        int err;
        if (getListaJugadores().isEmpty()) {
            System.out.println("LA LISTA DE JUGADORES ESTÁ VACÍA, NO PUEDES ELIMINAR A NADIE");
        }else {
            System.out.println("Introduce el nombre del jugador: ");
            do {
                try {
                    err = 0;
                    nombre = sc.next();

                    if (nombre.contains(" ")) {
                        throw new Exception("NOMBRE CON ESPACIOS");
                    }

                    boolean existe = true;
                    for (Jugador j : getListaJugadores()) {
                        if (j.getNombre().equalsIgnoreCase(nombre)) {
                            existe = false;
                            break;
                        }
                    }
                    if (existe) {
                        throw new Exception("JUGADOR NO EXISTENTE");
                    }
                } catch (Exception e) {
                    System.err.println("ERROR: " + e.getMessage());
                    err = 1;
                    Log.escribirLog("ERROR. Se ha producido un error en la aplicación: "+e.getMessage());
                    System.out.println("VUELVE A INTRODUCIR EL NOMBRE: ");
                    sc.nextLine();
                }
            } while (err == 1);

            for (int i = 0; i < getListaJugadores().size(); i++) {
                if (getListaJugadores().get(i).nombre.equals(nombre)) {
                    getListaJugadores().remove(i);
                    Ranking.eliminarJugadorDeRanking(nombre);
                    System.out.println("Jugador eliminado con éxito...");
                    Log.escribirLog("Jugador eliminado " + nombre);
                }
            }
        }
    }

    /**
     * Imprime el menú de jugadores.
     */
    public static void menuJugadores(){
        System.out.println("-----JUGADORES-----");
        System.out.println("1. Ver Jugadores");
        System.out.println("2. Añadir jugador");
        System.out.println("3. Eliminar jugador");
        System.out.println("4. Volver");
    }
}
