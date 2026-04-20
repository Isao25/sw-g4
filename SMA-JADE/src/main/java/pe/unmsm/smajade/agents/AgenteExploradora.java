package pe.unmsm.smajade.agents;

import jade.core.AID;
import jade.core.Agent;
import jade.core.behaviours.TickerBehaviour;
import jade.lang.acl.ACLMessage;
import pe.unmsm.smajade.core.DfUtils;
import pe.unmsm.smajade.core.Protocol;

import java.util.concurrent.ThreadLocalRandom;

public class AgenteExploradora extends Agent {
    private int missionCounter = 1;
    private static final String[] ZONAS = {"Zona-Norte", "Zona-Sur", "Zona-Este", "Zona-Oeste"};

    @Override
    protected void setup() {
        DfUtils.registerService(this, Protocol.SERVICE_EXPLORAR);

        addBehaviour(new TickerBehaviour(this, 8000) {
            @Override
            protected void onTick() {
                String missionId = "M-" + (missionCounter++);
                String zona = ZONAS[ThreadLocalRandom.current().nextInt(ZONAS.length)];
                int cantidad = ThreadLocalRandom.current().nextInt(15, 41);
                int riesgo = ThreadLocalRandom.current().nextInt(0, 101);

                ACLMessage aviso = new ACLMessage(ACLMessage.INFORM);
                aviso.addReceiver(new AID("Reina", AID.ISLOCALNAME));
                aviso.setOntology(Protocol.ONTOLOGY);
                aviso.setConversationId(missionId);
                aviso.setContent("HALLAZGO|" + missionId + "|" + zona + "|" + cantidad + "|" + riesgo);
                send(aviso);

                System.out.println("[Exploradora] Hallazgo enviado -> " + aviso.getContent());
            }
        });
    }

    @Override
    protected void takeDown() {
        DfUtils.deregister(this);
    }
}
