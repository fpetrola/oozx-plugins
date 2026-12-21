# Estado: los colores de Spec256 por identidad del juego, y el `.ezx` en la ventana
- **Current Phase**: Planning (plan escrito, falta la aprobación de Fernando)
- **Plan Phases**: 0 de 8 (F0–F7; F7 es opcional)
- **Last Action**: plan escrito en `wiki/plans/gfx-por-juego-plan.md` después de investigar Spec256, la biblioteca y el núcleo (solo lectura).
- **Next Action**: Fernando revisa el plan y contesta las preguntas de la sección 7; después, F0 (medir).

## Cómo retomar
`claude --agent dodo` y pedir: "ejecutá el plan wiki/plans/gfx-por-juego-plan.md desde wiki/plans/gfx-por-juego-status.md".

## Tabla de estado

| Fase | Objetivo | Estado |
|---|---|---|
| F0 | Medir: el `.ezx` se identifica, ajuste de colores a otra copia, costos de biblioteca, EZX de 128K | ✅ Hecha |
| F1 | Elegir un `.ezx` (o snapshot que lleve colores) en la ventana de Spec256 | ✅ Aprobada y commiteada |
| F2 | La biblioteca identifica el juego de un `.ezx` (y huecos de EZX 128K si se confirman) | ✅ Aprobada y commiteada |
| F3 | La biblioteca anota qué hay al lado de cada copia; copias por juego; migración; `whoIs` barato | ✅ Aprobada y commiteada |
| F4 | Núcleo: rol `TheSameGameElsewhere` y `FilesOfItsOwn.bySomeoneReplayingIt`; instalar | ✅ Commiteada en oozx |
| F5 | `tools/games` responde el rol con las copias seguras del mismo juego | ✅ Aprobada y commiteada |
| F6 | Spec256 usa los colores de otra copia (precedencia, ajuste a la memoria) y la ventana dice de dónde salieron | ✅ Aprobada y commiteada |
| F7 | Opcional: Spec256 sabe que alguien reproduce una grabación (guarda de RZX) | ⬜ Postergada: otra sesión tiene cambios sin commitear en RzxSession y RzxFrame |

## Notas
- En este archivo, una sola tabla: el monitor toma como fila toda línea que empiece con una barra vertical.
- Solo F4 toca el núcleo (`~/detodo/spectrum/versions/oozx`): pruebas de `machine/core`, instalar ese módulo, commit en ese repo. Las demás fases van en P y no instalan nada.
- JVM pesada y `mvn` solo bajo `flock /tmp/claude-1000/jvm-pesado.lock nice -n 19`, heap chico, con ≥ 2 GB libres; nunca `jvm-pesado.lock.1`. Mediciones cortas.
- En paralelo se pueden escribir F1, F2, F3 y F4; en serie F1 → F6 → F7 y F3 + F4 → F5 → F6.
- Nunca probar la migración sobre `~/.oozx/library.json`: siempre sobre una copia.
- Recursos: `devices/snapshots/src/test/resources/ezx/exolon.ezx` (48K, único del repo); `/home/fernando/detodo/spectrum/Spec256-Games/` (11 `.ezx`); `/home/fernando/detodo/spectrum/EmuZWin26/Autosave.ezx` (quizá 128K).

## Decisiones de Fernando (2026-12-21)
Plan aprobado con las respuestas propuestas: 1) lo elegido trae cfg, fondos y ROM; 2) colores de otra copia automáticos con chequeo de ajuste; 3) no subir FORMAT, completar sin reidentificar; 4) mejor ajuste + etiqueta, sin lista; 5) F7 entra; 6) pruebas con assumeTrue sobre Spec256-Games, sin snapshots nuevos en el repo; 7) rol TheSameGameElsewhere; 8) núcleo sigue en 0.1.7.

## Resultados F0 (2026-12-21)
Sondas en `~/detodo/spectrum/investigacion/tools/gfx-por-juego/` (`Probe.java`, `run.sh`, `fit-pairs.sh`, `role-probe/`); salidas crudas al lado (`id.tsv`, `copies.tsv`, `fit.txt`, `fit-abu.txt`, `cost.txt`, `ezx.txt`). Clases del worktree (`target/classes`) delante de los jar 0.1.7, `-Doozx.plugins=off`, biblioteca sobre una copia (`lib-copy.json`).

**1. El `.ezx` se identifica, con el mismo id.** `exolon.ezx` del repo → 0001686 Exolon 0,613. Los cuatro pares `.ezx` + `.sna` de `Spec256-Games` dan el mismo id: Bruce Lee 0,483/0,483, Chuckie Egg 0,931/0,931, Cybernoid II 0,259 (ezx)/0,368 (sna), Renegade 0,821/0,807. Los 11 `.ezx`: 10 sobre 0,2; Gun Runner sin respuesta (0). F2 nace verde (queda como red). **Falso positivo del catálogo:** "Spectral Invaders" 0004707 con 0,333 para `GAMEOV2.SNA`, `ThreeWeeks128k.SNA` y dos cintas (After The War, Navy Moves): F5 ofrecería los colores de Game Over 2 a Three Weeks; el ajuste los rechaza (abajo).

**2. Ajuste de los colores a otra memoria.** La medida del plan (direcciones de planos iguales que coinciden con la RAM) **no separa**: los ceros la inflan (Bruce Lee contra su propio `.sna`: 0,445; Jet Pac 16K: 0,77 por la RAM vacía). Medida que sí separa: **solo las direcciones de planos iguales cuyo byte no es 0** ("fitNonZero").

| Colores | Memoria | fitNonZero | (fit del plan) |
|---|---|---|---|
| propios (12 juegos) | su `.sna`/`.ezx` | 0,79–0,9998 (Sink Feel 0,69) | 0,44–0,9999 |
| KNLORE | Knight Lore del catálogo | 0,993 | 0,991 |
| PROFANAT | 2 `.z80` de Abu Simbel | 0,932 | 0,902 |
| brucelee256 (128K) | `brucelee.sna` 48K | 0,953 | 0,480 |
| AticAtac | 2 `.z80` | 0,787 | 0,785 |
| SABREW | Sabre Wulf del catálogo | 0,794 | 0,787 |
| LODERUNN | `LODE-2.Z80` (otra versión) | 0,368 | 0,491 |
| JETPAC (48K) | Jet Pac 16K | 0,097 | 0,770 |
| UNDERW | Underwurlde del catálogo | 0,036 | 0,229 |
| GAMEOV2 | Game Over 1 (mismo motor) | 0,162 | 0,345 |
| GAMEOV2 | ThreeWeeks128k (falso mismo id) | 0,013 | 0,229 |
| otros juegos (7 pares) | — | 0,004–0,037 | 0,10–0,19 |

Umbral propuesto para F6: **fitNonZero ≥ 0,5**. Pasan las copias que son la misma memoria (≥ 0,79); quedan fuera los juegos ajenos (≤ 0,16) y las otras versiones con el mismo id (Underwurlde, Jet Pac 16K, Lode Runner 0,37, que es "no colorear", lo seguro). `abusimbel.z80` no lo lee `DeclaredFormat` ("extended header of 0 bytes"); en F6 la RAM sale de la máquina cargada, no importa.

**3. Costos** (muestra de 300 de las 6332 copias): (a) volver a identificar 6,0–8,5 ms/copia → **38–54 s** para toda la biblioteca: camino (b) confirmado, no subir `FORMAT`; listar una carpeta 0,08 ms. (b) `identify` con acierto de caché 0,18 ms; `save` de `library.json` (1,26 MB) **25,6 ms**: el `save` es ~140 veces el `whoIs`. `load` 350 ms. (c) `carriedBy` 0,78 ms/archivo en la muestra (casi todos sin nada adentro); un `.ezx` 130–300 ms en JVM fría (desempaqueta NRV2E).

**4. EZX de 128K.** `Autosave.ezx` es **48K** (lock=1). Los 128K son `brucelee256.ezx` y `Head Over Heels.ezx` (lock=0), los dos con `+37 = +38 = 0` y banco de arriba 0: **no deciden** el corrimiento de uno; no hay un `.ezx` 128K con otro banco arriba. Huecos que sí se ven: Head Over Heels trae `GFXM1` y `GFXM7` que `carried` descarta (además `GFXM19` y `GFXR` en todos, sin uso); el `GFXB` de Bruce Lee mide 64006 (no 10 + 64000), así que su fondo **no sale** como `b00`.

**5. Rol de mentira en una prueba.** El procesador de crystal (`framework-build-processor`, que el `framework-maven-plugin` también corre en `testCompile`: hay `META-INF/crystal/.seen` en `test-classes`) escribe `META-INF/services/<rol>` para **cualquier** clase que implemente un `@RoleInterface`, sin `@Answers`. Con `-Doozx.plugins=off`, `Plugins.found` usa `ServiceLoader`: la clase de prueba aparece (verificado con `BesideTheGame`). Cuidado: aparece para todas las pruebas del módulo, así que tiene que contestar vacío salvo lo que la prueba le cargue. `Configuration.home()` se recalcula de `user.home` en cada llamada (redirigible), pero `LocalGames.library()` es un singleton estático: para F3/F5 conviene pasar la `GameLibrary` por constructor y no `LocalGames` sobre un `@TempDir`.

**Qué cambia en las fases siguientes**
- F6: la medida de ajuste es fitNonZero con umbral 0,5 (no la del plan).
- F2: sin trabajo de identificación; el arreglo de 128K de `EzxFormat.carried` queda sin confirmar (el corrimiento) salvo los `GFXM` de otros bancos (Head Over Heels) y el `GFXB` de 64006 (Bruce Lee), que sí tienen recurso en `Spec256-Games`.
- F3: camino (b); `whoIs` sin `save` en acierto de caché.
- F5: el falso id "Spectral Invaders" muestra que la candidata de mismo id puede ser otro juego: el ajuste de F6 es imprescindible.

## Notas para F6 (revisión de F3)
- La migración única (~6,8 s) corre dentro del candado estático de `LocalGames.library()`: precalentar la biblioteca fuera del hilo del emulador al arrancar, o publicarla tras `load` y completar `beside == null` en segundo plano.
- `carried` no se vuelve a preguntar mientras tamaño, fecha y sello no cambien: un cambio en lo que lleva un formato (p. ej. F2 en `EzxFormat`) necesita subir `FORMAT` o una migración. Commitear F2 antes de que se migre el `library.json` real.
- `Copy.carried` es un campo extra respecto del plan (desvío aceptado): evita descomprimir otra vez y dice si el gfx va adentro o al lado.
- Nota abierta (F2): el banco de arriba para la tercera parte del gfx sale de LOCK+38 y Port7ffd usa +37; ningún .ezx lo decide. Con gfN emitido también para el de arriba ya no se pierden colores.

## Nota de F5
- `aRecordingOfTheGameFindsThem` queda escrita pero se salta: el catálogo no identifica el snapshot que lleva `devices/all/src/test/resources/rzx/rick1.rzx` (con `CERTAINTY` 0,2), así que no hay una copia identificable para armar el caso. El camino `.rzx` → `gameRecorded` no tiene prueba verde.

## Costo medido en F6
`TheColoursOfAnotherCopyTest` (`devices/all`, todo real: biblioteca en `@TempDir` con `ChuckieEgg256.ezx`, `CHUCKIE.sna` cargado desde otra carpeta). Cargar y colorear con la otra copia (identificar el `.sna`, leer el `.ezx` y su gfx, calcular el ajuste) tarda **2,8 s en una JVM fría**, casi todo en leer el catálogo la primera vez. Con el catálogo ya leído (como en la aplicación, que identifica el archivo al abrirlo) son **32–40 ms**, y cargar el `.ezx` mismo, con sus colores adentro, 52 ms. Un juego sin colores en ningún lado no lee ningún gfx (38 ms en total en la prueba de `devices/spec256`). Sin precalentar: la migración única de `LocalGames.library()` (~6,8 s) la sigue pagando quien pregunte primero; en la aplicación es la identificación al abrir el archivo.

## Límite conocido de F6 (revisión)
- Colores de otra copia hechos para otro momento del juego (p. ej. el menú) pintan pantalla vieja: el título queda sobre la sala y cerca de la mitad de los píxeles encendidos pierde color. Lo arregla la primera fase del plan siguiente (ajustar pantalla y bytes "sin dibujo" a la memoria). Si se atrasa, alternativa: ofrecer la copia en la ventana en vez de aplicarla.
- No dar por hecha la prueba manual en el emulador hasta ese arreglo.
- Partes descomprimidas de un .zip todavía se anotan en la biblioteca.
- Menores para después: identificar sin guardar (hoy dos guardados por carga de un archivo desconocido), olvido atómico frente a un escaneo, Javadoc de ofAnotherCopy despegado.
