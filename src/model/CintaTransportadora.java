package model;

import java.util.LinkedList;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Cinta transportadora de baterías (buffer con capacidad limitada).
 *
 * Productores: los AGV (ponen baterías).
 * Consumidores: los robots (cogen baterías).
 *
 * Se protege con un ReentrantLock y dos Condition:
 *  - cintaNoPlena: aquí esperan los AGV cuando la cinta está llena
 *  - cintaNoBuida: aquí esperan los robots cuando la cinta está vacía
 */
public class CintaTransportadora {

    private final int capacidad;
    private final LinkedList<String> baterias = new LinkedList<>();

    private final ReentrantLock lock = new ReentrantLock();
    private final Condition cintaNoPlena = lock.newCondition();
    private final Condition cintaNoBuida = lock.newCondition();

    public CintaTransportadora(int capacidad) {
        this.capacidad = capacidad;
    }

    // Lo usan los AGV para dejar una batería en la cinta
    public void ponerBateria(String bateria) throws InterruptedException {
        lock.lock();
        try {
            // Si la cinta está llena el AGV espera a que un robot coja alguna
            while (baterias.size() == capacidad) {
                cintaNoPlena.await();
            }
            baterias.add(bateria);
            // Ahora la cinta ya no está vacía: avisamos a un robot que esté esperando
            cintaNoBuida.signal();
        } finally {
            // En el finally para que el lock se libere siempre, aunque salte una excepción
            lock.unlock();
        }
    }

    // Lo usan los robots para coger una batería de la cinta
    public String cogerBateria() throws InterruptedException {
        lock.lock();
        try {
            // Si no hay baterías el robot espera a que un AGV ponga alguna
            while (baterias.isEmpty()) {
                cintaNoBuida.await();
            }
            String bateria = baterias.removeFirst();
            // Ahora hay un hueco libre: avisamos a un AGV que esté esperando
            cintaNoPlena.signal();
            return bateria;
        } finally {
            lock.unlock();
        }
    }

    // Para el dashboard: también se lee con el lock para ver un valor correcto
    public int getCantidad() {
        lock.lock();
        try {
            return baterias.size();
        } finally {
            lock.unlock();
        }
    }

    public int getCapacidad() {
        return capacidad;
    }
}
