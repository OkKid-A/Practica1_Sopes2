/**
 * Modelo de datos que representa un proceso del sistema operativo.
 * Almacena los datos de entrada (llegada, ráfaga) y los resultados
 * calculados por el algoritmo de planificación (CT, TAT, WT, RT).
 */
public class Process {

    // --- Datos de entrada ---
    private String id; // Identificador del proceso (ej. "P1")
    private int arrivalTime; // Tiempo de llegada a la cola lista
    private int burstTime; // Duración de la BT requerida

    // --- Resultados calculados por el planificador ---
    private int completionTime; // CT: instante en que el proceso termina
    private int turnaroundTime; // TAT: tiempo total desde llegada hasta fin (CT - AT)
    private int waitingTime; // WT: tiempo que el proceso esperó en la cola (TAT - BT)
    private int responseTime; // RT: tiempo desde llegada hasta primera vez en CPU (Start - AT)

    // Tiempo en que el proceso tocó la CPU por primera vez; usado para calcular RT
    private int startTime;

    /**
     * Crea un proceso con los datos de entrada básicos.
     *
     * @param id Identificador del proceso
     * @param arrivalTime Tiempo de llegada al sistema
     * @param burstTime Duración de la ráfaga de CPU
     */
    public Process(String id, int arrivalTime, int burstTime) {
        // Validar que los valores sean no negativos
        if (arrivalTime < 0 || burstTime <= 0) {
            throw new IllegalArgumentException(
                "El tiempo de llegada debe ser >= 0 y la ráfaga de CPU > 0.");
        }
        this.id = id;
        this.arrivalTime = arrivalTime;
        this.burstTime = burstTime;
        this.startTime = -1; // -1 indica que aún no ha iniciado
    }

    // ---- Getters y setters ----

    public String getId() { return id; }

    public int getArrivalTime() { return arrivalTime; }

    public int getBurstTime() { return burstTime; }

    public int getCompletionTime() { return completionTime; }
    public void setCompletionTime(int completionTime) {
        this.completionTime = completionTime;
    }

    public int getTurnaroundTime() { return turnaroundTime; }
    public void setTurnaroundTime(int turnaroundTime) {
        this.turnaroundTime = turnaroundTime;
    }

    public int getWaitingTime() { return waitingTime; }
    public void setWaitingTime(int waitingTime) {
        this.waitingTime = waitingTime;
    }

    public int getResponseTime() { return responseTime; }
    public void setResponseTime(int responseTime) {
        this.responseTime = responseTime;
    }

    public int getStartTime() { return startTime; }
    public void setStartTime(int startTime) {
        // Solo guardar el primer arranque
        if (this.startTime == -1) {
            this.startTime = startTime;
        }
    }

    /**
     * Retorna una representación legible del proceso con todos sus métricas,
     * útil para depuración.
     */
    @Override
    public String toString() {
        return String.format("Proceso[id=%s, AT=%d, BT=%d, CT=%d, TAT=%d, WT=%d, RT=%d]",
            id, arrivalTime, burstTime, completionTime, turnaroundTime, waitingTime, responseTime);
    }
}
