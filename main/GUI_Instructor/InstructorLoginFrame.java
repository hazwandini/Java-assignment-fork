package GUI_Instructor;

import common_code.CRUD;
import common_code.FileMenu;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.util.List;
import java.util.function.Consumer;

/**
 * Instructor login screen.
 * Reads the instructor ID and password from data/instructor.txt.
 */
public class InstructorLoginFrame extends JFrame {

    private final JTextField instructorIDField;
    private final JPasswordField passwordField;
    private final Consumer<String> onLoginSuccess;

    public InstructorLoginFrame(Consumer<String> onLoginSuccess) {
        this.onLoginSuccess = onLoginSuccess;

        setTitle("Instructor Login");
        setSize(420, 270);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 15));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));

        JLabel titleLabel = new JLabel("Instructor Login", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 22));
        mainPanel.add(titleLabel, BorderLayout.NORTH);

        JPanel inputPanel = new JPanel(new GridLayout(2, 2, 10, 15));

        inputPanel.add(new JLabel("Instructor ID:"));
        instructorIDField = new JTextField();
        inputPanel.add(instructorIDField);

        inputPanel.add(new JLabel("Password:"));
        passwordField = new JPasswordField();
        inputPanel.add(passwordField);

        mainPanel.add(inputPanel, BorderLayout.CENTER);

        JButton loginButton = new JButton("Login");
        loginButton.addActionListener(e -> login());
        passwordField.addActionListener(e -> login());

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(loginButton);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        setContentPane(mainPanel);
    }

    private void login() {
        String instructorID = instructorIDField.getText().trim().toUpperCase();
        String password = new String(passwordField.getPassword());

        if (instructorID.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please enter your instructor ID and password.",
                    "Missing Information",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (!instructorID.matches("INS\\d{3}")) {
            JOptionPane.showMessageDialog(this,
                    "Instructor ID must follow the format INS001.",
                    "Invalid Instructor ID",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            File instructorFile = new File("data", FileMenu.INSTRUCTOR);
            List<String[]> instructors = CRUD.readFile(instructorFile);

            for (int i = 1; i < instructors.size(); i++) {
                String[] row = instructors.get(i);

                // instructor.txt:
                // ID | password | role | name | ...
                if (row.length >= 3
                        && row[0].equalsIgnoreCase(instructorID)
                        && row[1].equals(password)
                        && row[2].equalsIgnoreCase("Instructor")) {

                    if (row[1].equalsIgnoreCase(FileMenu.EMPTY_DOMAIN)) {
                        break;
                    }

                    if (onLoginSuccess == null) {
                        JOptionPane.showMessageDialog(this,
                                "Login successful, but no dashboard action was provided.",
                                "Login",
                                JOptionPane.INFORMATION_MESSAGE);
                        return;
                    }

                    dispose();
                    onLoginSuccess.accept(row[0]);
                    return;
                }
            }

            JOptionPane.showMessageDialog(this,
                    "Incorrect instructor ID or password.",
                    "Login Failed",
                    JOptionPane.ERROR_MESSAGE);

            passwordField.setText("");

        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this,
                    "Unable to read instructor accounts.\n" + ex.getMessage(),
                    "File Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Standalone test entry point.
     * In the full application, pass a callback that opens the instructor dashboard.
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            InstructorLoginFrame loginFrame = new InstructorLoginFrame(
                    instructorID -> new InstructorViewRatingFrame(instructorID, null).setVisible(true)
            );
            loginFrame.setVisible(true);
        });
    }
}
