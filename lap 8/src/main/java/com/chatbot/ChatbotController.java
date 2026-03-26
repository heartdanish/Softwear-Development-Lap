package com.chatbot;

import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.TextAlignment;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class ChatbotController {
    @FXML
    private TextField messageInput;
    @FXML
    private VBox messagesContainer;
    @FXML
    private Label statusLabel;
    @FXML
    private ScrollPane chatScroll;

    private ChatService chatService;
    private final DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");

    @FXML
    public void initialize() {
        chatService = new ChatService();
        
        addMessage("Bot", "Hello! I'm your AI assistant. How can I help you today?", true);
    }

    @FXML
    private void sendMessage() {
        String userMessage = messageInput.getText().trim();
        
        if (userMessage.isEmpty()) {
            return;
        }

        addMessage("You", userMessage, false);
        messageInput.clear();

        setStatus("Bot is typing...", true);

        chatService.sendMessageAsync(userMessage, new ChatService.ChatCallback() {
            @Override
            public void onSuccess(String response) {
                addMessage("Bot", response, true);
                setStatus("Ready", false);
                scrollToBottom();
            }

            @Override
            public void onError(String error) {
                addMessage("Bot", "Error: " + error, true);
                setStatus("Error occurred", false);
                scrollToBottom();
            }
        });
    }

    private void addMessage(String sender, String text, boolean isBot) {
        if (messagesContainer == null) {
            return;
        }
        
        VBox messageBox = new VBox(5);
        messageBox.setAlignment(isBot ? Pos.CENTER_LEFT : Pos.CENTER_RIGHT);
        messageBox.setMaxWidth(450);

        Label senderLabel = new Label(sender + " • " + LocalDateTime.now().format(timeFormatter));
        senderLabel.getStyleClass().add("timestamp");

        Label messageLabel = new Label(text);
        messageLabel.getStyleClass().add(isBot ? "bot-message" : "user-message");
        messageLabel.setWrapText(true);
        messageLabel.setTextAlignment(isBot ? TextAlignment.LEFT : TextAlignment.RIGHT);

        messageBox.getChildren().addAll(senderLabel, messageLabel);
        
        if (!isBot) {
            messageBox.setAlignment(Pos.CENTER_RIGHT);
            messageLabel.setMaxWidth(400);
        }

        messagesContainer.getChildren().add(messageBox);
    }

    private void setStatus(String text, boolean isTyping) {
        if (statusLabel == null) {
            return;
        }
        statusLabel.setText(text);
        statusLabel.getStyleClass().clear();
        statusLabel.getStyleClass().add(isTyping ? "status-typing" : "status-label");
    }

    private void scrollToBottom() {
        if (chatScroll != null) {
            chatScroll.setVvalue(1.0);
        }
    }
}