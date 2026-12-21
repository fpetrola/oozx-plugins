# Plan: juegos que se ven mal con Spec256

Pedido: `wiki/plans/spec256-juegos-mal-pedido.md`. Investigación: `~/detodo/spectrum/investigacion/tools/spec256-juegos/HALLAZGOS.md` (sonda `Juegos.java`, `run3.sh`, hojas en `out/`).
Aprobación: Dodo, sola (Fernando duerme). Lo que queda para Fernando está en la sección 6.

## 1. Diagnóstico (resumen)
- Con su propio snapshot + su propio `.GFX` (48K, plugins off), Game Over 1/2, Dizzy 1/2 y Phantis se ven bien. Los nueve procesadores no pierden el color ni perturban la RAM.
- El síntoma aparece cuando los colores **no vienen del momento en que se hizo el `.GFX`**: archivo elegido en la ventana (`chosen`), colores de otra copia (F6, commit 421ffa0, `fitNonZero >= 0,5`). El plano trae la pantalla y los bytes "sin dibujo" de otro momento: el título queda sobre la sala y ~la mitad de los píxeles encendidos queda sin color. Las copias de Fernando de esos juegos son cintas: camino probable (F6).
- Arreglo probado en la sonda (`reconcile2`, fila C de `out/sheet-r4-*`): ajustar el tercio de pantalla y los bytes "sin dibujo" a la memoria de la máquina, **nunca** los planos todos en cero (Knight Lore 594 px, Dizzy 87 px de regresión si se reconcilian).
- Aparte: Gun Runner `.ezx` carga en la pantalla de la ROM (lectura del EZX). Diferencias con ZX-Poly sin efecto visto. Game Over 1 en núcleo Generated diverge desde el cuadro 190: **fuera de alcance** (bug de núcleo, se anota).

## 2. Reglas de ejecución
- Arreglar el algoritmo existente antes que alternativas. Nada de bajar umbrales ni cambiar reglas sin medir.
- Toda fase se mide sobre el **conjunto fijo**: Exolon, Knight Lore, Bruce Lee, Renegade, Chuckie Egg, Dizzy 1, Dizzy 2, Game Over 1, Game Over 2, Phantis, Jet Pac, Cybernoid II (los que existan en `/home/fernando/detodo/spectrum/Spec256-Games/`). Con par propio (snapshot + gfx propios) el resultado **no debe cambiar ni un píxel** salvo que la fase lo busque y se documente.
- Corridas cortas (minutos), bajo `flock /tmp/claude-1000/jvm-pesado.lock nice -n 19`, heap chico, ≥ 2 GB libres. Nunca `jvm-pesado.lock.1`.
- **No tocar** `libs/rzx`, `tools/rzx` (RzxSession, RzxFrame, RecordingStart, SnapshotBeside), `libs/zx-trace`, `TheGamesKnown.java`, ni los planes `sala-con-xy-*` / `xy-en-grabaciones-*`: otra sesión los tiene sin commitear. Commits con `git add` de rutas explícitas, nunca `-A`.
- Núcleo oozx (`~/detodo/spectrum/versions/oozx`): no se toca. Todo lo de este plan vive en `devices/spec256` y `devices/snapshots` del worktree.
- TDD: prueba roja primero, mínimo código, verde, medir el conjunto fijo, commit.

## 3. Fases

### F0 — Arnés de regresión en el repo (primero: las demás lo necesitan)
**Objetivo:** convertir la sonda `Juegos.java` en pruebas del repo que comparan píxeles.
- Nueva clase de prueba en `devices/spec256/src/test/java/model/tests/devices/` (p. ej. `TheGamesAsTheyLookTest`), con `assumeTrue(new File(System.getenv("HOME"), "detodo/spectrum/Spec256-Games").isDirectory())`.
- Ayudante de prueba (en el mismo paquete de tests) que: carga un snapshot + colores (propios, elegidos o de otra copia), corre N cuadros headless (`-Doozx.plugins=off`, 48K), y devuelve una **huella**: píxeles encendidos sin color, CRC del framebuffer coloreado, y opcionalmente PNG en `target/` para mirar.
- Línea de base: huellas del par propio del conjunto fijo guardadas como constantes/archivo de recursos de prueba (texto chico, sin snapshots en el repo).
- Dos escenarios rojos documentados (marcados `@Disabled("F1")` o con aserción invertida hasta F1): Dizzy 1 y Game Over 1 con colores puestos ya en juego (escenario fila B de `sheet-r4-*`): hoy 6300/13500 px sin color en Dizzy 1.
- Reusar lo que ya existe: `TheColoursOfTheSameGameTest`, `TheChosenColoursTest`, `OtherCopiesAsATestSays`, `NineOnAMachineTest` (mirar antes de escribir ayudantes nuevos).
- Cuadros cortos (cientos, no miles); toda la clase en pocos minutos. Si tarda, separar en un perfil o marcar `@Tag("juegos")`.
**Aceptación:** con el código actual, las huellas del par propio pasan; los dos escenarios "en juego" quedan registrados como fallo conocido. Corre en < 5 min bajo el candado.

### F1 — Reconciliar los colores ajenos con la memoria de la máquina
**Objetivo:** arreglar el síntoma principal.
- En `Planes` (devices/spec256): método nuevo, p. ej. `takeWhatTheMachineShows(IntFunction<byte[]> ramOf, int top)` con la lógica de `reconcile2`:
  1. Bytes "sin dibujo" (ocho planos iguales) distintos de la RAM → byte de la máquina, **salvo que los planos sean todos 0**.
  2. Tercio de pantalla (banco 5, 0x0000–0x17FF): si la máquina enciende un bit que ningún plano tiene, o la máquina está en 0 → planos = byte de la máquina.
  3. Bancos 5, 2 y el de arriba (`top`).
- En `Spec256Peripheral.take(...)`: llamarlo **solo** cuando los colores no vienen del snapshot cargado (`chosenOnes != null` o `ofAnotherCopy`), después de `planes.take`. El par propio no pasa por aquí: por construcción no cambia.
- Pruebas: unitarias en `PlanesTest` (byte sin dibujo distinto → máquina; todos cero → intacto; pantalla con bit ajeno → máquina; pantalla compatible → intacta). Integración: los escenarios rojos de F0 pasan a verde (objetivo: Dizzy 1 en juego con < 5 % de píxeles encendidos sin color, el marcador de Game Over 1 se colorea al redibujarse).
- Medir el conjunto fijo: par propio idéntico (0 px). Renegade, Exolon: 0 px también por otra copia.
- Actualizar `gfx-por-juego-status.md` "Límite conocido de F6" → resuelto.
**Aceptación:** pruebas verdes, conjunto fijo sin cambios, hoja antes/después guardada en la carpeta de investigación.
**Riesgo:** celdas que la máquina redibuja recién luego quedan sin color hasta entonces (aceptado: es lo correcto, la sonda lo mostró). Si los ceros siguen dando problemas en algún juego, no tocarlos y anotar.

### F2 — Gun Runner: el `.ezx` se lee mal
**Objetivo:** que `gunRUNNER.ezx` arranque en el juego y no en la pantalla de la ROM.
- Investigar `devices/snapshots/.../EzxFormat.java` con ese archivo: bloques que no reconoce, registros (PC/SP), paginación, compresión. Comparar con `exolon.ezx` del repo y los otros 10 `.ezx`.
- Prueba roja en `devices/snapshots` (assumeTrue sobre el archivo): tras cargar, PC no está en la ROM de arranque / la pantalla no es la de la ROM.
- Arreglo mínimo en `EzxFormat`. Los otros 10 `.ezx` deben cargar igual que antes (comparar CRC de RAM y registros antes/después).
**Aceptación:** Gun Runner juega con colores; los demás `.ezx` idénticos. Si el formato resulta tener una variante no documentada que no se puede leer con seguridad, parar y dejarlo para Fernando con el hallazgo.
**Paralelo:** independiente de F1 (otro módulo); puede ir a la par.

### F3 — Diferencias con ZX-Poly, una por una, cada una detrás de una medida
Cada subfase: prueba, cambio, medir el conjunto fijo + los juegos afectados. **Si cambia algún par propio sin mejora visible, no se commitea** y se anota para Fernando.
- **F3a — Letra T en `Alignment`.** El tooltip la ofrece (`Spec256Frame.java:88`) y `Alignment.LETTERS` no la tiene. Ver qué significa en ZX-Poly (tabla 2.3.4: gameov1/2 `1PSsT`). Implementarla si está clara; si no, sacarla del tooltip. Prueba en `AlignmentTest`. Riesgo bajo.
- **F3b — `BkOverFF` por defecto.** Hoy false, ZX-Poly 1. Afecta a los juegos con `.B00` sin cfg (Game Over, Phantis, Army Moves, Cybernoid, Jetpac, Knight Lore, Sabre Wulf, Underwurlde, Abu Simbel). Medir esos con ambos valores; cambiar el defecto solo si ninguno empeora y alguno mejora (comparar contra la referencia de EmuZWin donde haya PNG). Si es ambiguo: no cambiar, anotar.
- **F3c — `UpMixChgBright` (9 juegos con =50) y demás claves cfg** (`DownMixChgBright`, `UpMixPaper`, `DownMixPaper`, `BkMixed`, `BkMixBkAttr`, `GFXScreenXORbuffered`, `AndMaskCF`, líneas `NN: addr=valor`). Primero `UpMixChgBright` (el único con uso real), según `SPEC256.MD`. Prueba en `TheRulesOfAGameTest`. Las demás solo si un juego de la colección las usa.
- **F3d — IN en seguidores.** Hoy 0xFF (`Spec256Core.java:45-47`); la referencia reparte el valor leído. Cambio en `devices/spec256` (no en oozx). Medir: RAM idéntica a OOP en el conjunto fijo (lo verifica `NineOnAMachineTest`/hash) y huellas.
- **F3e — Inmediatos.** Hoy leídos del plano (`Planes.java:306-307`); la referencia reparte el byte de la máquina. Solo si F3d sale bien y la medida lo justifica.
- GFXLeveled por píxel vs por byte: ningún cfg de la colección lo usa → no se hace, se anota.
**Paralelo:** F3a y F3c tocan archivos distintos (`Alignment`/`Spec256Frame` vs `Rules`/pintado); F3b, F3d y F3e en serie después de F1 (comparten huellas y núcleo de nueve).

### Fuera de alcance
- Game Over 1 en el núcleo Generated diverge del OOP desde el cuadro 190 (`out/r5.log`): bug del núcleo, no de color. Anotarlo en el status para Fernando.
- F7 de gfx-por-juego (guarda de RZX): sigue postergada por los cambios de la otra sesión.

## 4. Orden y paralelismo
F0 → F1 → (F3b, F3d, F3e en serie). F2 en paralelo desde F0 (o antes, no usa el arnés de Spec256). F3a y F3c en paralelo después de F0.
Si el tiempo/uso no alcanza: F0, F1 y F2 son el núcleo de valor; F3 se puede dejar a medias con el status al día.

## 5. Decisiones que toma Dodo sola
- Nombres de clases y métodos, ubicación del arnés, número de cuadros por juego.
- Reconciliar solo cuando los colores son ajenos; nunca planos en cero.
- No commitear un cambio de F3 que altere un par propio sin mejora visible.
- Saltar o recortar fases de F3 sin medida clara.

## 6. Para Fernando (al despertar)
- Confirmar el camino real con el que vio los fallos (cinta + otra copia, elegir archivo, RZX). Probar en el emulador Dizzy/Game Over/Phantis desde sus cintas después de F1.
- Cambios de defecto ambiguos de F3b (BkOverFF) y claves cfg sin uso claro.
- Gun Runner si F2 se para por un formato dudoso.
- Game Over 1 en Generated (cuadro 190).
- Firma de cerco si algún hallazgo pide tocar oozx (no previsto).

## 7. Riesgos
- Huellas frágiles por temporización (cuadros/interrupts): fijar número de cuadros y comparar CRC del framebuffer; si oscila, comparar conteo de píxeles sin color con tolerancia 0 en par propio.
- Memoria: las JVM pesadas comparten la máquina con otra sesión; siempre candado y heap chico.
- Archivos de Spec256-Games fuera del repo: las pruebas se saltan (assumeTrue) en otras máquinas; no son red en CI.
