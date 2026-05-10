public class Humano extends Jugador {
    protected int puntosTotal;

    /**
     *La única peculiaridad es la existecia del atributo puntod totales.
     */

    public Humano(String nombre, int puntosPartida, int puntosTotal) {
        super(nombre, puntosPartida);
        this.puntosTotal = puntosTotal;
    }

    public int getPuntosTotal() {
        return puntosTotal;
    }

    public void setPuntosTotal(int puntosTotal) {
        this.puntosTotal = puntosTotal;
    }
}
