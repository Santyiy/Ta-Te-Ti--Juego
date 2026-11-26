import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Collectors;

public class ServidorChat {
    private static final int PUERTO = 5000;
    private final List<Sesion> clientes = new CopyOnWriteArrayList<>();

    public static void main(String[] args) throws IOException {
        new ServidorChat().escuchar();
    }

    private void escuchar() throws IOException {
        try (ServerSocket servidor = new ServerSocket(PUERTO)) {
            System.out.println("Servidor de chat TCP en el puerto " + PUERTO);
            while (true) {
                Socket socket = servidor.accept();
                new Thread(() -> atender(socket), "chat-" + socket.getRemoteSocketAddress()).start();
            }
        }
    }

    private void atender(Socket socket) {
        Sesion sesion = null;
        try (Socket conexion = socket;
             var entrada = new BufferedReader(new InputStreamReader(
                     conexion.getInputStream(), StandardCharsets.UTF_8));
             var salida = new PrintWriter(conexion.getOutputStream(), true, StandardCharsets.UTF_8)) {
            String apodo = entrada.readLine();
            if (apodo == null || apodo.isBlank()) {
                salida.println("El apodo no puede estar vacío.");
                return;
            }
            sesion = registrar(apodo.strip(), salida);
            if (sesion == null) {
                salida.println("Ese apodo ya está en uso.");
                return;
            }
            difundir(sesion.apodo + " se conectó.", sesion);

            String mensaje;
            while ((mensaje = entrada.readLine()) != null) {
                mensaje = mensaje.strip();
                if (mensaje.equalsIgnoreCase("salir")) {
                    sesion.enviar("Te desconectaste de la sala.");
                    break;
                }
                if (mensaje.equalsIgnoreCase("/usuarios")) {
                    String apodos = clientes.stream().map(cliente -> cliente.apodo)
                            .collect(Collectors.joining(", "));
                    sesion.enviar("Usuarios conectados: " + apodos);
                } else if (!mensaje.isEmpty()) {
                    difundir(sesion.apodo + ": " + mensaje, sesion);
                }
            }
        } catch (IOException e) {
            System.err.println("Error de conexión con " + socket.getRemoteSocketAddress() + ": " + e.getMessage());
        } finally {
            if (sesion != null) {
                clientes.remove(sesion);
                difundir(sesion.apodo + " se desconectó.", sesion);
            }
        }
    }

    private synchronized Sesion registrar(String apodo, PrintWriter salida) {
        for (Sesion cliente : clientes) {
            if (cliente.apodo.equalsIgnoreCase(apodo)) {
                return null;
            }
        }
        Sesion sesion = new Sesion(apodo, salida);
        // La bienvenida es la primera línea que espera el cliente.
        sesion.enviar("Bienvenido, " + apodo + ". Usá /usuarios o salir.");
        clientes.add(sesion);
        return sesion;
    }

    private void difundir(String mensaje, Sesion remitente) {
        for (Sesion cliente : clientes) {
            if (cliente != remitente) {
                cliente.enviar(mensaje);
            }
        }
    }

    private static class Sesion {
        private final String apodo;
        private final PrintWriter salida;

        Sesion(String apodo, PrintWriter salida) {
            this.apodo = apodo;
            this.salida = salida;
        }

        synchronized void enviar(String mensaje) {
            salida.println(mensaje);
        }
    }
}
