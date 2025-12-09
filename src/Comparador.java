import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;
import java.time.Duration;
import java.util.Scanner;

public class Comparador {

    private static final HttpClient CLIENTE = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .build();

    private static Resultado obtenerMetricasWeb(String urlString) {
        long inicio = System.currentTimeMillis();

        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(new URI(urlString))
                    .timeout(Duration.ofSeconds(10))
                    .GET()
                    .build();

            HttpResponse<String> response = CLIENTE.send(request, BodyHandlers.ofString());

            long fin = System.currentTimeMillis();
            long tiempoRespuestaMs = fin - inicio;

            long tamanoContenidoBytes = 0;

            if (response.statusCode() == 200) {
                tamanoContenidoBytes = response.body().length();
            } else {
                System.out.println("Error al obtener " + urlString + ". Código de respuesta: " + response.statusCode());
            }

            return new Resultado(urlString, tiempoRespuestaMs, tamanoContenidoBytes);

        } catch (Exception e) {
            System.out.println("Fallo la petición a " + urlString + ": " + e.getMessage());
            return null;
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        String url1, url2;

        System.out.println("Comparador de Velocidad y Contenido");

        System.out.print("Introduce la primera URL: ");
        url1 = scanner.nextLine();

        do {
            System.out.print("Introduce la segunda URL: ");
            url2 = scanner.nextLine();
            if (url1.equals(url2)) {
                System.out.println("Las URLs deben ser distintas.");
            }
        } while (url1.equals(url2));

        scanner.close();

        System.out.println("\nObteniendo métricas de " + url1 + "...");
        Resultado resultado1 = obtenerMetricasWeb(url1);

        System.out.println("Obteniendo métricas de " + url2 + "...");
        Resultado  resultado2 = obtenerMetricasWeb(url2);

        System.out.println("\nResultados de la Comparación ");

        if (resultado1 == null && resultado2 == null) {
            System.out.println("No se pudieron obtener métricas de ninguna de las dos URLs.");
            return;
        }

        Resultado masRapida = null;
        Resultado masContenido = null;

        if (resultado1 != null && resultado2 != null) {
            masRapida = (resultado1.tiempoRespuestaMs <= resultado2.tiempoRespuestaMs) ? resultado1 : resultado2;
        } else if (resultado1 != null) {
            masRapida = resultado1;
        } else {
            masRapida = resultado2;
        }

        if (resultado1 != null && resultado2 != null) {
            masContenido = (resultado1.tamanoContenidoBytes >= resultado2.tamanoContenidoBytes) ? resultado1 : resultado2;
        } else if (resultado1 != null) {
            masContenido = resultado1;
        } else {
            masContenido = resultado2;
        }


        if (masRapida != null) {
            System.out.printf("La web más rápida ha sido: %s con %d ms.\n",
                    masRapida.url, masRapida.tiempoRespuestaMs);
        } else {
            System.out.println("No se pudo determinar la web más rápida.");
        }

        if (masContenido != null) {
            System.out.printf("La web con más contenido ha sido: %s con %d caracteres.\n",
                    masContenido.url, masContenido.tamanoContenidoBytes);
        } else {
            System.out.println("No se pudo determinar la web con más contenido.");
        }
    }
}