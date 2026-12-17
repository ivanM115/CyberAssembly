package app;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import model.CentralSoldadura;
import model.CintaTransportadora;
import model.SupervisorCentral;
import model.TaulerRegistre;
import tasks.AGVTask;
import tasks.RobotTask;
import tasks.SensorAvariesTask;
import tasks.TecnicManteniment;
import view.DashboardTask;

/**
 * Clase principal de la simulación CyberAssembly.
 * Pide los parámetros, crea los recursos compartidos, crea y arranca los hilos,
 * hace de supervisor (lanza la alerta), espera a que acaben con join()
 * y muestra el resumen final.
 */
public class MainApp {

    public static void main(String[] args) {
        // ---------- 1. Parámetros ----------
        Scanner sc = new Scanner(System.in);
        System.out.println("=== Simulacion CyberAssembly ===");
        System.out.println("(pulsa Enter para usar el valor por defecto)");
        int numRobots = pedirNumero(sc, "Numero de robots", 4);
        int numAGVs = pedirNumero(sc, "Numero de AGVs", 2);
        int numEstaciones = pedirNumero(sc, "Numero de estaciones de soldadura", 3);
        int capacidadCinta = pedirNumero(sc, "Capacidad de la cinta", 5);
        int cochesPorRobot = pedirNumero(sc, "Coches que fabrica cada robot", 4);

        // ---------- 2. Recursos compartidos (los monitores) ----------
        CintaTransportadora cinta = new CintaTransportadora(capacidadCinta);
        CentralSoldadura central = new CentralSoldadura(numEstaciones);
        TaulerRegistre tauler = new TaulerRegistre();
        SupervisorCentral supervisor = new SupervisorCentral();

        // ---------- 3. Crear tareas e hilos ----------
        List<RobotTask> robots = new ArrayList<>();
        List<Thread> hilosRobots = new ArrayList<>();
        for (int i = 1; i <= numRobots; i++) {
            RobotTask robot = new RobotTask(i, cochesPorRobot, cinta, central, tauler, supervisor);
            robots.add(robot);
            hilosRobots.add(new Thread(robot, robot.getNombre()));
        }

        List<AGVTask> agvs = new ArrayList<>();
        List<Thread> hilosAGVs = new ArrayList<>();
        for (int i = 1; i <= numAGVs; i++) {
            AGVTask agv = new AGVTask(i, cinta);
            agvs.add(agv);
            hilosAGVs.add(new Thread(agv, agv.getNombre()));
        }

        // Opción B: técnico (hilo normal) y sensor de averías (hilo demonio)
        TecnicManteniment tecnico = new TecnicManteniment(central);
        Thread hiloTecnico = new Thread(tecnico, "Tecnico");

        Thread hiloSensor = new Thread(new SensorAvariesTask(central), "Sensor");
        hiloSensor.setDaemon(true); // tiene que ir ANTES del start()

        DashboardTask dashboard = new DashboardTask(central, cinta, supervisor, tauler, robots, agvs, tecnico);
        Thread hiloDashboard = new Thread(dashboard, "Dashboard");

        // ---------- 4. Arrancar todos los hilos ----------
        hiloSensor.start();
        hiloTecnico.start();
        for (Thread t : hilosAGVs) {
            t.start();
        }
        for (Thread t : hilosRobots) {
            t.start();
        }
        hiloDashboard.start();

        try {
            // ---------- 5. El main hace de supervisor: provoca una alerta ----------
            Thread.sleep(5000);
            System.out.println("\n>>> SUPERVISOR: ALERTA DE SOBRECALENTAMIENTO! Los robots se pausan <<<");
            supervisor.activarAlerta();

            Thread.sleep(4000);
            System.out.println("\n>>> SUPERVISOR: Alerta resuelta. Los robots continuan <<<");
            supervisor.resolverAlerta();

            // ---------- 6. Esperar a que los robots fabriquen todos sus coches ----------
            for (Thread t : hilosRobots) {
                t.join();
            }

            // ---------- 7. Parar el resto de hilos ----------
            // Los AGV, el técnico y el dashboard tienen bucles sin fin,
            // así que los paramos con interrupt() y esperamos a que acaben con join().
            for (Thread t : hilosAGVs) {
                t.interrupt();
            }
            hiloTecnico.interrupt();
            hiloDashboard.interrupt();

            for (Thread t : hilosAGVs) {
                t.join();
            }
            hiloTecnico.join();
            hiloDashboard.join();
            // El sensor es demonio: no hace falta join(), muere solo cuando acaba el programa

        } catch (InterruptedException e) {
            System.out.println("El hilo principal ha sido interrumpido");
            Thread.currentThread().interrupt();
        }

        // ---------- 8. Resumen final ----------
        dashboard.mostrar("FINAL");

        int bateriasCargadas = 0;
        for (AGVTask agv : agvs) {
            bateriasCargadas += agv.getBateriasCargadas();
        }
        int cochesEsperados = numRobots * cochesPorRobot;
        int cochesCertificados = tauler.getCochesCertificados();
        int bateriasEnCinta = cinta.getCantidad();

        System.out.println("\n================ RESUMEN FINAL ================");
        System.out.println("Coches esperados:              " + cochesEsperados);
        System.out.println("Coches certificados:           " + cochesCertificados);
        System.out.println("Baterias cargadas por los AGV: " + bateriasCargadas);
        System.out.println("Baterias usadas + en la cinta: " + cochesCertificados + " + " + bateriasEnCinta
                + " = " + (cochesCertificados + bateriasEnCinta));
        System.out.println("Averias: " + central.getAverias() + " | Reparadas: " + central.getReparaciones());

        // Si hubiera condiciones de carrera, alguno de estos números no cuadraría
        if (cochesCertificados == cochesEsperados && bateriasCargadas == cochesCertificados + bateriasEnCinta) {
            System.out.println("OK: todo cuadra, no se ha perdido ni duplicado ningun coche ni bateria");
        } else {
            System.out.println("ERROR: los numeros no cuadran");
        }
    }

    // Pide un número por teclado. Si se pulsa Enter o se escribe algo raro, usa el valor por defecto.
    private static int pedirNumero(Scanner sc, String pregunta, int porDefecto) {
        System.out.print(pregunta + " [" + porDefecto + "]: ");
        if (!sc.hasNextLine()) {
            return porDefecto;
        }
        String linea = sc.nextLine().trim();
        try {
            int numero = Integer.parseInt(linea);
            if (numero > 0) {
                return numero;
            }
        } catch (NumberFormatException e) {
            // no es un número (o está vacío): usamos el valor por defecto
        }
        return porDefecto;
    }
}
