## Phase 1 Complete: Jugador por teclas y cajas por etiqueta

Lógica pura en `libs/zx-map-techniques`, paquete `com.fpetrola.z80.method.colour`: cajas por etiqueta a lo largo del tiempo y elección del jugador por acuerdo entre los pasos de la caja y las teclas de la grabación.

**Files created/changed:**
- libs/zx-map-techniques/src/main/java/com/fpetrola/z80/method/colour/{Box, Track, BoxesByTag, HeldKeys, ControlKeys, Agreement, PlayerByBoxes}.java
- libs/zx-map-techniques/src/test/java/com/fpetrola/z80/method/colour/PlayerByBoxesTest.java

**Functions created/changed:**
- PlayerByBoxes.playerOf / agreementOf; HeldKeys.read / at / during; ControlKeys.judge (horizontal siempre, vertical solo con tecla vertical apretada)

**Tests created/changed:**
- PlayerByBoxesTest (10): cajas por cuadro, última lectura vale, teclado/Kempston, jugador vs enemigo, joystick cada 8 cuadros, etiqueta quieta pierde, jugador que cae, retraso, teclas opuestas, desempate

**Review Status:** APPROVED (vigilar en datos reales: un enemigo que se mueve solo en vertical cuando el jugador apenas se mueve de costado)

**Git Commit Message:**
feature: elegir el jugador por cajas y teclas
