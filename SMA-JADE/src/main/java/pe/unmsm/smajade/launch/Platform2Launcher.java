package pe.unmsm.smajade.launch;

import jade.core.Profile;
import jade.core.ProfileImpl;
import jade.core.Runtime;
import jade.util.leap.Properties;
import jade.wrapper.AgentContainer;
import jade.wrapper.StaleProxyException;
import pe.unmsm.smajade.agents.AgenteRecolectora;
import pe.unmsm.smajade.agents.AgenteSoldado;
import pe.unmsm.smajade.agents.AgenteSpawner;

public class Platform2Launcher {
    public static void main(String[] args) {
        String mainHost = args.length > 0 ? args[0] : "localhost";
        String mainPort = args.length > 1 ? args[1] : "1099";

        Properties pp = new Properties();
        pp.setProperty(Profile.MAIN, Boolean.FALSE.toString());
        pp.setProperty(Profile.MAIN_HOST, mainHost);
        pp.setProperty(Profile.MAIN_PORT, mainPort);
        pp.setProperty(Profile.CONTAINER_NAME, "P2-RemoteContainer");

        Profile profile = new ProfileImpl(pp);
        AgentContainer remoteContainer = Runtime.instance().createAgentContainer(profile);

        try {
            remoteContainer.acceptNewAgent("Soldado", new AgenteSoldado()).start();
            remoteContainer.acceptNewAgent("RecolectoraBase", new AgenteRecolectora()).start();
            remoteContainer.acceptNewAgent("Spawner", new AgenteSpawner()).start();
            System.out.println("[Platform2Launcher] P2 conectada a " + mainHost + ":" + mainPort);
        } catch (StaleProxyException e) {
            throw new RuntimeException("No se pudo iniciar P2", e);
        }
    }
}
