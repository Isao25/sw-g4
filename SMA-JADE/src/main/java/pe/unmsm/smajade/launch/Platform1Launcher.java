package pe.unmsm.smajade.launch;

import jade.core.Profile;
import jade.core.ProfileImpl;
import jade.core.Runtime;
import jade.util.leap.Properties;
import jade.wrapper.AgentContainer;
import jade.wrapper.StaleProxyException;
import pe.unmsm.smajade.agents.AgenteExploradora;
import pe.unmsm.smajade.agents.AgenteReina;

public class Platform1Launcher {
    public static void main(String[] args) {
        Properties pp = new Properties();
        pp.setProperty(Profile.GUI, Boolean.TRUE.toString());
        pp.setProperty(Profile.CONTAINER_NAME, "P1-MainContainer");

        Profile profile = new ProfileImpl(pp);
        AgentContainer mainContainer = Runtime.instance().createMainContainer(profile);

        try {
            mainContainer.acceptNewAgent("Reina", new AgenteReina()).start();
            mainContainer.acceptNewAgent("Exploradora", new AgenteExploradora()).start();
            System.out.println("[Platform1Launcher] P1 iniciada con Reina y Exploradora.");
        } catch (StaleProxyException e) {
            throw new RuntimeException("No se pudo iniciar P1", e);
        }
    }
}
