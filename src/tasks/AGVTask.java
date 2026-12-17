package tasks;

import model.CintaTransportadora;

/**
 * Plataforma AGV: trae baterías y las deja en la cinta transportadora (productor).
 * Trabaja sin parar hasta que el MainApp la interrumpe al final de la simulación.
 */
public class AGVTask implements Runnable {

    private final int id;
    private final CintaTransportadora cinta;

    // volatile: lo escribe el AGV y lo lee el dashboard desde otro hilo
    private volatile String estado = "Esperando inicio";
    private volatile int bateriasCargadas = 0;

    public AGVTask(int id, CintaTransportadora cinta) {
        this.id = id;
        this.cinta = cinta;
    }

    @Override
    public void run() {
        try {
            while (!Thread.currentThread().isInterrupted()) {
                estado = "Trayendo bateria";
                Thread.sleep(500 + (int) (Math.random() * 700));

                String bateria = "B" + id + "-" + (bateriasCargadas + 1);
                estado = "Esperando hueco en la cinta";
                cinta.ponerBateria(bateria); // si la cinta está llena, espera dentro
                bateriasCargadas++;
            }
        } catch (InterruptedException e) {
            // Es la forma normal de parar este hilo: el main lo interrumpe
            // y salta la excepción en el sleep() o en el await() de la cinta.
        }
        estado = "PARADO";
    }

    public String getNombre() {
        return "AGV-" + id;
    }

    public String getEstado() {
        return estado;
    }

    public int getBateriasCargadas() {
        return bateriasCargadas;
    }
}
