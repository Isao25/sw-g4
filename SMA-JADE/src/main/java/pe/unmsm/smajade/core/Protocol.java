package pe.unmsm.smajade.core;

public final class Protocol {
    private Protocol() {
    }

    public static final String ONTOLOGY = "colonia-hormigas";

    public static final String SERVICE_EXPLORAR = "explorar-comida";
    public static final String SERVICE_RECOLECTAR = "transportar-comida";
    public static final String SERVICE_DEFENDER = "defender-ruta";
    public static final String SERVICE_REINA = "gestionar-colonia";
    public static final String SERVICE_SPAWNER = "crear-recolectora";

    public static final int UMBRAL_RIESGO_ESCOLTA = 60;
    public static final int UMBRAL_REPRODUCCION = 100;
    public static final int COSTO_REPRODUCCION = 60;
    public static final int MAX_RECOLECTORAS = 5;
}
