import javax.swing.*;
import java.io.*;
import java.net.*;

public class FS extends JFrame {

    private final JTextArea area;

    public FS() {
        setTitle("File Server");
        setSize(400, 300);
        area = new JTextArea();
        add(new JScrollPane(area));
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setVisible(true);

        startServer();
    }

    private void startServer() {
        new Thread(() -> {
            try (ServerSocket server = new ServerSocket(5000)) {
                area.append("Server started...\n");

                try (Socket socket = server.accept();
                     DataInputStream dis = new DataInputStream(socket.getInputStream())) {
                    area.append("Client connected\n");

                    String fileName = dis.readUTF();

                    try (FileOutputStream fos = new FileOutputStream("received_" + fileName)) {
                        byte[] buffer = new byte[4096];
                        int bytesRead;

                        while ((bytesRead = dis.read(buffer)) > 0) {
                            fos.write(buffer, 0, bytesRead);
                        }

                        area.append("File received successfully!\n");
                    }
                }
            } catch (IOException | SecurityException e) {
                area.append("Error: " + e.getMessage());
            }
        }).start();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(FS::new);
    }
}
