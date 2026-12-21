# Plan: una grabación RZX con sus colores de Spec256 (Three Weeks in Paradise 128K)

Fecha: 2026-12-20. Rama `mapas-analisis`, worktree `~/detodo/spectrum/versions/oozx-plugins-analisis` (P).
Estado: `rzx-spec256-status.md`.

## 0. De qué se trata

Reproducir un `.rzx` con los archivos de 256 colores de Spec256 asociados. Caso de aceptación:

- Colores: `/home/fernando/detodo/spectrum/Spec256-Games/TreeWeeks128k/` — `ThreeWeeks128k.SNA` (128K, PC 71DB, 7FFD=0x10: banco 0 en C000), `.gfx` (393216 bytes = bancos 5, 2 y 0), `.GF0 .GF1 .GF3 .GF4 .GF6 .GF7` (131072 bytes = un banco de RAM × 8), `.GFB` vacío, `.CFG`.
- Grabación: `/home/fernando/detodo/spectrum/rzx-top/5239/threeweeks.rzx` (trae un `.z80` v2 128K, 7FFD=0x16: banco 6 en C000; sus bancos 0, 2, 4 y 6 son iguales byte a byte a los del SNA).

Hoy no se puede por tres causas, una por fase:

1. **Interrupción bajo RZX con los nueve procesadores.** `RzxPlayback.playFrame` levanta la línea INT y corre una instrucción. `LockstepZ80.execute()` corre primero los ocho seguidores (`takenByAll(OOZ80::execute)`) y recién después `super.execute()`, que es quien ve la línea y llama a `interruption()`. Los seguidores no tienen la línea (`Alignment.Aligned.now()` no la copia): ejecutan una instrucción de más en el PC interrumpido, y la primera instrucción del manejador la ejecuta solo el procesador de la máquina. En la máquina normal no pasa (`Cpu.takeInterruptIfTheLineIsStillDown` llama a `interruption()` aparte).
2. **Los colores no se encuentran.** `RzxSession` escribe el snapshot de la grabación en un temporal y lo carga con `Snapshots.of(speccy).load(temp)`; `Snapshots` llama `beside(temp)` al primer `FilesOfItsOwn`, y al lado del temporal no hay nada. `rewind()` hace lo mismo y además termina la sesión de colores (`Spec256Peripheral.over()`).
3. **Spec256 es solo 48K.** `Planes` son 8 arreglos planos de 64K por dirección de CPU: ignora 7FFD, nadie lee `.GF0`–`.GF7`, y `paint()` pinta la pantalla del banco 7 con los colores del 5.

## 1. Qué se sabe (investigado el 2026-12-20)

- **Dependencia del núcleo.** P usa los jar `com.github.fpetrola.oozx:*:0.1.7` de `~/.m2`, que salen de `mvn install` sobre `~/detodo/spectrum/versions/oozx` (C). Como `mvn install` está prohibido, **todo el cambio va en P**. Las tres fases se pueden hacer sin tocar C; si alguna resultara imposible, se para y se pregunta.
- **Semántica de los archivos** (fuente: zxpoly, `Spec256Arch.java` L26, L131-133, L181-199 y `docs/SPEC256.MD` L109-131; no se encontró documentación propia de EmuZWin):
  - `.gfx` = bancos 5, 2 y el paginado en C000 según el 7FFD **del SNA**. `.GFn` = banco de RAM n. Si hay los dos para un banco, gana `.GFn`. No existen `.GF5` ni `.GF2`.
  - `.gfa` = colores de la ROM 0, `.gfb` = ROM 1; un archivo vacío se saltea. Un banco sin archivo se llena con la RAM del snapshot (8 planos iguales).
  - En este juego `.GF0` y el tercer tercio del `.gfx` difieren en 1854 direcciones, todas en C440–D01F: `.GF0` tiene ceros ahí (1810) y el `.gfx` tiene el estado vivo del momento del SNA (coincide con la RAM del SNA en 1473 de 1854; `.GF0` en 6). Parece un búfer que se llena al jugar (sin verificar).
  - `.GF1` y `.GF7` no tienen ningún color (todo 00/FF). `.GF6` tiene 10001 grupos coloreados.
- **Núcleo, lo que ya hay y se reusa:**
  - `FilesOfItsOwn` (`beside(String url)`, `files()`); se llega con `speccy.peripheralRegistry.anyThatIs(FilesOfItsOwn.class)`. `Snapshots` no tiene un "beside" público.
  - `Spec256Peripheral.beside` busca por nombre base + terminación, sin distinguir mayúsculas, en la carpeta de la URL. `processors.use(...)` queda diferido (`loop.later`) y se aplica en `RzxSession.playFrame` (`applyWhatWasDeferred`) antes del primer fetch.
  - Paginación: `speccy.banks` (`SpectrumMemory`: `ram(n).bytes`, `shown()`, `Ram.pageNum`), `speccy.machine.current.paging()` (`port7ffd()`, `page(slot)`, `screen()`). No hay aviso de cambio de página.
  - `Cpu.step()` llama `getOoz80().execute()` polimórfico: `LockstepZ80` lo recibe.
- **RZX:** el constructor de `RzxPlayback` llama `player.setup(recording)`, que vuelve al cuadro 0. `RzxSession` rehace el playback en cada cambio de procesador (`speccy.processors.onChanged`): en el cuadro 0 es inocuo; después del cuadro 0 desincroniza la grabación.
- **Módulos:** `libs/rzx` y `tools/rzx` no dependen de `devices/spec256` ni al revés. `devices/all` tiene los dos y ya tiene una prueba con `RzxSession` (`AyFromSnapshotTest`): ahí van las pruebas de punta a punta.
- **Nombres:** la grabación se llama `threeweeks.rzx` y los colores `ThreeWeeks128k.*`: el nombre base **no coincide**. Con los archivos como están hace falta elegirlos a mano (fase 2, parte B) o copiar la grabación con el nombre de los colores.
- Documento del núcleo que dice "solo 48K": `C/doc/plan-spec256.md:122-125` (no se toca desde P; anotar en el cierre que quedó viejo).

## 2. Reglas para todas las fases

- **TDD:** primero la prueba que falla, después el cambio mínimo. Cada fase termina con las pruebas del módulo en verde y el neto de líneas dicho.
- **Memoria:** toda JVM pesada o `mvn` va con `flock /tmp/claude-1000/jvm-pesado.lock nice -n 19 ...`, heap chico (`MAVEN_OPTS=-Xmx512m`; el `argLine` de las pruebas lo fija el pom), una sola a la vez y con ≥ 2 GB libres. **Nunca** tomar `jvm-pesado.lock.1`. **Nunca** `mvn install`.
- Módulos de a uno: `mvn -o -q -pl devices/spec256 test -Dtest=...`; para `devices/all`, `-pl devices/all -am` con `-Dtest=... -Dsurefire.failIfNoSpecifiedTests=false` (el reactor toma las clases del árbol, no las de `~/.m2`).
- **Buscar lo hecho antes de agregar** (`git log`, `wiki/`, la clase dueña del concepto). El código tiende a achicarse: nada de una segunda implementación en paralelo; 48K tiene que quedar como el caso particular de 128K, no como otro camino.
- **Arreglar lo que hay antes de reemplazarlo.** Si una idea falla, se agotan sus variantes y se informa; cambiar de idea lo decide Fernando.
- Commits con rutas explícitas, uno por fase, después de la revisión.

## 3. Fases

### F1 — La interrupción la toman los nueve (LockstepZ80)

Archivo: `devices/spec256/src/main/java/com/fpetrola/oozx/speccy/devices/spec256/LockstepZ80.java`. Prueba: `devices/spec256/src/test/java/model/tests/devices/NineInStepTest.java` (sin máquina: `Planes.of(file())`, `new Spec256Core(...)`, `core.cpu(state, null)`).

1. Pruebas rojas, como las que ya hay en `NineInStepTest`:
   - IM 1, IFF1 puesto, en el PC una instrucción que cambia memoria (p. ej. `INC (HL)`) y en 0038 `PUSH AF`. Se pone `state.setINTLine(true)` y se llama `execute()` una vez. Se espera en los ocho planos: la celda de `(HL)` sin tocar, y en la pila del plano el PC de retorno y el AF del plano. Hoy falla en las dos cosas.
   - Lo mismo con la sombra de un EI (`isPendingEI`): con la línea puesta, los nueve corren la instrucción protegida y toman la interrupción en el `execute()` siguiente.
   - Lo mismo para la NMI (`state.takeNMI()`), si se puede armar con el `State` de la prueba.
2. Arreglo en `LockstepZ80.execute()`, antes de `takenByAll(OOZ80::execute)`: si hay NMI pendiente, `nmi()` y volver; si `state.isIntLine() && state.acceptsInterrupt()`, `interruption()` (las dos ya están sobrescritas para los nueve). `OOZ80.interruption()` baja la línea al terminar, así que `super.execute()` no la toma otra vez. Comprobar con `javap` que el jar 0.1.7 de `~/.m2` tiene `takeNMI`/`acceptsInterrupt` como el fuente de C.
3. Verde en todo `devices/spec256` (el camino de la máquina normal no cambia: `NineOnAMachineTest`, `TheSessionOfAGameTest`).

Criterio: las pruebas nuevas rojas antes y verdes después; ninguna otra cambia.

### F2 — La grabación encuentra sus colores (A: al lado; B: elegidos)

Archivos: `libs/rzx/src/main/java/com/fpetrola/oozx/rzx/RzxSession.java`, `tools/rzx/src/main/java/com/fpetrola/oozx/speccy/tools/rzx/RzxFrame.java`. Pruebas de sesión en `devices/all/src/test` (junto a `AyFromSnapshotTest`), porque necesitan el plugin de Spec256 en el classpath.

Diseño (sin que `libs/rzx` conozca a Spec256; solo `FilesOfItsOwn`, que es del núcleo):

- `RzxSession` guarda una URL "al lado de la cual están los archivos del juego": la del `.rzx` al abrir con `open(File)`; ninguna con `follow(recorder)`.
- Un solo método privado carga el snapshot y después, si hay URL, llama `speccy.peripheralRegistry.anyThatIs(FilesOfItsOwn.class).beside(url)` (si hay alguno). Lo usan `of()` y `rewind()`: hoy las dos repiten el `Snapshots.of(speccy).load(...)`.
- Un método público (p. ej. `besideOf(String url)`) cambia esa URL y hace `rewind()`: es lo que llama la interfaz (B). Así la elección se recuerda en cada `rewind()` y el cambio de procesador ocurre siempre en el cuadro 0.

Pasos:

1. Prueba roja (A): en un `@TempDir`, una grabación corta copiada como `juego.rzx` con `juego.gfx` al lado (48K, para no depender de F3; sirve `jsw-full.rzx` de los recursos de `libs/rzx` con un `.gfx` de 393216 bytes como los de `TheSessionOfAGameTest`). `RzxSession.open`, un `playFrame()`: se espera el procesador `Spec256` y `playing()` no nulo. Después `rewind()` + `playFrame()`: sigue en `Spec256`.
2. Prueba roja (B): la misma grabación sin nada al lado; `session.besideOf(otraCarpeta/colores.sna)`; se espera `Spec256`, cuadro 0, y que la reproducción avance N cuadros sin desincronizarse (mismo índice de cuadro y misma memoria final que sin colores).
3. Verificar antes de implementar: `SnapshotFormat.carriedBy(new File("x.rzx"))` devuelve un mapa vacío y no lanza (lo llama `besideOf` de Spec256). Si lanza, se arregla donde corresponda dentro de P o se pasa la URL con otra forma; no se envuelve con un try.
4. Implementar en `RzxSession`.
5. **Riesgo del reinicio del reproductor** (`player.setup` en cada cambio de procesador): con el diseño de arriba el cambio cae siempre en el cuadro 0. Dejar además una prueba que lo fije (cambio de procesador con cuadro > 0 no debe rebobinar la grabación sin rebobinar la máquina): si hoy falla, el arreglo es que `onChanged` no rehaga el playback a mitad de grabación sino que lleve la cuenta al procesador nuevo, o que se rechace; elegir lo más chico y decirlo. Quien use `getPlayback()` salteando `session.playFrame()` (p. ej. `prototypes/sprite-inflate/.../Grab.java`) no aplica lo diferido: no se arregla acá, se anota.
6. Interfaz (B): en `RzxFrame`, un botón más con el patrón de los que hay (`Widgets.iconButton` + `addActionListener`, :90-143), "Asociar colores…", que abre `Widgets.openFile(...)` con filtro `.gfx`/`.sna`/`.z80`/`.szx` y llama `session.besideOf(elegido)` dentro de `speccy.loop.later` (o en el hilo que reproduce, como hace Stop con `rewind()`; mirar cómo lo llama hoy). El botón va siempre: no hace falta saber si se encontraron colores. Avisar en el texto de ayuda que la reproducción vuelve al comienzo.
7. `Spec256Peripheral`: un `.gfb`/`.gfa` de 0 bytes se saltea sin avisar (hoy cae en "ROM colours that are not this ROM's"). Prueba en `TheSessionOfAGameTest`.

Criterio: pruebas de A y B verdes; `libs/rzx` (21 pruebas) y `devices/all` sin cambios en las demás; a mano, abrir `jsw-full.rzx` con un `.gfx` al lado y ver que cambia de procesador.

### F3 — Spec256 en 128K: planos por banco

Archivos: `devices/spec256/.../Planes.java`, `Spec256Peripheral.java`, quizá `LockstepZ80.java`/`Spec256Core.java`. Pruebas: `PlanesTest`, `TheSessionOfAGameTest` (ya arma un SNA de 128K, :59 y :109), `TheScreenOfAGameTest`, y una de punta a punta en `devices/all`.

**F3.0 — Medir antes de tocar (sin código de producción).** Con sondas en el scratchpad:
- Cuántas direcciones de cada banco tienen, en el snapshot de la grabación, un byte distinto del que suponen los planos (planos todos iguales ≠ byte de la máquina), por banco. Los bancos 1, 3, 5 y 7 difieren del SNA: decir cuánto y dónde.
- En qué cuadro de `threeweeks.rzx` ya se ve el juego (para las capturas).
Con eso se confirma o se ajusta el paso 6.

**Diseño de `Planes`** (un solo camino; 48K es 128K con 7FFD=0):
- Cada plano pasa de 64K por dirección a ROM (16K) + 8 bancos de 16K, y una tabla de 4 entradas "dónde empieza cada cuarto de la memoria" (ROM, banco 5, banco 2, banco paginado). `read/write/peek` del plano usan `tabla[address >> 14] + (address & 0x3FFF)`.
- La tabla se pone al día cuando cambia la página. Como no hay aviso de paginación y solo el procesador de la máquina (que corre último) puede cambiarla, alcanza con que `LockstepZ80.execute()` le diga a `Planes` el banco de C000 antes de correr a los seguidores, comparando un entero por instrucción. De dónde sale el banco: `speccy.machine.current.paging().page(3)` o `speccy.memory.reading(0xC000).memory()` → `Ram.pageNum`; ver cuál existe en todas las máquinas (48K incluido) y usar una sola. Medir con `SpeedProbe` que los nueve procesadores no pierdan más de ~5 % (hoy 4,31 ms por cuadro sin imagen en Cybernoid).
- La paginación especial de +2A/+3 (1FFD, RAM en 0000) queda fuera: decirlo y, si es barato, no entrar en Spec256 con esa página puesta.
- `colourOf`/`noColoursOfItsOwn` para la pantalla piden "banco mostrado + desplazamiento": `paint()` y `noColoursAnywhereIn` dejan de usar `Planes.RAM + at` y usan `banks.shown().pageNum`.

**Carga** (`Planes.take` + `Spec256Peripheral.beside`):
- `.gfx` = bancos 5, 2 y N. N es el 7FFD del `.sna` de 128K que tenga el nombre de los colores (byte 27+49152+2 de un archivo de 131103 bytes), si existe; si no, el banco paginado en la máquina en ese momento (lo que vale para SNA+gfx y para un SZX). Para la grabación esto importa: su máquina tiene el banco 6 paginado y el tercio del `.gfx` es del banco 0.
- `.GF0`–`.GF7` (y lo mismo traído dentro de un snapshot, por `besideOf`): cada uno es su banco y **gana sobre el `.gfx`** (lo que hace zxpoly). Tamaño exigido 131072; otro tamaño se avisa y se ignora.
- Un banco sin archivo: 8 planos iguales a la RAM de la máquina (hoy en 48K no hace falta porque el `.gfx` cubre todo).
- `.gfa`/`.gfb` en 128K: ROM 0 y ROM 1. Hoy hay un solo juego de planos de ROM; si Three Weeks no los trae (su `.GFB` está vacío), queda como está y se anota.

**Guardado** (`files()`): en 48K igual que hoy (solo `gfx`: no cambia el formato ni las pruebas). En 128K, `gfx` (5, 2 y el paginado ahora) más `gf0`…`gf7` de los otros bancos, de modo que cargar lo guardado dé los mismos planos. Verificar que `SzxMapping` (`tools/mappings`) lleva claves cualesquiera; prueba de ida y vuelta.

Pasos (cada uno: prueba roja → cambio):
1. `PlanesTest`: un plano escribe en C000 con el banco 0 y con el 6 y lee cosas distintas; con el banco de 48K todo da como hoy (las pruebas actuales no cambian).
2. `PlanesTest`: `take` de `.gfx` con N dado; `.GFn` gana; banco sin archivo sale de la RAM; `files()` de 128K vuelve a cargar igual.
3. `NineInStepTest`: un `OUT` a 7FFD del procesador de la máquina cambia el banco que ven los seguidores en la instrucción siguiente.
4. `TheScreenOfAGameTest`: con la pantalla del banco 7 mostrada, se pinta con los colores del banco 7.
5. `TheSessionOfAGameTest` (128K): SNA con 7FFD≠0 + `.gfx` + un `.GFn`; N leído del `.sna` de al lado cuando la URL no es el SNA.
6. **Desfase entre el snapshot de los colores y el de la grabación** (solo si F3.0 lo muestra): al cargar, donde los 8 planos de una dirección son iguales entre sí (no es dibujo) y distintos del byte de la máquina, se ponen iguales al de la máquina. Es la misma regla de "banco sin archivo", aplicada por dirección. Cuidado: los `.GFn` tienen zonas en cero donde la RAM tiene datos (GF0 C440–D01F, GF1 D800–DAFF, GF3 FF18–FFFE); no se sabe si es a propósito. Medir en capturas con y sin el paso, y decidir con Fernando (pregunta 2).
7. De punta a punta en `devices/all`: `threeweeks.rzx` copiada a un `@TempDir` como `ThreeWeeks128k.rzx` junto a los archivos de colores (o `besideOf(...)` hacia la carpeta original), sin `quiet()` y con `speccy.picture.active = true`; reproducir hasta el cuadro elegido en F3.0 y afirmar: procesador `Spec256`, la reproducción llega al mismo cuadro que sin colores, y en `speccy.picture.pixels` hay colores que no son de los 16 de Sinclair (umbral medido, no inventado) y `cellsWithNoColours()` bajo. La prueba se saltea si no están los archivos (`assumeTrue`), como las del banco de grabaciones.
8. Capturas: volcar `speccy.picture.pixels` a PNG (como `TheScreenOfAGameTest`; `Grab` no sirve, pinta 16 colores desde la memoria) en 3 o 4 cuadros, en `wiki/` o donde diga Fernando, y mirarlas: Wally y el fondo coloreados, sin basura en la pantalla del banco 7.

Criterio: todo `devices/spec256` verde, juegos de 48K pintan igual que antes (comparar una captura de Cybernoid antes y después, byte a byte), `SpeedProbe` dentro del margen, y la aceptación del paso 7 con sus capturas.

### Cierre
- `rzx-spec256-status.md` al día, un `rzx-spec256-phase-N-complete.md` por fase como en los otros planes.
- Anotar que `C/doc/plan-spec256.md:122-125` ("Sólo 48K") quedó viejo; se corrige cuando se toque C.

## 4. Dependencias

F1 → F3 (sin F1 los planos de la pila se ensucian en cada cuadro bajo RZX). F2 es independiente de F1 y de F3 y se prueba con un juego de 48K. La aceptación final necesita las tres.

## 5. Riesgos

- **El snapshot de la grabación no es el del SNA de los colores** (bancos 1, 3, 5 y 7 distintos; otra página puesta). Es el riesgo mayor: los seguidores leen datos de sus planos, no de la máquina. Se mide en F3.0 y se trata en el paso 6.
- **`.GF0` contra el tercio del `.gfx`**: con "gana `.GFn`" la zona C440–D01F del banco 0 arranca en cero. Para una grabación que empieza en otro momento parece lo más limpio, pero no está probado.
- **Costo por acceso** de resolver el banco en 8 planos: por eso la tabla puesta al día una vez por instrucción y `SpeedProbe` como puerta.
- **Reinicio del reproductor** al cambiar de procesador después del cuadro 0 (F2, paso 5).
- **Los jar de `~/.m2` pueden no ser el fuente de C** (jar del 23/11, HEAD de C del 24/11): mirar firmas con `javap`, no con el fuente.
- **Reglas del `.CFG`** de Three Weeks (`UpColorsMixed`, `UpMixChgBright=50`, `DownMixPaper`, `BkOverFF`): si `Rules` no entiende alguna, el color sale distinto de EmuZWin; se ve en las capturas y se anota, no entra en este plan salvo que impida la aceptación.

## 6. Qué NO entra

- Cambios en C (núcleo) ni `mvn install`.
- +2A/+3 con paginación especial; Pentagon/Scorpion con más de 128K.
- Pintar o editar colores; arreglar el `.gfx` del juego.
- Que `Grab` y otros que saltean `session.playFrame()` apliquen lo diferido.

## 7. Preguntas para Fernando

1. **Nombre distinto.** `threeweeks.rzx` no se llama como `ThreeWeeks128k.*`. El plan lo resuelve con "Asociar colores…" (y la prueba copia la grabación con el otro nombre). ¿Alcanza, o querés además que busque en la carpeta de la grabación un único juego de colores aunque el nombre no coincida?
2. **`.GFn` contra `.gfx`** cuando difieren, y el paso 6 (igualar a la máquina lo que no es dibujo): el plan toma "gana `.GFn`" como zxpoly y decide el paso 6 con capturas. ¿De acuerdo?
3. **Dónde va el botón**: en `RzxFrame` (propuesto, no depende de Spec256) o en `Spec256Frame`.
4. ¿Las capturas de aceptación quedan en el repo (`wiki/`) o solo en el informe?

**Respuestas de Fernando (2026-12-20):** (1) alcanza con el botón "Asociar colores…"; (2) gana `.GFn` sobre `.gfx`, y el paso 6 se decide con capturas; (3) el botón va en `RzxFrame`; (4) las capturas solo en el informe, no en el repo.

## 8. Notas de F3 (2026-12-20)

- **F3.0** (snapshot de la grabación, 7FFD=0x16, contra los planos con las reglas nuevas): direcciones "planos iguales ≠ byte de la máquina" por banco: 0 (GF0) 3045 en todo el banco; 1 (GF1) 0; 2 (gfx) 0; 3 (GF3) 0; 4 (GF4) 0; 5 (gfx) 5832 en 0000–2CAD (pantalla y algo más); 6 (GF6) 18 en 11FE–211F; 7 (GF7) 5663 en 0017–3D72 (segunda pantalla). Contra el SNA la grabación difiere en los bancos 1 (889), 3 (186), 5 (6190) y 7 (5467). El juego se ve desde ~cuadro 2000 (título 500, menú 1500).
- **Paso 6 (igualar a la máquina lo que no es dibujo): no hizo falta.** La diferencia está casi toda en las dos pantallas, que el juego redibuja; las capturas de los cuadros 2000/2250/2500/3000 salen coloreadas y sin basura (62–71 colores que no son de Sinclair, 55 celdas sin colores: las letras del panel), y la RAM de los 8 bancos es igual con y sin colores en cada uno.
- **48K igual que antes:** Cybernoid, 600 cuadros, el `gfx` de los planos idéntico a HEAD en 150/300/450/600 (la imagen también, aunque no cambiaba entre cuadros en ninguno de los dos).
- **SpeedProbe** (Cybernoid, mejor de 5×300, ms/cuadro, nuevo / HEAD): nueve sin imagen 3,29 y 3,87 / 3,47 y 3,90; nueve con 256 colores 3,75 y 3,82 / 4,28 y 3,75. Dentro del margen (ruido mayor que la diferencia).
- **Guardado 128K:** `gfx` (5, 2 y el de arriba según la máquina) más `gfN` de todos los bancos salvo 5 y 2, el de arriba incluido: como `gfN` gana, vuelve a su banco aunque el `.sna` de al lado diga otra cosa.
- **Pendiente / fuera:** un solo juego de planos de ROM para las dos ROM del 128K (`.gfa`/`.gfb`); la paginación especial de +2A/+3 (1FFD, todo RAM) no entra: con ella puesta los colores no se toman y se avisa. `RzxSession.loadTheStart` relee los archivos de colores en cada rebobinado (sin caché).

- Paginado especial del +3 que el juego activa después de cargar: no se detecta; los nueve siguen con las ranuras 1 y 2 fijas en los bancos 5 y 2. Fuera de alcance.
- `banksBeside` llama a `followThePaging()` sin avisar a `Permutations`; inofensivo si `cpu()` se rehace en cada `processors.use` (sin verificar en el jar del núcleo).
