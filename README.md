# ActionFlow (Fabric, Minecraft Java 26.3)

Mod cliente que anima el golpe de los jugadores segun el arma en mano:
espada = tajo, hacha = golpe por encima de la cabeza, otra cosa = punetazo.
Funciona en tercera persona y en primera persona, y tambien anima a los
otros jugadores que veas.

Usa Player Animation Library (PAL) como base. Las animaciones son
originales (`src/main/resources/assets/actionflow/player_animations/combat.json`),
no copiadas de ningun addon.

## Requisitos
- JDK 25
- Gradle 9.6 (`gradle wrapper --gradle-version 9.6.0` para generar el wrapper)
- Fabric Loader 0.19.5+, Fabric API 0.160.6+26.3, Player Animation Library para 26.3

## Compilar y probar
    gradle wrapper --gradle-version 9.6.0
    ./gradlew runClient
    ./gradlew build        # el jar queda en build/libs/

## Que NO esta hecho todavia
- Mobs: PAL anima jugadores automaticamente, pero los mobs hay que animarlos
  a mano (controlador propio + mixin al modelo de cada mob).
- Animaciones de movimiento (correr, saltar, caer).
- Sincronizar animaciones desde el servidor.

## Si algo no compila
El codigo no se pudo compilar al escribirlo (sin acceso a los repositorios).
Lo mas probable: un import de PAL con otro paquete (usa "Import class" del IDE),
o `pal_version` en gradle.properties (revisa la tabla de versiones en la
documentacion de PAL).
