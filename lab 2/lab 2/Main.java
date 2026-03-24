import java.awt.*;
import java.sql.*;
import javax.swing.*;

public class Main extends JFrame {

    // ===== DATABASE CONFIGURATION =====
    static final String URL = "jdbc:mysql://localhost:3306/minibank";
    static final String USER = "root";      // change if needed
    static final String PASSWORD = "";      // change if needed

    static Connection con;
    
    // ===== GUI COMPONENTS =====
    private JPanel mainPanel;
    private JTextField accNumberField, amountField, nameField, balanceField;
    private JTextArea displayArea;
    private JButton createBtn, depositBtn, withdrawBtn, balanceBtn, exitBtn;

    // ===== DB CONNECTION =====
    static void connectDB() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            con = DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (ClassNotFoundException | SQLException e) {
            System.out.println("❌ Database Connection Failed");
            System.err.println("Error details: " + e.getMessage());
        }
    }

    // ===== MAIN METHOD =====
    public Main() {
        connectDB();
        initializeGUI();
    }

    // ===== INITIALIZE GUI =====
    private void initializeGUI() {
        setTitle("Mini Banking System - Swing");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(600, 500);
        setLocationRelativeTo(null);
        setResizable(false);

        // Main Panel
        mainPanel = new JPanel();
        mainPanel.setLayout(new BorderLayout(10, 10));
        mainPanel.setBackground(new Color(240, 248, 255));

        // Top Panel - Title
        JPanel titlePanel = new JPanel();
        titlePanel.setBackground(new Color(70, 130, 180));
        JLabel titleLabel = new JLabel("Mini Banking System");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        titleLabel.setForeground(Color.WHITE);
        titlePanel.add(titleLabel);

        // Center Panel - Input Fields
        JPanel inputPanel = new JPanel(new GridLayout(5, 2, 10, 10));
        inputPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        inputPanel.setBackground(new Color(240, 248, 255));

        // Account Number
        JLabel accLabel = new JLabel("Account Number:");
        accNumberField = new JTextField();
        inputPanel.add(accLabel);
        inputPanel.add(accNumberField);

        // Name
        JLabel nameLabel = new JLabel("Name:");
        nameField = new JTextField();
        inputPanel.add(nameLabel);
        inputPanel.add(nameField);

        // Initial Balance
        JLabel balLabel = new JLabel("Amount/Balance:");
        balanceField = new JTextField();
        inputPanel.add(balLabel);
        inputPanel.add(balanceField);

        // Amount
        JLabel amtLabel = new JLabel("Transaction Amount:");
        amountField = new JTextField();
        inputPanel.add(amtLabel);
        inputPanel.add(amountField);

        // Display Area
        JLabel displayLabel = new JLabel("Messages:");
        displayArea = new JTextArea(5, 40);
        displayArea.setEditable(false);
        displayArea.setFont(new Font("Arial", Font.PLAIN, 12));
        JScrollPane scrollPane = new JScrollPane(displayArea);
        inputPanel.add(displayLabel);
        inputPanel.add(scrollPane);

        // Bottom Panel - Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        buttonPanel.setBackground(new Color(240, 248, 255));

        createBtn = new JButton("Create Account");
        depositBtn = new JButton("Deposit");
        withdrawBtn = new JButton("Withdraw");
        balanceBtn = new JButton("Check Balance");
        exitBtn = new JButton("Exit");

        createBtn.setPreferredSize(new Dimension(120, 35));
        depositBtn.setPreferredSize(new Dimension(120, 35));
        withdrawBtn.setPreferredSize(new Dimension(120, 35));
        balanceBtn.setPreferredSize(new Dimension(120, 35));
        exitBtn.setPreferredSize(new Dimension(120, 35));

        // Add Action Listeners
        createBtn.addActionListener(e -> createAccountGUI());
        depositBtn.addActionListener(e -> depositGUI());
        withdrawBtn.addActionListener(e -> withdrawGUI());
        balanceBtn.addActionListener(e -> checkBalanceGUI());
        exitBtn.addActionListener(e -> exitApplication());

        buttonPanel.add(createBtn);
        buttonPanel.add(depositBtn);
        buttonPanel.add(withdrawBtn);
        buttonPanel.add(balanceBtn);
        buttonPanel.add(exitBtn);

        // Add panels to main
        mainPanel.add(titlePanel, BorderLayout.NORTH);
        mainPanel.add(inputPanel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);
        setVisible(true);
    }

    // ===== CREATE ACCOUNT GUI =====
    private void createAccountGUI() {
        try {
            if (accNumberField.getText().isEmpty() || nameField.getText().isEmpty() || balanceField.getText().isEmpty()) {
                displayArea.append("❌ Please fill all fields\n");
                return;
            }

            int acc = Integer.parseInt(accNumberField.getText());
            String name = nameField.getText();
            double bal = Double.parseDouble(balanceField.getText());

            String sql = "INSERT INTO account VALUES (?,?,?)";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, acc);
            ps.setString(2, name);
            ps.setDouble(3, bal);

            ps.executeUpdate();
            displayArea.append("✅ Account Created Successfully\n");
            clearFields();

        } catch (NumberFormatException ex) {
            displayArea.append("❌ Invalid input format\n");
        } catch (SQLException e) {
            displayArea.append("❌ Database Error: " + e.getMessage() + "\n");
        }
    }

    // ===== DEPOSIT GUI =====
    private void depositGUI() {
        try {
            if (accNumberField.getText().isEmpty() || amountField.getText().isEmpty()) {
                displayArea.append("❌ Please enter Account Number and Amount\n");
                return;
            }

            int acc = Integer.parseInt(accNumberField.getText());
            double amt = Double.parseDouble(amountField.getText());

            String sql = "UPDATE account SET balance = balance + ? WHERE acc_no=?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setDouble(1, amt);
            ps.setInt(2, acc);

            int rows = ps.executeUpdate();
            if (rows > 0)
                displayArea.append("✅ Deposit Successful: ₹" + amt + "\n");
            else
                displayArea.append("❌ Account Not Found\n");
            
            clearFields();

        } catch (NumberFormatException ex) {
            displayArea.append("❌ Invalid input format\n");
        } catch (SQLException e) {
            displayArea.append("❌ Database Error: " + e.getMessage() + "\n");
        }
    }

    // ===== WITHDRAW GUI =====
    private void withdrawGUI() {
        try {
            if (accNumberField.getText().isEmpty() || amountField.getText().isEmpty()) {
                displayArea.append("❌ Please enter Account Number and Amount\n");
                return;
            }

            int acc = Integer.parseInt(accNumberField.getText());
            double amt = Double.parseDouble(amountField.getText());

            String check = "SELECT balance FROM account WHERE acc_no=?";
            PreparedStatement ps1 = con.prepareStatement(check);
            ps1.setInt(1, acc);
            ResultSet rs = ps1.executeQuery();

            if (rs.next()) {
                if (rs.getDouble(1) >= amt) {
                    String sql = "UPDATE account SET balance = balance - ? WHERE acc_no=?";
                    PreparedStatement ps2 = con.prepareStatement(sql);
                    ps2.setDouble(1, amt);
                    ps2.setInt(2, acc);
                    ps2.executeUpdate();
                    displayArea.append("✅ Withdrawal Successful: ₹" + amt + "\n");
                } else {
                    displayArea.append("❌ Insufficient Balance\n");
                }
            } else {
                displayArea.append("❌ Account Not Found\n");
            }
            
            clearFields();

        } catch (NumberFormatException ex) {
            displayArea.append("❌ Invalid input format\n");
        } catch (SQLException e) {
            displayArea.append("❌ Database Error: " + e.getMessage() + "\n");
        }
    }

    // ===== CHECK BALANCE GUI =====
    private void checkBalanceGUI() {
        try {
            if (accNumberField.getText().isEmpty()) {
                displayArea.append("❌ Please enter Account Number\n");
                return;
            }

            int acc = Integer.parseInt(accNumberField.getText());

            String sql = "SELECT * FROM account WHERE acc_no=?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, acc);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                displayArea.append("━━━━━━━━━━━━━━━━━━━━━━━\n");
                displayArea.append("Account No : " + rs.getInt("acc_no") + "\n");
                displayArea.append("Name       : " + rs.getString("name") + "\n");
                displayArea.append("Balance    : ₹" + rs.getDouble("balance") + "\n");
                displayArea.append("━━━━━━━━━━━━━━━━━━━━━━━\n");
            } else {
                displayArea.append("❌ Account Not Found\n");
            }

        } catch (NumberFormatException ex) {
            displayArea.append("❌ Invalid input format\n");
        } catch (SQLException e) {
            displayArea.append("❌ Database Error: " + e.getMessage() + "\n");
        }
    }

    // ===== CLEAR FIELDS =====
    private void clearFields() {
        accNumberField.setText("");
        nameField.setText("");
        balanceField.setText("");
        amountField.setText("");
    }

    // ===== EXIT APPLICATION =====
    private void exitApplication() {
        displayArea.append("Thank You for using Mini Banking System!\n");
        JOptionPane.showMessageDialog(this, "Goodbye!", "Exit", JOptionPane.INFORMATION_MESSAGE);
        System.exit(0);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Main());
    }
}
