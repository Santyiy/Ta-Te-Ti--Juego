import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public class ConsumidorDeAPI {
    public static void main(String[] args) {
        String urlElegida = "https://api.open-meteo.com/v1/forecast"
                + "?latitude=-34.60&longitude=-58.38&current=temperature_2m"
                + "&timezone=America%2FArgentina%2FBuenos_Aires";
        String titulo = "Temperatura actual en Buenos Aires (Open-Meteo)";

        if (args.length > 0) {
            if (!args[0].equalsIgnoreCase("github")) {
                System.err.println("Uso: java ConsumidorDeAPI [github]");
                return;
            }
            urlElegida = "https://api.github.com/repos/open-meteo/open-meteo";
            titulo = "Información del repositorio open-meteo/open-meteo (GitHub)";
        }

        HttpClient cliente = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
        HttpRequest peticion = HttpRequest.newBuilder(URI.create(urlElegida))
                .header("Accept", "application/json")
                .header("User-Agent", "ConsumidorDeAPI-Java")
                .timeout(Duration.ofSeconds(20))
                .GET()
                .build();

        try {
            HttpResponse<String> respuesta = cliente.send(
                    peticion, HttpResponse.BodyHandlers.ofString());
            int estado = respuesta.statusCode();
            System.out.println(titulo);
            System.out.println("Código de estado HTTP: " + estado);
            System.out.println(estado == 200 ? "Respuesta en formato JSON:" : "Cuerpo de la respuesta:");
            System.out.println(respuesta.body());
        } catch (IOException e) {
            System.err.println("Ocurrió un error al conectar: " + e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.err.println("La consulta se interrumpió.");
        }
    }
}
