import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Implementación del algoritmo First Come First Served (FCFS).
 *
 * Política: los procesos se ejecutan en estricto orden de llegada.
 * Es no apropiativo: una vez que un proceso toma la CPU, no lo suelta
 * hasta terminar su ráfaga completa.
 *
 * Ventajas : sencillo, sin inanición.
 * Desventajas: puede producir el "efecto convoy" (procesos cortos esperan
 *              detrás de procesos muy largos).
 */
public class FCFSScheduler extends Scheduler {

    public FCFSScheduler() {
        algorithmName = "FCFS (First Come First Served)";
    }

    /**
     * Simula FCFS sobre la lista de procesos recibida.
     * Ordena por tiempo de llegada y ejecuta cada uno sin interrupción.
     *
     * @param processes Lista de procesos a planificar
     */
    @Override
    public void simulate(List<Process> processes) {
        // Crear una copia ordenada por AT para no alterar la lista original
        List<Process> sorted = new ArrayList<>(processes);
        sorted.sort(Comparator.comparingInt(Process::getArrivalTime));

        int currentTime = 0; // Reloj de la simulación

        for (Process p : sorted) {
            // Si la CPU está libre antes de que llegue el próximo proceso → ciclo en idle
            if (currentTime < p.getArrivalTime()) {
                // Registrar período de inactividad en el diagrama de Gantt
                ganttChart.addEntry("IDLE", currentTime, p.getArrivalTime());
                currentTime = p.getArrivalTime();
            }

            // El proceso inicia en currentTime y termina tras su ráfaga completa
            int start = currentTime;
            int end   = currentTime + p.getBurstTime();

            // Registrar en el diagrama de Gantt
            ganttChart.addEntry(p.getId(), start, end);

            // Calcular y almacenar todas las métricas del proceso
            computeMetrics(p, start, end);

            // Avanzar el reloj
            currentTime = end;
        }
    }
}
