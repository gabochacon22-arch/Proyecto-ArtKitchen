package modelo.seguridad;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import java.net.InetAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

public final class RecoveryEndpointClient {

    private static final String ENDPOINT_URL = "https://script.google.com/macros/s/ID/exec";
    private static final String APP_TOKEN = "CAMBIAR_ESTO_POR_UN_TOKEN_LARGO_Y_ALEATORIO_32_CHARS";
    private static final Gson GSON = new Gson();

    private static final HttpClient CLIENT = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .followRedirects(HttpClient.Redirect.NORMAL)
            .build();

    private RecoveryEndpointClient() {}

    public static Resultado solicitarCodigo() {
        JsonObject payload = new JsonObject();
        payload.addProperty("token", APP_TOKEN);
        payload.addProperty("action", "request");
        payload.addProperty("equipo", obtenerNombreEquipo());
        return enviar(payload);
    }

    public static Resultado verificarCodigo(String codigo) {
        JsonObject payload = new JsonObject();
        payload.addProperty("token", APP_TOKEN);
        payload.addProperty("action", "verify");
        payload.addProperty("code", codigo == null ? "" : codigo.trim());
        return enviar(payload);
    }

    private static Resultado enviar(JsonObject payload) {
        try {
            HttpRequest req = HttpRequest.newBuilder()
                    .uri(URI.create(ENDPOINT_URL))
                    .timeout(Duration.ofSeconds(15))
                    .header("Content-Type", "application/json; charset=UTF-8")
                    .POST(HttpRequest.BodyPublishers.ofString(GSON.toJson(payload), StandardCharsets.UTF_8))
                    .build();

            HttpResponse<String> resp = CLIENT.send(req, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            if (resp.statusCode() != 200) {
                return new Resultado(false, "Error del servidor (HTTP " + resp.statusCode() + ").");
            }

            JsonObject json = GSON.fromJson(resp.body(), JsonObject.class);
            boolean ok = json != null && json.has("ok") && json.get("ok").getAsBoolean();
            String msg = ok
                    ? (json.has("message") ? json.get("message").getAsString() : "OK")
                    : (json != null && json.has("error") ? json.get("error").getAsString() : "Error desconocido.");
            return new Resultado(ok, msg);

        } catch (Exception ex) {
            return new Resultado(false, "Sin conexión a internet o servicio no disponible. Use la clave maestra offline.");
        }
    }

    private static String obtenerNombreEquipo() {
        try {
            return InetAddress.getLocalHost().getHostName();
        } catch (Exception e) {
            return System.getProperty("user.name", "PC");
        }
    }

    public record Resultado(boolean ok, String mensaje) {}
}