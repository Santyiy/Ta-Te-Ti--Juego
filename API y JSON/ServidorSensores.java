import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

public class ServidorSensores {
    private static final int PUERTO = 6000;
    private final Lectura[] historial = new Lectura[10];
    private int siguientePosicion;
    private int cantidad;
    private final ReentrantLock bloqueo = new ReentrantLock();
    private final Condition turnoDisponible = bloqueo.newCondition();
    private long siguienteTurno;

    public static void main(String[] args) throws IOException {
        new ServidorSensores().escuchar();
    }

    private void escuchar() throws IOException {
        try (DatagramSocket servidor = new DatagramSocket(PUERTO)) {
            System.out.println("Servidor de sensores UDP en el puerto " + PUERTO);
            byte[] buffer = new byte[65_535];
            long recibidos = 0;
            while (true) {
                DatagramPacket paquete = new DatagramPacket(buffer, buffer.length);
                servidor.receive(paquete);
                String trama = new String(paquete.getData(), paquete.getOffset(),
                        paquete.getLength(), StandardCharsets.UTF_8);
                long turno = recibidos++;
                new Thread(() -> procesar(trama, turno), "sensor-" + turno).start();
            }
        }
    }

    private void procesar(String trama, long turno) {
        Lectura lectura = interpretar(trama);

        // Los hilos analizan en paralelo y actualizan el historial en orden de llegada.
        bloqueo.lock();
        try {
            while (turno != siguienteTurno) {
                turnoDisponible.awaitUninterruptibly();
            }
            if (lectura == null) {
                System.err.println("Datagrama inválido. Se esperaba ID_SENSOR:TEMPERATURA.");
            } else {
                registrar(lectura);
            }
            siguienteTurno++;
            turnoDisponible.signalAll();
        } finally {
            bloqueo.unlock();
        }
    }

    private Lectura interpretar(String trama) {
        int separador = trama.indexOf(':');
        if (separador < 0) {
            return null;
        }
        String id = trama.substring(0, separador).strip();
        if (id.isEmpty()) {
            return null;
        }
        try {
            double temperatura = Double.parseDouble(trama.substring(separador + 1).strip());
            return Double.isFinite(temperatura) ? new Lectura(id, temperatura) : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private void registrar(Lectura lectura) {
        historial[siguientePosicion] = lectura;
        siguientePosicion = (siguientePosicion + 1) % historial.length;
        cantidad = Math.min(cantidad + 1, historial.length);

        double suma = 0;
        for (int i = 0; i < cantidad; i++) {
            suma += historial[i].temperatura;
        }
        System.out.printf(Locale.ROOT, "%s: %.1f °C | Promedio general (%d lecturas): %.2f °C%n",
                lectura.id, lectura.temperatura, cantidad, suma / cantidad);
    }

    private static class Lectura {
        private final String id;
        private final double temperatura;

        Lectura(String id, double temperatura) {
            this.id = id;
            this.temperatura = temperatura;
        }
    }
}
