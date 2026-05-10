import Config.Depuracion;
import net.objecthunter.exp4j.Expression;
import net.objecthunter.exp4j.ExpressionBuilder;
import java.util.*;

/**
 * Clase para jugar partida, incluye todos los minijuegos, la implementación desde el main para jugar
 * y además un podio.
 * A lo largo del método se ve que sumo a los puntos de la partida +0, y esto es debido a que si a futuros se pide que resten,
 * que sea más fácil implementar dicha función.
 * Hay muchos métodos, esto se debe a que he usado el refactor en bastantes ocasiones para acortar métodos y que no pasen de las 50 lineas.
 *He tendio bastentes problemas a la hora de limpiar el buffer, he conseguido solucionar todos los problemas con el buffer,
 * pero si ocurre algo raro en alguna respuesta (Que no creo) Se debe al buffer.
 */

public class JugarPartida {
    static boolean modoDepuracion = Depuracion.isDepuracion();
    static Scanner sc = new Scanner(System.in);
    static Random random = new Random();
    static ArrayList<Jugador> listaPartida = new ArrayList<>();
    static int rondas; static int numJugadores = 0; static int numHuman=-1;
    static boolean cancelarPartida = false;
    public static ArrayList<Jugador> getListaPartida() {
        return listaPartida;
    }
    /**
     * Inicia para jugar una partida, implementado en el "Main", se ajustan los parámetros de la partida como la
     * configuración de rondas, y ejecución de rondas de juego con juegos aleatorios.
     * Luego añade el podio al final de la partida, regristra todo lo ocurrido y reinicia todo eliminando puntosPartida
     * y vacíando el ArrayList.
     * * controla multiples errores que en caso de que ocurran el programa no cierra, sino que da la opción de repetir.
     */
    public static void partida() {
        if (modoDepuracion) {
            System.out.println("Modo depuración activado");
        }
        boolean valido = false;
        boolean validoRondas=true;
        cancelarPartida = false;
        System.out.println("----PARTDIDA----");

        numJugadores = selecJugadores(numJugadores, valido);
        anadirJugadores(numJugadores, numHuman);
        if (cancelarPartida) {
            System.out.println("Volviendo al menú principal...");
            return;
        }
        shuffleTurnos();
        parametrosRondas(validoRondas);
        System.out.println();
        System.out.println("ENTER para comenzar partida...");
        sc.nextLine();
        Log.escribirLog("Inicio de partida con "+(numHuman+1)+" jugadores humanos, "+(numJugadores-(numHuman+1))+ " jugadores de CPU");
        for (int i = 0; i < rondas; i++) {
            System.out.println("RONDA "+(i+1)+":");
            for (int j = 0; j < listaPartida.size(); j++) {
                System.out.println("Turno de "+listaPartida.get(j).nombre+":");
                System.out.println();
                juegosRandom(j);
            }
        }
        podio();
        for (int i = 0; i < listaPartida.size(); i++) {
            if (listaPartida.get(i)instanceof Humano){
                ((Humano) listaPartida.get(i)).puntosTotal=((Humano) listaPartida.get(i)).puntosTotal+listaPartida.get(i).puntosPartida;
            }
        }

        System.out.println();
        System.out.println("FIN DE LA PARTIDA.");
        Historico.guardarHistorico();
        for (int i = 0; i < listaPartida.size(); i++) {
            listaPartida.get(i).puntosPartida=0;
        }
        listaPartida.clear();
        Main.vecesJugado++;

        if (Main.vecesJugado == 3) {
            Ranking.guardarRanking();
            Main.vecesJugado = 0;
        }
    }


    /**
     * Método implementado dentro del método "partida"
     * controla multiples errores que en caso de que ocurran el programa no cierra, sino que da la opción de repetir.
     * pide número de jugadores.
     */
    private static int selecJugadores(int num, boolean valido) {
        do {
            System.out.println("Introduce el número de jugadores (de 2 a 4):");
            try {
                num = sc.nextInt();
                sc.nextLine();
                if (num >= 2 && num <= 4) {
                    valido = true;
                } else {
                    throw new Exception("ERROR: EL NÚMERO DEBE ESTAR ENTRE 2 Y 4");
                }
            } catch (InputMismatchException e) {
                System.err.println("ERROR: HAS INTRODUCIDO UN CARÁCTER NO VÁLIDO");
                Log.escribirLog("ERROR. Se ha producido un error en la aplicación: "+e.getMessage());
                sc.nextLine();
            }catch (Exception e){
                System.err.println("ERROR: "+e.getMessage());
                Log.escribirLog("ERROR. Se ha producido un error en la aplicación: "+e.getMessage());
            }
        } while (!valido);
        return num;
    }

    /**
     *En este caso especifica este método la cantidad de humanos o jugadores tipo CPU en la partida.
     *Controla errores.
     */
    private static void anadirJugadores(int num, int numHuman) {
        int numCPU;
        boolean validoJug = false;

        do {
            validoJug=false;
            System.out.println("¿Cuántos de los "+ num +" jugadores deseas que sean humanos?");
            try {
                numHuman = sc.nextInt();
                sc.nextLine();

                if (numHuman > num || numHuman <0){
                    throw new Exception("HAS INTRODUCIDO UN NÚMERO NO PERMITIDO DENTRO DEL MARGEN ");
                }

            } catch (InputMismatchException e) {
                System.err.println("ERROR: HAS INTRODUCIDO UN CARÁCTER NO VÁLIDO");
                Log.escribirLog("ERROR. Se ha producido un error en la aplicación: "+e.getMessage());
                sc.nextLine();
                validoJug=true;
            } catch (Exception e) {
                System.err.println("ERROR: "+e.getMessage());
                Log.escribirLog("ERROR. Se ha producido un error en la aplicación: "+e.getMessage());
                validoJug=true;
            }
        }while (validoJug);

        numCPU=num-numHuman;

        if (anadirHumanos(numHuman)) return;

        if (numCPU>0){
            for (int i = 0; i < numCPU; i++) {
                listaPartida.add(new CPU("CPU"+(i+1),0));
            }
        }
        System.out.println();
        System.out.println("¡Participantes añadidos con éxito!");
        System.out.println("Se elegirán los turnos aleatoriamente...");
        System.out.println();
    }

    /**
     *Este método se encarga de buscar el humano introducido por teclado y añadirlo al programa.
     *En caso de no ser encontrado te da la opción de repetir o de volver al menú.
     * Controla errores en caso de que se introduxcan por teclado parámetros erronos.
     * Introduce los dujadores dentro del arraylist partida.
     */
    private static boolean anadirHumanos(int numHuman) {
        String nombre;
        boolean valido2;
        if (numHuman >0){
            int jugPosicion;
            int op =0;
            for (int i = 0; i < numHuman; i++) {
                do {
                    do {
                        valido2=true;
                        System.out.println("Introduce el nombre del jugador número "+(i+1));
                        nombre= sc.next();
                        sc.nextLine();
                        for (int j = 0; j < listaPartida.size(); j++) {
                            if (listaPartida.get(j).nombre.equals(nombre)){
                                System.err.println("ERROR: No se puede añadir a un jugador añadidio previamente.");
                                valido2=false;
                            }
                        }
                    }while (!valido2);

                    jugPosicion = encontrarJug(nombre);
                    if (jugPosicion==-1){
                        boolean valido=true;
                        do {
                            try {
                                System.out.println("JUGADOR NO ENCONTRADO");
                                System.out.println("1. volver a introducir nombre");
                                System.out.println("2. volver al menú");
                                op = sc.nextInt();
                                sc.nextLine();
                                if (op > 2 || op < 1){
                                    valido=false;
                                    System.err.println("ERROR: DEBE SER UN NÚMERO DEL 1 AL 2");
                                    System.out.println("Repite:");
                                }
                                if (op == 2) {
                                    cancelarPartida = true;
                                    listaPartida.clear();
                                    return true;
                                }
                            }catch (InputMismatchException e){
                                System.err.println("ERROR: HAS INTRODUCIDO UN CARÁCTER NO VÁLIDO");
                                sc.nextLine();
                                Log.escribirLog("ERROR. Se ha producido un error en la aplicación: "+e.getMessage());
                            }
                        }while (!valido);
                    }
                }while (jugPosicion==-1 && op==1);

                    listaPartida.add(Jugadores.getListaJugadores().get(jugPosicion));
                    System.out.println("El jugador con nombre " + nombre + " ha sido añadido");
                    System.out.println();
            }
        }
        return false;
    }

    /**
     * Método que utilizando el método shuffle consigue cambiar el orden del Arraylist de los jugadores para que los turnos sean aleatorios.
     */
    public static void shuffleTurnos(){
        System.out.println("TURNOS:");
        Collections.shuffle(listaPartida);
        for (int i = 0; i < listaPartida.size(); i++) {
            System.out.println((i+1)+". "+listaPartida.get(i).nombre);
        }
        System.out.println();
    }

    /**
     *Método implementado en el método añadirHumanos que sirve para encontar el jugador solicitado por teclado.
     */
    private static int encontrarJug(String nombre){
        for (int i = 0; i < Jugadores.getListaJugadores().size(); i++) {
            if (Jugadores.getListaJugadores().get(i).nombre.equals(nombre)){
                return i;
            }
        }
        return -1;
    }

    /**
     *Método para elegir las rondas que se van a jugar en la partida
     * Controla excepciones.
     */
    private static void parametrosRondas(boolean validoRondas) {
        int op=0;
        do {
            try {
                System.out.println("Elige el tipo de partida:");
                System.out.println("1. Partida Rápida (3 rondas)");
                System.out.println("2. Partida Corta (5 rondas)");
                System.out.println("3. Partida Normal (10 rondas) ");
                op = sc.nextInt();
                sc.nextLine();
                if (op > 3 || op < 1){
                    validoRondas =false;
                    System.err.println("ERROR: DEBE SER UN NÚMERO DEL 1 AL 3");
                    System.out.println("Repite:");
                }

            }catch (InputMismatchException e){
                System.err.println("ERROR: HAS INTRODUCIDO UN CARÁCTER NO VÁLIDO");
                Log.escribirLog("ERROR. Se ha producido un error en la aplicación: "+e.getMessage());
                sc.nextLine();
            }
        }while (!validoRondas);

        switch (op){
            case 1: rondas=3; System.out.println("Has seleccionado Partida Rápida."); System.out.println();
                break;
            case 2: rondas=5; System.out.println("Has seleccionado Partida Corta."); System.out.println();
                break;
            case 3: rondas=10; System.out.println("Has seleccionado Partida Normal."); System.out.println();
                break;
        }

    }

    /**
     *Método implementado en partida, que su función se trata de un switch que llama a los juegos de forma aleatoria.
     * Se repite en función del número de rondas y de jugadores en partida.
     */
    public static void juegosRandom (int j){
        int numRandom=random.nextInt(1,5);
        switch (numRandom){
            case 1: System.out.println("---PREGUNTA MATEMÁTICAS---");System.out.println();
                    preguntaMates(j);
                break;
            case 2: System.out.println("---PREGUNTA MASTERMIND---");System.out.println();
                    mastermind(j);
                break;
            case 3: System.out.println("---PREGUNTA GEOGRAFÍA---");System.out.println();
                    preguntaGeografia(j);
                break;
            case 4: System.out.println("---PREGUNTA CRONÓMETRO MENTAL---");System.out.println();
                    preguntaCronometro(j);
                break;
        }
    }

    /**
     *Pregunta de matemáticas, método principal que útiliza la librería exp4j de java para validar las expresiones en formato Strig.
     * Controla exepcione y además suma los puntos en función de la respuesta.
     * A lo largo del código, cuando se fdlla una pregunta, le sumo 0 a los puntos, lo hago en caso de futuras implementaciones
     * como que por ejemplo se llegue a pedir que resten en vez de que sumen 0 puntos.
     * Implementa un instance of Humano y CPU el cual en caso de ser CPU siempre acierta la pregunta.
     */
    public static void preguntaMates(int j){
        int resultJug;
        String expresion = generarExpersion();
        Expression ex = new ExpressionBuilder(expresion).build();
        double resultadoDouble=ex.evaluate();
        int resultadoInt = (int) Math.round(resultadoDouble);
        System.out.println();
        if (modoDepuracion) {
            System.out.println("Resultado: "+resultadoInt);
        }
        System.out.print("RESPUESTA: ");

        if (listaPartida.get(j)instanceof Humano) {
            try {
                resultJug = sc.nextInt();
                sc.nextLine();
                if (resultJug == resultadoInt) {
                    System.out.println("Resultado correcto +1 punto");
                    System.out.println();
                    listaPartida.get(j).puntosPartida = listaPartida.get(j).puntosPartida + 1;
                } else {
                    System.out.println("Resultado erroneo +0 puntos");
                    System.out.println("El resultado era "+resultadoInt);
                    System.out.println();
                    listaPartida.get(j).puntosPartida = listaPartida.get(j).puntosPartida + 0;
                }
            } catch (InputMismatchException e) {
                System.out.println("Resultado erroneo +0 puntos");
                Log.escribirLog("ERROR. Se ha producido un error en la aplicación: "+e.getMessage());
                System.out.println();
                listaPartida.get(j).puntosPartida = listaPartida.get(j).puntosPartida + 0;
            }
        }else if (listaPartida.get(j)instanceof CPU){
            System.out.println(resultadoInt);
            System.out.println("Resultado correcto +1 punto");
            System.out.println();
            listaPartida.get(j).puntosPartida=listaPartida.get(j).puntosPartida+1;
        }
    }

    /**
     *Método que genra expresiones aleatorias. Número de enteros, los enteros y las operaciones.
     * Todo de forma aleatoria. Y lo devuelve en forma de String
     */
    private static String generarExpersion() {
        int numEnteros;
        int num;
        int randomOp;
        String numString;
        String operacion = "";
        String expresion;
        System.out.println("Expresión matemática: ");
        System.out.println();
        numEnteros=random.nextInt(4,8);
        expresion="";
        for (int j = 0; j < numEnteros; j++) {
            num=random.nextInt(2,12);
            randomOp =random.nextInt(1,4);
            switch (randomOp){
                case 1: operacion="+"; break;
                case 2: operacion="-"; break;
                case 3: operacion="*"; break;
            }
            numString=String.valueOf(num);
            expresion=expresion+numString+operacion;
        }
        expresion=expresion.substring(0, expresion.length() - 1);
        System.out.println(expresion);
        return expresion;
    }

    /**
     *Método de la pregunta mastermind que implementa varios métodos, como el método para generar las cifras u
     * el método para comparar y validar.
     * Controla exepciones en caso de introducir parámetros erróneos.
     * Implementa el instance of CPU que hace que la CPU seleccione unas cifras aleatorias en cada uno de sus tuenos.
     */
    public static void mastermind(int j) {
        String respuesta = "";
        boolean valido =true;
        System.out.println("Se ha generado un número de tres cifras no repetidas aleatorio...");
        System.out.println("Adivínalo: ");
        String cifras = generarCifras();
        if (modoDepuracion) {
            System.out.println("Número secreto: "+cifras);
        }
        System.out.println();
        for (int i = 0; i < 3; i++) {
            System.out.println("Intento Nº" + (i + 1));
            System.out.println();
            System.out.print("RESPUESTA: ");
            if (listaPartida.get(j) instanceof Humano){
                do {
                    try {
                        respuesta = sc.next();
                        sc.nextLine();
                        if (respuesta.length()!=3||!respuesta.contains("1")&&!respuesta.contains("2")&&!respuesta.contains("3")
                                &&!respuesta.contains("4")&&!respuesta.contains("5")&&!respuesta.contains("6")
                                &&!respuesta.contains("7")&&!respuesta.contains("8")&&!respuesta.contains("9")){
                            throw new Exception("Parámetros no permitidos (permitido solo 3 ciffras de valores enteros)");
                        }
                        valido=true;
                    } catch (Exception e) {
                        System.err.println("ERROR: "+e.getMessage());
                        System.out.println();
                        System.out.print("RESPUESTA: ");
                        Log.escribirLog("ERROR. Se ha producido un error en la aplicación: "+e.getMessage());
                        valido=false;
                    }

                }while (!valido);
            }else if (listaPartida.get(j) instanceof CPU){
                respuesta=generarCifras();
                System.out.println(respuesta);
            }
            if (respuesta.equals(cifras)) {
                System.out.println(listaPartida.get(j).nombre + " ha adivinado el número. +1 punto");
                listaPartida.get(j).puntosPartida=listaPartida.get(j).puntosPartida+1;
                break;
            }
            compararCifras(respuesta, cifras);
            if (i == 2) {
                System.out.println();
                System.out.println(listaPartida.get(j).nombre + " ha perdido los intentos. +0 puntos");
                System.out.println("El número secreto es "+cifras);
                System.out.println();
                listaPartida.get(j).puntosPartida=listaPartida.get(j).puntosPartida+0;
            }
        }
    }

    /**
     *Método String que devuelve las cifras del mastermind de forma aleatoria, son 3 cifras no repetidas.
     */
    private static String generarCifras() {
        int numRand;
        String num;
        String cifras = "";
        for (int i = 0; i < 3; i++) {
            do {
                numRand = random.nextInt(10);
                num = String.valueOf(numRand);
            } while (cifras.contains(num));
            cifras = cifras + num;
        }
        return cifras;
    }

    /**
     *Método que compara las cifras generadas con la respuesta que ha lanzado el jugador.
     * Controla si hay correctas mal ubicadas o correctas bien ubicadas.
     */
    public static void compararCifras(String respuesta, String cifras) {
        int correctBien = 0;
        int correctMal = 0;

        for (int i = 0; i < 3; i++) {
            if (respuesta.charAt(i) == cifras.charAt(i)) {
                correctBien++;
            } else if (cifras.contains(String.valueOf(respuesta.charAt(i)))) {
                correctMal++;
            }
        }

        System.out.println(correctBien + " cifras correctas bien ubicadas.");
        System.out.println(correctMal + " cifras correctas mal ubicadas.");
    }


    /**
     *Método de las preguntas de Geografía que necesita de los objetos ciudad y de la clse ciudades para leer el fichero "ciudades.csv".
     * Contiene un ArrayList de ciudades que de forma aleatoria y sin repetirse obtienen un orden que determina cual es la ciudad objetivo.
     * Las ciudades que no son las objetivo, mediante la formula de Harversine se comparan todas y se determina cual es la más cercaa a la objetivo.
     * Controla excepciones, solo perrmite la entrada de carácteres de la A a la D.
     * Implementa múltiples métodos debido a su gran tamaño, como la formula, el "menú" de elección de pregunta y el menú en caso de fallar.
     * La CPU en este caso responde un carácter de la A a la D de forma aleatoria con el instance of.
     */
    public static void preguntaGeografia (int j){
        ArrayList<Ciudad> listaCiudades;
        ArrayList<Ciudad> ciudadesPartida = new ArrayList<>();
        HashSet<Integer> indicesUsados = new HashSet<>();
        boolean valido;
        String respuesta = "";
        Ciudades.addCiudadesFichero();
        listaCiudades = Ciudades.getListaCiudades();
        hacerListas(ciudadesPartida, listaCiudades, indicesUsados);
        do {
            valido = true;
            double distanciaA = calculateDistanceByHaversineFormula(ciudadesPartida.get(1).longitud, ciudadesPartida.get(1).latitud, ciudadesPartida.get(0).longitud, ciudadesPartida.get(0).latitud);
            double distanciaB = calculateDistanceByHaversineFormula(ciudadesPartida.get(2).longitud, ciudadesPartida.get(2).latitud, ciudadesPartida.get(0).longitud, ciudadesPartida.get(0).latitud);
            double distanciaC = calculateDistanceByHaversineFormula(ciudadesPartida.get(3).longitud, ciudadesPartida.get(3).latitud, ciudadesPartida.get(0).longitud, ciudadesPartida.get(0).latitud);
            double distanciaD = calculateDistanceByHaversineFormula(ciudadesPartida.get(4).longitud, ciudadesPartida.get(4).latitud, ciudadesPartida.get(0).longitud, ciudadesPartida.get(0).latitud);
            Ciudad ciudadCorecta = ciudadesPartida.get(1);
            String letraCorrecta = "A";
            double distanciaCorrecta = distanciaA;
            if (distanciaB < distanciaCorrecta) {
                distanciaCorrecta = distanciaB;
                ciudadCorecta = ciudadesPartida.get(2);
                letraCorrecta = "B";
            }
            if (distanciaC < distanciaCorrecta) {
                distanciaCorrecta = distanciaC;
                ciudadCorecta = ciudadesPartida.get(3);
                letraCorrecta = "C";
            }
            if (distanciaD < distanciaCorrecta) {
                distanciaCorrecta = distanciaD;
                ciudadCorecta = ciudadesPartida.get(4);
                letraCorrecta = "D";
            }
            pintaTest(ciudadesPartida, distanciaA, distanciaB, distanciaC, distanciaD, letraCorrecta);
            try {
                if (listaPartida.get(j) instanceof Humano) {
                    respuesta = sc.nextLine().toUpperCase();
                } else if (listaPartida.get(j) instanceof CPU) {
                    int respuestaRandom = random.nextInt(1, 5);
                    respuesta = switchRespuestaCPU(respuestaRandom, respuesta);
                    System.out.println(respuesta);
                }
                if (respuesta.length() > 1 || !respuesta.equals("A") && !respuesta.equals("B") && !respuesta.equals("C") && !respuesta.equals("D")) {
                    throw new Exception("OPCIÓN NO VÁLIDA");
                }
                double distanciaRespuesta = switchDistanciaRespuesta(respuesta, distanciaA, distanciaB, distanciaC, distanciaD);
                respuestasResult(j, distanciaRespuesta, distanciaCorrecta, ciudadCorecta, ciudadesPartida, distanciaA, distanciaB, distanciaC, distanciaD);
            } catch (Exception e) {
                System.err.println("ERROR: " + e.getMessage());Log.escribirLog("ERROR. Se ha producido un error en la aplicación: "+e.getMessage());
                valido = false;
            }
        } while (!valido);
    }

    /**
     *Método que en primer lugar usa un do-while para que las ciudades no se repitan dentro del ArrayList de Ciudades.
     * Implementa múltiples ArrayList como ciudadesPartida y listaCiudades y un HashSet para comprobar los indices o posiciones usados anteriormente.
     */
    private static void hacerListas(ArrayList<Ciudad> ciudadesPartida, ArrayList<Ciudad> listaCiudades, HashSet<Integer> indicesUsados) {
        int ciudadRandom;
        do {
            ciudadRandom = JugarPartida.random.nextInt(listaCiudades.size());
        } while (indicesUsados.contains(ciudadRandom));
        Ciudad ciudadObjetivo = listaCiudades.get(ciudadRandom);
        ciudadesPartida.add(ciudadObjetivo);
        indicesUsados.add(ciudadRandom);
        HashSet<String> nombresUsados = new HashSet<>();
        nombresUsados.add(ciudadObjetivo.nombre.toLowerCase());
        while (ciudadesPartida.size() < 5) {
            ciudadRandom = JugarPartida.random.nextInt(listaCiudades.size());
            Ciudad nueva = listaCiudades.get(ciudadRandom);
            String nombreLower = nueva.nombre.toLowerCase();

            if (!nombresUsados.contains(nombreLower)) {
                ciudadesPartida.add(nueva);
                nombresUsados.add(nombreLower);
                indicesUsados.add(ciudadRandom);
            }
        }
    }

    /**
     *Switch que determina las respuestas de la CPU.
     */
    private static String switchRespuestaCPU(int respuestaRandom, String respuesta) {
        switch (respuestaRandom){
            case 1: respuesta = ("A"); break;
            case 2: respuesta = ("B"); break;
            case 3: respuesta = ("C"); break;
            case 4: respuesta = ("D"); break;
        }
        return respuesta;
    }

    /**
     *Métdo que valida el resultado con u if. En caso de acertar suma puntos y se muestra en consola.
     * Y en caso de fallar suma 0 puntos y muestra el test pero con las distancias calculadas y la opción correcta.
     */
    private static void respuestasResult(int j, double distanciaRespuesta, double distanciaCorrecta, Ciudad ciudadCorecta, ArrayList<Ciudad> ciudadesPartida, double distanciaA
            , double distanciaB, double distanciaC, double distanciaD) {
        if (distanciaRespuesta == distanciaCorrecta){
            System.out.println(listaPartida.get(j).getNombre()+" ha acertado. +1 punto");
            System.out.println();
            listaPartida.get(j).puntosPartida=listaPartida.get(j).puntosPartida+1;
        }else{
            System.out.println();
            System.out.println("Ciudad objetivo: "+ ciudadesPartida.get(0).nombre);
            System.out.println("A) "+ ciudadesPartida.get(1).nombre+" -> "+distanciaA+" KM");
            System.out.println("B) "+ ciudadesPartida.get(2).nombre+" -> "+distanciaB+" KM");
            System.out.println("C) "+ ciudadesPartida.get(3).nombre+" -> "+distanciaC+" KM");
            System.out.println("D) "+ ciudadesPartida.get(4).nombre+" -> "+distanciaD+" KM");
            System.out.println("La respuesta correcta era "+ ciudadCorecta.nombre);
            System.out.println();
            System.out.println(listaPartida.get(j).getNombre()+" ha fallado. +0 puntos");
            System.out.println();
            listaPartida.get(j).puntosPartida=listaPartida.get(j).puntosPartida+0;
        }
    }

    /**
     *Switch que devuelve la entrada por teclado de la respuesta en la opción que deseabamos elegir en forma de double.
     */
    private static double switchDistanciaRespuesta(String respuesta, double distanciaA, double distanciaB, double distanciaC, double distanciaD) {
        double distanciaRespuesta = -1;
        switch (respuesta) {
            case "A":
                distanciaRespuesta = distanciaA;
                break;
            case "B":
                distanciaRespuesta = distanciaB;
                break;
            case "C":
                distanciaRespuesta = distanciaC;
                break;
            case "D":
                distanciaRespuesta = distanciaD;
                break;
            default:
                System.err.println("Respuesta no válida");
                break;
        }
        return distanciaRespuesta;
    }

    /**
     *Método que pinta el test al principio de la pregunta, pero en caso de estar activado el modo depuración pinta el mismo menú,
     * pero incluyendo la distancia de cada ciudad y la respuesta correcta en su letra.
     */
    private static void pintaTest(ArrayList<Ciudad> ciudadesPartida, double distanciaA, double distanciaB, double distanciaC, double distanciaD, String letraCorrecta) {
        if (modoDepuracion) {
            System.out.println("Ciudad objetivo: " + ciudadesPartida.get(0).nombre);
            System.out.println("A) " + ciudadesPartida.get(1).nombre + " -> " + distanciaA + " KM");
            System.out.println("B) " + ciudadesPartida.get(2).nombre + " -> " + distanciaB + " KM");
            System.out.println("C) " + ciudadesPartida.get(3).nombre + " -> " + distanciaC + " KM");
            System.out.println("D) " + ciudadesPartida.get(4).nombre + " -> " + distanciaD + " KM");
            System.out.println();
            System.out.println("¿Cuál está más cerca? (A, B, C o D) Respuesta correcta = " + letraCorrecta);
            System.out.print("RESPUESTA: ");
        }else {
            System.out.println("Ciudad objetivo: "+ ciudadesPartida.get(0).nombre);
            System.out.println("A) "+ ciudadesPartida.get(1).nombre);
            System.out.println("B) "+ ciudadesPartida.get(2).nombre);
            System.out.println("C) "+ ciudadesPartida.get(3).nombre);
            System.out.println("D) "+ ciudadesPartida.get(4).nombre);
            System.out.println();
            System.out.println("¿Cuál está más cerca? (A, B, C o D) : ");
            System.out.print("RESPUESTA: ");
        }
    }

    /**
     *Método que recibe como parámetros la latitud y longitud de la ciudad objetivo y de la ciudad a comparar.
     *Usa la formula de Haversine y calcula la distancia en kilómetros entre los dos puntos devolviendola como un int.
     */
    private static int calculateDistanceByHaversineFormula(double lon1, double lat1, double lon2, double lat2) {
        double earthRadius = 6371; // km

        lon1 = Math.toRadians(lon1);
        lat1 = Math.toRadians(lat1);
        lon2 = Math.toRadians(lon2);
        lat2 = Math.toRadians(lat2);

        double dlon = lon2 - lon1;
        double dlat = lat2 - lat1;

        double sinlat = Math.sin(dlat / 2);
        double sinlon = Math.sin(dlon / 2);

        double a = (sinlat * sinlat) + Math.cos(lat1) * Math.cos(lat2) * (sinlon * sinlon);
        double c = 2 * Math.asin(Math.min(1.0, Math.sqrt(a)));

        double distanceInMeters = earthRadius * c * 1000;
        return (int) distanceInMeters;
    }

    /**
     *Método preguntaCronomero que usando el currentTimeMillis calcula el tiempo esperado entre un next line y otro.
     * Después el tiempo transcurrido con el math.round lo paso a formato segundos y si se pasa 0.5 milesimas por arriba o debajo
     * de los segundos objetivo doy como fallada la respuesta.
     * en caso de ser CPU el jugador, hago que siempre fale con un do-while que genera un número siempre 0.5 milesimas
     * por encima o debajo del nñumero objetivo.
     */
    public static void preguntaCronometro (int j){

        double tiempoTranscurrido = 0;
        int segundosObjetivo = random.nextInt(5) + 1;

        System.out.println("Objetivo: " + segundosObjetivo + " segundos");

        if (listaPartida.get(j) instanceof Humano) {
            System.out.println("Pulsa ENTER para comenzar...");
            sc.nextLine();

            long tiempoInicio = System.currentTimeMillis();

            System.out.println("Pulsa ENTER para parar el cronómetro...");
            sc.nextLine();

            long tiempoFin = System.currentTimeMillis();
            tiempoTranscurrido = Math.round(((tiempoFin - tiempoInicio) / 1000.0) * 100.0) / 100.0;

        } else if (listaPartida.get(j) instanceof CPU) {
            double numero;
            do {
                numero = 0 + (6 - 0) * random.nextDouble();
            } while (Math.abs(numero - segundosObjetivo) <= 0.5);
            numero = Math.round(numero * 100.0) / 100.0;
            tiempoTranscurrido = numero;

            System.out.println("CPU pensando...");
            try {
                Thread.sleep(1000); // 1 segundo de espera visual
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }

        System.out.println("Has esperado " + tiempoTranscurrido + " segundos");

            if (Math.abs(tiempoTranscurrido - segundosObjetivo) <= 0.5) {
                System.out.println(listaPartida.get(j).nombre+"ha acertado. +1 punto");
                System.out.println();
                listaPartida.get(j).puntosPartida=listaPartida.get(j).puntosPartida+1;
            } else {
                System.out.println(listaPartida.get(j).nombre+" ha fallado. +0 puntos");
                System.out.println();
                listaPartida.get(j).puntosPartida=listaPartida.get(j).puntosPartida+0;
            }
    }

    /**
     * Podio que imprime en pantalla en orden los jugadores según sus puntos durante la partida, registra todo en el log y
     * además dice si ha habido empates gracias a un int de empate y muestra los que han empatado.
     * Método implementado en Partida.
     */
    private static void podio (){
        for (int i = 0; i < listaPartida.size() - 1; i++) {
            for (int j = i + 1; j < listaPartida.size(); j++) {
                if (listaPartida.get(j).puntosPartida > listaPartida.get(i).puntosPartida) {
                    Jugador jug = listaPartida.get(i);
                    listaPartida.set(i, listaPartida.get(j));
                    listaPartida.set(j, jug);
                }
            }
        }
        int maxPuntos = listaPartida.get(0).puntosPartida;
        String ganadores = listaPartida.get(0).nombre;
        int empate = 1;

        for (int i = 1; i < listaPartida.size(); i++) {
            if (listaPartida.get(i).puntosPartida == maxPuntos) {
                ganadores = ganadores + ", " + listaPartida.get(i).nombre;
                empate++;
            }
        }
        if (empate == 1) {
            System.out.println("El ganador es: " + ganadores + " con " + maxPuntos + " puntos.");
            Log.escribirLog("Fin de partida con " + listaPartida.size() + " jugadores. Ganador ha sido " + ganadores);
        } else {
            System.out.println("Empate entre los jugadores: " + ganadores + " con " + maxPuntos + " puntos.");
            Log.escribirLog("Fin de partida con " + listaPartida.size() + " jugadores. Ha habido empate. Consulte el histórico para más información");
        }
        for (int i = 0; i < listaPartida.size(); i++) {
            System.out.println((i + 1) + ". " + listaPartida.get(i).nombre + " - " + listaPartida.get(i).puntosPartida + " puntos");
        }
    }
}
