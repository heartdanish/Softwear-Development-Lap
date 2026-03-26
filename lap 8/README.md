# Java Chatbot Application

A GUI-based chatbot application using JavaFX with REST API integration.

## Project Structure

```
lap 8/
├── pom.xml
├── src/main/java/com/chatbot/
│   ├── ChatbotApplication.java   # Main GUI application
│   ├── ChatbotController.java   # UI controller & logic
│   ├── ChatService.java         # API integration service
│   ├── ChatServiceException.java # Custom exception
│   └── Config.java             # Configuration (API URL & Key)
├── src/main/resources/
│   ├── main.fxml               # GUI layout
│   └── styles.css              # UI styling
└── README.md                   # This file
```

## Prerequisites

- JDK 11 or higher (JDK 17+ recommended for JavaFX 17)
- Maven 3.6+

## Configuration

Before running the application, you must configure your API credentials:

1. Open `src/main/java/com/chatbot/Config.java`
2. Replace `YOUR_API_URL_HERE` with your actual API endpoint URL
3. Replace `YOUR_API_KEY_HERE` with your actual API key

Example:
```java
public static final String API_URL = "https://api.example.com/chat";
public static final String API_KEY = "sk-1234567890abcdef";
```

## Build & Run

### Using Maven

**Compile the project:**
```bash
mvn compile
```

**Run the application:**
```bash
mvn exec:java
```

### Using an IDE (IntelliJ/Eclipse/VS Code)

1. Import the project as a Maven project
2. Configure your JDK (11+)
3. Run `ChatbotApplication.main()`

## Features

- **Modern GUI** - Clean dark-themed interface with chat bubbles
- **Real-time messaging** - Async API calls with "typing" indicator
- **Timestamps** - Each message shows time
- **Error handling** - Network errors, invalid API keys, server errors
- **Resizable window** - Minimum size 400x500px

## Usage

1. Type your message in the text field
2. Press Enter or click "Send" to send
3. Bot response appears in chat bubbles
4. Click the X or close window to exit

## Dependencies

- **JavaFX 17.0.2** - GUI framework
- **OkHttp 4.12.0** - HTTP client for REST API calls
- **Gson 2.10.1** - JSON parsing library
- **Maven** - Build tool

## Error Handling

The application handles:
- Network errors
- Invalid API key (HTTP 401)
- Forbidden access (HTTP 403)
- Server errors (HTTP 5xx)
- Empty responses

## Customization

### Modify API Request/Response
Edit `ChatService.java`:
- Change request body format in `sendMessage()`
- Adjust response parsing in `parseResponse()`

### Modify Colors
Edit `src/main/resources/styles.css`

### Modify Window Size
Edit `ChatbotApplication.java`:
```java
Scene scene = new Scene(root, 600, 700);
```