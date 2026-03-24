import javax.swing.*;
import java.io.*;
import java.net.*;

public class FC extends JFrame {

    private final JTextArea area;
    private final JButton sendButton;

    public FC() {
        setTitle("File Client");
        setSize(400, 300);
        area = new JTextArea();
        sendButton = new JButton("Select & Send File");

        add(new JScrollPane(area), "Center");
        add(sendButton, "South");

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setVisible(true);

        sendButton.addActionListener(e -> sendFile());
    }

    private void sendFile() {
        try {
            JFileChooser chooser = new JFileChooser();
            int result = chooser.showOpenDialog(this);

            if (result == JFileChooser.APPROVE_OPTION) {
                File selectedFile = chooser.getSelectedFile();

                try (Socket socket = new Socket("localhost", 5000);
                     DataOutputStream dos = new DataOutputStream(socket.getOutputStream());
                     FileInputStream fis = new FileInputStream(selectedFile)) {
                    dos.writeUTF(selectedFile.getName());

                    byte[] buffer = new byte[4096];
                    int bytesRead;

                    while ((bytesRead = fis.read(buffer)) > 0) {
                        dos.write(buffer, 0, bytesRead);
                    }

                    area.append("File sent successfully!\n");
                }
            }
        } catch (IOException | SecurityException ex) {
            area.append("Error: " + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(FC::new);
    }
}
