package student;

import javax.swing.*;
import java.awt.*;

public class StudentGUI extends JFrame {

    private String studentID;

    private CardLayout cardLayout;
    private JPanel mainPanel;

    public StudentGUI(String studentID) {

        this.studentID = studentID;

        setTitle("Student Management System");
        setSize(1000, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Main layout
        setLayout(new BorderLayout());

        // Navigation menu
        JPanel navigationPanel = new JPanel();
        navigationPanel.setLayout(new GridLayout(5, 1, 5, 5));

        JButton dashboardButton = new JButton("Dashboard");
        JButton browseButton = new JButton("Browse Classes");
        JButton bookingButton = new JButton("My Bookings");
        JButton paymentButton = new JButton("My Payments");
        JButton ratingButton = new JButton("Instructor Ratings");

        navigationPanel.add(dashboardButton);
        navigationPanel.add(browseButton);
        navigationPanel.add(bookingButton);
        navigationPanel.add(paymentButton);
        navigationPanel.add(ratingButton);

        // Main content area
        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        // Create the different panels
        StudentDashboardPanel dashboard =
                new StudentDashboardPanel(studentID);

        StudentBrowsePanel browse =
                new StudentBrowsePanel(studentID);

        StudentBookingPanel booking =
                new StudentBookingPanel(studentID);

        StudentPaymentPanel payment =
                new StudentPaymentPanel(studentID);

        StudentRatingPanel rating =
                new StudentRatingPanel(studentID);

        // Add panels to the main content area
        mainPanel.add(dashboard, "Dashboard");
        mainPanel.add(browse, "Browse");
        mainPanel.add(booking, "Booking");
        mainPanel.add(payment, "Payment");
        mainPanel.add(rating, "Rating");

        // Navigation button actions
        dashboardButton.addActionListener(e ->
                cardLayout.show(mainPanel, "Dashboard"));

        browseButton.addActionListener(e ->
                cardLayout.show(mainPanel, "Browse"));

        bookingButton.addActionListener(e ->
                cardLayout.show(mainPanel, "Booking"));

        paymentButton.addActionListener(e ->
                cardLayout.show(mainPanel, "Payment"));

        ratingButton.addActionListener(e ->
                cardLayout.show(mainPanel, "Rating"));

        add(navigationPanel, BorderLayout.WEST);
        add(mainPanel, BorderLayout.CENTER);

        // Open dashboard first
        cardLayout.show(mainPanel, "Dashboard");

        setVisible(true);
    }

    public static void main(String[] args) {

        String studentID = JOptionPane.showInputDialog(
                null,
                "Enter your Student ID:"
        );

        if (studentID != null && !studentID.trim().isEmpty()) {
            new StudentGUI(studentID.trim());
        }
    }
}
