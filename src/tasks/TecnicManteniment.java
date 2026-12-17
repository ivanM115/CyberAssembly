package tasks;

import model.CentralSoldadura;

/**
 * OPCIÓN B: técnico de mantenimiento.
 * Revisa las estaciones y, si encuentra una averiada, la repara y la vuelve a activar.
 * NO es demonio: el MainApp lo interrumpe al final y espera a que acabe con join().
 */
public class TecnicManteniment implements Runnable {

    private final CentralSoldadura central;

    // volatile: lo lee el dashboard desde otro hilo
    private volatile String estado = "Vigilando";

    public TecnicManteniment(CentralSoldadura central) {
        this.central = central;
    }

    @Override
    public void run() {
        try {
            while (!Thread.currentThread().isInterrupted()) {
                int estacion = central.buscarEstacionAveriada();
                if (estacion == -1) {
                    estado = "Vigilando";
                    Thread.sleep(500); // no hay averías, vuelve a mirar en medio segundo
                } else {
                    estado = "Reparando E" + estacion;
                    Thread.sleep(2500); // tiempo de reparación
                    central.repararEstacion(estacion);
                }
            }
        } catch (InterruptedException e) {
            // El main nos interrumpe cuando se acaba la producción
        }
        estado = "Fin de turno";
    }

    public String getEstado() {
        return estado;
    }
}
