package pe.unmsm.smajade.agents;

import jade.core.Agent;
import jade.core.behaviours.CyclicBehaviour;
import jade.core.behaviours.WakerBehaviour;
import jade.lang.acl.ACLMessage;
import jade.lang.acl.MessageTemplate;
import pe.unmsm.smajade.core.DfUtils;
import pe.unmsm.smajade.core.Protocol;

import java.util.concurrent.ThreadLocalRandom;

public class AgenteSoldado extends Agent {

    @Override
    protected void setup() {
        DfUtils.registerService(this, Protocol.SERVICE_DEFENDER);
        System.out.println("[Soldado] patrullando rutas.");

        addBehaviour(new CyclicBehaviour(this) {
            @Override
            public void action() {
                MessageTemplate mt = MessageTemplate.and(
                        MessageTemplate.MatchPerformative(ACLMessage.REQUEST),
                        MessageTemplate.MatchOntology(Protocol.ONTOLOGY)
                );

                ACLMessage msg = receive(mt);
                if (msg == null) {
                    block();
                    return;
                }

                String content = msg.getContent();
                if (content == null || !content.startsWith("MISION_ESCOLTA|")) {
                    return;
                }

                String[] p = content.split("\\|");
                if (p.length < 4) {
                    return;
                }

                String missionId = p[1];
                String zona = p[2];
                int riesgo = parseIntSafe(p[3]);

                ACLMessage agree = msg.createReply();
                agree.setPerformative(ACLMessage.AGREE);
                agree.setContent("Escolta aceptada en " + zona);
                send(agree);

                addBehaviour(new WakerBehaviour(myAgent, 1500) {
                    @Override
                    protected void onWake() {
                        int reduccion = ThreadLocalRandom.current().nextInt(20, 51);
                        int riesgoFinal = Math.max(0, riesgo - reduccion);

                        ACLMessage informe = new ACLMessage(ACLMessage.INFORM);
                        informe.addReceiver(msg.getSender());
                        informe.setOntology(Protocol.ONTOLOGY);
                        informe.setConversationId(missionId);
                        informe.setContent("RUTA_ESCOLTA|" + missionId + "|" + zona + "|riesgo-final=" + riesgoFinal);
                        send(informe);

                        System.out.println("[Soldado] misión " + missionId + " escoltada. Riesgo final=" + riesgoFinal);
                    }
                });
            }
        });
    }

    private int parseIntSafe(String value) {
        try {
            return Integer.parseInt(value.trim());
        } catch (Exception e) {
            return 0;
        }
    }

    @Override
    protected void takeDown() {
        DfUtils.deregister(this);
    }
}
