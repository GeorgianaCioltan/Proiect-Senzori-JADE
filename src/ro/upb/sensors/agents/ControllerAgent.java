package ro.upb.sensors.agents;

import jade.core.Agent;
import jade.core.behaviours.CyclicBehaviour;
import jade.domain.DFService;
import jade.domain.FIPAAgentManagement.DFAgentDescription;
import jade.domain.FIPAAgentManagement.ServiceDescription;
import jade.domain.FIPAException;
import jade.lang.acl.ACLMessage;
import ro.upb.sensors.gui.ControllerGUI;
import ro.upb.sensors.gui.SensorDashboardGui;
import ro.upb.sensors.model.SensorReading;

import javax.swing.*;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

// HTTP către Python
import java.net.HttpURLConnection;
import java.net.URL;
import java.io.OutputStream;
import java.io.BufferedReader;
import java.io.InputStreamReader;

public class ControllerAgent extends Agent {

    private ControllerGUI gui;
    private final List<SensorReading> history = new ArrayList<>();

    @Override
    protected void setup() {
        System.out.println(getLocalName() + " started as ControllerAgent.");

        gui = new ControllerGUI(this);

        // PORNEȘTE dashboard-ul unic (control panel)
        SwingUtilities.invokeLater(() -> new SensorDashboardGui(
                this,
                "press1",
                "temp1",
                "hum1"
        ));

        addBehaviour(new CyclicBehaviour(this) {
            @Override
            public void action() {
                ACLMessage msg = receive();
                if (msg != null) {
                    if ("sensor-reading".equals(msg.getOntology())) {
                        handleSensorReading(msg);
                    }
                } else {
                    block();
                }
            }
        });
    }

    private void handleSensorReading(ACLMessage msg) {
        String content = msg.getContent();
        String[] parts = content.split(";");
        if (parts.length == 5) {
            String sensorId = parts[0];
            String sensorType = parts[1];
            String unit = parts[2];
            double value = Double.parseDouble(parts[3]);
            String mode = parts[4];

            SensorReading reading = new SensorReading(sensorId, sensorType, unit, value, mode, LocalDateTime.now());
            history.add(reading);

            // USE-CASE: presiune negativă => senzor defect
            if ("PRESSURE".equalsIgnoreCase(sensorType) && value < 0) {
                String warning = "!!! SENSOR DEFECT: " + sensorId + " presiune negativă: " + value + " " + unit;
                if (gui != null) gui.appendLog(warning);
            }

            // umiditate 0..100
            if ("HUMIDITY".equalsIgnoreCase(sensorType) && (value < 0 || value > 100)) {
                String warning = "!!! HUMIDITY OUT OF RANGE (0-100): " + sensorId + " = " + value + " " + unit;
                if (gui != null) gui.appendLog(warning);
            }

            if (gui != null) gui.appendReading(reading);

        } else {
            if (gui != null) gui.appendLog("Mesaj invalid primit: " + content);
        }
    }

    public void saveHistoryToFile() {
        String filename = "sensor_history.txt";
        try (FileWriter fw = new FileWriter(filename, false)) {
            for (SensorReading r : history) {
                fw.write(r.toString() + System.lineSeparator());
            }
            if (gui != null) gui.appendLog("History saved to " + filename);
        } catch (IOException e) {
            if (gui != null) gui.appendLog("Error saving history: " + e.getMessage());
        }
    }

    public void shutdownSystem() {
        DFAgentDescription template = new DFAgentDescription();
        ServiceDescription sd = new ServiceDescription();
        sd.setType("sensor");
        template.addServices(sd);

        try {
            DFAgentDescription[] result = DFService.search(this, template);

            ACLMessage shutdownMsg = new ACLMessage(ACLMessage.REQUEST);
            shutdownMsg.setOntology("shutdown");

            for (DFAgentDescription dfd : result) {
                shutdownMsg.addReceiver(dfd.getName());
            }

            send(shutdownMsg);

            if (gui != null) {
                gui.appendLog("Shutdown message sent to all sensors.");
                gui.close();
            }

            doDelete();

        } catch (FIPAException e) {
            e.printStackTrace();
        }
    }

    public void analyzeHistoryWithPython() {
        if (history.isEmpty()) {
            if (gui != null) gui.appendLog("Nu există citiri în istoric pentru analiză.");
            return;
        }

        try {
            StringBuilder json = new StringBuilder();
            json.append("{\"readings\":[");

            boolean first = true;
            for (SensorReading r : history) {
                if (!first) json.append(",");
                first = false;

                String ts = r.getTimestamp().toString();

                json.append("{")
                        .append("\"sensorId\":\"").append(r.getSensorId()).append("\",")
                        .append("\"sensorType\":\"").append(r.getSensorType()).append("\",")
                        .append("\"unit\":\"").append(r.getUnit()).append("\",")
                        .append("\"value\":").append(r.getValue()).append(",")
                        .append("\"timestamp\":\"").append(ts).append("\",")
                        .append("\"mode\":\"").append(r.getMode()).append("\"")
                        .append("}");
            }
            json.append("]}");

            URL url = new URL("http://127.0.0.1:8000/analyze");
            HttpURLConnection con = (HttpURLConnection) url.openConnection();
            con.setRequestMethod("POST");
            con.setRequestProperty("Content-Type", "application/json");
            con.setDoOutput(true);

            try (OutputStream os = con.getOutputStream()) {
                os.write(json.toString().getBytes());
                os.flush();
            }

            int status = con.getResponseCode();
            StringBuilder response = new StringBuilder();

            try (BufferedReader br = new BufferedReader(
                    new InputStreamReader(status >= 200 && status < 300 ? con.getInputStream() : con.getErrorStream()))) {
                String line;
                while ((line = br.readLine()) != null) response.append(line);
            }

            if (gui != null) gui.appendLog("Python analyze (" + status + "): " + response);

            con.disconnect();

        } catch (Exception e) {
            if (gui != null) gui.appendLog("Eroare la analiza cu Python: " + e.getMessage());
        }
    }

    @Override
    protected void takeDown() {
        System.out.println(getLocalName() + " terminating.");
    }
}
