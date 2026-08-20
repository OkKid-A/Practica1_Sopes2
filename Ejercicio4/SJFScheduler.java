import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Implementación del algoritmo Shortest Job First (SJF) — versión NO apropiativa.
 *
 * Política: en cada punto de decisión (cuando la CPU queda libre) se selecciona
 * el proceso disponible con la ráfaga de CPU más corta.  Si hay empate en BT,
 * se desempata por orden de llegada (AT).
 *
 * Ventajas : minimiza el tiempo de espera promedio (óptimo para no apropiativo).
 * Desventajas: puede provocar inanición en procesos largos si llegan continuamente
 *              procesos más cortos.
 */
public class SJFScheduler extends Scheduler {

    public SJFScheduler() {
        algorithmName = "SJF (Shortest Job First — no apropiativo)";
    }

    /**
     * Simula SJF no apropiativo sobre la lista de procesos recibida.
     * En cada instante libre elige el proceso disponible con menor BT.
     *
     * @param processes Lista de procesos a planificar
     */
    @Override
    public void simulate(List<Process> processes) {
        // Cola de procesos pendientes (aún no ejecutados)
        List<Process> pending = new ArrayList<>(processes);

        int currentTime = 0; // Reloj de la simulación
        int completed   = 0; // Contador de procesos terminados

        while (completed < processes.size()) {
            // Recopilar todos los procesos que ya llegaron y están esperando
            List<Process> ready = new ArrayList<>();
            for (Process p : pending) {
                if (p.getArrivalTime() <= currentTime) {
                    ready.add(p);
                }
            }

            if (ready.isEmpty()) {
                // Ningún proceso ha llegado aún → avanzar al siguiente AT más cercano
                int nextArrival = pending.stream()
                    .mapToInt(Process::getArrivalTime)
                    .min()
                    .orElse(currentTime + 1);
                ganttChart.addEntry("IDLE", currentTime, nextArrival);
                currentTime = nextArrival;
                continue;
            }

            // Seleccionar el proceso con menor BT; en empate, el de menor AT
            Process selected = ready.stream()
                .min(Comparator
                    .comparingInt(Process::getBurstTime)
                    .thenComparingInt(Process::getArrivalTime))
                .get();

            // Ejecutar el proceso seleccionado hasta completarlo
            int start = currentTime;
            int end   = currentTime + selected.getBurstTime();

            ganttChart.addEntry(selected.getId(), start, end);
            computeMetrics(selected, start, end);

            // Actualizar estado de la simulación
            currentTime = end;
            pending.remove(selected);
            completed++;
        }
    }
}
