package ro.upb.sensors.agents;

import jade.core.AID;
import jade.core.Agent;
import jade.core.behaviours.CyclicBehaviour;
import jade.core.behaviours.TickerBehaviour;
import jade.domain.DFService;
import jade.domain.FIPAException;
import jade.domain.FIPAAgentManagement.DFAgentDescription;
import jade.domain.FIPAAgentManagement.ServiceDescription;
import jade.lang.acl.ACLMessage;

public class SensorAgent extends Agent {

    private String sensorId;
    private String sensorType;
    private String unit;
    private String controllerName;

    private int periodSeconds = 30;
    private boolean periodicEnabled = true;

    private double lastValue = 0;
    private TickerBehaviour ticker;

    @Override
    protected void setup() {
        Object[] args = getArguments();
        if (args != null && args.length >= 4) {
            sensorId = (String) args[0];
            sensorType = (String) args[1];
            unit = (String) args[2];
            controllerName = (String) args[3];
            if (args.length >= 5) periodSeconds = (int) args[4];
        } else {
            sensorId = getLocalName();
            sensorType = "GENERIC";
            unit = "N/A";
            controllerName = "controller";
        }

        if ("PRESSURE".equalsIgnoreCase(sensorType)) lastValue = 101325;
        else if ("TEMPERATURE".equalsIgnoreCase(sensorType)) lastValue = 22;
        else if ("HUMIDITY".equalsIgnoreCase(sensorType)) lastValue = 50;

        registerInDF();
        startOrRestartTicker();

        addBehaviour(new CyclicBehaviour(this) {
            @Override
            public void action() {
                ACLMessage msg = receive();
                if (msg != null) {
                    if ("shutdown".equals(msg.getOntology())) {
                        doDelete();
                        return;
                    }
                    if ("sensor-control".equals(msg.getOntology())) {
                        handleControlMessage(msg);
                        return;
                    }
                } else block();
            }
        });
    }

    private void registerInDF() {
        DFAgentDescription dfd = new DFAgentDescription();
        dfd.setName(getAID());
        ServiceDescription sd = new ServiceDescription();
        sd.setType("sensor");
        sd.setName(sensorType + "-sensor");
        dfd.addServices(sd);

        try { DFService.register(this, dfd); }
        catch (FIPAException e) { e.printStackTrace(); }
    }

    private void startOrRestartTicker() {
        if (ticker != null) removeBehaviour(ticker);

        ticker = new TickerBehaviour(this, periodSeconds * 1000L) {
            @Override
            protected void onTick() {
                if (!periodicEnabled) return;
                sendReading(lastValue, true);
            }
        };
        addBehaviour(ticker);
    }

    private void handleControlMessage(ACLMessage msg) {
        String content = msg.getContent();
        if (content == null) return;
        String[] parts = content.split(";");
        if (parts.length < 2) return;

        String cmd = parts[0].trim();
        String val = parts[1].trim();

        switch (cmd) {
            case "MANUAL_VALUE":
                try {
                    lastValue = Double.parseDouble(val);
                    sendReading(lastValue, false);
                } catch (NumberFormatException ignored) {}
                break;

            case "PERIODIC_ENABLED":
                periodicEnabled = Boolean.parseBoolean(val);
                break;

            case "PERIOD_SECONDS":
                try {
                    int sec = Integer.parseInt(val);
                    if (sec != 30 && sec != 60) sec = 30;
                    periodSeconds = sec;
                    startOrRestartTicker();
                } catch (NumberFormatException ignored) {}
                break;
        }
    }

    public void sendReading(double value, boolean periodic) {
        ACLMessage msg = new ACLMessage(ACLMessage.INFORM);
        msg.setOntology("sensor-reading");
        msg.setContent(sensorId + ";" + sensorType + ";" + unit + ";" + value + ";" + (periodic ? "PERIODIC" : "MANUAL"));
        msg.addReceiver(new AID(controllerName, AID.ISLOCALNAME));
        send(msg);
    }

    @Override
    protected void takeDown() {
        try { DFService.deregister(this); }
        catch (FIPAException e) { e.printStackTrace(); }
    }
}
