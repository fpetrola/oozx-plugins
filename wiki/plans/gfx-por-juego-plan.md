# Plan: los colores de Spec256 por identidad del juego, y el `.ezx` en la ventana

Fecha: 2026-12-21. Rama `mapas-analisis`, worktree `~/detodo/spectrum/versions/oozx-plugins-analisis` (P). Núcleo: `~/detodo/spectrum/versions/oozx` (C, rama `main`, repo aparte).
Estado: `gfx-por-juego-status.md`.

## 0. De qué se trata

Tres pedidos, uno apoyado en el otro:

1. **Colores por identidad.** El escaneo de disco ya identifica cada archivo por su contenido. Cuando encuentra una copia de un juego que tiene colores de Spec256 (un `.gfx` del mismo nombre al lado, con sus `.gf0`–`.gf7`/`.cfg`/`.bNN`, o colores llevados dentro del snapshot, como un `.ezx`), eso se anota en la biblioteca. Después, al cargar **el mismo juego desde cualquier lado** (otro `.z80`, una cinta, una grabación), Spec256 usa esos colores solo.
2. **EZX.** (a) Que la biblioteca identifique el juego que hay dentro de un `.ezx`. (b) Que en la ventana de Spec256 se pueda elegir un `.ezx` como archivo de colores; hoy no funciona.
3. **Guarda de RZX (fase opcional).** Spec256 sabe que hay una grabación solo porque la URL termina en `.rzx`; se le escapan `RzxSession.besideOf(url)` y `RzxSession.follow(recorder)`.

Precedencia final de dónde salen los colores (de mayor a menor):

1. el archivo **elegido** en la ventana;
2. lo que el snapshot cargado **lleva adentro** (`SnapshotFormat.carriedBy`);
3. el archivo del **mismo nombre** al lado;
4. **otra copia del mismo juego** que la biblioteca conoce con colores (nuevo).

Los pasos 2 y 3 ya son una sola función (`Spec256Peripheral.besideOf`, por terminación); el 4 se agrega detrás y solo cuando 1–3 no dieron un `gfx`.

## 1. Qué se sabe (investigado el 2026-12-21, solo leyendo)

### Por qué hoy no se puede elegir un `.ezx` en la ventana
- `Spec256Frame.choose()` (l.166-178) filtra `*.gfx`: el `.ezx` ni se ve salvo con "All files".
- `Spec256Peripheral.colouredBy(File)` (l.243) → `coloursIn` (l.266-279) lee los bytes crudos y exige `file.length == Planes.LENGTH` (393216). Un `.ezx` pesa 67–152 KB: avisa "is not a game's colours" y no cambia nada. `stillTheChosenOnes()` (l.259) repite la misma comprobación en cada carga.
- Nadie llama `SnapshotFormat.carriedBy` sobre el archivo elegido. `EzxFormat.carried` (`devices/snapshots/.../EzxFormat.java` l.114) ya arma un `"gfx"` de 393216 bytes exactos (afirmado en `AnEzxFromEmuZWinIsReadTest` l.55), más `"cfg"`, `"gfb"`, `"gfa"`, `"b00"`…
- Aun pasando la comprobación, lo elegido solo reemplaza el `gfx`: `cfg`, ROM, fondos y bancos siguen saliendo del nombre del juego cargado (`take`, l.166-169; así lo dice el Javadoc l.237-241).
- Un `.ezx` cargado **como juego** ya funciona (`TheSessionOfAGameTest` l.120 y l.140).

### Identidad y biblioteca (`tools/catalogue`, `tools/games`)
- `GameLibrary` (217 líneas): `byPath` es el único índice (**no hay índice por id de juego**); `record Copy(path, size, modified, game, score, stamp)` l.77; `identify(Path, certainty)` l.123 (acierto de caché por tamaño + fecha + `stamp`); `scan` l.99/105; `askAgain` l.187; `FORMAT = 3` l.47, `stamp() = catalogue.stamp()*31 + FORMAT`. `save`/`load` con Jackson sobre el record; `Copy` **no** tiene `@JsonIgnoreProperties`.
- Al subir `FORMAT` no se descarta nada: `LocalGames.library()` llama `askAgain`, que vuelve a tomar la huella de **todas** las copias (6332 en esta máquina), en el hilo que pregunte primero. Costo sin medir.
- `LocalGames` (99 líneas): `CERTAINTY = 0.2`; `whoIs(Path)` l.89 identifica y **guarda `library.json` entero en cada llamada** (1,26 MB), acierte la caché o no; no está sincronizado y `byPath` es un `LinkedHashMap` mientras el escaneo corre en un `SwingWorker`.
- `loadable` = `DownloadAndUnzip.loadable(name)` menos `.rzx`. `DownloadAndUnzip.aSnapshot` pregunta a los `SnapshotFormat` puestos: **el `.ezx` ya es cargable** con `device-snapshots` instalado, y `SnapshotPayload` usa `EzxFormat.ram/ramInSight` (heredados de `DeclaredFormat`, desempaquetan NRV2E). En teoría el `.ezx` ya se identifica; **no hay ninguna prueba ni ningún `.ezx` en `library.json`** (extensiones hoy: tap 3336, z80 1355, tzx 1265, sna 190, szx 177).
- `GamesFrame.asResult` l.652-666 calcula `inColour` en vivo con `BesideTheGame.anythingBeside(copy.path())` y dice por qué no lo guarda: "depende de qué plugins están puestos, y eso cambia". Lo que se guarde tiene que ser un dato crudo (terminaciones encontradas), no el veredicto de un plugin.
- `TheGamesKnown.gameIn(file)` (rol `WhatGameThisIs`, `tools/games`): resuelve `.zip` y `.rzx` (`gameRecorded`, l.72: escribe el snapshot de la grabación a un temporal y lo identifica; deja una `Copy` con ruta temporal en la biblioteca hasta el próximo `forgetMissing`).
- Dependencias: `devices/spec256` depende de `device-snapshots` y `devices-kit`; **no** de `tool-catalogue` (y así tiene que quedar). `tool-games` es el único que depende de `tool-catalogue`. `devices/all` los tiene a todos: ahí van las pruebas de punta a punta.

### Roles
- Un rol es una interfaz `@RoleInterface` en C (`machine/core`, paquete `com.fpetrola.oozx.plugins`, o `machine/devices/kit`), con ayudantes estáticos que recorren `dev.plugdesk.app.Plugins.found(...)`. Quien lo implementa no registra nada a mano (lo genera el procesador de crystal-plugins). Ejemplo completo: `BesideTheGame` (C) ← `Spec256Colours` (P, `@Answers("gfx")`) ← `GamesFrame`.
- `C/machine/core/src/test/.../AWayInSaysSoTest.java` l.44 lista los roles; `C/doc/wiki/Plugins.md` l.66-71 tiene la tabla "About games".

### RZX
- `RzxSession.loadTheStart()` (`libs/rzx`, l.227-232): carga el snapshot **temporal** con `Snapshots.load` (→ `beside(temporal)`) y después, si hay, `beside(besideOf)`. `follow(recorder)` no tiene URL. `release()` l.309 es Take Over.
- `Spec256Peripheral.aRecording(url)` (l.282) solo mira `.rzx`; se usa en `colouredBy(File)` l.251. `activate` (l.547) y `machineWasReset` (l.541) borran `loaded` durante una carga que cambia de modelo.
- `FilesOfItsOwn` (C, `machine/core/.../peripherals/FilesOfItsOwn.java`): `beside(String url)` y `default files()`. Único implementador: `Spec256Peripheral`.

### EZX de 128K: dos huecos sin verificar
- `EzxFormat.carried` toma el banco de arriba de `whole[LOCK + 38] & 7`; `Port7ffd.read` (l.178) lo toma de `u8(37)`. Parece un corrimiento de uno.
- Los `GFXM` de bancos que no son 5, 2 y el de arriba se descartan: no salen como `"gf0"`…`"gf7"`.
- Único `.ezx` del repo: `devices/snapshots/src/test/resources/ezx/exolon.ezx` (48K). Fuera del repo: 11 en `/home/fernando/detodo/spectrum/Spec256-Games/<juego>/` y `/home/fernando/detodo/spectrum/EmuZWin26/Autosave.ezx` (820104 bytes, quizá 128K).

### Construcción
- P compila contra `com.github.fpetrola.oozx:*:0.1.7` de `~/.m2`. Un cambio en C se ve en P recién después de instalar C. **Este plan sí toca C** (a diferencia de `rzx-spec256-plan.md`), solo en F4.
- La aplicación que corre trae su propio núcleo: un plugin que llame a un método nuevo contra una aplicación vieja da `NoSuchMethodError`.

## 2. Reglas para todas las fases

- **TDD:** primero la prueba que falla, después el cambio mínimo. Cada fase termina con las pruebas del módulo en verde y el neto de líneas dicho.
- **Memoria:** toda JVM pesada o `mvn` va con `flock /tmp/claude-1000/jvm-pesado.lock nice -n 19 ...`, `MAVEN_OPTS=-Xmx512m`, una sola a la vez y con ≥ 2 GB libres. Nunca `jvm-pesado.lock.1`. Las mediciones, cortas.
- Módulos de a uno: `mvn -o -q -pl devices/spec256 test -Dtest=...`; para `devices/all`, `-pl devices/all -am -Dtest=... -Dsurefire.failIfNoSpecifiedTests=false`.
- **Núcleo (solo F4):** en C, pruebas del módulo tocado (`mvn -o -q -pl machine/core test`), después `mvn -o -q -DskipTests -pl machine/core install` (solo ese módulo), y commit en el repo C aparte. Ninguna otra fase instala nada.
- **Reusar lo que hay.** `besideOf` sigue siendo la única función que resuelve "de dónde sale cada terminación"; la biblioteca sigue sin saber de formatos (todo le llega por `GameLibrary.Emulator`); Spec256 sigue sin saber de formatos ni de catálogo. Nada de un segundo camino en paralelo.
- **Arreglar antes de reemplazar.** Si una idea falla se agotan sus variantes y se informa; cambiar de idea lo decide Fernando.
- Nombres como los del código (frases en inglés: `colouredBy`, `whoIs`, `TheGamesKnown`); avisos a la persona con `TellsThePerson.that(...)`; cambios desde Swing con `on.loop.later(...)`.
- Un commit por fase, con rutas explícitas, después de la revisión.

## 3. Fases

### F0 — Medir antes de tocar (sin código de producción)

Sondas en el scratchpad, corridas cortas. Responden lo que el diseño da por supuesto:

1. **¿El `.ezx` se identifica?** Con `GameLibrary` + `GameFingerprint.Index.shipped()` + `SnapshotPayload`: puntaje de `exolon.ezx` y de 3 o 4 de `Spec256-Games` contra el catálogo, y si dan el **mismo id** que el `.sna`/`.z80` del mismo juego. Umbral: `CERTAINTY` 0,2.
2. **Ajuste de los colores a otra copia.** Para 3 o 4 juegos con `.sna` + `.gfx` en `Spec256-Games` y otra copia del mismo juego en la biblioteca (otro `.z80`, una cinta ya cargada no hace falta): fracción de direcciones del `gfx` cuyos 8 planos son iguales entre sí y **distintos** del byte de RAM de la otra copia. Sirve para fijar el umbral de F6 (ver "regla de varias copias"). Medir también un par **que no corresponde** (otro juego, u otra versión 48K/128K del mismo id) para ver que el número los separa.
3. **Costos:** (a) volver a identificar toda la biblioteca (lo que cuesta subir `FORMAT`): medir sobre una muestra de 300 copias y extrapolar a 6332; (b) `LocalGames.whoIs` con acierto de caché, con y sin el `save`; (c) `SnapshotFormat.carriedBy` por archivo.
4. **EZX de 128K:** ver si `Autosave.ezx` u otro es de 128K; si lo es, decir qué banco de arriba dan `LOCK+37` y `LOCK+38` y cuál coincide con la máquina cargada, y qué `GFXM` trae.
5. Cómo se arma en una prueba un rol de mentira: si una clase en `src/test` que implementa un `@RoleInterface` aparece en `Plugins.found` con `-Doozx.plugins=off`, y si `Configuration.home()` se puede redirigir a un `@TempDir`.

Salida: una tabla corta en la sección 8 de este archivo. Si (1) da que el `.ezx` no alcanza el umbral, o (2) no separa lo que corresponde de lo que no, se para y se pregunta antes de F2/F6.

### F1 — Elegir un `.ezx` en la ventana (solo P, `devices/spec256`)

Archivos: `Spec256Peripheral.java`, `Spec256Frame.java`. Pruebas: `TheChosenColoursTest`.

Diseño: lo elegido deja de ser "los bytes de un gfx" y pasa a ser **otra fuente por terminación**, la misma función que ya existe: `besideOf(chosen.getPath())` da lo llevado adentro si es un snapshot (`.ezx`, `.szx`) o los archivos del mismo nombre si es un `.gfx`. `take` consulta primero la fuente elegida y, para lo que no tenga, la del juego cargado.

Pasos (prueba roja → cambio):
1. `aChosenEzxColoursTheGameWithWhatItCarries`: un `.sna` sin nada al lado, se elige `exolon.ezx` → procesador `Spec256`, `files().get("gfx")` igual a `EzxFormat.carried(...).get("gfx")`. Hoy falla por el tamaño.
2. `aChosenSnapshotThatCarriesNoColoursIsToldAndThePreviousColoursStay`: elegir un `.sna` cualquiera avisa y no cambia nada. La comprobación de `Planes.LENGTH` se aplica a la parte `"gfx"` resuelta, no al archivo.
3. `whatTheChosenFileBringsComesAlong`: el `cfg`, `gfb`/`gfa` y `bNN` del `.ezx` elegido se usan (según la respuesta a la pregunta 1; si Fernando prefiere "solo el gfx", esta prueba afirma lo contrario y el cambio es más chico). Nunca `regs` ni `name` de lo elegido: los registros son del momento de **ese** snapshot, no del juego cargado (hoy `again` ya pasa `null`).
4. `stillTheChosenOnes()` pasa por la misma resolución (un `.ezx` elegido sigue valiendo en la carga siguiente; si desapareció, avisa y decide el nombre, como hoy).
5. `Spec256Frame.choose()`: el filtro pasa a "colores o un snapshot que los lleve" (`gfx`, `ezx`, `szx`). Texto de ayuda al día. Lo mismo en el filtro de "Associate Colours" de `RzxFrame` l.446 (agregar `ezx`; `RzxSession.besideOf(ezx)` ya funciona por `carriedBy`).
6. Las 13 pruebas actuales de `TheChosenColoursTest` siguen verdes sin tocarlas (salvo la que fije "solo el gfx", si la hay, según la pregunta 1).

Criterio: elegir `exolon.ezx` sobre un Exolon en `.sna`/`.z80` lo colorea; todo `devices/spec256` verde.

### F2 — La biblioteca identifica el juego de un `.ezx` (solo P)

Archivos: probablemente ninguno de producción; pruebas en `devices/all` (`TheLibraryOfWhatIsOnThisMachineTest`, que tiene los formatos en el classpath). `EzxFormat` solo si F0.4 confirmó los huecos.

1. `aGameInsideAnEzxIsNamedByTheCatalogue`: `exolon.ezx` copiado a un `@TempDir`, `loadable` real (`DownloadAndUnzip.loadable`, no la expresión regular de la prueba, que no tiene `ezx`) → `Copy.identified()` y título Exolon. Si F0.1 dio verde, esta prueba nace verde: queda como red, y se dice.
2. `anEzxAndASnapshotOfTheSameGameAreTheSameGame`: el `.ezx` y un `.sna`/`.z80` de Exolon dan el mismo id (hace falta un snapshot de Exolon como recurso; si no hay uno chico que se pueda agregar, `assumeTrue` sobre `Spec256-Games`).
3. Solo si F0.4 lo confirmó, con un `.ezx` de 128K como recurso (pregunta 6): en `AnEzxFromEmuZWinIsReadTest`, el banco de arriba de `carried` coincide con el de la máquina leída, y los `GFXM` de los demás bancos salen como `"gf0"`…`"gf7"` (lo que `banksBeside` ya consume). Arreglo en `EzxFormat.carried`.

Criterio: `.ezx` identificado con el mismo id que las otras copias; sin cambios en las demás pruebas.

### F3 — La biblioteca anota qué hay al lado de cada copia (solo P, `tools/catalogue`)

Archivos: `GameLibrary.java`, `LocalGames.java`. Pruebas: `TheLibraryOfWhatIsOnThisMachineTest` (`devices/all`).

Diseño:
- `Copy` gana un componente `List<String> beside`: las **terminaciones crudas** encontradas para esa copia, en minúsculas: las de los archivos del mismo nombre (`BesideTheGame.kindsBeside(file)`, que ya existe en C) más las claves de `SnapshotFormat.carriedBy(file)`. Dato crudo, no veredicto: no depende de qué plugin de colores esté puesto (la objeción de `GamesFrame` l.663). `null` = "todavía no se miró".
- Llega por un método nuevo de `GameLibrary.Emulator` con valor por defecto vacío (`beside(Path)`), cableado en `LocalGames`: `GameLibrary` sigue sin saber de formatos.
- **Cuándo se refresca:** lo llevado adentro depende del contenido (lo cubre tamaño + fecha); los archivos de al lado pueden aparecer o irse sin que cambie el juego, así que en cada `scan` se vuelve a mirar el listado de la carpeta (barato, un listado por carpeta) aunque la huella acierte la caché. `identify` de un archivo suelto (lo que hace `whoIs` al cargar) no relista.
- `copiesOf(String id)`: las copias identificadas de un juego. Índice en memoria por id, armado en `load` y mantenido en `identify`/`forget`; no un filtro lineal con orden en cada pregunta.
- `@JsonIgnoreProperties(ignoreUnknown = true)` en `Copy`: una versión vieja que lea un archivo nuevo hoy falla, queda con la biblioteca vacía y la pisa al guardar.
- **Migración** (pregunta 3). Dos caminos; se elige con el número de F0.3a:
  - (a) subir `FORMAT` a 4, como dice su comentario ("bumped whenever a copy starts recording something new"): simple, pero vuelve a tomar la huella de las 6332 copias en el primer `library()` del hilo que pregunte.
  - (b) no subir `FORMAT` (ninguna copia "se contestaría distinto") y que `askAgain` trate `beside == null` como "mirar al lado, sin volver a tomar la huella". **Recomendado** si (a) pasa de unos segundos.
- **Costo de la primera carga** (lo va a pagar el hilo del emulador en F6): `whoIs` deja de guardar `library.json` cuando la copia devuelta es la misma instancia (acierto de caché); guarda solo si algo cambió. Y `identify`/`scan`/`save`/`copiesOf` se sincronizan sobre la biblioteca: hoy el escaneo en segundo plano y `whoIs` tocan el mismo `LinkedHashMap` sin candado, y F6 agrega otro hilo.
- `TheGamesKnown.gameRecorded`: después de identificar el temporal, `library.forget(temp)`; hoy deja una copia con ruta muerta por cada grabación mirada.

Pasos (prueba roja → cambio):
1. `whatIsBesideACopyIsWrittenDown`: juego + `.gfx` + `.cfg` del mismo nombre → `copy.beside()` contiene `gfx` y `cfg`; sobrevive a `save`/`load`.
2. `whatASnapshotCarriesIsWrittenDownToo`: `exolon.ezx` → contiene `gfx`.
3. `coloursThatArriveLaterAreSeenByTheNextScan` y `coloursThatAreGoneAreForgottenByTheNextScan`: sin tocar el juego.
4. `allTheCopiesOfAGameAreFoundByTheGame`: dos copias del mismo juego con nombres distintos → `copiesOf(id)` da las dos; una borrada y `forgetMissing` → una.
5. `aLibraryFromBeforeIsLookedBesideWithoutBeingIdentifiedAgain` (camino b) o la existente `aLibraryWrittenAgainstAnOlderCatalogueIsAskedAgain` adaptada (camino a).
6. `aFileThatIsKnownIsNotWrittenDownAgain`: `whoIs` con acierto de caché no reescribe el archivo (fecha de `library.json` sin cambio). Necesita `LocalGames` sobre un `@TempDir` (F0.5); si no se puede redirigir, la regla "guardar solo si cambió" se prueba en `GameLibrary` (un `identify` que dice si cambió algo).
7. `aLibraryWrittenByANewerVersionIsStillRead` (propiedad desconocida en el JSON).

Criterio: pruebas verdes; `library.json` de esta máquina se lee, se completa y no pierde copias (probar sobre una **copia** del archivo, nunca sobre `~/.oozx/library.json`).

### F4 — Núcleo: el rol y el aviso de reproducción (C, una sola instalación)

Único lugar donde se toca C. Los dos agregados son métodos/interfaces nuevos, compatibles hacia atrás; van juntos para instalar una sola vez. Si la F7 no se hace (pregunta 5), la parte B se saca.

A. **Rol nuevo** en `C/machine/core/src/main/java/com/fpetrola/oozx/plugins/`, de la familia de `BesideTheGame` (nombre propuesto `TheSameGameElsewhere`; `ColoursOfTheGame` sería más corto pero ata el núcleo a Spec256):

```java
@RoleInterface
public interface TheSameGameElsewhere {
  /** Other files on this machine that are the same game as this one and have that kind beside them or inside. */
  List<String> with(String game, String kind);
  static List<String> having(String game, String kind) { /* Plugins.found(...), junta y sin repetir */ }
}
```
- Pregunta por **ruta de archivo** (Spec256 no sabe de ids) y **terminación** (`"gfx"`); responde **rutas**. Los bytes los lee quien pregunta, con su `besideOf(ruta)`: así vienen también `cfg`, bancos, ROM y fondos de esa copia, y la biblioteca no guarda colores.
- **Cambio (Fernando, F4):** sin `having` estático (cerco `no-static-method`); quien pregunta recorre `Plugins.found(TheSameGameElsewhere.class)` y junta sin repetir.
- Sin implementador instalado, `Plugins.found` da lista vacía: Spec256 sin `tool-games` se porta como hoy.
- Pruebas: agregar el rol al arreglo de `AWayInSaysSoTest` l.44; una prueba chica de `having` sin nadie puesto (lista vacía). Fila nueva en `C/doc/wiki/Plugins.md` ("About games").

B. **`FilesOfItsOwn`**: `default void bySomeoneReplayingIt(boolean replaying) {}` con su Javadoc (quién lo llama y cuándo). Sin prueba propia en C (no hay implementador en C); se prueba en F7.

Pasos: pruebas de `machine/core` en C → instalar `machine/core` → en P, `mvn -o -q -pl devices/spec256 compile` para ver que toma el jar nuevo → commit en C. Anotar en el cierre que `C/doc/plan-spec256.md` sigue viejo.

Criterio: C verde en `machine/core`; P compila contra el jar instalado; la aplicación se reconstruye antes de la prueba manual final.

### F5 — La biblioteca responde el rol (solo P, `tools/games`)

Archivos: clase nueva junto a `TheGamesKnown` (p. ej. `TheSameGameOnThisMachine implements TheSameGameElsewhere`); la lógica de "qué copias" en `GameLibrary` (F3). Pruebas en `devices/all`.

Regla de la respuesta (**solo coincidencias seguras**):
- El archivo preguntado tiene que estar identificado con puntaje ≥ `CERTAINTY`; lo mismo cada copia candidata. Un archivo sin identidad no recibe colores por esta vía (solo por nombre, como hoy).
- Candidatas: `copiesOf(id)` con la terminación en `beside`, cuyo archivo **existe ahora**, menos el propio archivo preguntado.
- Reusa `TheGamesKnown.gameIn` para saber quién es (ya resuelve `.zip` y `.rzx`).
- Orden: mayor puntaje primero, después la más nueva, después la ruta (determinista). Como mucho 5. El orden es solo una sugerencia: quien decide cuál sirve es Spec256 (F6), mirando los colores contra la memoria.

Pasos (prueba roja → cambio):
1. `theColoursOfAnotherCopyOfTheGameAreFound`: biblioteca sobre un `@TempDir` con `juego.sna` + `juego.gfx` y, en otra carpeta, el mismo juego como `otro.z80` → `with(otro.z80, "gfx")` da la ruta de `juego.sna`.
2. `aGameNobodyKnowsGetsNoColoursFromElsewhere` (sin identificar → vacío) y `anotherGameIsNeverOffered`.
3. `aCopyThatIsGoneIsNotOffered`; `theFileItselfIsNotOffered`.
4. `anEzxOfTheGameIsOfferedForItsColours` (lo llevado adentro cuenta).
5. `aRecordingOfTheGameFindsThem` (`.rzx` → `gameRecorded`), si `rick1.rzx` o `jsw-full.rzx` tienen una copia identificable para armar el caso.

La clase recibe la biblioteca por constructor (por defecto `LocalGames.library()`), para probarla sin `~/.oozx`.

Criterio: pruebas verdes en `devices/all`; `tools/games` sin otros cambios.

### F6 — Spec256 usa los colores de otra copia y dice de dónde salieron (solo P, `devices/spec256`)

Archivos: `Spec256Peripheral.java`, `Spec256Frame.java`. Pruebas: `TheChosenColoursTest` o una clase nueva `TheColoursOfTheSameGameTest`; de punta a punta en `devices/all`.

Diseño:
- En `take`, si ni lo elegido ni `besideOf(url)` dieron `"gfx"`: `TheSameGameElsewhere.having(url, "gfx")`. Para cada ruta candidata, `besideOf(ruta)` es la fuente de todo el juego de archivos (`gfx`, `gfN`, `cfg`, `gfb`/`gfa`, `bNN`, y `sna` para el banco de arriba). **Nunca** `regs` ni `name` de la otra copia.
- **Regla cuando varias copias tienen colores distintos (y red contra una versión distinta del mismo juego):** los colores están atados a la memoria. Una dirección cuyos 8 planos son iguales entre sí "no es dibujo" y debería valer el byte de la máquina. Se calcula el **ajuste** = fracción de esas direcciones que coinciden con la RAM cargada; gana la candidata de mejor ajuste, y si ninguna pasa el umbral medido en F0.2 **no se colorea** (se avisa una vez, con la ruta descartada). Esto vale solo para la vía 4: lo elegido, lo llevado y lo del mismo nombre se toman como hoy, sin juzgar.
- **Costo de la primera carga:** la pregunta se hace solo si 1–3 fallaron; cuesta una identificación (caché después de F3; la aplicación ya identifica el archivo al abrirlo, `ZXSpectrumDesktopApp` l.1084) y leer hasta 5 `gfx` de 393 KB. Medir en F6 con un juego sin colores y con uno con 2 copias: el objetivo es que no se note al cargar (decir el número). Un juego sin colores en ningún lado no lee ningún `gfx`.
- **De dónde salieron:** `Spec256Peripheral` recuerda la fuente de la sesión (elegido / llevado en el snapshot / por nombre / otra copia + ruta) y la ventana la muestra. Textos propuestos para la etiqueta `from` de `Spec256Frame.refresh()`:
  - `colours from <archivo>` (elegido; ya existe)
  - `colours carried in <snapshot>`
  - `colours by the game's name` (ya existe)
  - `colours of the same game, from <ruta corta>` con la ruta completa en el tooltip
  - `no colours for this game`
  más el sufijo de pausa que ya hay. El selector de archivo abre en la carpeta de la fuente actual.
- "By name" sigue significando "olvidar lo elegido": vuelve a decidir la cadena 2 → 3 → 4.
- `hasColours(url)` (lo que contesta `Spec256Colours` a `BesideTheGame`) **no** cambia: `GamesFrame` ya junta las copias de un juego (`kept.inColour |= other.inColour`, l.766).

Pasos (prueba roja → cambio; el rol de mentira según F0.5: una clase de prueba que lo implemente o, si `Plugins.found` no la ve, una costura mínima en el periférico):
1. `aGameWithNothingBesideItTakesTheColoursOfAnotherCopy`.
2. Precedencia, una prueba por escalón: `aChosenFileWinsOverTheColoursOfAnotherCopy`, `whatTheSnapshotCarriesWinsOverAnotherCopy`, `theFileOfTheSameNameWinsOverAnotherCopy`.
3. `ofSeveralCopiesTheOneThatFitsTheMemoryIsTaken` y `coloursThatDoNotFitThisMemoryAreNotTaken` (un `gfx` armado con planos iguales ≠ RAM).
4. `theRestOfWhatThatCopyHasComesWithItsColours` (`cfg`, un `gfN`) y `theRegistersOfAnotherCopyAreNeverTaken`.
5. `theWindowSaysWhereTheColoursCameFrom` (`TheWindowOfAGameTest` o sobre el método que arma el texto): los cinco casos.
6. `goingBackToTheNameLetsAnotherCopyDecide` (después de "By name").
7. De punta a punta en `devices/all`, con todo real (biblioteca en `@TempDir`, `TheSameGameOnThisMachine`, `Spec256Peripheral`): escaneo de una carpeta con `exolon.ezx`; se carga un Exolon en `.sna`/`.z80` desde otra carpeta → procesador `Spec256` y la etiqueta nombra el `.ezx`.
8. A mano (Fernando): escanear `Spec256-Games`, cargar uno de esos juegos desde otra carpeta o desde una cinta, mirar la etiqueta.

Criterio: pruebas verdes; un juego sin colores en ningún lado carga igual de rápido que antes (número dicho); los juegos con colores al lado pintan igual que antes.

### F7 (opcional) — Spec256 sabe que alguien reproduce una grabación

Depende de F4-B. Archivos: `libs/rzx/.../RzxSession.java`, `Spec256Peripheral.java`. Pruebas: `TheChosenColoursTest`, `devices/all/ARecordingFindsItsColoursTest`.

1. `RzxSession.loadTheStart()`: primera línea, `bySomeoneReplayingIt(true)` al `FilesOfItsOwn` de la máquina (antes de `Snapshots.load`, así los dos `beside` ya lo ven). Cubre `open`, `follow`, `rewind` y `besideOf`, que pasan todos por ahí. `release()` (Take Over) dice `false`.
2. `Spec256Peripheral`: guarda la bandera y `colouredBy(File)` l.251 la usa en vez de `aRecording(loaded)`. La bandera **no** se borra en `activate` ni en `machineWasReset` (corren dentro de la carga cuando cambia el modelo). `aRecording` se va si queda sin uso.
3. Pruebas rojas: en `devices/all`, con `RzxSession.follow(recorder)` y con `besideOf("x.gfx")`, elegir colores a mitad de la reproducción avisa y espera al comienzo (hoy los aplica en el medio). `duringARecordingTheChoiceWaitsForWhereTheRecordingStarts` pasa a usar la llamada nueva. Después de `release()`, la elección se aplica en el momento.
4. La etiqueta de la ventana puede decirlo ("a recording is playing: applies where it starts").

Nota: con F5/F6 una grabación ya encuentra colores por identidad sin nada al lado (el `beside(temporal)` de `Snapshots.load` identifica el snapshot por contenido). Que la biblioteca **liste** los `.rzx` como copias no entra: `LocalGames` los excluye a propósito ("an RZX is somebody playing a game, not a copy of one").

Criterio: pruebas verdes en `libs/rzx`, `devices/spec256` y `devices/all`.

### Cierre
- `gfx-por-juego-status.md` al día; un `gfx-por-juego-phase-N-complete.md` por fase y `gfx-por-juego-complete.md` al final, como los otros planes.
- Reconstruir la aplicación con el núcleo nuevo antes de la prueba manual.

## 4. Dependencias y qué puede ir en paralelo

```
F0 ──► F1 ─────────────┐
   ├─► F2              ├─► F6 ──► (F7)
   ├─► F3 ──► F5 ──────┤
   └─► F4 ──► F5       │
        └──────────────┘
```

- **Tocan C:** solo F4 (y por lo tanto instala). F5, F6 y F7 necesitan el jar instalado por F4.
- **En paralelo** (archivos disjuntos): F1 (`devices/spec256`), F2 (`devices/snapshots` + pruebas), F3 (`tools/catalogue`) y F4 (C). Las corridas de `mvn` igual van de a una por el candado; lo paralelo es la escritura. F2 y F3 agregan pruebas a la misma clase de `devices/all`: si van a la vez, cada una en su propia clase de prueba.
- **En serie:** F1 → F6 → F7 (las tres tocan `Spec256Peripheral.take`/`colouredBy`); F3 + F4 → F5 → F6.
- F1 y F2 dan valor solas (pedido 2) y se pueden entregar antes que el resto.

## 5. Riesgos

- **Colores de otra versión del mismo juego** (48K contra 128K, otra edición, un crack): mismo id de ZXDB, otra memoria → pantalla con basura. Es el riesgo mayor de la vía 4; la red es el ajuste contra la memoria (F6), cuyo umbral depende de que F0.2 separe bien. Si no separa, la vía 4 queda como sugerencia en la ventana en vez de automática (pregunta 2).
- **Momento distinto del snapshot**: la otra copia se guardó en otro punto del juego. En el plan anterior (Three Weeks, F3.0) las diferencias cayeron en la pantalla y no molestaron, pero es un solo caso.
- **Migración de `library.json`**: subir `FORMAT` vuelve a tomar 6332 huellas en el primer hilo que pregunte; una versión vieja que lea el archivo nuevo lo vacía. Por eso el camino (b) y `ignoreUnknown`. Probar siempre sobre una copia.
- **Hilos**: `GameLibrary` sin candado hoy; F6 pregunta desde el hilo del emulador mientras un escaneo puede estar corriendo. F3 lo sincroniza; cuidar que un escaneo largo no congele una carga (el candado se toma por archivo, no por escaneo entero).
- **Núcleo y aplicación desparejos**: plugin nuevo contra aplicación con núcleo viejo → `NoSuchMethodError`/rol inexistente. Los jar de `~/.m2` (23/11) pueden no ser el fuente de C: mirar con `javap` antes de F4.
- **Dato guardado que envejece**: `.gfx` que aparece o se borra entre escaneos. Lo borrado se filtra al responder (existencia); lo nuevo se ve recién en el próximo escaneo.
- **Plugin de snapshots ausente al escanear**: los `.ezx` no son cargables y lo llevado adentro no se ve; al instalarlo hay que volver a escanear.
- **EZX de 128K**: los dos huecos de `EzxFormat.carried` no tienen recurso de prueba; sin un `.ezx` de 128K quedan anotados, no arreglados.
- **Cambio de contrato de "lo elegido"** (F1, paso 3): hoy el Javadoc dice que de lo elegido sale solo el `gfx`.
- **Un solo `FilesOfItsOwn`** recibe la URL (`anyThatIs` da el primero): no cambia, pero el aviso de reproducción hereda esa limitación.

## 6. Qué NO entra

- Que `tools/games` deje de calcular `inColour` en vivo (podría leer `Copy.beside`; es una mejora aparte).
- Que la biblioteca liste grabaciones `.rzx` como copias.
- Guardar colores dentro de `library.json`, o copiarlos a otro lado: solo se anotan terminaciones y se lee del archivo original.
- Buscar colores en internet o en el catálogo embarcado.
- Escribir `.ezx`; +2A/+3 con paginación especial; pintar o editar colores.
- Una lista en la ventana para elegir entre varias copias (ver pregunta 4).

## 7. Preguntas para Fernando

1. **Qué trae un archivo elegido.** Al elegir un `.ezx` (o un `.gfx` de otra carpeta), ¿vienen también su `cfg`, sus fondos y sus colores de ROM (propuesto: sí, y lo que no tenga sale del nombre del juego), o solo el `gfx` como hoy?
2. **Automático o sugerido.** Los colores de otra copia, ¿se aplican solos al cargar (propuesto, con la comprobación de ajuste contra la memoria) o la ventana solo los ofrece y hay que aceptarlos?
3. **Migración.** ¿Subir `FORMAT` a 4 (simple, vuelve a identificar las 6332 copias una vez) o completar "qué hay al lado" sin volver a tomar huellas (propuesto si F0 mide más de unos segundos)?
4. **Varias copias con colores distintos.** El plan toma la que mejor ajusta a la memoria y lo dice en la etiqueta; para cambiarla se usa "Colours file...". ¿Alcanza, o querés una lista con las copias encontradas en la ventana?
5. **F7 (guarda de RZX).** ¿Entra en este plan (cuesta un método más en el núcleo, en la misma instalación de F4) o queda para después?
6. **Recursos de prueba.** ¿Se puede agregar al repo un snapshot chico de Exolon (para "el `.ezx` y el `.sna` son el mismo juego") y un `.ezx` de 128K, o esas pruebas quedan con `assumeTrue` sobre `Spec256-Games`?
7. **Nombre del rol** en el núcleo: `TheSameGameElsewhere` (general, por terminación) o `ColoursOfTheGame` (más corto, pero habla de colores en el núcleo).
8. **Versión.** ¿El núcleo sigue en 0.1.7 al agregar el rol, o se sube para que una aplicación vieja no cargue el plugin nuevo?

## 8. Notas de las fases

(Se completa al ejecutar: tabla de F0, números de costo, umbral de ajuste elegido.)
