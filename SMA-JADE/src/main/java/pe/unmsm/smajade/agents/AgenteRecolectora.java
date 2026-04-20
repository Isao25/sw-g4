package pe.unmsm.smajade.agents;

import jade.core.Agent;
import jade.core.behaviours.CyclicBehaviour;
import jade.core.behaviours.WakerBehaviour;
import jade.lang.acl.ACLMessage;
import jade.lang.acl.MessageTemplate;
import pe.unmsm.smajade.core.DfUtils;
import pe.unmsm.smajade.core.Protocol;

import java.util.concurrent.ThreadLocalRandom;

public class AgenteRecolectora extends Agent {

    @Override
    protected void setup() {
        DfUtils.registerService(this, Protocol.SERVICE_RECOLECTAR);
        System.out.println("[" + getLocalName() + "] lista para transportar recursos.");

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
                if (content == null || !content.startsWith("MISION_RECOLECTAR|")) {
                    ACLMessage refuse = msg.createReply();
                    refuse.setPerformative(ACLMessage.REFUSE);
                    refuse.setContent("No entiendo la solicitud");
                    send(refuse);
                    return;
                }

                String[] p = content.split("\\|");
                if (p.length < 5) {
                    ACLMessage refuse = msg.createReply();
                    refuse.setPerformative(ACLMessage.REFUSE);
                    refuse.setContent("Formato de misión inválido");
                    send(refuse);
                    return;
                }

                String missionId = p[1];
                String zona = p[2];
                int cantidad = parseIntSafe(p[3]);

                ACLMessage agree = msg.createReply();
                agree.setPerformative(ACLMessage.AGREE);
                agree.setContent("Recolectora en camino a " + zona);
                send(agree);

                addBehaviour(new WakerBehaviour(myAgent, 2500) {
                    @Override
                    protected void onWake() {
                        double factor = ThreadLocalRandom.current().nextDouble(0.65, 1.01);
                        int entregado = (int) Math.round(cantidad * factor);

                        ACLMessage done = new ACLMessage(ACLMessage.INFORM);
                        done.addReceiver(msg.getSender());
                        done.setOntology(Protocol.ONTOLOGY);
                        done.setConversationId(missionId);
                        done.setContent("RECURSOS_ENTREGADOS|" + missionId + "|" + entregado + "|" + getLocalName());
                        send(done);

                        System.out.println("[" + getLocalName() + "] misión " + missionId + " completada: " + entregado + " recursos.");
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
