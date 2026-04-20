package pe.unmsm.smajade.agents;

import jade.core.Agent;
import jade.core.behaviours.CyclicBehaviour;
import jade.domain.FIPAAgentManagement.DFAgentDescription;
import jade.lang.acl.ACLMessage;
import jade.lang.acl.MessageTemplate;
import pe.unmsm.smajade.core.DfUtils;
import pe.unmsm.smajade.core.Protocol;

public class AgenteReina extends Agent {
    private int stock = 0;
    private int recolectorasActivas = 1; // arrancamos con 1 recolectora base en P2
    private boolean spawnPendiente = false;

    @Override
    protected void setup() {
        DfUtils.registerService(this, Protocol.SERVICE_REINA);

        addBehaviour(new CyclicBehaviour(this) {
            @Override
            public void action() {
                MessageTemplate mt = MessageTemplate.MatchOntology(Protocol.ONTOLOGY);
                ACLMessage msg = receive(mt);
                if (msg == null) {
                    block();
                    return;
                }

                String content = msg.getContent();
                if (content == null || content.isBlank()) {
                    return;
                }

                if (content.startsWith("HALLAZGO|")) {
                    gestionarHallazgo(msg);
                } else if (content.startsWith("RECURSOS_ENTREGADOS|")) {
                    procesarEntrega(msg);
                } else if (content.startsWith("RUTA_ESCOLTA|")) {
                    System.out.println("[Reina] Reporte de seguridad: " + content);
                } else if (content.startsWith("RECOLECTORA_CREADA|")) {
                    spawnPendiente = false;
                    recolectorasActivas++;
                    stock = Math.max(0, stock - Protocol.COSTO_REPRODUCCION);
                    System.out.println("[Reina] Nueva recolectora activa. Total=" + recolectorasActivas + ", stock=" + stock);
                } else if (msg.getPerformative() == ACLMessage.FAILURE) {
                    spawnPendiente = false;
                    System.out.println("[Reina] Falló reproducción: " + content);
                }
            }
        });

        System.out.println("[Reina] Lista para coordinar colonia.");
    }

    private void gestionarHallazgo(ACLMessage hallazgo) {
        String[] p = hallazgo.getContent().split("\\|");
        if (p.length < 5) {
            return;
        }

        String missionId = p[1];
        String zona = p[2];
        int cantidad = parseIntSafe(p[3]);
        int riesgo = parseIntSafe(p[4]);

        // 1) solicitar recolección
        DFAgentDescription[] recolectoras = DfUtils.searchByService(this, Protocol.SERVICE_RECOLECTAR);
        if (recolectoras.length > 0) {
            ACLMessage reqRecolectar = new ACLMessage(ACLMessage.REQUEST);
            reqRecolectar.addReceiver(recolectoras[0].getName());
            reqRecolectar.setOntology(Protocol.ONTOLOGY);
            reqRecolectar.setConversationId(missionId);
            reqRecolectar.setContent("MISION_RECOLECTAR|" + missionId + "|" + zona + "|" + cantidad + "|" + riesgo);
            send(reqRecolectar);
            System.out.println("[Reina] REQUEST recolección -> " + reqRecolectar.getContent());
        } else {
            System.out.println("[Reina] No hay recolectoras en DF para misión " + missionId);
        }

        // 2) solicitar escolta si el riesgo es alto
        if (riesgo >= Protocol.UMBRAL_RIESGO_ESCOLTA) {
            DFAgentDescription[] soldados = DfUtils.searchByService(this, Protocol.SERVICE_DEFENDER);
            if (soldados.length > 0) {
                ACLMessage reqEscolta = new ACLMessage(ACLMessage.REQUEST);
                reqEscolta.addReceiver(soldados[0].getName());
                reqEscolta.setOntology(Protocol.ONTOLOGY);
                reqEscolta.setConversationId(missionId);
                reqEscolta.setContent("MISION_ESCOLTA|" + missionId + "|" + zona + "|" + riesgo);
                send(reqEscolta);
                System.out.println("[Reina] REQUEST escolta -> " + reqEscolta.getContent());
            } else {
                System.out.println("[Reina] Riesgo alto, pero no hay soldado disponible para " + missionId);
            }
        }
    }

    private void procesarEntrega(ACLMessage entrega) {
        String[] p = entrega.getContent().split("\\|");
        if (p.length < 3) {
            return;
        }

        String missionId = p[1];
        int entregado = parseIntSafe(p[2]);
        stock += entregado;

        System.out.println("[Reina] Recursos recibidos misión " + missionId + ": +" + entregado + " | stock=" + stock);

        evaluarReproduccion();
    }

    private void evaluarReproduccion() {
        if (spawnPendiente) {
            return;
        }

        if (stock < Protocol.UMBRAL_REPRODUCCION) {
            return;
        }

        if (recolectorasActivas >= Protocol.MAX_RECOLECTORAS) {
            return;
        }

        DFAgentDescription[] spawners = DfUtils.searchByService(this, Protocol.SERVICE_SPAWNER);
        if (spawners.length == 0) {
            System.out.println("[Reina] No hay spawner disponible. Reproducción postergada.");
            return;
        }

        ACLMessage reqSpawn = new ACLMessage(ACLMessage.REQUEST);
        reqSpawn.addReceiver(spawners[0].getName());
        reqSpawn.setOntology(Protocol.ONTOLOGY);
        reqSpawn.setConversationId("SPAWN-" + System.currentTimeMillis());
        reqSpawn.setContent("CREAR_RECOLECTORA|stock=" + stock + "|activos=" + recolectorasActivas);
        send(reqSpawn);
        spawnPendiente = true;

        System.out.println("[Reina] REQUEST reproducción -> " + reqSpawn.getContent());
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
