package student;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class StudentPaymentPanel extends JPanel {

    private StudentPayment studentPayment;
    private StudentBooking studentBooking;

    private JTable paymentTable;
    private DefaultTableModel tableModel;

    public StudentPaymentPanel(String studentID) {

        studentPayment = new StudentPayment(studentID);
        studentBooking = new StudentBooking(studentID);

        setLayout(new BorderLayout(10, 10));

        JLabel title = new JLabel(
                "My Payments",
                SwingConstants.CENTER
        );

        title.setFont(new Font("Arial", Font.BOLD, 24));

        add(title, BorderLayout.NORTH);

        // Payment history table
        String[] columns = {
            "Payment ID",
            "Booking ID",
            "Class ID",
            "Amount (RM)",
            "Payment Date",
            "Payment Method",
            "Status"
        };

        tableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        paymentTable = new JTable(tableModel);

        add(new JScrollPane(paymentTable), BorderLayout.CENTER);

        // Buttons
        JPanel buttonPanel = new JPanel();

        JButton refreshButton = new JButton("Refresh");
        JButton payButton = new JButton("Make Payment");

        buttonPanel.add(refreshButton);
        buttonPanel.add(payButton);

        add(buttonPanel, BorderLayout.SOUTH);

        refreshButton.addActionListener(e -> refreshTable());
        payButton.addActionListener(e -> makePayment());

        refreshTable();
    }

    // DISPLAY PAYMENT HISTORY
    private void refreshTable() {

        tableModel.setRowCount(0);

        try {

            List<String[]> payments =
                    studentPayment.viewPayments();

            for (String[] payment : payments) {

                if (payment.length != 8) {
                    continue;
                }

                Object[] row = {
                    payment[0],
                    payment[1],
                    payment[3],
                    payment[4],
                    payment[5],
                    payment[6],
                    payment[7]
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

    // MAKE PAYMENT
    private void makePayment() {

        try {

            List<String[]> bookings =
                    studentBooking.viewBookings();

            DefaultComboBoxModel<String> bookingModel =
                    new DefaultComboBoxModel<>();

            // Find bookings awaiting payment
            for (String[] booking : bookings) {

                if (booking.length == 7
                        && booking[6].equalsIgnoreCase("Pending Payment")) {

                    bookingModel.addElement(
                            booking[0] + " - " + booking[2]
                    );
                }
            }

            if (bookingModel.getSize() == 0) {

                JOptionPane.showMessageDialog(
                        this,
                        "You have no bookings awaiting payment."
                );

                return;
            }

            JComboBox<String> bookingBox =
                    new JComboBox<>(bookingModel);

            String[] paymentMethods = {
                "Cash",
                "Credit/Debit Card",
                "Online Banking",
                "E-Wallet"
            };

            JComboBox<String> methodBox =
                    new JComboBox<>(paymentMethods);

            JPanel inputPanel = new JPanel(new GridLayout(2, 2, 5, 5));

            inputPanel.add(new JLabel("Select Booking:"));
            inputPanel.add(bookingBox);

            inputPanel.add(new JLabel("Payment Method:"));
            inputPanel.add(methodBox);

            int choice = JOptionPane.showConfirmDialog(
                    this,
                    inputPanel,
                    "Make Payment",
                    JOptionPane.OK_CANCEL_OPTION
            );

            if (choice == JOptionPane.OK_OPTION) {

                String selectedBooking =
                        bookingBox.getSelectedItem().toString();

                String bookingID =
                        selectedBooking.split(" - ")[0];

                String paymentMethod =
                        methodBox.getSelectedItem().toString();

                String[] payment =
                        studentPayment.addPayment(
                                bookingID,
                                paymentMethod
                        );

                JOptionPane.showMessageDialog(
                        this,
                        "Payment successful!\n\n" +
                        "Payment ID: " + payment[0] +
                        "\nAmount: RM " + payment[4] +
                        "\nMethod: " + payment[6] +
                        "\nStatus: " + payment[7]
                );

                refreshTable();
            }

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage(),
                    "Payment Failed",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}
