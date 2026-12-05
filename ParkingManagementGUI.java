import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.ParseException;
import java.util.List;

/**
 * ParkingManagementGUI - the Swing user interface.
 * Extends JFrame (INHERITANCE) and uses EVENT HANDLING (ActionListeners)
 * to respond to button clicks.
 */
public class ParkingManagementGUI extends JFrame {

    // ---------- Colours used in the design ----------
    private static final Color NAVY   = new Color(25, 42, 86);
    private static final Color BLUE   = new Color(41, 128, 185);
    private static final Color GREEN  = new Color(39, 174, 96);
    private static final Color RED    = new Color(192, 57, 43);
    private static final Color ORANGE = new Color(230, 126, 34);
    private static final Color GREY   = new Color(127, 140, 141);
    private static final Color BG     = new Color(236, 240, 241);

    private final ParkingManager manager;

    // ---------- Swing components ----------
    private JTextField txtVehicleNumber;
    private JComboBox<String> cmbType;
    private JSpinner spnExtraHours;
    private JTable table;
    private DefaultTableModel tableModel;
    private JLabel lblAvailable, lblOccupied, lblTotal, lblStatus;
    private JLabel[] slotLabels;

    public ParkingManagementGUI(ParkingManager manager) {
        this.manager = manager;

        setTitle("Parking Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1050, 700);
        setMinimumSize(new Dimension(950, 650));
        setLocationRelativeTo(null);                 // centre on screen
        getContentPane().setBackground(BG);
        setLayout(new BorderLayout(10, 10));

        add(createHeaderPanel(), BorderLayout.NORTH);
        add(createInputPanel(), BorderLayout.WEST);
        add(createTablePanel(), BorderLayout.CENTER);
        add(createSlotPanel(), BorderLayout.SOUTH);

        refreshAll();
    }

    // ============================================================
    // Building the panels
    // ============================================================

    /** Top title bar. */
    private JPanel createHeaderPanel() {
        JPanel panel = new JPanel(new GridLayout(2, 1));
        panel.setBackground(NAVY);
        panel.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));

        JLabel title = new JLabel("Parking Management System", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 28));
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel(
                "Car: Rs.20/hr   |   Bike: Rs.10/hr   |   Truck: Rs.50/hr + Rs.30 handling",
                SwingConstants.CENTER);
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 13));
        subtitle.setForeground(new Color(189, 195, 199));

        panel.add(title);
        panel.add(subtitle);
        return panel;
    }

    /** Left side: input fields and buttons. */
    private JPanel createInputPanel() {
        JPanel panel = new JPanel(new GridLayout(0, 1, 6, 6));
        panel.setBackground(Color.WHITE);
        panel.setPreferredSize(new Dimension(300, 0));
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(0, 10, 0, 0),
                BorderFactory.createCompoundBorder(
                        BorderFactory.createTitledBorder("Vehicle Details"),
                        BorderFactory.createEmptyBorder(8, 10, 8, 10))));

        txtVehicleNumber = new JTextField();
        txtVehicleNumber.setFont(new Font("SansSerif", Font.BOLD, 16));
        txtVehicleNumber.addActionListener(e -> handleEntry());   // Enter key = entry

        cmbType = new JComboBox<>(new String[]{"Car", "Bike", "Truck"});
        cmbType.setFont(new Font("SansSerif", Font.PLAIN, 15));

        spnExtraHours = new JSpinner(new SpinnerNumberModel(0, 0, 240, 1));
        spnExtraHours.setFont(new Font("SansSerif", Font.PLAIN, 15));

        JButton btnEntry = createButton("Vehicle Entry", GREEN);
        JButton btnExit  = createButton("Vehicle Exit", RED);
        JButton btnFee   = createButton("Calculate Fee", BLUE);
        JButton btnClear = createButton("Clear", ORANGE);
        JButton btnQuit  = createButton("Exit Application", GREY);

        // ----- EVENT HANDLING: connect each button to its handler method -----
        btnEntry.addActionListener(e -> handleEntry());
        btnExit.addActionListener(e -> handleExit());
        btnFee.addActionListener(e -> handleCalculateFee());
        btnClear.addActionListener(e -> handleClear());
        btnQuit.addActionListener(e -> handleQuitApplication());

        panel.add(new JLabel("Vehicle Number (e.g. MH12AB1234)"));
        panel.add(txtVehicleNumber);
        panel.add(new JLabel("Vehicle Type"));
        panel.add(cmbType);
        panel.add(new JLabel("Extra hours parked (demo simulation)"));
        panel.add(spnExtraHours);
        panel.add(btnEntry);
        panel.add(btnExit);
        panel.add(btnFee);
        panel.add(btnClear);
        panel.add(btnQuit);
        return panel;
    }

    /** Centre: table of parked vehicles. */
    private JPanel createTablePanel() {
        String[] columns = {"Slot", "Vehicle Number", "Type", "Entry Time", "Rate (Rs/hr)"};

        // Anonymous subclass of DefaultTableModel so the user cannot edit cells
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        table = new JTable(tableModel);
        table.setRowHeight(26);
        table.setFont(new Font("SansSerif", Font.PLAIN, 14));
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 14));
        table.setFillsViewportHeight(true);

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(0, 0, 0, 10),
                BorderFactory.createTitledBorder("Currently Parked Vehicles")));
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        // Clicking a row copies the vehicle number to the text field (handy for exit)
        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (!e.getValueIsAdjusting() && row >= 0) {
                txtVehicleNumber.setText(tableModel.getValueAt(row, 1).toString());
            }
        });
        return panel;
    }

    /** Bottom: slot map, counters and status message. */
    private JPanel createSlotPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 8));
        panel.setBackground(BG);
        panel.setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 10));

        // --- counters ---
        lblTotal     = createCounterLabel(NAVY);
        lblAvailable = createCounterLabel(GREEN);
        lblOccupied  = createCounterLabel(RED);
        JPanel counters = new JPanel(new GridLayout(1, 3, 10, 0));
        counters.setOpaque(false);
        counters.add(lblTotal);
        counters.add(lblAvailable);
        counters.add(lblOccupied);

        // --- slot map ---
        int total = manager.getTotalSlots();
        int columns = 5;
        int rows = (int) Math.ceil(total / (double) columns);
        JPanel grid = new JPanel(new GridLayout(rows, columns, 6, 6));
        grid.setBorder(BorderFactory.createTitledBorder("Parking Slot Availability"));
        slotLabels = new JLabel[total];
        for (int i = 0; i < total; i++) {
            slotLabels[i] = new JLabel("", SwingConstants.CENTER);
            slotLabels[i].setOpaque(true);
            slotLabels[i].setForeground(Color.WHITE);
            slotLabels[i].setFont(new Font("SansSerif", Font.BOLD, 13));
            slotLabels[i].setPreferredSize(new Dimension(100, 45));
            grid.add(slotLabels[i]);
        }

        // --- status message ---
        lblStatus = new JLabel("Welcome! Enter a vehicle number to begin.");
        lblStatus.setFont(new Font("SansSerif", Font.BOLD, 14));

        panel.add(counters, BorderLayout.NORTH);
        panel.add(grid, BorderLayout.CENTER);
        panel.add(lblStatus, BorderLayout.SOUTH);
        return panel;
    }

    // ============================================================
    // Event handlers
    // ============================================================

    /** Vehicle Entry button. */
    private void handleEntry() {
        try {
            String type = (String) cmbType.getSelectedItem();
            ParkingSlot slot = manager.parkVehicle(txtVehicleNumber.getText(), type);

            String message = "Vehicle parked successfully in Slot " + slot.getSlotNumber() + ".";
            setStatus(message, GREEN);
            refreshAll();
            handleClear();
            JOptionPane.showMessageDialog(this, message, "Entry Successful",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (ParkingException ex) {                 // our custom exceptions
            showError(ex);
        }
    }

    /** Vehicle Exit button: removes the vehicle and shows the receipt. */
    private void handleExit() {
        try {
            int extraHours = readExtraHours();
            ParkingManager.Receipt receipt =
                    manager.exitVehicle(txtVehicleNumber.getText(), extraHours);

            setStatus("Vehicle exited. Fee collected: Rs. "
                    + String.format("%.2f", receipt.getFee()), GREEN);
            refreshAll();
            handleClear();
            showReceipt(receipt.toText("PARKING RECEIPT"), "Parking Receipt");
        } catch (ParkingException ex) {
            showError(ex);
        }
    }

    /** Calculate Fee button: shows the current fee without removing the vehicle. */
    private void handleCalculateFee() {
        try {
            int extraHours = readExtraHours();
            ParkingManager.Receipt receipt =
                    manager.calculateCurrentFee(txtVehicleNumber.getText(), extraHours);
            setStatus("Fee calculated (vehicle is still parked).", BLUE);
            showReceipt(receipt.toText("FEE ESTIMATE"), "Parking Fee");
        } catch (ParkingException ex) {
            showError(ex);
        }
    }

    /** Clear button: resets the input fields (parked vehicles are NOT removed). */
    private void handleClear() {
        txtVehicleNumber.setText("");
        cmbType.setSelectedIndex(0);
        spnExtraHours.setValue(0);
        table.clearSelection();
        txtVehicleNumber.requestFocus();
    }

    /** Exit Application button. */
    private void handleQuitApplication() {
        int choice = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to exit?", "Exit Application",
                JOptionPane.YES_NO_OPTION);
        if (choice == JOptionPane.YES_OPTION) {
            System.exit(0);
        }
    }

    // ============================================================
    // Helper methods
    // ============================================================

    /** Reads the spinner value safely (handles half-typed or invalid text). */
    private int readExtraHours() throws ParkingException.InvalidInputException {
        try {
            spnExtraHours.commitEdit();
        } catch (ParseException e) {
            throw new ParkingException.InvalidInputException(
                    "Extra hours must be a whole number between 0 and 240.");
        }
        return ((Number) spnExtraHours.getValue()).intValue();
    }

    /** Re-draws the table, counters and slot map from the manager's data. */
    private void refreshAll() {
        // table
        tableModel.setRowCount(0);
        for (ParkingSlot slot : manager.getParkedSlots()) {
            Vehicle v = slot.getVehicle();
            tableModel.addRow(new Object[]{
                    slot.getSlotNumber(), v.getVehicleNumber(), v.getVehicleType(),
                    v.getFormattedEntryTime(), String.format("%.2f", v.getHourlyRate())});
        }

        // counters
        lblTotal.setText("Total Slots: " + manager.getTotalSlots());
        lblAvailable.setText("Available: " + manager.getAvailableCount());
        lblOccupied.setText("Occupied: " + manager.getOccupiedCount());

        // slot map (green = free, red = occupied)
        List<ParkingSlot> slots = manager.getSlots();
        for (int i = 0; i < slots.size(); i++) {
            ParkingSlot slot = slots.get(i);
            if (slot.isOccupied()) {
                slotLabels[i].setBackground(RED);
                slotLabels[i].setText("<html><center>Slot " + slot.getSlotNumber() + "<br>"
                        + slot.getVehicle().getVehicleNumber() + "</center></html>");
            } else {
                slotLabels[i].setBackground(GREEN);
                slotLabels[i].setText("<html><center>Slot " + slot.getSlotNumber()
                        + "<br>Free</center></html>");
            }
        }
    }

    private void setStatus(String message, Color color) {
        lblStatus.setText(message);
        lblStatus.setForeground(color);
    }

    private void showError(ParkingException ex) {
        setStatus(ex.getMessage().replace("\n", " "), RED);
        JOptionPane.showMessageDialog(this, ex.getMessage(), ex.getErrorTitle(),
                JOptionPane.ERROR_MESSAGE);
    }

    private void showReceipt(String text, String title) {
        JTextArea area = new JTextArea(text);
        area.setFont(new Font("Monospaced", Font.PLAIN, 14));
        area.setEditable(false);
        JOptionPane.showMessageDialog(this, area, title, JOptionPane.PLAIN_MESSAGE);
    }

    private JButton createButton(String text, Color colour) {
        JButton button = new JButton(text);
        button.setBackground(colour);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("SansSerif", Font.BOLD, 14));
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setBorderPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    private JLabel createCounterLabel(Color colour) {
        JLabel label = new JLabel("", SwingConstants.CENTER);
        label.setOpaque(true);
        label.setBackground(colour);
        label.setForeground(Color.WHITE);
        label.setFont(new Font("SansSerif", Font.BOLD, 16));
        label.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        return label;
    }
}