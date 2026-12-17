package tasks;

import model.CentralSoldadura;

/**
 * OPCIÓN B: sensor que provoca averías aleatorias en las estaciones de soldadura.
 *
 * En el MainApp se marca como hilo DEMONIO (setDaemon(true)).
 * Un hilo demonio no impide que el programa termine: cuando acaban todos
 * los hilos normales, la JVM lo mata sola. Por eso puede tener un bucle
 * infinito y no hace falta interrumpirlo ni hacerle join().
 */
public class SensorAvariesTask implements Runnable {

    private final CentralSoldadura central;

    public SensorAvariesTask(CentralSoldadura central) {
        this.central = central;
    }

    @Override
    public void run() {
        try {
            while (true) {
                Thread.sleep(2000 + (int) (Math.random() * 2000));
                // La central elige una estación libre al azar y la marca como AVERIADA.
                // Si no hay ninguna libre no pasa nada, lo intentará en la siguiente vuelta.
                central.averiarEstacionLibre();
            }
        } catch (InterruptedException e) {
            // No debería pasar, pero si pasa el sensor simplemente se para
        }
    }
}
