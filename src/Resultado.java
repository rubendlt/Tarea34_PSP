public class Resultado {
    long tiempoRespuestaMs;
    long tamanoContenidoBytes;
    String url;

    public Resultado(String url, long tiempoRespuestaMs, long tamanoContenidoBytes) {
        this.url = url;
        this.tiempoRespuestaMs = tiempoRespuestaMs;
        this.tamanoContenidoBytes = tamanoContenidoBytes;
    }
}