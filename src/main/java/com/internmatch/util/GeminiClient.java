package com.internmatch.util;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

/**
 * Calls the Google Gemini API (the system's external AI API).
 * The API key is read from the GEMINI_API_KEY environment variable and never stored in code or files.
 */
public class GeminiClient {

    private static final String ENDPOINT = "https://generativelanguage.googleapis.com/v1beta/models/%s:generateContent";
    private static final HttpClient HTTP = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();

    private static String model() {
        String m = System.getenv("GEMINI_MODEL");
        return (m == null || m.trim().isEmpty()) ? "gemini-3.5-flash-lite" : m.trim();
    }

    /**
     * Sends a prompt and returns the model's text answer.
     * @param jsonOutput true to ask Gemini to answer in JSON only
     * @throws IOException if the key is missing, the API is unreachable or it returns an error
     */
    public static String generate(String prompt, boolean jsonOutput) throws IOException {
        String key = System.getenv("GEMINI_API_KEY");
        if (key == null || key.trim().isEmpty()) {
            throw new IOException("GEMINI_API_KEY environment variable is not set.");
        }

        JsonObject part = new JsonObject();
        part.addProperty("text", prompt);
        JsonArray parts = new JsonArray();
        parts.add(part);
        JsonObject content = new JsonObject();
        content.addProperty("role", "user");
        content.add("parts", parts);
        JsonArray contents = new JsonArray();
        contents.add(content);

        JsonObject body = new JsonObject();
        body.add("contents", contents);
        JsonObject config = new JsonObject();
        config.addProperty("temperature", 0.3);
        if (jsonOutput) config.addProperty("responseMimeType", "application/json");
        body.add("generationConfig", config);

        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(String.format(ENDPOINT, model())))
                .timeout(Duration.ofSeconds(60))
                .header("Content-Type", "application/json")
                .header("x-goog-api-key", key.trim())
                .POST(HttpRequest.BodyPublishers.ofString(body.toString(), StandardCharsets.UTF_8))
                .build();

        HttpResponse<String> resp;
        try {
            resp = HTTP.send(req, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("The request to the AI service was interrupted.");
        }
        if (resp.statusCode() != 200) {
            throw new IOException("AI service returned HTTP " + resp.statusCode() + ": " + shorten(resp.body()));
        }

        try {
            JsonObject root = JsonParser.parseString(resp.body()).getAsJsonObject();
            return root.getAsJsonArray("candidates").get(0).getAsJsonObject()
                       .getAsJsonObject("content").getAsJsonArray("parts").get(0).getAsJsonObject()
                       .get("text").getAsString();
        } catch (RuntimeException e) {
            throw new IOException("The AI service returned an unexpected response.");
        }
    }

    private static String shorten(String s) {
        if (s == null) return "";
        return s.length() > 300 ? s.substring(0, 300) + "..." : s;
    }
}
