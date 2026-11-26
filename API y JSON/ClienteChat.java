import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public class ClienteChat {
    private static final int PUERTO = 5000;

    public static void main(String[] args) {
        String servidor = args.length > 0 ? args[0] : "localhost";
        try (var teclado = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));
             var conexion = new Socket()) {
            conexion.connect(new InetSocketAddress(servidor, PUERTO), 5000);
            var entrada = new BufferedReader(new InputStreamReader(
                    conexion.getInputStream(), StandardCharsets.UTF_8));
            var salida = new PrintWriter(conexion.getOutputStream(), true, StandardCharsets.UTF_8);

            System.out.print("Ingresá tu apodo: ");
            System.out.flush();
            String apodo = teclado.readLine();
            if (apodo == null) {
                return;
            }
            salida.println(apodo);
            String bienvenida = entrada.readLine();
            if (bienvenida == null) {
                System.err.println("El servidor cerró la conexión.");
                return;
            }
            System.out.println(bienvenida);
            if (!bienvenida.startsWith("Bienvenido, ")) {
                return;
            }

            Thread receptor = new Thread(() -> escuchar(entrada), "chat-entrada");
            receptor.start();

            String mensaje;
            while (receptor.isAlive() && (mensaje = teclado.readLine()) != null) {
                salida.println(mensaje);
                if (mensaje.strip().equalsIgnoreCase("salir") || salida.checkError()) {
                    break;
                }
            }
            conexion.shutdownOutput();
            receptor.join();
        } catch (IOException e) {
            System.err.println("Error de conexión: " + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private static void escuchar(BufferedReader entrada) {
        try {
            String mensaje;
            while ((mensaje = entrada.readLine()) != null) {
                System.out.println(mensaje);
            }
        } catch (IOException e) {
            System.err.println("Se interrumpió la recepción: " + e.getMessage());
        }
    }
}
