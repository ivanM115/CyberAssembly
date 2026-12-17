package model;

/**
 * Supervisor central de la fábrica.
 *
 * Es un MONITOR clásico: métodos synchronized + wait() / notifyAll().
 * Cuando hay alerta de sobrecalentamiento ("Superescalfament") los robots
 * se quedan dormidos con wait() hasta que el supervisor la resuelve.
 */
public class SupervisorCentral {

    // true mientras haya alerta de sobrecalentamiento
    private boolean alertaActiva = false;

    // El supervisor activa la alerta
    public synchronized void activarAlerta() {
        alertaActiva = true;
    }

    // El supervisor resuelve la alerta y despierta a TODOS los robots que estaban esperando
    public synchronized void resolverAlerta() {
        alertaActiva = false;
        notifyAll();
    }

    // Lo llaman los robots antes de trabajar.
    // Si hay alerta se quedan parados con wait().
    // Se usa while y no if porque cuando el robot se despierta tiene que volver
    // a comprobar la condición (la alerta se podría haber activado otra vez
    // o el hilo se podría despertar sin que nadie le avise).
    public synchronized void esperarSiHayAlerta() throws InterruptedException {
        while (alertaActiva) {
            wait(); // suelta el monitor y se duerme hasta el notifyAll()
        }
    }

    public synchronized boolean isAlertaActiva() {
        return alertaActiva;
    }
}
