package student;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class StudentBrowsePanel extends JPanel {

    private StudentBooking studentBooking;

    private JTable scheduleTable;
    private DefaultTableModel tableModel;

    public StudentBrowsePanel(String studentID) {

        studentBooking = new StudentBooking(studentID);

        setLayout(new BorderLayout(10, 10));

        // Page title
        JLabel title = new JLabel(
                "Browse Available Classes",
                SwingConstants.CENTER
        );

        title.setFont(new Font("Arial", Font.BOLD, 24));

        add(title, BorderLayout.NORTH);

        // Table
        String[] columns = {
            "Schedule ID",
            "Class ID",
            "Class Name",
            "Date",
            "Other Details",
            "Status"
        };

        tableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        scheduleTable = new JTable(tableModel);

        JScrollPane scrollPane = new JScrollPane(scheduleTable);

        add(scrollPane, BorderLayout.CENTER);

        // Buttons
        JPanel buttonPanel = new JPanel();

        JButton refreshButton = new JButton("Refresh");
        JButton bookButton = new JButton("Book Selected Class");

        buttonPanel.add(refreshButton);
        buttonPanel.add(bookButton);

        add(buttonPanel, BorderLayout.SOUTH);

        // Button actions
        refreshButton.addActionListener(e -> refreshTable());

        bookButton.addActionListener(e -> bookSelectedClass());

        // Load schedules when panel opens
        refreshTable();
    }

    // DISPLAY AVAILABLE SCHEDULES
    private void refreshTable() {

        tableModel.setRowCount(0);

        try {

            List<String[]> schedules =
                    studentBooking.viewAvailableClasses();

            for (String[] schedule : schedules) {

                String[] cls =
                        StudentData.findClass(schedule[1]);

                String className = "Unknown Class";

                if (cls != null && cls.length > 1) {
                    className = cls[1];
                }

                // Combine schedule columns 3, 4 and 5
                String otherDetails =
                        schedule[3] + " | " +
                        schedule[4] + " | " +
                        schedule[5];

                Object[] row = {
                    schedule[0],
                    schedule[1],
                    className,
                    schedule[2],
                    otherDetails,
                    schedule[6]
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

    // BOOK SELECTED SCHEDULE
    private void bookSelectedClass() {

        int selectedRow = scheduleTable.getSelectedRow();

        if (selectedRow == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select a class first."
            );

            return;
        }

        String scheduleID =
                tableModel.getValueAt(selectedRow, 0).toString();

        int confirmation = JOptionPane.showConfirmDialog(
                this,
                "Do you want to book this class?",
                "Confirm Booking",
                JOptionPane.YES_NO_OPTION
        );

        if (confirmation == JOptionPane.YES_OPTION) {

            try {

                String[] booking =
                        studentBooking.bookClass(scheduleID);

                JOptionPane.showMessageDialog(
                        this,
                        "Booking successful!\n" +
                        "Booking ID: " + booking[0] +
                        "\nStatus: " + booking[6] +
                        "\nPlease proceed to payment."
                );

                refreshTable();

            } catch (Exception e) {

                JOptionPane.showMessageDialog(
                        this,
                        e.getMessage(),
                        "Booking Failed",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        }
    }
}
