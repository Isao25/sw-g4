package pe.unmsm.smajade.core;

import jade.core.Agent;
import jade.domain.DFService;
import jade.domain.FIPAAgentManagement.DFAgentDescription;
import jade.domain.FIPAAgentManagement.ServiceDescription;
import jade.domain.FIPAException;

public final class DfUtils {
    private DfUtils() {
    }

    public static void registerService(Agent agent, String serviceType) {
        DFAgentDescription dfd = new DFAgentDescription();
        dfd.setName(agent.getAID());

        ServiceDescription sd = new ServiceDescription();
        sd.setType(serviceType);
        sd.setName(agent.getLocalName() + "-" + serviceType);
        dfd.addServices(sd);

        try {
            DFService.register(agent, dfd);
            System.out.println("[DF] " + agent.getLocalName() + " registró servicio: " + serviceType);
        } catch (FIPAException e) {
            System.err.println("[DF] Error al registrar servicio " + serviceType + " en " + agent.getLocalName());
            e.printStackTrace();
        }
    }

    public static DFAgentDescription[] searchByService(Agent agent, String serviceType) {
        DFAgentDescription template = new DFAgentDescription();
        ServiceDescription sd = new ServiceDescription();
        sd.setType(serviceType);
        template.addServices(sd);

        try {
            return DFService.search(agent, template);
        } catch (FIPAException e) {
            System.err.println("[DF] Error buscando servicio: " + serviceType);
            e.printStackTrace();
            return new DFAgentDescription[0];
        }
    }

    public static void deregister(Agent agent) {
        try {
            DFService.deregister(agent);
            System.out.println("[DF] " + agent.getLocalName() + " se desregistró del DF.");
        } catch (FIPAException e) {
            System.err.println("[DF] Error al desregistrar a " + agent.getLocalName());
            e.printStackTrace();
        }
    }
}
