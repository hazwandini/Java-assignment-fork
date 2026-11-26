package student;

import javax.swing.*;
import java.awt.*;

public class StudentDashboardPanel extends JPanel {

    public StudentDashboardPanel(String studentID) {

        setLayout(new BorderLayout(10, 10));

        JLabel title = new JLabel(
                "Student Dashboard",
                SwingConstants.CENTER
        );

        title.setFont(new Font("Arial", Font.BOLD, 28));

        JLabel welcome = new JLabel(
                "Welcome, " + studentID + "!",
                SwingConstants.CENTER
        );

        welcome.setFont(new Font("Arial", Font.PLAIN, 20));

        JLabel instruction = new JLabel(
                "Use the navigation menu to manage your classes, bookings and payments.",
                SwingConstants.CENTER
        );

        JPanel contentPanel = new JPanel(new GridLayout(3, 1, 10, 10));

        contentPanel.add(title);
        contentPanel.add(welcome);
        contentPanel.add(instruction);

        add(contentPanel, BorderLayout.CENTER);
    }
}
