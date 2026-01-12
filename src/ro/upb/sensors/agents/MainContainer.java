package ro.upb.sensors.agents;

import jade.core.Profile;
import jade.core.ProfileImpl;
import jade.core.Runtime;
import jade.wrapper.AgentController;
import jade.wrapper.ContainerController;

/**
 * Pornește platforma JADE și creează agenții.
 */
public class MainContainer {
    public static void main(String[] args) {
        try {
            Runtime rt = Runtime.instance();
            Profile p = new ProfileImpl();
            p.setParameter(Profile.GUI, "true"); // pornește și GUI-ul JADE

            // dacă ai probleme cu portul 1099, poți seta alt port:
            // p.setParameter("jade_imtp_leap_JICP_JICPMediator_port", "1100");

            ContainerController cc = rt.createMainContainer(p);

            // ControllerAgent
            AgentController controller = cc.createNewAgent(
                    "controller",
                    "ro.upb.sensors.agents.ControllerAgent",
                    new Object[]{});
            controller.start();

            // Sensor PRESIUNE
            AgentController press1 = cc.createNewAgent(
                    "press1",
                    "ro.upb.sensors.agents.SensorAgent",
                    new Object[]{"press-1", "PRESSURE", "Pa", "controller", 30});
            press1.start();

            // Sensor TEMPERATURĂ
            AgentController temp1 = cc.createNewAgent(
                    "temp1",
                    "ro.upb.sensors.agents.SensorAgent",
                    new Object[]{"temp-1", "TEMPERATURE", "°C", "controller", 30});
            temp1.start();

            // Sensor UMIDITATE
            AgentController hum1 = cc.createNewAgent(
                    "hum1",
                    "ro.upb.sensors.agents.SensorAgent",
                    new Object[]{"hum-1", "HUMIDITY", "%", "controller", 30});
            hum1.start();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
