package Bank_project_java.bank_app;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

public class BankAppAllInOne {

    // Main launcher to choose app type
    public static void main(String[] args) {
        System.out.println("Run (S)wing GUI app or (C)onsole app?");
        Scanner scanner = new Scanner(System.in);
        String choice = scanner.nextLine();

        if (choice.equalsIgnoreCase("S")) {
            SwingUtilities.invokeLater(() -> new BankSwingApp().setVisible(true));
        } else {
            BankConsoleApp.runConsole();
        }
        scanner.close();
    }

    static class DatabaseConnector {

        private static final String DB_URL = "jdbc:mysql://localhost:3306/bank_db";
        private static final String USER = "root";
        private static final String PASS = "1234"; // CHANGE THIS

        // Establishes connection to the database
        public static Connection getConnection() throws SQLException {
            try {
                Class.forName("com.mysql.cj.jdbc.Driver");
                return DriverManager.getConnection(DB_URL, USER, PASS);
            } catch (ClassNotFoundException e) {
                System.err.println("JDBC Driver not found. Please add the MySQL Connector/J JAR to your classpath.");
                throw new SQLException("Driver not found", e);
            }
        }
    }

    static class BankLogic {

        // Creates a new account in the database
        public boolean createAccount(String username, double initialBalance) {
            String sql = "INSERT INTO accounts (username, balance) VALUES (?, ?)";
            try (Connection conn = DatabaseConnector.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, username);
                pstmt.setDouble(2, initialBalance);
                int rowsAffected = pstmt.executeUpdate();
                return rowsAffected > 0;
            } catch (SQLException e) {
                if (e.getSQLState().equals("23000")) {
                    System.err.println("Error: Username '" + username + "' already exists.");
                } else {
                    e.printStackTrace();
                }
                return false;
            }
        }

        // Deposits money into an account
        public boolean deposit(String username, double amount) {
            if (amount <= 0) return false;
            String sql = "UPDATE accounts SET balance = balance + ? WHERE username = ?";
            try (Connection conn = DatabaseConnector.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setDouble(1, amount);
                pstmt.setString(2, username);
                int rowsAffected = pstmt.executeUpdate();
                return rowsAffected > 0;
            } catch (SQLException e) {
                e.printStackTrace();
                return false;
            }
        }

        // Withdraws money from an account
        public boolean withdraw(String username, double amount) {
            if (amount <= 0) return false;
            try (Connection conn = DatabaseConnector.getConnection()) {
                conn.setAutoCommit(false); 

                double currentBalance = checkBalance(username, conn); 

                if (currentBalance < amount) {
                    System.err.println("Insufficient funds.");
                    conn.rollback();
                    return false;
                }

                String sql = "UPDATE accounts SET balance = balance - ? WHERE username = ?";
                try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                    pstmt.setDouble(1, amount);
                    pstmt.setString(2, username);
                    int rowsAffected = pstmt.executeUpdate();
                    if (rowsAffected > 0) {
                        conn.commit(); 
                        return true;
                    } else {
                        conn.rollback();
                        return false;
                    }
                }
            } catch (SQLException e) {
                e.printStackTrace();
                return false;
            }
        }

        // Checks the balance for a user
        public double checkBalance(String username) {
            try (Connection conn = DatabaseConnector.getConnection()) {
                return checkBalance(username, conn); 
            } catch (SQLException e) {
                e.printStackTrace();
                return -1;
            }
        }

        // Private helper to check balance with an existing connection
        private double checkBalance(String username, Connection conn) throws SQLException {
            String sql = "SELECT balance FROM accounts WHERE username = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, username);
                try (ResultSet rs = pstmt.executeQuery()) {
                    return rs.next() ? rs.getDouble("balance") : -1;
                }
            }
        }
    }

    static class BankConsoleApp {
        
        // Runs the console application logic
        public static void runConsole() {
            BankLogic bank = new BankLogic();
            Scanner scanner = new Scanner(System.in);

            System.out.println("Welcome to the Bank Console App");
            System.out.print("Enter username: ");
            String username = scanner.nextLine();

            System.out.print("Enter initial balance to create account (or 0 if exists): ");
            double initialBalance = scanner.nextDouble();
            if (initialBalance > 0) {
                if (bank.createAccount(username, initialBalance)) {
                    System.out.println("Account created successfully.");
                } else {
                    System.out.println("Account creation failed (username might exist).");
                }
            }

            System.out.print("Enter deposit amount: ");
            double depositAmount = scanner.nextDouble();
            if (bank.deposit(username, depositAmount)) {
                System.out.println("Deposit successful.");
            } else {
                System.out.println("Deposit failed.");
            }

            System.out.print("Enter withdrawal amount: ");
            double withdrawAmount = scanner.nextDouble();
            if (bank.withdraw(username, withdrawAmount)) {
                System.out.println("Withdrawal successful.");
            } else {
                System.out.println("Withdrawal failed (check funds or username).");
            }

            double balance = bank.checkBalance(username);
            if (balance >= 0) {
                System.out.println("Current balance: " + balance);
            } else {
                System.out.println("Could not find account for user: " + username);
            }
            scanner.close();
        }
    }

    static class BankSwingApp extends JFrame {
        private static final long serialVersionUID = 1L;
        private BankLogic bank;
        private JTextField usernameField;
        private JTextField amountField;
        private JLabel resultLabel;

        // Constructor for the Swing GUI
        public BankSwingApp() {
            bank = new BankLogic();
            setTitle("Bank Application (DB Connected)");
            setSize(400, 250);
            setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            setLocationRelativeTo(null);

            JPanel panel = new JPanel();
            panel.setLayout(new GridLayout(5, 2, 10, 10));
            panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

            panel.add(new JLabel("Username:"));
            usernameField = new JTextField();
            panel.add(usernameField);

            panel.add(new JLabel("Amount:"));
            amountField = new JTextField();
            panel.add(amountField);

            JButton createButton = new JButton("Create Account");
            createButton.addActionListener(e -> handleCreate());
            panel.add(createButton);

            JButton depositButton = new JButton("Deposit");
            depositButton.addActionListener(e -> handleTransaction("Deposit"));
            panel.add(depositButton);

            JButton withdrawButton = new JButton("Withdraw");
            withdrawButton.addActionListener(e -> handleTransaction("Withdraw"));
            panel.add(withdrawButton);

            JButton checkBalanceButton = new JButton("Check Balance");
            checkBalanceButton.addActionListener(e -> checkBalance());
            panel.add(checkBalanceButton);

            resultLabel = new JLabel("Welcome! Enter details.");
            resultLabel.setHorizontalAlignment(SwingConstants.CENTER);
            
            add(panel, BorderLayout.CENTER);
            add(resultLabel, BorderLayout.SOUTH);
        }

        // Helper to get username from text field
        private String getUsername() { return usernameField.getText().trim(); }

        // Helper to get amount from text field
        private double getAmount() {
            try { return Double.parseDouble(amountField.getText()); } 
            catch (NumberFormatException e) { return -1; }
        }
        
        // Handles the 'Create Account' button action
        private void handleCreate() {
            String username = getUsername();
            double amount = getAmount();
            if (username.isEmpty()) { resultLabel.setText("Username cannot be empty."); return; }
            if (amount < 0) { resultLabel.setText("Initial balance cannot be negative."); return; }
            
            if (bank.createAccount(username, amount)) {
                resultLabel.setText("Account created for " + username + ". Balance: $" + amount);
            } else {
                resultLabel.setText("Failed to create account (username may exist).");
            }
        }

        // Handles 'Deposit' and 'Withdraw' button actions
        private void handleTransaction(String type) {
            String username = getUsername();
            double amount = getAmount();
            if (username.isEmpty()) { resultLabel.setText("Username cannot be empty."); return; }
            if (amount <= 0) { resultLabel.setText("Amount must be a positive number."); return; }

            boolean success = false;
            if ("Deposit".equals(type)) {
                success = bank.deposit(username, amount);
                resultLabel.setText(success ? "Deposit successful." : "Deposit failed.");
            } else if ("Withdraw".equals(type)) {
                success = bank.withdraw(username, amount);
                resultLabel.setText(success ? "Withdrawal successful." : "Withdrawal failed (insufficient funds?).");
            }
            if(success) checkBalance();
        }

        // Handles the 'Check Balance' button action
        private void checkBalance() {
            String username = getUsername();
            if (username.isEmpty()) { resultLabel.setText("Username cannot be empty."); return; }
            
            double balance = bank.checkBalance(username);
            if (balance >= 0) {
                resultLabel.setText("Balance for " + username + ": $" + balance);
            } else {
                resultLabel.setText("User '" + username + "' not found.");
            }
        }
    }
}