package student;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class StudentBookingPanel extends JPanel {

    private StudentBooking studentBooking;

    private JTable bookingTable;
    private DefaultTableModel tableModel;

    public StudentBookingPanel(String studentID) {

        studentBooking = new StudentBooking(studentID);

        setLayout(new BorderLayout(10, 10));

        JLabel title = new JLabel(
                "My Bookings",
                SwingConstants.CENTER
        );

        title.setFont(new Font("Arial", Font.BOLD, 24));

        add(title, BorderLayout.NORTH);

        // Table columns
        String[] columns = {
            "Booking ID",
            "Class ID",
            "Schedule ID",
            "Booking Date",
            "Scheduled Date",
            "Status"
        };

        tableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        bookingTable = new JTable(tableModel);

        add(new JScrollPane(bookingTable), BorderLayout.CENTER);

        // Buttons
        JPanel buttonPanel = new JPanel();

        JButton refreshButton = new JButton("Refresh");
        JButton rescheduleButton = new JButton("Reschedule");
        JButton cancelButton = new JButton("Cancel Booking");

        buttonPanel.add(refreshButton);
        buttonPanel.add(rescheduleButton);
        buttonPanel.add(cancelButton);

        add(buttonPanel, BorderLayout.SOUTH);

        refreshButton.addActionListener(e -> refreshTable());
        rescheduleButton.addActionListener(e -> rescheduleBooking());
        cancelButton.addActionListener(e -> cancelBooking());

        refreshTable();
    }

    // DISPLAY STUDENT BOOKINGS
    private void refreshTable() {

        tableModel.setRowCount(0);

        try {

            List<String[]> bookings =
                    studentBooking.viewBookings();

            for (String[] booking : bookings) {

                if (booking.length != 7) {
                    continue;
                }

                Object[] row = {
                    booking[0],
                    booking[2],
                    booking[3],
                    booking[4],
                    booking[5],
                    booking[6]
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

    // RESCHEDULE SELECTED BOOKING
    private void rescheduleBooking() {

        int selectedRow = bookingTable.getSelectedRow();

        if (selectedRow == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select a booking first."
            );

            return;
        }

        String bookingID =
                tableModel.getValueAt(selectedRow, 0).toString();

        String classID =
                tableModel.getValueAt(selectedRow, 1).toString();

        try {

            List<String[]> schedules =
                    studentBooking.viewAvailableClasses();

            DefaultComboBoxModel<String> comboModel =
                    new DefaultComboBoxModel<>();

            // Only show schedules belonging to the same class
            for (String[] schedule : schedules) {

                if (schedule[1].equals(classID)) {

                    comboModel.addElement(
                            schedule[0] + " - " + schedule[2]
                    );
                }
            }

            if (comboModel.getSize() == 0) {

                JOptionPane.showMessageDialog(
                        this,
                        "No alternative schedules are available."
                );

                return;
            }

            JComboBox<String> scheduleBox =
                    new JComboBox<>(comboModel);

            int choice = JOptionPane.showConfirmDialog(
                    this,
                    scheduleBox,
                    "Select New Schedule",
                    JOptionPane.OK_CANCEL_OPTION
            );

            if (choice == JOptionPane.OK_OPTION) {

                String selectedSchedule =
                        scheduleBox.getSelectedItem().toString();

                // Extract Schedule ID
                String newScheduleID =
                        selectedSchedule.split(" - ")[0];

                studentBooking.rescheduleBooking(
                        bookingID,
                        newScheduleID
                );

                JOptionPane.showMessageDialog(
                        this,
                        "Booking rescheduled successfully!"
                );

                refreshTable();
            }

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage(),
                    "Reschedule Failed",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // CANCEL SELECTED BOOKING
    private void cancelBooking() {

        int selectedRow = bookingTable.getSelectedRow();

        if (selectedRow == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select a booking first."
            );

            return;
        }

        String bookingID =
                tableModel.getValueAt(selectedRow, 0).toString();

        int confirmation = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to cancel this booking?",
                "Cancel Booking",
                JOptionPane.YES_NO_OPTION
        );

        if (confirmation == JOptionPane.YES_OPTION) {

            try {

                studentBooking.cancelBooking(bookingID);

                JOptionPane.showMessageDialog(
                        this,
                        "Booking cancelled successfully!"
                );

                refreshTable();

            } catch (Exception e) {

                JOptionPane.showMessageDialog(
                        this,
                        e.getMessage(),
                        "Cancellation Failed",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        }
    }
}
