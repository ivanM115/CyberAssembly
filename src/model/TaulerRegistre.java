package model;

import java.util.concurrent.Semaphore;

/**
 * Tablero de registro central, donde se firma el certificado de calidad de cada coche.
 *
 * Aunque haya varias estaciones soldando a la vez, aquí solo puede firmar
 * UN robot cada vez -> Semaphore(1) (semáforo binario o mutex).
 */
public class TaulerRegistre {

    // Un solo permiso = solo un robot dentro
    private final Semaphore mutex = new Semaphore(1);

    // volatile para que el dashboard (otro hilo) lea siempre el valor actualizado.
    // El ++ no es atómico, pero solo se hace dentro del mutex, así que no hay carrera.
    private volatile int cochesCertificados = 0;

    public void firmarCertificado() throws InterruptedException {
        mutex.acquire(); // si otro robot está firmando, este espera aquí
        try {
            Thread.sleep(300); // tiempo que se tarda en firmar
            cochesCertificados++;
        } finally {
            mutex.release(); // dejamos el tablero libre para el siguiente robot
        }
    }

    public int getCochesCertificados() {
        return cochesCertificados;
    }
}
