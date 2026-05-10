public class Jugador {


    protected String nombre;
    protected int puntosPartida;


    public Jugador(String nombre, int puntosPartida) {
        this.nombre = nombre;
        this.puntosPartida = puntosPartida;
    }

    public String getNombre() {return nombre;}

    public void setNombre(String nombre) {this.nombre = nombre;}

}
