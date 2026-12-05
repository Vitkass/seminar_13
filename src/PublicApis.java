import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Locale;

public class PublicApis {
    private static final HttpClient CLIENT = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5)).build();

    private static JsonElement read(String address) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(URI.create(address))
                .timeout(Duration.ofSeconds(15))
                .header("User-Agent", "java-http-seminar/1.0")
                .header("Accept", "application/vnd.github+json")
                .GET().build();
        HttpResponse<String> response = CLIENT.send(request,
                HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        System.out.println("HTTP " + response.statusCode());
        response.headers().firstValue("X-RateLimit-Remaining")
                .ifPresent(value -> System.out.println("remaining=" + value));
        response.headers().firstValue("Link")
                .ifPresent(value -> System.out.println("Link: " + value));
        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            throw new IllegalStateException("HTTP error: " + response.body()
                    .substring(0, Math.min(500, response.body().length())));
        }
        String contentType = response.headers().firstValue("Content-Type").orElse("");
        if (!contentType.toLowerCase(Locale.ROOT).contains("json")) {
            throw new IllegalStateException("Expected JSON, got " + contentType);
        }
        return JsonParser.parseString(response.body());
    }

    public static void main(String[] args) throws Exception {
        String mode = args.length > 0 ? args[0] : "github";
        String repo = args.length > 1 ? args[1] : "Vitkass/seminar_13";
        if (args.length > 2 || !repo.matches("[A-Za-z0-9-]+/[A-Za-z0-9_.-]+")) {
            throw new IllegalArgumentException("Usage: PublicApis.java github|tags OWNER/REPO");
        }
        String address = "https://api.github.com/repos/" + repo;
        switch (mode) {
            case "github": {
                JsonObject repository = read(address).getAsJsonObject();
                // JsonNull and absent fields are printed as null without dereferencing them.
                System.out.println("language=" + repository.get("language"));
                System.out.println("stars=" + repository.get("stargazers_count"));
                System.out.println("description=" + repository.get("description"));
                break;
            }
            case "tags": {
                // Exactly two pages, three tags per page, for the seminar exercise.
                for (int page = 1; page <= 2; page++) {
                    JsonArray tags = read(address + "/tags?per_page=3&page=" + page)
                            .getAsJsonArray();
                    System.out.println("page=" + page + ", items=" + tags.size());
                    for (JsonElement tag : tags) {
                        System.out.println(tag.getAsJsonObject().get("name").getAsString());
                    }
                }
                break;
            }
            default:
                throw new IllegalArgumentException("Supported modes: github | tags");
        }
    }
}
