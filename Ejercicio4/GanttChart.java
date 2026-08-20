import java.util.ArrayList;
import java.util.List;

/**
 * Genera y muestra en consola el diagrama de Gantt de la ejecución.
 * Cada entrada de la tabla registra qué proceso ocupó la CPU y en qué
 * intervalo de tiempo lo hizo.
 */
public class GanttChart {

    /**
     * Representa un bloque del diagrama de Gantt:
     * el proceso que ejecutó y su ventana de tiempo [inicio, fin).
     */
    public static class Entry {
        String processId; // "IDLE" cuando la CPU está desocupada
        int start;
        int end;

        public Entry(String processId, int start, int end) {
            this.processId = processId;
            this.start = start;
            this.end = end;
        }
    }

    // Lista de bloques en orden cronológico
    private List<Entry> entries = new ArrayList<>();

    /**
     * Agrega un bloque al diagrama.
     *
     * @param processId Identificador del proceso (o "IDLE")
     * @param start Instante de inicio del bloque
     * @param end Instante de fin del bloque
     */
    public void addEntry(String processId, int start, int end) {
        if (start >= end) {
            // Bloque vacío — no agregar
            return;
        }
        entries.add(new Entry(processId, start, end));
    }

    /**
     * Imprime el diagrama de Gantt en dos filas:
     *  - Fila superior: etiquetas de cada bloque enmarcadas
     *  - Fila inferior: marcas de tiempo en los bordes de cada bloque
     *
     * Ejemplo:
     *  | P1 | P2 | IDLE | P3 |
     *  0    3    7      9    12
     */
    public void print() {
        if (entries.isEmpty()) {
            System.out.println("  (diagrama vacío)");
            return;
        }

        // --- Construir la fila de etiquetas ---
        StringBuilder topRow = new StringBuilder(" ");
        for (Entry e : entries) {
            // Cada celda tiene al menos 4 caracteres de ancho para legibilidad
            String label = " " + e.processId + " ";
            topRow.append("|").append(label);
        }
        topRow.append("|");

        // --- Construir la fila de tiempos ---
        // La anchura de cada celda debe coincidir con el label de arriba
        StringBuilder bottomRow = new StringBuilder();
        int pos = 0; // posición en la fila inferior (en caracteres)

        for (int i = 0; i < entries.size(); i++) {
            Entry e = entries.get(i);
            String label = " " + e.processId + " ";
            int cellWidth = label.length() + 1; // +1 por el '|'

            String timeStr = String.valueOf(e.start);

            // Colocar el número de tiempo y rellenar con espacios hasta el borde derecho
            bottomRow.append(timeStr);
            // Espacios para llegar al siguiente borde
            int spacesNeeded = cellWidth - timeStr.length();
            for (int s = 0; s < spacesNeeded; s++) {
                bottomRow.append(" ");
            }
            pos += cellWidth;
        }
        // Agregar el tiempo final (fin del último bloque)
        bottomRow.append(entries.get(entries.size() - 1).end);

        System.out.println(topRow);
        System.out.println(bottomRow);
    }

    /** Retorna los bloques para consultas externas (ej. cálculo de RT). */
    public List<Entry> getEntries() {
        return entries;
    }
}
