package com.chatbot;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Scanner;

public class ChatbotApp {
    private static final DateTimeFormatter TIMESTAMP_FORMAT = 
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public static void main(String[] args) {
        System.out.println("╔═══════════════════════════════════════╗");
        System.out.println("║     Welcome to Java Chatbot!          ║");
        System.out.println("║     Type 'exit' to quit               ║");
        System.out.println("╚═══════════════════════════════════════╝");
        System.out.println();

        ChatService chatService = new ChatService();
        Scanner scanner = new Scanner(System.in);

        boolean running = true;

        while (running) {
            System.out.print("User: ");
            String userInput = scanner.nextLine().trim();

            if (userInput.isEmpty()) {
                System.out.println("[Bot] Please enter a message.");
                continue;
            }

            if (userInput.equalsIgnoreCase("exit")) {
                running = false;
                printTimestamp();
                System.out.println("Bot: Goodbye! Have a nice day!");
                break;
            }

            printTimestamp();
            System.out.println("Bot: Bot is typing...");

            try {
                String botReply = chatService.sendMessage(userInput);
                printTimestamp();
                System.out.println("Bot: " + botReply);
            } catch (ChatServiceException e) {
                printTimestamp();
                System.out.println("Bot: Error - " + e.getMessage());
            } catch (Exception e) {
                printTimestamp();
                System.out.println("Bot: Unexpected error - " + e.getMessage());
            }

            System.out.println();
        }

        scanner.close();
        System.out.println("Chat session ended.");
    }

    private static void printTimestamp() {
        System.out.print("[" + LocalDateTime.now().format(TIMESTAMP_FORMAT) + "] ");
    }
}