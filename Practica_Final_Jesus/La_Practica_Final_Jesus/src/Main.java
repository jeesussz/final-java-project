
import Config.Depuracion;
import java.util.InputMismatchException;
import java.util.Scanner;

/**
 * Clase Main desde la que se ejecuta el programa JQUIZ.
 * Desde esta clase podemos acceder a todas sus opciones. Cuenta con un Switch para acceder a las clases.
 * A la hora de introducir la opción cuenta con un try-cath para controlar exepciones.
 */

public class Main {
    static int vecesJugado;
    static boolean modoDepuracion = Depuracion.isDepuracion();
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        Ranking.cargarRankingJugadores();
        if (modoDepuracion) {
            System.out.println("***Modo depuración activado***");
        }
        int op=0;
        boolean valido=false;
        do {
            do {
                pintamenu();
                try {
                    op = sc.nextInt();
                    if (op >= 1 && op <= 5){
                        valido=true;
                    }else{
                        System.err.println("ERROR: EL NÚMERO DEBE ESTAR ENTRE 1 Y 5 ");
                    }
                }catch (InputMismatchException e){
                    Log.escribirLog("ERROR. Se ha producido un error en la aplicación: "+e.getMessage());
                    System.err.println("ERROR: HAS INTRODUCIDO UN CARÁCTER NO VÁLIDO");
                    sc.nextLine();
                }
            }while (!valido);

            switch (op){
                case 1:
                    JugarPartida.partida();
                    break;
                case 2:
                    Ranking.leerRanking();
                    break;
                case 3:
                    Historico.leerHistorico();
                    break;
                case 4:
                    Jugadores.interaccionesJugadores();
                    break;
                case 5:
                    System.out.println("Saliste de JQUIZ...");
                    break;
            }
        }while (op!=5);
    }

    /**
     * Este método pinta el menú.
     */
    public static void pintamenu (){
        System.out.println("------JQUIZ------");
        System.out.println("1. Jugar Partida");
        System.out.println("2. Ranking");
        System.out.println("3. Histórico");
        System.out.println("4. Jugadores");
        System.out.println("5. salir");
    }
}