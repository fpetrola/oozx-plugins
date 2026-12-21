# X/Y del jugador en grabaciones nuevas (Game Over, Saboteur 2, Avalon)

**Objetivo:** que el mapa en vivo encuentre X/Y del jugador cuando el emulador reproduce un RZX de un juego que no está entre los 34. Es la fase **S5 "juegos nuevos"** de `sala-con-xy-conocidas-plan.md`: tres juegos no vistos, con la respuesta anotada antes de tocar el código.

**Origen (Fernando, 2026-12-21):** con el emulador y el plugin del mapa corriendo RZX de Game Over, Saboteur 2 y Avalon, no aparece X/Y.

Estado: `xy-en-grabaciones-status.md`.

## Reglas (las de `sala-con-xy-conocidas-plan.md` y la memoria de Fernando)
1. Un solo algoritmo por cosa. Ante una falla se arregla o se mejora el que ya existe hasta agotarlo; recién después se mira otro.
2. Cada mejora es general (nada de casos por juego), con una prueba que falle sin ella.
3. Después de cada cambio se vuelven a medir los 34 y los 3 juegos nuevos: ninguno pierde lo que tenía.
4. Antes de proponer, buscar lo ya hecho: git, `wiki/plans/*-status.md`, `investigacion/mapas-automaticos/tandas/notas.md`, los `.patch` de `wiki/plans/`.
5. JVM pesadas: `flock /tmp/claude-1000/jvm-pesado.lock nice -n 19`, heap chico, una a la vez, solo con 2 GB libres. Nunca tomar `jvm-pesado.lock.1`. Sin `mvn install`.
6. No copiar al repo archivos grandes de terceros. Las pruebas que necesiten una grabación la buscan en su lugar y se saltean si no está (`assumeTrue`, como `RecordedTimelineTest` y `TheRomIsNotWrittenTest`).
7. Otra sesión trabaja en este árbol en gfx-por-juego (`devices/spec256`, `devices/all`, `tools/games`, `wiki/plans/spec256-juegos-mal-pedido.md`, `gfx-por-juego-*`): no tocar esos archivos ni incluirlos en commits.

## La respuesta, anotada antes (regla de S5)
- **Game Over**: X B762, Y B764. Sala BEB4/BEB2 (sale probada con el reloj forzado; sin confirmar contra el desensamblado). AE19/AE86 son, casi seguro, copias de la tabla de dibujo.
- **Saboteur 2**: X 96D3, Y 96D4, con signo, en celdas de carácter: X de -3 a 38 o más (más ancha que la fila; al salir por 29 vuelve en -3 en la misma fila), Y de -6 a 11, medido en los primeros 8000 cuadros de `sabot2_8.rzx`. 96D5/96D6 = 32·Y + X (palabra). AB37 es copia de la X. 664E es un señuelo de Y (cambia sobre todo en los redibujos).
- **Avalon**: X EB00, Y EAFF.
- Falta el visto de Fernando sobre estas direcciones (pregunta abierta 1).

## Diagnóstico (resumen; los números salen de las sondas)
Sondas, clases y resultados: `/tmp/claude-1000/s/582235829854/scratchpad/xy3/` (`src/`, `res/`, `run.sh`, `runmap.sh`, `cp.txt`, `cp-map.txt`). Es un directorio volátil: la fase G0 lo pasa a un lugar que dure.

**Game Over, por la pantalla: nada.** `Timeline.Clocks.winner()` (`libs/zx-method/.../Timeline.java:395-402`; lo usa `RecordedTimeline.of`, `libs/zx-trace/.../RecordedTimeline.java:38-40`) elige el sitio leído en más cuadros: BB0D, el barrido de teclado de la interrupción (9863 cuadros), y no A5EC/AE99, la lectura del paso del juego (2113 cuadros, uno cada 4,7). Con ese reloj el dibujo cae 2 a 4 tics después de que cambia la X (`res/go1-lag.txt`: atrasos 10, 122, 336, 200, 84, 20, 5) y `Screen.columnsAround` (`Screen.java:82-84`) mira solo el tic y el siguiente: apoyo 0,26 contra el 0,9 que pide `ScreenAxis`. El límite ya está escrito como cuidado en `ScreenAxis.java:68`. Con el reloj forzado a A5EC/AE99: jugador PROVEN (AE19/AE86) y sala BEB4/BEB2 PROVEN.

**Saboteur 2.**
- (a) 8 de 9 grabaciones (`saboteur2-1..7,9.rzx`) llevan la instantánea AFUERA: bloque 0x30 con flags=1 y, como dato, una ruta `C:\...\saboteur2.z80`. `RzxSession.snapshotFileOf` (`RzxSession.java:329-334`) escribe la ruta como si fuera la instantánea y la carga falla; `RzxFrame.java:359-368` muestra "Could not read". `saboteur2.z80` está al lado de las grabaciones.
- (b) Por la pantalla, en `sabot2_8.rzx`: X/Y bien (por la copia AB37) casi todo el tiempo; después la Y pasa a 664E, que se lee como una franja de 61 filas que siempre contiene al ninja. `OnScreenPairs.Pair.wins` (`OnScreenPairs.java:94-97`) desempata por `waited`: 0,016 contra 0,020. El par bueno explica 7087 muestras; el otro, 5275 (`res/sab2-8-par.txt`).
- (c) Por las teclas: 91CE/96D6, mal. El taint llega a 96D3/96D4, pero `MovedByKeys.packed` nunca prueba 96D5 = 32·96D4 + 96D3 porque `rowWidth` (`MovedByKeys.java:294-311`) lee los bytes sin signo. `OnScreenPairs.place` y `ScreenAxis.going` ya leen dando la vuelta como bytes.

**Avalon.** Por la pantalla acierta recién a los ~10000 tics (5,5 minutos): `res/ava-v3.txt`. Antes da pares equivocados, y a los 600 tics uno PROVEN y falso (7C95/7C99). Sin investigar. Costo: `OnScreenPairs` 575 s de 656 s en la grabación entera (648 columnas × 622 filas); `LiveMap.leapAgain` rehace todo cada 500 ms (`LiveMap.java:74,170-175`), así que la ventana se atrasa. El camino de las teclas se queda sin memoria (`KeyTrace.followed`, `KeyTrace.java:173`): 8000 cuadros con 512 MB, 20000 con 1200 MB.

**Camino de las teclas bajo RZX, en todos.** `KeysFollowed.follow` (`KeysFollowed.java:76-87`) repasa por `KeyTrace` lo que regrabó `RzxRecorder`. La regrabación guarda un fetch de más por cuadro en Game Over y Saboteur 2 (`res/regraba.txt`: game-over1, corrimiento 1, 2999 cuadros, valores iguales 2999, fetch iguales 0, diferencia +1 en los 2999; Bruce Lee 2845 de 2999); es exacta en Avalon y JSW. Al repetirla se desvía: A5EC se lee en 6616 cuadros en vez de 2113 (`res/go1-rerec-sitios.txt` contra `res/go1-sitios.txt`). Sospecha: la cuenta del acknowledge (`RzxRecorder.java:73-74,100-110`: `acknowledged`, `stepped - 1`, tope de 2 por instrucción); a mirar también HALT y el cuadro en que empieza la cuenta. Memoria: `KeysFollowed.full()` (`KeysFollowed.java:110-113`) se rinde a 7/8 del heap contando basura sin recolectar.

**La entrada NO es la causa común:** `InputsSeen` decodifica los IN (teclado y Kempston) bajo RZX.

## Con qué se mide
- **Los 34, sala con X/Y dadas**: `~/detodo/spectrum/investigacion/tools/mapas/sala/ciclo.sh <etiqueta> [antes]`. Compila el árbol con esa etiqueta (`sondas-flujo/rapido/preparar.sh` deja `~/detodo/spectrum/versions/analisis-salida/clases-<etiqueta>/`), corre `medir.sh` (`Sala.java` con `xy-dadas.tsv`, resultados en `resultados/<etiqueta>/`) y compara con `comparar.py` contra `[antes]` (por omisión `base+s2`; usar la etiqueta de G0). `medir.sh` toma el candado por juego: **no envolver `ciclo.sh` en flock**.
- **Los 34, X/Y por las teclas**: `sala/teclas.sh <etiqueta> <clases> [patron]` (8000 cuadros).
- **Los 34, X/Y por la pantalla**: `CLASES=<etiqueta> sala/vivo.sh <etiqueta> [patron]`.
- **Por qué falla uno**: `CLASES=<etiqueta> sala/porque.sh <juego> [celda...]`; `tras.sh` dice cuándo dibuja.
- **Los 3 nuevos**: las sondas de `xy3/src` (`Vivo2`/`Vivo3` pantalla cada N tics, `Teclas2` teclas, `Reloj` relojes y atrasos, `Sitios` sitios de lectura, `Regraba` y `Cmp` regrabación contra original), con `run.sh`/`runmap.sh`.
- Qué mide cada cambio: los de reloj y pantalla (G4, G5, G6) cambian la línea de tiempo o los pares, así que van `ciclo.sh` **y** `vivo.sh`; los de teclas (G2, G3), `teclas.sh`; G1 y G7 no cambian resultados de análisis, pero se mide igual que nada se mueva.
- Grabaciones: `~/.oozx/downloads/www.rzxarchive.co.uk/` (`g/gameover.zip/game-over1.rzx`, `GameOver1_2.rzx`; `s/saboteur2.zip/sabot2_8.rzx`, `saboteur2-*.rzx`, `saboteur2.z80`; `a/avalon.rzx`) y `~/detodo/spectrum/rzx-top/`.

## Fases
Orden por valor sobre riesgo. Cada fase: prueba roja → arreglo → pruebas del módulo → medir 34 + 3 → sin pérdidas → revisión → commit. Si una medición muestra una pérdida, la fase no cierra: se busca la causa (`porque.sh`) y se mejora el mismo arreglo.

### G0. Base y herramientas (sin tocar código del producto)
- Pasar `xy3/src/*.java`, `run.sh`, `runmap.sh` y los `res/*.txt` chicos que se citan acá a `~/detodo/spectrum/investigacion/tools/mapas/sala/grabaciones/` (fuera de este árbol). No copiar `.rzx`, `.timeline` ni los `*-v2.txt` de cientos de KB.
- Agregar los 3 juegos, con la respuesta de arriba, a una lista aparte (`grabaciones/xy-nuevos.tsv`, mismo formato que `xy-dadas.tsv`); **no** a `xy-dadas.tsv`: los 34 siguen siendo 34.
- Medir HEAD: `ciclo.sh g0 <última etiqueta medida>`, `teclas.sh g0 g0`, `vivo.sh g0`, y los 3 nuevos por pantalla y por teclas. Es el "antes" de todo lo demás.
- Hecho cuando: hay una tabla de base (34 + 3, pantalla, teclas y sala) en el status o en `grabaciones/base.md`.

### G1. La instantánea que una grabación deja afuera — `libs/rzx`, `tools/rzx`
- **Rojo**: prueba en `libs/rzx/src/test/java/model/tests/media/` (p. ej. `ARecordingWithItsSnapshotBesideItTest`) que arma en un directorio temporal una grabación chica con el bloque de instantánea externo (flags=1, dato = una ruta de Windows `C:\algo\juego.z80`) y pone `juego.z80` al lado; `RzxSession.open` debe arrancar desde ese estado y reproducir igual que la misma grabación con la instantánea adentro. Segunda prueba: sin el archivo al lado, el error nombra el archivo que falta. Se arma con el grabador y una instantánea propios (como `ARecordingOfAMachineReplaysTheSameTest`), sin archivos de terceros. Una tercera, con `saboteur2-1.rzx` real, que se saltea si no está.
- **Arreglo**: en `RzxSession.open`/`snapshotFileOf`, si el bloque dice externo, tomar de la ruta solo el nombre de archivo (cortando por `\` y por `/`), buscarlo al lado de la grabación sin distinguir mayúsculas, y cargarlo por el camino común de instantáneas. Nunca abrir la ruta tal cual viene: es un dato de un archivo ajeno. Ver primero si el parser ya expone el flag (bloque 0x30) y qué hace `RecordingStart.java:55`, que tiene la misma guarda. `RzxFrame.openRecording` solo necesita que el mensaje diga qué archivo falta.
- **Verificar**: cómo llega una grabación elegida desde el game browser (¿extraída a `~/.oozx/downloads/.../saboteur2.zip/` con sus vecinas, o una sola entrada en un temporal?). Si llega sola, "al lado" tiene que ser la misma entrada del archivo de origen (`sourceEntry` en `RzxFrame`).
- **Hecho cuando**: las 9 de Saboteur 2 abren; pruebas de `libs/rzx` y `tools/rzx` en verde; los 34 sin cambios (basta `ciclo.sh` de control, o saltearlo si el diff no toca nada que usen).
- Riesgo: bajo.

### G2. La regrabación repite exacto — `libs/rzx` (`RzxRecorder`), `tools/map` (`KeysFollowed`)
- **Rojo**: extender `ARecordingOfAMachineReplaysTheSameTest` con un caso que reproduce una grabación de Game Over (o Saboteur 2, Bruce Lee) con un `RzxRecorder` encima y compara, cuadro a cuadro, `fetchCounter` y `returnValues` con el original (lo que hace `xy3/src/Regraba.java`). Hoy: +1 fetch en los 2999 cuadros. Se saltea si la grabación no está. Además, un caso sin terceros: un programa mínimo propio que reproduzca la causa una vez encontrada (HALT esperando la interrupción, EI/DI, IM 2, prefijos), para que la prueba no dependa de archivos de afuera.
- **Buscar la causa antes de tocar**: qué distingue a Game Over/Saboteur 2/Bruce Lee (fallan) de Avalon/JSW (exactos). Candidatos: el `stepped - 1` del acknowledge; el HALT (R sigue contando mientras espera); el tope `stepped > 2 ? 2`; en qué fetch se da por empezado el cuadro (`aboutToFetch` con `frameCount`), que explicaría el corrimiento de 1 cuadro. Separar dos cosas: error del grabador con la máquina libre (teclado en vivo) y error solo al grabar encima de una reproducción.
- **Arreglo**: el del grabador, general. Criterio de hecho: fetch y valores iguales en el 100 % de los cuadros para las 5 grabaciones (Game Over, Saboteur 2, Bruce Lee, Avalon, JSW), y `Sitios` sobre la regrabación da los mismos cuadros por sitio que sobre el original (A5EC 2113).
- **Alternativa a decidir (pregunta abierta 2)**: cuando la máquina la maneja una grabación, `KeysFollowed` puede seguir el RZX original (sus cuadros hasta el actual) en vez de regrabar: exacto por construcción y sin costo de grabar. No reemplaza arreglar el grabador, que también sirve al juego en vivo.
- **Medir**: `teclas.sh` en los 34 (no debe cambiar: usan el original); los 3 nuevos por teclas en vivo (`runmap.sh` con el plugin) antes y después.
- Riesgo: medio. El grabador es base de `TheLiveMapIsTheRecordedMapTest`, `TheMapByLeapsIsTheSameAtAnySpeedTest` y otros de `tools/map`: correrlos todos.

### G3. `rowWidth` con signo — `libs/zx-map-techniques` (`MovedByKeys`)
- **Rojo**: en `libs/zx-trace/src/test/java/com/fpetrola/z80/analysis/MovedByKeysTest.java`, un caso con X e Y de un byte que pasan por 255↔0 (negativos) y una palabra = 32·Y + X: `packed` debe probar la palabra como empaquetado de las dos. Hoy `rowWidth` devuelve 0.
- **Arreglo**: leer las diferencias de las partes dando la vuelta como bytes, igual que `OnScreenPairs.place` y `ScreenAxis.going` (reusar esa lectura, no escribir otra). Cuidar también `xs.last() - xs.first() < width`: además de comparar sin signo, rechaza a Saboteur 2, cuya X recorre más que la fila (-3..38). Se cambia por: rechazar solo si algún paso mueve la X más que el ancho con la Y quieta (una fila que la palabra no muestra). Donde no hay vuelta el resultado es el mismo que ahora.
- **Hallado al implementar**: con la lectura con signo y la regla del paso, Saboteur 2 seguía sin salir por dos causas más. (1) `follows` pide un valor de la parte por cada valor de la palabra, y con una X más ancha que la fila una palabra son dos lugares (0106 es 38,7 y 6,8): se relaja solo cuando hace falta leer dando la vuelta o la X es más ancha que la fila (`wide`), y entonces la prueba es la suma exacta en cada cuadro quieto más la regla del paso. (2) Los cuadros "quietos" se calculaban sobre las ~150 celdas juntas; en Saboteur 2 alguna cambia en cada cuadro y no quedaba ninguno: ahora se calculan con las celdas propias de cada par (la dibujada y sus partes).
- **Hecho cuando**: Saboteur 2 por las teclas da 96D3/96D4 (no 91CE/96D6) en `sabot2_8.rzx` con 8000 cuadros; `teclas.sh` en los 34 sigue en 32 de 34 con las mismas celdas.
- Riesgo: bajo a medio (puede probar empaquetados que antes no; mirar en los 34 cuáles aparecen nuevos).
- Depende de G2 solo para verse en vivo; en la medición por grabación original no.

### G4. El desempate de `Pair.wins` — `libs/zx-map-techniques` (`OnScreenPairs`)
- **Antes de tocar**: volcar en los 34 y los 3 los empates que hoy decide `waited` (pares que comparten celda y coinciden en `hits == samples`): cuántos son y cuáles cambiarían con cada candidato. Revisar los casos que justifican la regla actual (Chuckie Egg, Three Weeks 6CBF/6CC0, arreglos A' y C en `sala-con-xy-conocidas-status.md`) y por qué `HeldAnswer`/el arreglo C no frenaron el cambio de Y en Saboteur 2 (664E no es copia).
- **Rojo**: prueba sintética (junto a las de `OnScreenPairs`/`CoordinatesTest`) con dos pares que comparten la X: una Y que sigue a la cosa en cada paso y otra que cambia solo en los redibujos y cuya caja, más alta, siempre contiene a la primera, con `waited` apenas menor. Debe ganar la primera.
- **Arreglo, candidatos en este orden**: (1) cuando la caja de un par contiene siempre a la del otro, gana la más ajustada: es estructural, sin umbral; (2) antes de `waited`, gana el par cuya otra celda explica más cambios propios (7087 contra 5275). Se elige con el volcado: el que arregla Saboteur 2 sin cambiar ninguno de los 34. El javadoc de `wins` y el `Decl` se actualizan con la medida.
- **Hecho cuando**: Saboteur 2 por pantalla mantiene AB37 o 96D3 con 96D4 hasta el final de `sabot2_8.rzx`; `vivo.sh` y `ciclo.sh` sin pérdidas; Three Weeks sigue en 0 saltos de mira.
- Riesgo: medio.

### G5. El reloj es el paso del juego — `libs/zx-method` (`Timeline.Clocks`), `libs/zx-trace` (`RecordedTimeline`)
La de más riesgo: cambia la línea de tiempo de todo juego con más de un sitio de lectura.
- **Antes de tocar**: con `Reloj`/`Sitios` sobre los 34, listar los sitios de cada juego y cuál ganaría con cada criterio. Solo sirve un criterio que cambie al ganador en Game Over y en ninguno de los 34 que hoy anda (o que, donde cambie, mejore).
- **Rojo**: prueba en `RecordedTimelineTest` (o junto a `Timeline`) con dos sitios: uno leído todos los cuadros desde la interrupción, pase lo que pase, y otro leído una vez por vuelta del bucle del juego cada varios cuadros, con los cambios de pantalla agrupados después de sus lecturas. Hoy gana el primero; debe ganar el segundo. Más una con `game-over1.rzx`, que se saltea si no está.
- **Arreglo A (mejorar `winner()`)**: preferir la lectura que marca el paso del juego a la que suena todos los cuadros sin importar nada. Criterios a medir: (a) los cambios de pantalla (o de memoria) se agrupan después de sus lecturas; (b) el sitio estable más lento que todavía separa cada cambio de pantalla. Ojo: `Clocks` hoy solo ve lecturas de puerto y fin de cuadro; (a) necesita que le lleguen las escrituras de pantalla, también en vivo (`LiveMap` usa `clocks.build()`), y `RecordedTimeline.of` elige en una primera pasada. Un sitio lento puede ser de un menú: pedir que sea estable a lo largo de la partida.
- **Arreglo B (alternativa)**: ensanchar la ventana de `ScreenAxis.tally`/`Screen.columnsAround` hasta el próximo cambio de la celda. Más chico de código, pero con riesgo de coincidencias falsas en los 34; medirlo aparte, no junto con A.
- **Decisión**: con las dos mediciones en la mano; se prefiere el que no mueve a ninguno de los 34. Va al status con los números.
- **Hecho cuando**: Game Over por pantalla da jugador (AE19/AE86 o B762/B764) y sala BEB4/BEB2; con G2 hecha, las teclas dicen B762/B764 y la preferencia de original sobre copia ya existente (A' de Three Weeks) las elige; `ciclo.sh`, `vivo.sh` y `teclas.sh` sin pérdidas; `TheMapByLeapsIsTheSameAtAnySpeedTest` y `TheLiveMapIsTheRecordedMapTest` en verde.
- Riesgo: alto.

### G6. Avalon: el PROVEN temprano y falso (investigación primero)
- **Investigar** con `Vivo3` cada 300 tics y `porque.sh`: por qué 7C95/7C99 sale PROVEN a los 600 tics y por qué EB00/EAFF queda AMBIGUOUS hasta los 10000. Buscar primero lo ya propuesto: el arreglo **B** de Three Weeks ("no dar PROVEN si una columna sin par está mucho más caminada") y la nota de que "antes se da PROVEN un par ajeno apenas gobernado" (`sala-con-xy-conocidas-status.md`, 2026-12-18). Mirar también si el reloj de Avalon es el correcto (G5) antes de culpar a los pares.
- **Salida de la investigación**: causa escrita en el status con números, y una de dos: (a) un arreglo general con su prueba roja, que se implementa y mide como las demás; (b) si la causa es de G4 o G5, se anota y se vuelve a medir Avalon al cerrar esas.
- **Hecho cuando**: Avalon no da ningún PROVEN falso en ningún corte de la grabación, y da EB00/EAFF antes que ahora (meta a fijar con la causa en la mano).
- Riesgo: medio; alcance incierto hasta investigar.

### G7. Que el mapa en vivo aguante: tiempo y memoria — `tools/map`, `libs/zx-trace`
- **Memoria de las teclas**: `KeysFollowed.full()` cuenta basura. Rojo: prueba que llena el heap de basura recolectable y pide que no se rinda. Arreglo: medir lo ocupado después de recolectar (o el uso del pool viejo tras GC) antes de cancelar. Después, perfilar `KeyTrace.followed` (lotes en paralelo, `AT_ONCE`): bajar lo retenido por lote para que 20000 cuadros de Avalon entren en un heap razonable; meta a fijar con el perfil (`perfil.sh`).
- **Tiempo del mapa por saltos**: `LiveMap.leapAgain` rehace todo cada 500 ms. Arreglo en dos pasos: (1) no volver a empezar hasta que termine el anterior y espaciar según lo que tardó; (2) que `OnScreenPairs` (575 s de 656 s) no recalcule lo ya visto: llevar la cuenta por par y sumar solo los tics nuevos, sin cambiar el resultado. Rojo: el resultado incremental es igual al de una sola pasada (ampliar `TheMapByLeapsIsTheSameAtAnySpeedTest`/`AMapMadeAgainWhileThePlayerPlaysTest`), y una cota de tiempo en una línea de tiempo larga.
- **Velocidad alta**: `speed.emulation=20000` deja al análisis atrás; ver pregunta abierta 4.
- **Hecho cuando**: con Avalon entera la ventana muestra un resultado de hace menos de N segundos (N a fijar) y las teclas terminan sin "not enough memory" con el heap por omisión del emulador; los resultados de los 34 son idénticos a los de antes (es solo rendimiento).
- Riesgo: medio (lo incremental puede cambiar resultados si no es exacto; por eso la prueba de igualdad).

### G8. Cierre
- Medir todo junto (34 + 3, pantalla, teclas, sala) contra G0; tabla en el status.
- Fernando prueba en el emulador con el plugin y los RZX de los tres juegos.
- Actualizar la fila S5 de `sala-con-xy-conocidas-status.md` y `investigacion/mapas-automaticos/tandas/notas.md` con las salas nuevas, confirmadas cambiando la celda.

## Qué puede ir en paralelo
- Tocan módulos y archivos distintos, así que las pruebas rojas y los arreglos se pueden escribir a la vez: **G1** (`libs/rzx` `RzxSession`, `tools/rzx`) ∥ **G3** (`MovedByKeys`) ∥ **G5** (`zx-method`, `zx-trace`); y **G2** (`RzxRecorder`, `KeysFollowed`) ∥ **G4** (`OnScreenPairs`). G1 y G2 comparten módulo pero no archivos; G3 y G4, lo mismo.
- **Las mediciones no**: el candado las pone en fila, y `preparar.sh` compila el árbol entero. Cada arreglo entra al árbol y se mide solo, con su etiqueta, para que una pérdida tenga un solo culpable. Orden de entrada: G1, G2, G3, G4, G5.
- G6 espera a G5 (el reloj puede ser parte de la causa) y conviene después de G4. G7 al final: es rendimiento y no debe mezclarse con cambios de resultado.
- G0 va antes que todo.

## Riesgos
- **G5 mueve a los 34**: un reloj distinto cambia tics, apoyos y estadías. Mitigación: la lista previa de ganadores por criterio y la medición doble (sala y pantalla).
- **G4 revierte Three Weeks o Chuckie Egg**: la regla de `waited` está ahí por ellos. Mitigación: el volcado de empates antes de elegir candidato.
- **G2 puede no ser del grabador** sino de grabar encima de una reproducción; por eso se separan los dos casos antes de arreglar.
- **Las pruebas con grabaciones reales se saltean** donde no están: cada fase necesita además su prueba sintética, que es la que protege.
- **La "verdad" de los 3 juegos** viene de la investigación, no de un desensamblado; si Fernando corrige una dirección cambian los criterios de hecho, no las fases.
- **El scratchpad se borra**: G0 primero.
- **Árbol compartido**: commits solo con los archivos de la fase (nada de `git add -A`).

## Preguntas abiertas
1. Fernando: ¿las X/Y de arriba son las buenas (Game Over B762/B764, Saboteur 2 96D3/96D4, Avalon EB00/EAFF)?
2. G2: bajo RZX, ¿seguir el original en vez de regrabar? Recomendado: arreglar el grabador igual y, si el arreglo no alcanza el 100 %, usar el original cuando lo hay.
3. G5: ¿criterio A (reloj) o B (ventana)? Recomendado A, con B medido aparte como control; decide la medición en los 34.
4. `speed.emulation=20000`: ¿el mapa en vivo tiene que seguir el ritmo a esa velocidad, o alcanza con avisar que va atrasado y ponerse al día al frenar? Recomendado lo segundo.
5. G1: ¿una grabación abierta desde el game browser tiene a sus vecinas a mano? Se verifica en la fase.
6. G6: ¿qué demora es aceptable para Avalon (hoy 5,5 minutos de juego)?

## Referencias
- `wiki/plans/sala-con-xy-conocidas-plan.md` y `-status.md` (reglas, A/A'/B/C de Three Weeks, P1/P2 de Renegade).
- `wiki/plans/flujo-tecla-tramo-2-plan.md`, `teclas-por-el-bufer-plan.md` (camino de las teclas).
- `wiki/plans/rzx-spec256-plan.md` (sesión RZX).
- Sondas y resultados: `/tmp/claude-1000/s/582235829854/scratchpad/xy3/`.
- Herramientas: `~/detodo/spectrum/investigacion/tools/mapas/sala/`.
