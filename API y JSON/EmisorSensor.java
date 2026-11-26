import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;

public class EmisorSensor {
    private static final int PUERTO = 6000;
    private static final long INTERVALO_MS = 3000;

    public static void main(String[] args) {
        String id = args.length > 0 ? args[0].strip() : "SENSOR_A";
        String servidor = args.length > 1 ? args[1] : "localhost";
        if (id.isEmpty() || id.contains(":")) {
            System.err.println("Ingresá un ID de sensor sin dos puntos.");
            return;
        }

        try (DatagramSocket socket = new DatagramSocket()) {
            InetAddress destino = InetAddress.getByName(servidor);
            while (!Thread.currentThread().isInterrupted()) {
                double temperatura = ThreadLocalRandom.current().nextInt(180, 351) / 10.0;
                String trama = String.format(Locale.ROOT, "%s:%.1f", id, temperatura);
                byte[] datos = trama.getBytes(StandardCharsets.UTF_8);
                socket.send(new DatagramPacket(datos, datos.length, destino, PUERTO));
                System.out.println("Lectura enviada: " + trama);
                Thread.sleep(INTERVALO_MS);
            }
        } catch (IOException e) {
            System.err.println("Error al enviar la lectura: " + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
