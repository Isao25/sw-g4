package pe.unmsm.smajade.agents;

import jade.core.Agent;
import jade.core.behaviours.CyclicBehaviour;
import jade.lang.acl.ACLMessage;
import jade.lang.acl.MessageTemplate;
import jade.wrapper.AgentController;
import pe.unmsm.smajade.core.DfUtils;
import pe.unmsm.smajade.core.Protocol;

public class AgenteSpawner extends Agent {
    private int counter = 1;

    @Override
    protected void setup() {
        DfUtils.registerService(this, Protocol.SERVICE_SPAWNER);
        System.out.println("[Spawner] listo para crear recolectoras dinámicas.");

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

                if (msg.getContent() == null || !msg.getContent().startsWith("CREAR_RECOLECTORA|")) {
                    ACLMessage refuse = msg.createReply();
                    refuse.setPerformative(ACLMessage.REFUSE);
                    refuse.setContent("Solicitud no soportada");
                    send(refuse);
                    return;
                }

                String newName = "RecolectoraDyn-" + System.currentTimeMillis() + "-" + (counter++);

                try {
                    AgentController ac = getContainerController()
                            .createNewAgent(newName, AgenteRecolectora.class.getName(), new Object[]{"dinamica"});
                    ac.start();

                    ACLMessage ok = msg.createReply();
                    ok.setPerformative(ACLMessage.INFORM);
                    ok.setContent("RECOLECTORA_CREADA|" + newName);
                    send(ok);

                    System.out.println("[Spawner] creada " + newName);
                } catch (Exception e) {
                    ACLMessage fail = msg.createReply();
                    fail.setPerformative(ACLMessage.FAILURE);
                    fail.setContent("Error creando recolectora: " + e.getMessage());
                    send(fail);
                    e.printStackTrace();
                }
            }
        });
    }

    @Override
    protected void takeDown() {
        DfUtils.deregister(this);
    }
}
