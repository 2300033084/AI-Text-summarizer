import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Scanner;

public class Main {

    private static final String API_URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent";

    /** Loads the Gemini API key from the GEMINI_API_KEY environment variable or a local .env file. */
    private static String loadApiKey() throws IOException {
        String envKey = System.getenv("GEMINI_API_KEY");
        if (envKey != null && !envKey.isBlank()) {
            return envKey.trim();
        }

        Path envFile = Path.of(".env");
        if (Files.exists(envFile)) {
            for (String rawLine : Files.readAllLines(envFile)) {
                String line = rawLine.trim();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }
                int eqIndex = line.indexOf('=');
                if (eqIndex <= 0) {
                    continue;
                }
                String name = line.substring(0, eqIndex).trim();
                if (!"GEMINI_API_KEY".equals(name)) {
                    continue;
                }
                String value = line.substring(eqIndex + 1).trim();
                if ((value.startsWith("\"") && value.endsWith("\""))
                        || (value.startsWith("'") && value.endsWith("'"))) {
                    value = value.substring(1, value.length() - 1).trim();
                }
                if (!value.isEmpty()) {
                    return value;
                }
            }
        }
        return null;
    }

public static void main(String[] args) throws Exception {
        String apiKey = loadApiKey();
        if (apiKey == null) {
            System.err.println("Error: GEMINI_API_KEY is not set. Set the GEMINI_API_KEY environment variable or add it to a .env file.");
            System.exit(1);
        }

        Scanner scanner = new Scanner(System.in);
        System.out.println("=== AI Text Summarizer ===");
        System.out.print("Enter text to summarize: ");
        String userText = scanner.nextLine();

        // Build the JSON request body
        String requestBody = "{"
                + "\"contents\": [{"
                + "\"parts\": [{"
                + "\"text\": \"Summarize this in 3 lines: " + userText + "\""
                + "}]"
                + "}]"
                + "}";

        // Create HTTP client and request
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(API_URL))
                .header("Content-Type", "application/json")
                .header("x-goog-api-key", apiKey)
                .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                .build();

        // Send request and get response
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        // Extract just the summary text from JSON response
        String responseBody = response.body();
        int textStart = responseBody.indexOf("\"text\": \"") + 9;
        int textEnd = responseBody.indexOf("\"", textStart);
        String summary = responseBody.substring(textStart, textEnd);

        System.out.println("\n=== Summary ===");
        System.out.println(summary);
    }
}