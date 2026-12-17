package tasks;

import model.CentralSoldadura;
import model.CintaTransportadora;
import model.SupervisorCentral;
import model.TaulerRegistre;

/**
 * Robot de ensamblaje. Para cada coche hace:
 *  1. Comprueba si hay alerta (si la hay, se pausa)
 *  2. Coge una batería de la cinta
 *  3. Pide una estación de soldadura y suelda
 *  4. Firma el certificado en el tablero central
 */
public class RobotTask implements Runnable {

    private final int id;
    private final int cochesAFabricar;
    private final CintaTransportadora cinta;
    private final CentralSoldadura central;
    private final TaulerRegistre tauler;
    private final SupervisorCentral supervisor;

    // volatile: lo escribe el robot y lo lee el dashboard desde otro hilo
    private volatile String estado = "Esperando inicio";
    private volatile int cochesTerminados = 0;

    public RobotTask(int id, int cochesAFabricar, CintaTransportadora cinta, CentralSoldadura central,
                     TaulerRegistre tauler, SupervisorCentral supervisor) {
        this.id = id;
        this.cochesAFabricar = cochesAFabricar;
        this.cinta = cinta;
        this.central = central;
        this.tauler = tauler;
        this.supervisor = supervisor;
    }

    @Override
    public void run() {
        try {
            for (int i = 1; i <= cochesAFabricar; i++) {
                // 1. Protocolo de emergencia
                comprobarAlerta();

                // 2. Coger batería (si la cinta está vacía, espera dentro de cogerBateria)
                estado = "Esperando bateria";
                String bateria = cinta.cogerBateria();

                // 3. Soldar (antes volvemos a mirar la alerta, soldar es lo que calienta)
                comprobarAlerta();
                estado = "Esperando estacion (lleva " + bateria + ")";
                int estacion = central.ocuparEstacion(id);
                try {
                    estado = "Soldando en E" + estacion;
                    Thread.sleep(1000 + (int) (Math.random() * 1000));
                } finally {
                    // Pase lo que pase, la estación se libera
                    central.liberarEstacion(estacion);
                }

                // 4. Firmar el certificado (solo un robot a la vez)
                estado = "Firmando certificado";
                tauler.firmarCertificado();
                cochesTerminados++;
            }
            estado = "TERMINADO";
        } catch (InterruptedException e) {
            estado = "Interrumpido";
            Thread.currentThread().interrupt(); // volvemos a marcar la interrupción (buena práctica)
        }
    }

    private void comprobarAlerta() throws InterruptedException {
        if (supervisor.isAlertaActiva()) {
            estado = "PAUSADO (alerta)"; // solo es para que se vea en el dashboard
        }
        supervisor.esperarSiHayAlerta(); // aquí es donde de verdad se queda esperando
    }

    public String getNombre() {
        return "Robot-" + id;
    }

    public String getEstado() {
        return estado;
    }

    public int getCochesTerminados() {
        return cochesTerminados;
    }

    public int getCochesAFabricar() {
        return cochesAFabricar;
    }
}
