package GUI_Instructor;

import instructor.ViewInstructorRating;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Displays only the ratings belonging to the currently logged-in instructor.
 */
public class InstructorViewRatingFrame extends JFrame {

    private final String instructorID;
    private final ViewInstructorRating ratingLogic;

    private final DefaultTableModel tableModel;
    private final JTable ratingTable;
    private final JLabel totalLabel;
    private final JLabel averageLabel;
    private final JTextField searchField;
    private final JComboBox<String> scoreFilter;

    // Pass the existing instructor dashboard frame so the Back button can return to it.
    public InstructorViewRatingFrame(String instructorID, JFrame dashboardFrame) {
        this.instructorID = instructorID;
        ratingLogic = new ViewInstructorRating(instructorID);

        setTitle("View Instructor Ratings - " + instructorID);
        setSize(950, 580);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel titleLabel = new JLabel("Student Ratings");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 23));

        JLabel instructorLabel = new JLabel("Instructor ID: " + instructorID);
        instructorLabel.setFont(new Font("Arial", Font.PLAIN, 14));

        JPanel headingPanel = new JPanel(new BorderLayout());
        headingPanel.add(titleLabel, BorderLayout.NORTH);
        headingPanel.add(instructorLabel, BorderLayout.SOUTH);

        totalLabel = new JLabel("Total ratings: 0");
        averageLabel = new JLabel("Average rating: 0.00 / 5");

        JPanel summaryPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 8));
        summaryPanel.add(totalLabel);
        summaryPanel.add(averageLabel);

        JPanel topPanel = new JPanel(new BorderLayout(5, 8));
        topPanel.add(headingPanel, BorderLayout.NORTH);
        topPanel.add(summaryPanel, BorderLayout.SOUTH);

        String[] columns = {
                "Rating ID", "Booking ID", "Student ID",
                "Class ID", "Score", "Feedback", "Date"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        ratingTable = new JTable(tableModel);
        ratingTable.setRowHeight(25);
        ratingTable.setAutoResizeMode(JTable.AUTO_RESIZE_LAST_COLUMN);
        ratingTable.getColumnModel().getColumn(5).setPreferredWidth(350);

        JScrollPane scrollPane = new JScrollPane(ratingTable);

        searchField = new JTextField(18);
        scoreFilter = new JComboBox<>(new String[]{
                "All Scores", "5", "4", "3", "2", "1"
        });

        JButton searchButton = new JButton("Search");
        JButton resetButton = new JButton("Reset");

        searchButton.addActionListener(e -> loadRatings());
        resetButton.addActionListener(e -> {
            searchField.setText("");
            scoreFilter.setSelectedItem("All Scores");
            loadRatings();
        });
        searchField.addActionListener(e -> loadRatings());
        scoreFilter.addActionListener(e -> loadRatings());

        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filterPanel.add(new JLabel("Search:"));
        filterPanel.add(searchField);
        filterPanel.add(new JLabel("Rating score:"));
        filterPanel.add(scoreFilter);
        filterPanel.add(searchButton);
        filterPanel.add(resetButton);

        JButton backButton = new JButton("Go Back");
        backButton.addActionListener(e -> {
            dispose();

            // The dashboard is supplied by the main instructor application.
            if (dashboardFrame != null) {
                dashboardFrame.setVisible(true);
                dashboardFrame.toFront();
            }
        });

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottomPanel.add(backButton);

        JPanel centerPanel = new JPanel(new BorderLayout(5, 8));
        centerPanel.add(filterPanel, BorderLayout.NORTH);
        centerPanel.add(scrollPane, BorderLayout.CENTER);

        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(centerPanel, BorderLayout.CENTER);
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        setContentPane(mainPanel);
        loadRatings();
    }

    private void loadRatings() {
        try {
            String keyword = searchField.getText().trim();
            String selectedScore = (String) scoreFilter.getSelectedItem();

            List<String[]> ratings;

            if (!keyword.isEmpty()) {
                ratings = ratingLogic.searchRatings(keyword);
            } else {
                ratings = ratingLogic.viewRatings();
            }

            tableModel.setRowCount(0);

            for (String[] rating : ratings) {
                if (rating.length != 8) {
                    continue;
                }

                if (!"All Scores".equals(selectedScore)
                        && !rating[5].equals(selectedScore)) {
                    continue;
                }

                tableModel.addRow(new Object[]{
                        rating[0],
                        rating[1],
                        rating[2],
                        rating[3],
                        rating[5] + " / 5",
                        rating[6],
                        rating[7]
                });
            }

            totalLabel.setText("Total ratings: " + ratingLogic.getTotalRatings());
            averageLabel.setText(String.format(
                    "Average rating: %.2f / 5",
                    ratingLogic.getAverageRating()
            ));

            if (tableModel.getRowCount() == 0) {
                // An empty table is valid when this instructor has no matching ratings.
                ratingTable.clearSelection();
            }

        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this,
                    "Unable to load instructor ratings.\n" + ex.getMessage(),
                    "Rating Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}
