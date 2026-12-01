import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;

public class API {
    private static final String BASE_URL = "https://pokeapi.co/api/v2/";
    private final HttpClient client;

    public API() {
        this.client = HttpClient.newHttpClient();
    }

    //interroga pokeapi per nome o id ed estrae i dati principali
    public Pokemon getPokemon(String query) throws IOException, InterruptedException {
        if (query == null || query.isBlank()) {
            throw new IllegalArgumentException("Inserire un nome o un id valido");
        }

        String normalized = URLEncoder.encode(query.trim().toLowerCase(), StandardCharsets.UTF_8)
                .replace("+", "%20");

        HttpRequest httpRequest = HttpRequest.newBuilder()
                .GET()
                .uri(URI.create(BASE_URL + "pokemon/" + normalized))
                .build();

        HttpResponse<String> response = client.send(httpRequest, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() == 404) {
            throw new IOException("Pokemon non trovato su PokeAPI");
        }
        if (response.statusCode() != 200) {
            throw new IOException("Errore HTTP " + response.statusCode() + " durante la richiesta");
        }

        return parsePokemon(response.body());
    }

    //estrae id, nome, tipo 1 ed eventuale tipo 2 dal json della risposta
    private Pokemon parsePokemon(String jsonBody) throws IOException {
        JsonObject root = JsonParser.parseString(jsonBody).getAsJsonObject();
        int id = root.get("id").getAsInt();
        String name = root.get("name").getAsString();
        JsonArray types = root.getAsJsonArray("types");

        String type1 = extractTypeName(types, 0);
        if (type1 == null) {
            throw new IOException("Risposta JSON priva del tipo principale");
        }
        String type2 = extractTypeName(types, 1);

        return new Pokemon(id, name, type1, type2);
    }

    private String extractTypeName(JsonArray types, int index) {
        if (types == null || index >= types.size()) {
            return null;
        }
        return types.get(index)
                .getAsJsonObject()
                .getAsJsonObject("type")
                .get("name")
                .getAsString();
    }
}
