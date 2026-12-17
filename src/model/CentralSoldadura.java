package model;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Semaphore;

/**
 * Central que gestiona las N estaciones de soldadura.
 *
 * - Semaphore contador (N permisos): controla CUÁNTOS robots pueden soldar a la vez.
 * - Array estaciones + métodos synchronized: decide QUÉ estación concreta usa cada robot,
 *   para que dos robots no elijan la misma estación en el mismo milisegundo.
 */
public class CentralSoldadura {

    // Valores que puede tener cada posición del array.
    // Si el valor es mayor que 0, es el número del robot que la está usando.
    public static final int LIBRE = 0;
    public static final int AVERIADA = -1;

    private final int[] estaciones;
    private final Semaphore semaforo;

    // Contadores de la opción B (averías)
    private int averias = 0;
    private int reparaciones = 0;

    public CentralSoldadura(int numEstaciones) {
        estaciones = new int[numEstaciones]; // al crearse valen 0 = todas LIBRES
        // true = semáforo justo: los robots entran por orden de llegada
        semaforo = new Semaphore(numEstaciones, true);
    }

    // ===================== ROBOTS =====================

    // El robot pide una estación. Devuelve el número de la estación que le ha tocado.
    public int ocuparEstacion(int idRobot) throws InterruptedException {
        // 1) Esperamos a que haya hueco (si las N están ocupadas el robot se bloquea aquí).
        //    El acquire va FUERA del synchronized: si estuviera dentro, el robot se dormiría
        //    con el monitor cogido y nadie podría liberar estaciones -> bloqueo mutuo (deadlock).
        semaforo.acquire();
        // 2) Ya tenemos plaza, ahora buscamos cuál está libre
        return buscarYReservar(idRobot);
    }

    // synchronized: solo un hilo a la vez puede recorrer el array.
    // Así dos robots nunca pueden quedarse con la misma estación.
    private synchronized int buscarYReservar(int idRobot) {
        for (int i = 0; i < estaciones.length; i++) {
            if (estaciones[i] == LIBRE) {
                estaciones[i] = idRobot;
                return i;
            }
        }
        return -1; // no pasa nunca: si tenemos permiso del semáforo, hay alguna libre
    }

    // El robot ha terminado de soldar
    public void liberarEstacion(int numEstacion) {
        marcarLibre(numEstacion);
        semaforo.release(); // devolvemos el permiso -> puede entrar otro robot
    }

    private synchronized void marcarLibre(int numEstacion) {
        estaciones[numEstacion] = LIBRE;
    }

    // ===================== OPCIÓN B: AVERÍAS =====================

    // Lo llama el sensor. Avería una estación LIBRE elegida al azar.
    // Devuelve el número de la estación averiada, o -1 si no ha podido averiar ninguna.
    // Con tryAcquire() la avería se queda un permiso del semáforo,
    // así ningún robot puede entrar en esa estación mientras esté rota.
    // tryAcquire() no se bloquea nunca, por eso sí se puede llamar dentro del synchronized.
    public synchronized int averiarEstacionLibre() {
        // Apuntamos qué estaciones están libres
        List<Integer> libres = new ArrayList<>();
        for (int i = 0; i < estaciones.length; i++) {
            if (estaciones[i] == LIBRE) {
                libres.add(i);
            }
        }
        // Si no hay ninguna libre, o todas las libres ya están reservadas por robots, no hacemos nada
        if (libres.isEmpty() || !semaforo.tryAcquire()) {
            return -1;
        }
        int elegida = libres.get((int) (Math.random() * libres.size()));
        estaciones[elegida] = AVERIADA;
        averias++;
        return elegida;
    }

    // Lo llama el técnico. Devuelve una estación averiada, o -1 si no hay ninguna.
    public synchronized int buscarEstacionAveriada() {
        for (int i = 0; i < estaciones.length; i++) {
            if (estaciones[i] == AVERIADA) {
                return i;
            }
        }
        return -1;
    }

    // El técnico la ha reparado: vuelve a estar libre y devolvemos el permiso al semáforo
    public void repararEstacion(int numEstacion) {
        marcarReparada(numEstacion);
        semaforo.release();
    }

    private synchronized void marcarReparada(int numEstacion) {
        estaciones[numEstacion] = LIBRE;
        reparaciones++;
    }

    // ===================== PARA EL DASHBOARD =====================

    public synchronized String getEstadoEstaciones() {
        String texto = "";
        for (int i = 0; i < estaciones.length; i++) {
            if (estaciones[i] == LIBRE) {
                texto += "[E" + i + ": libre] ";
            } else if (estaciones[i] == AVERIADA) {
                texto += "[E" + i + ": AVERIADA] ";
            } else {
                texto += "[E" + i + ": Robot-" + estaciones[i] + "] ";
            }
        }
        return texto;
    }

    public synchronized int getOcupadas() {
        int ocupadas = 0;
        for (int i = 0; i < estaciones.length; i++) {
            if (estaciones[i] > 0) {
                ocupadas++;
            }
        }
        return ocupadas;
    }

    public synchronized int getAverias() {
        return averias;
    }

    public synchronized int getReparaciones() {
        return reparaciones;
    }

    public int getNumEstaciones() {
        return estaciones.length;
    }
}
