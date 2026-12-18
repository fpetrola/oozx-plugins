## Phase 4b Complete: Etiquetas de dirección en KeyFlow (ScreenReach)

Cada celda candidata leída lleva un lugar como dato puro; toda escritura a pantalla anota qué celdas fijaron su dirección, separando columna (H) de línea/fila/tercio (V). Antes del commit se arregló una regresión de F3 (dbbfde2: la omisión solo marca registros).

**Files created/changed:**
- libs/zx-method/src/main/java/com/fpetrola/z80/method/Trace.java
- libs/zx-trace/src/main/java/com/fpetrola/z80/analysis/KeyFlow.java, KeyTrace.java, KeyedTrace.java
- libs/zx-trace/src/test/java/com/fpetrola/z80/analysis/ScreenReachTest.java (nuevo), MovedByKeysTest.java, KeysOfTheGamesTest.java, SondaAlcanceDeTeclasTest.java
- fuera del repo: sondas-flujo/src-trace/Sonda*.java y censo/SondaPantallaF4b.java (constructores)

**Functions created/changed:** `ScreenReach`, `Trace.screenReaches()`, `KeyFlow.reachScreen` (en `label` y `copyToMemory`), `memKeysOf` (lugar), `KeyTrace.candidates/batches/reached/screenReaches` (`Reached(reaches, unexamined)`), `follow(cells)`

**Tests:** ScreenReachTest 17 (columna, línea, fila, tercio, solo valor, constante, fuera de pantalla, atributos, LDIR con DE, PUSH solo valor, (IX+d) con acarreo, tandas y tope, lugar en flag no decide, punta a punta con TinyZ80); MovedByKeysTest corre todo con celdas; aByteThePressedKeyWrote... (fix F3).

**Medición:** q4fix = q4b estricto 12/14/10; 10 de 12 SI alcanzan por dirección; X = H, Y = V sola (DD, Crimbo, Bruce Lee, Monty, Dan Dare). Fix F3: Wally BC6C/BC70 vuelven a SI, Monty FF03 limpia, pierde Finders AA70; ruido baja fuerte; hechos 1740 → 2026.

**Límites conocidos:** (IX+d) con acarreo no etiqueta los bits altos; PUSH solo valor; screenReaches sin prueba con RZX real; tope 32 tandas (solo Wally).

**Review Status:** APPROVED (tras una revisión)

**Git Commit Message:** 679c80b
```
feature: las celdas que deciden dónde se dibuja

- KeyFlow marca con un lugar cada celda candidata leída, como dato puro
- toda escritura a pantalla anota qué celdas fijaron su dirección
- columna (bits 0-4) separada de línea, fila y tercio (bits 5-12)
- KeyTrace repasa las candidatas en tandas de 19 y avisa si el tope corta
- los lugares no deciden por control ni tocan las teclas de KeyWrite
```
