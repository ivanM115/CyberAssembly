package view;

import java.util.List;

import model.CentralSoldadura;
import model.CintaTransportadora;
import model.SupervisorCentral;
import model.TaulerRegistre;
import tasks.AGVTask;
import tasks.RobotTask;
import tasks.TecnicManteniment;

/**
 * Dashboard por consola.
 * Es la única clase (junto con el MainApp) que imprime por pantalla, así los
 * hilos de trabajo no llenan el código de System.out.println.
 * Cada segundo lee el estado de los recursos compartidos y lo muestra.
 */
public class DashboardTask implements Runnable {

    private final CentralSoldadura central;
    private final CintaTransportadora cinta;
    private final SupervisorCentral supervisor;
    private final TaulerRegistre tauler;
    private final List<RobotTask> robots;
    private final List<AGVTask> agvs;
    private final TecnicManteniment tecnico;

    public DashboardTask(CentralSoldadura central, CintaTransportadora cinta, SupervisorCentral supervisor,
                         TaulerRegistre tauler, List<RobotTask> robots, List<AGVTask> agvs,
                         TecnicManteniment tecnico) {
        this.central = central;
        this.cinta = cinta;
        this.supervisor = supervisor;
        this.tauler = tauler;
        this.robots = robots;
        this.agvs = agvs;
        this.tecnico = tecnico;
    }

    @Override
    public void run() {
        int segundos = 0;
        try {
            // Se repite hasta que el main lo interrumpe
            while (!Thread.currentThread().isInterrupted()) {
                mostrar("t = " + segundos + " s");
                Thread.sleep(1000);
                segundos++;
            }
        } catch (InterruptedException e) {
            // El main nos ha interrumpido: se acaba el dashboard
        }
    }

    // Monta todo el texto y lo imprime de golpe para que no se mezcle con otros mensajes
    public void mostrar(String titulo) {
        StringBuilder sb = new StringBuilder();
        sb.append("\n============ DASHBOARD CyberAssembly [" + titulo + "] ============\n");

        String alerta = supervisor.isAlertaActiva() ? "ACTIVA (robots en pausa)" : "no";
        sb.append("Alerta de sobrecalentamiento: " + alerta + "\n");

        int cantidad = cinta.getCantidad();
        sb.append("Cinta de baterias: " + barra(cantidad, cinta.getCapacidad())
                + " " + cantidad + "/" + cinta.getCapacidad() + "\n");

        sb.append("Estaciones ocupadas: " + central.getOcupadas() + "/" + central.getNumEstaciones()
                + "  " + central.getEstadoEstaciones() + "\n");

        sb.append("Averias: " + central.getAverias() + "  Reparadas: " + central.getReparaciones()
                + "  Tecnico: " + tecnico.getEstado() + "\n");

        sb.append("Coches certificados: " + tauler.getCochesCertificados() + "\n");

        sb.append("Robots:\n");
        for (RobotTask r : robots) {
            sb.append(String.format("   %-9s coches %d/%d -> %s\n",
                    r.getNombre(), r.getCochesTerminados(), r.getCochesAFabricar(), r.getEstado()));
        }

        sb.append("AGVs:\n");
        for (AGVTask a : agvs) {
            sb.append(String.format("   %-9s cargadas %-3d -> %s\n",
                    a.getNombre(), a.getBateriasCargadas(), a.getEstado()));
        }

        System.out.print(sb);
    }

    // Dibuja la cinta, por ejemplo [###--]
    private String barra(int cantidad, int capacidad) {
        String texto = "[";
        for (int i = 0; i < capacidad; i++) {
            if (i < cantidad) {
                texto += "#";
            } else {
                texto += "-";
            }
        }
        return texto + "]";
    }
}
