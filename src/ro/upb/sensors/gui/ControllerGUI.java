package ro.upb.sensors.gui;

import ro.upb.sensors.agents.ControllerAgent;
import ro.upb.sensors.model.SensorReading;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.format.DateTimeFormatter;

public class ControllerGUI extends JFrame {

    private final ControllerAgent agent;

    private final DefaultTableModel tableModel;
    private final JTable table;

    private final JTextArea logArea;

    private final JButton btnSave;
    private final JButton btnShutdown;
    private final JButton btnAnalyze;

    private final JLabel lblStatus;
    private int totalReadings = 0;

    private final DateTimeFormatter fmt = DateTimeFormatter.ofPattern("HH:mm:ss");

    public ControllerGUI(ControllerAgent agent) {
        super("Controller - Sensor Dashboard");
        this.agent = agent;

        btnSave = new JButton("Save history");
        btnSave.addActionListener(e -> this.agent.saveHistoryToFile());

        btnAnalyze = new JButton("Analyze (Python/LLM)");
        btnAnalyze.addActionListener(e -> this.agent.analyzeHistoryWithPython());

        btnShutdown = new JButton("Shutdown system");
        btnShutdown.addActionListener(e -> this.agent.shutdownSystem());

        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topBar.add(btnSave);
        topBar.add(btnAnalyze);
        topBar.add(btnShutdown);

        tableModel = new DefaultTableModel(
                new Object[]{"Sensor ID", "Type", "Value", "Unit", "Mode", "Timestamp"}, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        table = new JTable(tableModel);
        table.setFillsViewportHeight(true);

        // highlight rânduri invalide
        table.setDefaultRenderer(Object.class, new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus,
                                                           int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

                String type = String.valueOf(table.getValueAt(row, 1));
                double v = Double.parseDouble(String.valueOf(table.getValueAt(row, 2)));

                boolean bad = ("PRESSURE".equalsIgnoreCase(type) && v < 0)
                        || ("HUMIDITY".equalsIgnoreCase(type) && (v < 0 || v > 100));

                if (!isSelected) {
                    c.setBackground(bad ? new Color(255, 210, 210) : Color.WHITE);
                }
                return c;
            }
        });

        logArea = new JTextArea(12, 60);
        logArea.setEditable(false);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Readings Table", new JScrollPane(table));
        tabs.addTab("Log", new JScrollPane(logArea));

        lblStatus = new JLabel("Ready.");
        lblStatus.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));

        setLayout(new BorderLayout());
        add(topBar, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);
        add(lblStatus, BorderLayout.SOUTH);

        setMinimumSize(new Dimension(900, 520));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setVisible(true);
    }

    public void appendReading(SensorReading reading) {
        totalReadings++;

        tableModel.addRow(new Object[]{
                reading.getSensorId(),
                reading.getSensorType(),
                reading.getValue(),
                reading.getUnit(),
                reading.getMode(),
                reading.getTimestamp()
        });

        lblStatus.setText("Total readings: " + totalReadings +
                " | Last: " + reading.getSensorType() + " from " + reading.getSensorId() +
                " = " + reading.getValue() + " " + reading.getUnit() +
                " @ " + reading.getTimestamp().toLocalTime().format(fmt));

        logArea.append(reading.toString() + "\n");
        logArea.setCaretPosition(logArea.getDocument().getLength());
    }

    public void appendLog(String text) {
        logArea.append(text + "\n");
        logArea.setCaretPosition(logArea.getDocument().getLength());
        if (text.startsWith("!!!")) lblStatus.setText(text);
    }

    public void close() {
        dispose();
    }
}
