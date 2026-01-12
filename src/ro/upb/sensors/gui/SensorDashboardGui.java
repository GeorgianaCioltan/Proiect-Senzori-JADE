package ro.upb.sensors.gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSlider;
import javax.swing.SwingConstants;

import jade.core.AID;
import jade.core.Agent;
import jade.lang.acl.ACLMessage;

/**
 * Dashboard unic pentru toți senzorii.
 * Trimite comenzi ACL către agenții senzor (press1/temp1/hum1).
 */
public class SensorDashboardGui extends JFrame {

    private final Agent owner;
    private final String pressAgentName;
    private final String tempAgentName;
    private final String humAgentName;

    public SensorDashboardGui(Agent owner, String pressAgentName, String tempAgentName, String humAgentName) {
        super("Sensors Dashboard");

        this.owner = owner;
        this.pressAgentName = pressAgentName;
        this.tempAgentName = tempAgentName;
        this.humAgentName = humAgentName;

        setLayout(new GridLayout(3, 1, 10, 10));
        add(createSensorPanel("Pressure (Pa)", 90000, 110000, 101325, pressAgentName));
        add(createSensorPanel("Temperature (°C)", -20, 50, 22, tempAgentName));
        add(createSensorPanel("Humidity (%)", 0, 100, 50, humAgentName));

        setSize(720, 520);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setVisible(true);
    }

    private JPanel createSensorPanel(String title, int min, int max, int init, String targetAgent) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder(title));

        JLabel lblValue = new JLabel("Value: " + init, SwingConstants.CENTER);

        JSlider slider = new JSlider(min, max, init);
        slider.setPaintTicks(true);
        slider.setPaintLabels(true);
        slider.setMajorTickSpacing((max - min) / 5);
        
        slider.addChangeListener(e -> lblValue.setText("Value: " + slider.getValue()));

        JButton btnSend = new JButton("Send MANUAL");
        btnSend.addActionListener(e -> sendControl(targetAgent, "MANUAL_VALUE;" + slider.getValue()));

        JCheckBox chkPeriodic = new JCheckBox("Periodic ON", true);
        chkPeriodic.addActionListener(e -> sendControl(targetAgent, "PERIODIC_ENABLED;" + chkPeriodic.isSelected()));

        JComboBox<String> cmbPeriod = new JComboBox<>(new String[]{"30 sec", "60 sec"});
        cmbPeriod.setSelectedIndex(0);
        cmbPeriod.addActionListener(e -> {
            int sec = cmbPeriod.getSelectedIndex() == 0 ? 30 : 60;
            sendControl(targetAgent, "PERIOD_SECONDS;" + sec);
        });

        JPanel controls = new JPanel(new FlowLayout());
        controls.add(btnSend);
        controls.add(chkPeriodic);
        controls.add(new JLabel("Period:"));
        controls.add(cmbPeriod);

        panel.add(lblValue, BorderLayout.NORTH);
        panel.add(slider, BorderLayout.CENTER);
        panel.add(controls, BorderLayout.SOUTH);

        return panel;
    }

    private void sendControl(String targetAgentName, String content) {
        ACLMessage msg = new ACLMessage(ACLMessage.REQUEST);
        msg.setOntology("sensor-control");
        msg.setContent(content);
        msg.addReceiver(new AID(targetAgentName, AID.ISLOCALNAME));
        owner.send(msg);
    }
}
