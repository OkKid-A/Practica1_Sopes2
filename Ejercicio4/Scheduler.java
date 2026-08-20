import java.util.List;

/**
 * Clase base abstracta para los algoritmos de planificación de CPU.
 * Define el contrato que deben cumplir FCFS y SJF, y proporciona
 * la lógica común para calcular métricas y mostrar resultados.
 */
public abstract class Scheduler {

    // Nombre del algoritmo; cada subclase lo inicializa
    protected String algorithmName;

    // Diagrama de Gantt generado durante la simulación
    protected GanttChart ganttChart = new GanttChart();

    /**
     * Ejecuta la simulación sobre la lista de procesos recibida.
     * Cada subclase implementa la política de selección correspondiente.
     *
     * @param processes Lista de procesos a planificar (se modifica internamente
     *                  al escribir CT, TAT, WT y RT en cada proceso)
     */
    public abstract void simulate(List<Process> processes);

    /**
     * Calcula e imprime en consola todas las métricas (CT, TAT, WT, RT)
     * junto con los promedios de WT y TAT, y el diagrama de Gantt.
     * Debe llamarse después de simulate().
     *
     * @param processes Lista de procesos ya simulados
     */
    public void printResults(List<Process> processes) {
        System.out.println("\n========================================");
        System.out.println("  Resultados: " + algorithmName);
        System.out.println("========================================");

        // Encabezado de la tabla de métricas
        System.out.printf("%-8s %-6s %-6s %-6s %-6s %-6s %-6s%n",
            "Proceso", "AT", "BT", "CT", "TAT", "WT", "RT");
        System.out.println("--------------------------------------------------------");

        double totalTAT = 0;
        double totalWT  = 0;

        for (Process p : processes) {
            System.out.printf("%-8s %-6d %-6d %-6d %-6d %-6d %-6d%n",
                p.getId(),
                p.getArrivalTime(),
                p.getBurstTime(),
                p.getCompletionTime(),
                p.getTurnaroundTime(),
                p.getWaitingTime(),
                p.getResponseTime());
            totalTAT += p.getTurnaroundTime();
            totalWT  += p.getWaitingTime();
        }

        System.out.println("--------------------------------------------------------");
        System.out.printf("Tiempo de espera promedio   (WT avg):  %.2f%n",
            totalWT  / processes.size());
        System.out.printf("Tiempo de retorno promedio  (TAT avg): %.2f%n",
            totalTAT / processes.size());

        // Mostrar el diagrama de Gantt al final
        System.out.println("\nDiagrama de Gantt:");
        ganttChart.print();
        System.out.println();
    }

    /**
     * Calcula CT, TAT, WT y RT para un proceso una vez que se conoce
     * su tiempo de inicio (startTime) y de finalización (completionTime).
     * Centraliza esta lógica para evitar duplicarla en cada subclase.
     *
     * @param p Proceso al que se le calculan las métricas
     * @param startTime Instante en que la CPU empezó a ejecutarlo
     * @param completionTime Instante en que el proceso terminó
     */
    protected void computeMetrics(Process p, int startTime, int completionTime) {
        p.setStartTime(startTime);
        p.setCompletionTime(completionTime);

        // TAT = CT - AT  (tiempo total desde llegada hasta fin)
        p.setTurnaroundTime(completionTime - p.getArrivalTime());

        // WT = TAT - BT  (tiempo que no hizo nada útil)
        p.setWaitingTime(p.getTurnaroundTime() - p.getBurstTime());

        // RT = StartTime - AT  (latencia hasta la primera respuesta)
        p.setResponseTime(startTime - p.getArrivalTime());
    }
}
