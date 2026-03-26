package com.chatbot;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import javafx.application.Platform;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

public class ChatService {
    private static final MediaType JSON = MediaType.parse("application/json; charset=utf-8");
    private final OkHttpClient client;
    private final Gson gson;
    private final List<JsonObject> conversationHistory;

    public ChatService() {
        this.client = new OkHttpClient.Builder()
                .connectTimeout(Config.TIMEOUT_SECONDS, TimeUnit.SECONDS)
                .readTimeout(Config.TIMEOUT_SECONDS, TimeUnit.SECONDS)
                .writeTimeout(Config.TIMEOUT_SECONDS, TimeUnit.SECONDS)
                .build();
        this.gson = new Gson();
        this.conversationHistory = new ArrayList<>();
    }

    public void sendMessageAsync(String userMessage, ChatCallback callback) {
        if (userMessage == null || userMessage.trim().isEmpty()) {
            Platform.runLater(() -> callback.onError("Message cannot be empty"));
            return;
        }

        new Thread(() -> {
            try {
                String response = sendMessage(userMessage);
                Platform.runLater(() -> callback.onSuccess(response));
            } catch (ChatServiceException e) {
                Platform.runLater(() -> callback.onError(e.getMessage()));
            } catch (Exception e) {
                Platform.runLater(() -> callback.onError("Unexpected error: " + e.getMessage()));
            }
        }).start();
    }

    public String sendMessage(String userMessage) throws ChatServiceException {
        if (userMessage == null || userMessage.trim().isEmpty()) {
            throw new ChatServiceException("Message cannot be empty");
        }

        JsonObject userMsg = new JsonObject();
        userMsg.addProperty("role", "user");
        userMsg.addProperty("content", userMessage);
        conversationHistory.add(userMsg);

        JsonObject requestBody = new JsonObject();
        requestBody.addProperty("model", Config.MODEL);

        JsonArray messages = new JsonArray();
        for (JsonObject msg : conversationHistory) {
            messages.add(msg);
        }
        requestBody.add("messages", messages);

        String jsonBody = gson.toJson(requestBody);

        Request request = new Request.Builder()
                .url(Config.API_URL)
                .addHeader("Authorization", "Bearer " + Config.API_KEY)
                .addHeader("Content-Type", "application/json")
                .addHeader("HTTP-Referer", "https://localhost")
                .addHeader("X-Title", "JavaFXChatbot")
                .post(RequestBody.create(jsonBody, JSON))
                .build();

        try (Response response = client.newCall(request).execute()) {
            return handleResponse(response);
        } catch (IOException e) {
            throw new ChatServiceException("Network error: " + e.getMessage(), e);
        }
    }

    private String handleResponse(Response response) throws ChatServiceException {
        int code = response.code();
        String body = "";

        try {
            body = response.body() != null ? response.body().string() : "";
        } catch (IOException e) {
            throw new ChatServiceException("Failed to read response body", e);
        }

        if (code == 401) {
            throw new ChatServiceException("Invalid API key. Please check your API_KEY in Config.java");
        }

        if (code == 403) {
            throw new ChatServiceException("Access forbidden. Check API permissions");
        }

        if (code == 404) {
            throw new ChatServiceException("Model not found (404). Please check the model name in Config.java");
        }

        if (code >= 500) {
            throw new ChatServiceException("Server error (" + code + "). Please try again later");
        }

        if (code != 200) {
            throw new ChatServiceException("API error: HTTP " + code + " - " + body);
        }

        if (body.isEmpty()) {
            throw new ChatServiceException("Empty response from server");
        }

        return parseResponse(body);
    }

    private String parseResponse(String responseBody) throws ChatServiceException {
        try {
            JsonObject json = gson.fromJson(responseBody, JsonObject.class);

            if (json.has("choices") && json.getAsJsonArray("choices").size() > 0) {
                JsonObject choice = json.getAsJsonArray("choices").get(0).getAsJsonObject();
                if (choice.has("message")) {
                    JsonObject message = choice.getAsJsonObject("message");
                    if (message.has("content")) {
                        String botResponse = message.get("content").getAsString();
                        
                        JsonObject botMsg = new JsonObject();
                        botMsg.addProperty("role", "assistant");
                        botMsg.addProperty("content", botResponse);
                        conversationHistory.add(botMsg);
                        
                        return botResponse;
                    }
                }
            }

            if (json.has("error")) {
                JsonObject error = json.getAsJsonObject("error");
                String message = error.has("message") ? error.get("message").getAsString() : "Unknown error";
                throw new ChatServiceException("API Error: " + message);
            }

            return json.toString();

        } catch (JsonSyntaxException e) {
            throw new ChatServiceException("Invalid JSON response: " + e.getMessage());
        } catch (Exception e) {
            throw new ChatServiceException("Failed to parse response: " + e.getMessage());
        }
    }

    public void clearHistory() {
        conversationHistory.clear();
    }

    public interface ChatCallback {
        void onSuccess(String response);
        void onError(String error);
    }
}
