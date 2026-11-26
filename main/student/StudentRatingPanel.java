package student;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class StudentRatingPanel extends JPanel {

    private StudentRating studentRating;
    private StudentBooking studentBooking;

    private JTable ratingTable;
    private DefaultTableModel tableModel;

    public StudentRatingPanel(String studentID) {

        studentRating = new StudentRating(studentID);
        studentBooking = new StudentBooking(studentID);

        setLayout(new BorderLayout(10, 10));

        JLabel title = new JLabel(
                "Instructor Ratings",
                SwingConstants.CENTER
        );

        title.setFont(new Font("Arial", Font.BOLD, 24));

        add(title, BorderLayout.NORTH);

        // Rating history table
        String[] columns = {
            "Rating ID",
            "Booking ID",
            "Class ID",
            "Instructor ID",
            "Score",
            "Feedback",
            "Rating Date"
        };

        tableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        ratingTable = new JTable(tableModel);

        add(new JScrollPane(ratingTable), BorderLayout.CENTER);

        // Buttons
        JPanel buttonPanel = new JPanel();

        JButton refreshButton = new JButton("Refresh");
        JButton rateButton = new JButton("Submit Rating");

        buttonPanel.add(refreshButton);
        buttonPanel.add(rateButton);

        add(buttonPanel, BorderLayout.SOUTH);

        refreshButton.addActionListener(e -> refreshTable());
        rateButton.addActionListener(e -> submitRating());

        refreshTable();
    }

    // DISPLAY RATING HISTORY
    private void refreshTable() {

        tableModel.setRowCount(0);

        try {

            List<String[]> ratings =
                    studentRating.viewRatings();

            for (String[] rating : ratings) {

                if (rating.length != 8) {
                    continue;
                }

                Object[] row = {
                    rating[0],
                    rating[1],
                    rating[3],
                    rating[4],
                    rating[5],
                    rating[6],
                    rating[7]
                };

                tableModel.addRow(row);
            }

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // SUBMIT INSTRUCTOR RATING
    private void submitRating() {

        try {

            List<String[]> bookings =
                    studentBooking.viewBookings();

            DefaultComboBoxModel<String> bookingModel =
                    new DefaultComboBoxModel<>();

            // Only show confirmed bookings
            for (String[] booking : bookings) {

                if (booking.length == 7
                        && booking[6].equalsIgnoreCase("Confirmed")) {

                    bookingModel.addElement(
                            booking[0] + " - " + booking[2]
                    );
                }
            }

            if (bookingModel.getSize() == 0) {

                JOptionPane.showMessageDialog(
                        this,
                        "You have no confirmed bookings to rate."
                );

                return;
            }

            JComboBox<String> bookingBox =
                    new JComboBox<>(bookingModel);

            String[] scores = {
                "1",
                "2",
                "3",
                "4",
                "5"
            };

            JComboBox<String> scoreBox =
                    new JComboBox<>(scores);

            JTextArea feedbackArea = new JTextArea(5, 20);

            feedbackArea.setLineWrap(true);
            feedbackArea.setWrapStyleWord(true);

            JScrollPane feedbackScroll =
                    new JScrollPane(feedbackArea);

            JPanel inputPanel = new JPanel(new GridLayout(3, 2, 5, 5));

            inputPanel.add(new JLabel("Select Booking:"));
            inputPanel.add(bookingBox);

            inputPanel.add(new JLabel("Rating Score:"));
            inputPanel.add(scoreBox);

            inputPanel.add(new JLabel("Feedback:"));
            inputPanel.add(feedbackScroll);

            int choice = JOptionPane.showConfirmDialog(
                    this,
                    inputPanel,
                    "Submit Instructor Rating",
                    JOptionPane.OK_CANCEL_OPTION
            );

            if (choice == JOptionPane.OK_OPTION) {

                String selectedBooking =
                        bookingBox.getSelectedItem().toString();

                String bookingID =
                        selectedBooking.split(" - ")[0];

                int ratingScore =
                        Integer.parseInt(
                                scoreBox.getSelectedItem().toString()
                        );

                String feedback =
                        feedbackArea.getText().trim();

                String[] rating =
                        studentRating.addRating(
                                bookingID,
                                ratingScore,
                                feedback
                        );

                JOptionPane.showMessageDialog(
                        this,
                        "Rating submitted successfully!\n\n" +
                        "Rating ID: " + rating[0] +
                        "\nScore: " + rating[5] +
                        "\nThank you for your feedback!"
                );

                refreshTable();
            }

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage(),
                    "Rating Failed",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}
