import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Punto de entrada del simulador de planificación de CPU.
 *
 * Flujo principal:
 *  1. Solicitar al usuario la cantidad de procesos.
 *  2. Leer los datos de cada proceso (ID, AT, BT).
 *  3. Mostrar el menú de algoritmos disponibles.
 *  4. Ejecutar la simulación con el algoritmo elegido.
 *  5. Mostrar la tabla de métricas y el diagrama de Gantt.
 *  6. Preguntar si desea continuar con otro algoritmo sobre los mismos procesos.
 */
public class Main {

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        System.out.println("╔══════════════════════════════════════╗");
        System.out.println("║  Simulador de Planificación de CPU   ║");
        System.out.println("╚══════════════════════════════════════╝");

        // Leer procesos una sola vez; se reutilizan para cada algoritmo elegido
        List<Process> processes = readProcesses(sc);

        boolean continuar = true;
        while (continuar) {
            // Mostrar el menú y obtener la selección del usuario
            int opcion = showMenu(sc);

            // Crear copias limpias para que cada ejecución parta de datos frescos
            // (las métricas se escriben directamente sobre los objetos Process)
            List<Process> fresh = cloneProcesses(processes);

            // Instanciar y ejecutar el algoritmo elegido
            Scheduler scheduler;
            switch (opcion) {
                case 1:
                    scheduler = new FCFSScheduler();
                    break;
                case 2:
                    scheduler = new SJFScheduler();
                    break;
                default:
                    System.out.println("Opción no reconocida. Terminando.");
                    break;
            }

            // Ejecutar la simulación con la lista fresca y mostrar resultados
            if (opcion == 1 || opcion == 2) {
                scheduler = (opcion == 1) ? new FCFSScheduler() : new SJFScheduler();
                scheduler.simulate(fresh);
                scheduler.printResults(fresh);
            }

            // Preguntar si desea simular con otro algoritmo
            System.out.print("¿Desea simular con otro algoritmo? (s/n): ");
            String resp = sc.next().trim().toLowerCase();
            continuar = resp.equals("s") || resp.equals("si") || resp.equals("sí");
        }

        System.out.println("\nSimulación finalizada. ¡Hasta luego!");
        sc.close();
    }

    /**
     * Lee del teclado el número de procesos y sus datos.
     * Valida que la cantidad sea positiva y que AT >= 0 y BT > 0.
     *
     * @param sc Scanner de entrada estándar
     * @return Lista de procesos creados con los datos ingresados
     */
    private static List<Process> readProcesses(Scanner sc) {
        int n = 0;

        // Leer número de procesos con validación
        while (n <= 0) {
            System.out.print("\nIngrese el número de procesos (> 0): ");
            try {
                n = Integer.parseInt(sc.next().trim());
                if (n <= 0) {
                    System.out.println("  ERROR: Debe ingresar un número mayor a cero.");
                }
            } catch (NumberFormatException e) {
                System.out.println("  ERROR: Ingrese un número entero válido.");
            }
        }

        List<Process> processes = new ArrayList<>();

        System.out.println("\nIngrese los datos de cada proceso:");
        System.out.println("  (AT = Arrival Time | BT = Burst Time)\n");

        for (int i = 1; i <= n; i++) {
            String id = "P" + i;
            int at = -1, bt = 0;

            // Leer tiempo de llegada con validación
            while (at < 0) {
                System.out.printf("  %s - AT: ", id);
                try {
                    at = Integer.parseInt(sc.next().trim());
                    if (at < 0) {
                        System.out.println("    ERROR: AT no puede ser negativo.");
                    }
                } catch (NumberFormatException e) {
                    System.out.println("    ERROR: Ingrese un número entero válido.");
                }
            }

            // Leer BT con validación
            while (bt <= 0) {
                System.out.printf("  %s - BT:   ", id);
                try {
                    bt = Integer.parseInt(sc.next().trim());
                    if (bt <= 0) {
                        System.out.println("    ERROR: BT debe ser mayor a cero.");
                    }
                } catch (NumberFormatException e) {
                    System.out.println("    ERROR: Ingrese un número entero válido.");
                }
            }

            try {
                processes.add(new Process(id, at, bt));
            } catch (IllegalArgumentException e) {
                // Defensa adicional en caso de condición de borde no cubierta arriba
                System.out.println("    ERROR al crear proceso: " + e.getMessage());
                i--; // Repetir esta iteración
            }
        }

        return processes;
    }

    /**
     * Muestra el menú de selección de algoritmo y retorna la opción elegida.
     * Repite hasta recibir una opción válida.
     *
     * @param sc Scanner de entrada estándar
     * @return Número de opción elegida (1 = FCFS, 2 = SJF)
     */
    private static int showMenu(Scanner sc) {
        int opcion = 0;
        while (opcion < 1 || opcion > 2) {
            System.out.println("\n--- Seleccione el algoritmo de planificación ---");
            System.out.println("  1. FCFS (First Come First Served)");
            System.out.println("  2. SJF  (Shortest Job First — no apropiativo)");
            System.out.print("  Opción: ");
            try {
                opcion = Integer.parseInt(sc.next().trim());
                if (opcion < 1 || opcion > 2) {
                    System.out.println("  ERROR: Elija 1 o 2.");
                }
            } catch (NumberFormatException e) {
                System.out.println("  ERROR: Ingrese un número entero válido.");
            }
        }
        return opcion;
    }

    /**
     * Crea copias independientes de cada proceso de la lista original,
     * con AT y BT intactos pero sin métricas calculadas.
     * Esto permite ejecutar varios algoritmos sobre los mismos datos de entrada.
     *
     * @param original Lista de procesos originales
     * @return Nueva lista con procesos "limpios"
     */
    private static List<Process> cloneProcesses(List<Process> original) {
        List<Process> copy = new ArrayList<>();
        for (Process p : original) {
            copy.add(new Process(p.getId(), p.getArrivalTime(), p.getBurstTime()));
        }
        return copy;
    }
}
