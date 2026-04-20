# SMA-JADE (SW-G4)

Proyecto de Sistema Multi-Agente con JADE para el caso **Colonia de Hormigas (Supervivencia/Logística)**.

## Objetivo de la tarea

Demostrar:

- entorno distribuido (P1 y P2),
- mínimo 4 agentes,
- uso de páginas amarillas (DF),
- intercambio de mensajes FIPA-ACL,
- lógica colaborativa entre agentes,
- implementación en Maven Java.

## Diseño implementado

### Plataforma 1 (P1)

- `AgenteReina`: coordina misiones, consolida recursos y decide reproducción.
- `AgenteExploradora`: detecta fuentes de comida y reporta hallazgos.

### Plataforma 2 (P2)

- `AgenteRecolectora` (base + dinámicas): transporta recursos.
- `AgenteSoldado`: escolta rutas cuando hay alto riesgo.
- `AgenteSpawner`: crea nuevas recolectoras dinámicamente (opción 2 estable).

## Estructura

- [pom.xml](pom.xml)
- [src/main/java/pe/unmsm/smajade/core/Protocol.java](src/main/java/pe/unmsm/smajade/core/Protocol.java)
- [src/main/java/pe/unmsm/smajade/core/DfUtils.java](src/main/java/pe/unmsm/smajade/core/DfUtils.java)
- [src/main/java/pe/unmsm/smajade/agents/AgenteExploradora.java](src/main/java/pe/unmsm/smajade/agents/AgenteExploradora.java)
- [src/main/java/pe/unmsm/smajade/agents/AgenteReina.java](src/main/java/pe/unmsm/smajade/agents/AgenteReina.java)
- [src/main/java/pe/unmsm/smajade/agents/AgenteRecolectora.java](src/main/java/pe/unmsm/smajade/agents/AgenteRecolectora.java)
- [src/main/java/pe/unmsm/smajade/agents/AgenteSoldado.java](src/main/java/pe/unmsm/smajade/agents/AgenteSoldado.java)
- [src/main/java/pe/unmsm/smajade/agents/AgenteSpawner.java](src/main/java/pe/unmsm/smajade/agents/AgenteSpawner.java)
- [src/main/java/pe/unmsm/smajade/launch/Platform1Launcher.java](src/main/java/pe/unmsm/smajade/launch/Platform1Launcher.java)
- [src/main/java/pe/unmsm/smajade/launch/Platform2Launcher.java](src/main/java/pe/unmsm/smajade/launch/Platform2Launcher.java)

## Requisitos

- Java 17+
- Maven 3.8+

## Cómo ejecutar

Ubícate en la carpeta del proyecto:

`Multi-Agent System/SW-G4/SMA-JADE`

### 1) Compilar

```bash
mvn clean package -DskipTests
```

### 2) Levantar P1 (Main Container + GUI)

```bash
mvn exec:java -Dexec.mainClass="pe.unmsm.smajade.launch.Platform1Launcher"
```

### 3) Levantar P2 (Remote Container)

En otra terminal:

```bash
mvn exec:java -Dexec.mainClass="pe.unmsm.smajade.launch.Platform2Launcher" -Dexec.args="localhost 1099"
```

> Si ejecutas en dos máquinas/VM/Docker, reemplaza `localhost` por la IP de P1.

## Flujo funcional

1. `AgenteExploradora` reporta: `HALLAZGO|...`.
2. `AgenteReina` busca servicios en DF.
3. `AgenteReina` envía `REQUEST` a `AgenteRecolectora`.
4. Si riesgo alto, también envía `REQUEST` a `AgenteSoldado`.
5. `AgenteRecolectora` responde con `RECURSOS_ENTREGADOS|...`.
6. `AgenteReina` acumula stock.
7. Si `stock >= umbral` y no excede máximo, `AgenteReina` solicita al `AgenteSpawner` crear una nueva recolectora.
8. `AgenteSpawner` crea agente dinámico y confirma con `RECOLECTORA_CREADA|...`.

## Evidencias para la sustentación

- registros de DF (`registró servicio`, búsquedas exitosas),
- mensajes ACL entre contenedores,
- creación dinámica de `RecolectoraDyn-*`,
- incremento de capacidad de recolección.

## Notas de estabilidad

- Reproducción controlada con límites (`MAX_RECOLECTORAS`).
- Desregistro DF en `takeDown()`.
- Uso de `ontology` común: `colonia-hormigas`.
