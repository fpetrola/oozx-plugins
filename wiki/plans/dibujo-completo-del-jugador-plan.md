# Dibujo completo del jugador (opción C, sin bucle): plan

## Qué queremos
La búsqueda por color (plan `cajas-por-color-plan.md`, hasta 1694ae5) ya da, por cuadro, UNA zona de memoria del dibujo del jugador y su caja en pantalla. Falta encontrar TODAS las partes de memoria que forman el dibujo completo: máscara, otras partes, copias pre-corridas, todos los cuadros de animación. Lo hacemos por la estructura de llamadas, como en lift (TaintReplay + CallGroups, commit bd0df42b): "en algún lado se manda a dibujar al jugador y adentro de esa llamada se levanta todo lo necesario".

## Idea en simple
1. Por cuadro, un árbol de llamadas seguido por el SP (no contando CALL/RET): un nodo por invocación, con su padre; se reinicia cada cuadro.
2. Cada lectura de memoria anota el nodo actual; cada escritura en pantalla (o en un búfer que después llega a pantalla) también.
3. En cada cuadro: entre las invocaciones que leyeron la zona del jugador (la de color), elegir la que escribió dentro de su caja. Subir por los padres con la regla de lift: el más alto que todavía "parece una cosa" (caja ≤ 8 celdas × 48 filas, ≥ 20 % lleno), y parar donde un nodo llama a la misma rutina ≥ 2 veces (cada llamada de adentro es un objeto: así la misma rutina que dibuja al jugador y a los enemigos no los junta). Juntar todas las lecturas de ese nodo y sus descendientes.
4. Unir entre cuadros → el dibujo completo: lista de partes de memoria con cuántas veces se leyeron. Mostrarlo en "What it found" del mapa y dejarlo como dato.

## Fuera del plan (límite conocido)
- Corte por "vuelta de bucle": si una sola invocación dibuja a todos sin una llamada por objeto, la regla del paso 3 no separa al jugador de los demás. Fernando lo dejó afuera. Se informa en la medición como "sin corte por llamadas" y se usa sólo la zona de color en ese juego.

## Referencias
- lift: `pipeline/zx-analysis/.../minizx3d/TaintReplay.java` (pila por SP l.1335-1414, `writeNode[]` l.394, `nodeParent` l.413), `CallGroups.java` (`compute(...)`, regla de subir), `pipeline/zx-discovery/.../SpriteComposites.java`; docs `doc/arquitectura/visor/VISUALIZACION-3D.md` §5-6, `DETECCION-SPRITES-3D.md` §4.2. Se porta la lógica, sin libGDX (`IntArray` → arreglo propio) y sin depender de lift.
- Acá: `libs/zx-trace/.../analysis/TraceListener.java` (l.42-44 `callStack`/`callSiteStack`, l.171-174 los cuenta por CALL/RET), `libs/coloured-boxes` (`ZoneTag`), `libs/zx-map-techniques/.../colour/` (`NarrowedBoxes`, `PlayerCells`), `tools/map/.../ByColour.java`.

## Reglas del repo que valen acá
Sin estáticos, objetos y no ids (el nodo es un objeto `Invocation` con su padre, no un int en un arreglo), roles para cruzar plugins a través del plugin-biblioteca `coloured-boxes`, TDD, sin tocar el núcleo de oozx (si hiciera falta, fase aparte marcada "necesita firma cerco de Fernando"). Corridas cortas (1000–2000 cuadros) con el candado de memoria compartida.

## Convivencia con el otro agente
Otro agente está cambiando `ByColour`, `PlayerCells`, `PixelLines`, `Agreement` (tramo más largo, ajuste de X, acuerdo pesado). Este plan NO edita esas clases: sólo CONSUME su salida (zona + caja por cuadro) a través de una interfaz chica nueva (`PlayerZoneByFrame`) que se implementa con lo que hay. El único punto de contacto con `ByColour` es la fase 5 (mostrar), que se hace al final y con rebase sobre lo del otro agente.

---

## Fase 0 — Decidir dónde vive el árbol y línea base (corta)
- Leer cómo `TraceListener` lleva la pila hoy y quién usa `callStack`, `callSiteStack`, `Tracer.currentCaller` (evidencia C1).
- Decisión (regla "arreglar antes de agregar"): **arreglar en TraceListener**: reemplazar el conteo por CALL/RET por seguimiento por SP (SP baja 2 con PC en otro lado = llamada, incluidas condicionales y RST; SP sube 2 con PC en otro lado = vuelta; PUSH/POP no mueven el PC así que no cuentan; vuelta que deja el SP arriba de varios nodos = desapilar todos esos; ISR por EI/JP = cerrar por SP). Los usuarios actuales siguen viendo `currentCaller` igual o mejor. Si leer muestra que algún consumidor depende del conteo viejo (p. ej. un test fijado), se agrega un tracker al lado y se anota por qué.
- Línea base: en los 11 juegos de `cajas-color.tsv`, con 1500 cuadros, contar cuántos cuadros tienen zona+caja de color (eso es el techo de esta búsqueda).
- Salida: nota en el status con la decisión y la tabla base.

### Resultado de la fase 0 (2026-12-22)
**Quién usa la pila hoy** (`TraceListener` l.42-44, conteo en l.168-179, no 171-174):
- `callStack` (entrada de la rutina viva) → sólo `methodOf` (l.130: `"$" + entrada`, el primer valor visto por pc) → campo `"method"` de la tabla de sitios → `AnalysisDump.loadSites` → `AnalysisDB.site(pc, routine, …)` → `Trace.routineOf(pc)`, que leen `Flow` (corte "dentro de la rutina"), `DispatchCascade` y `Rebuilds` (columna `routine`).
- `callSiteStack` → `Tracer.currentCaller` (estático, ya existente) → `Tracer.callerStats` (evidencia C1, clave sitio×caller) → `AnalysisDump.dumpCallers` → `Trace.callerRows()/callerIntervals()`.
- Tests: ninguno fija el conteo CALL/RET. `ASecondTraceStartsFromNothingTest` sólo toca `callerStats` y `reset()`; `PortedDispatchTest` y `TraceStub` stubean `routineOf`. `TinyZ80` (test de zx-trace) ya pone SP y sirve para los tests de la fase 1.

**Decisión:** arreglar en `TraceListener` (no tracker al lado): el árbol por SP (objeto `CallTree` que el listener tiene, no estático) reemplaza a `callStack`/`callSiteStack`; `methodOf` sale de la entrada del nodo actual y `Tracer.currentCaller` del sitio de llamada del nodo actual (se sigue alimentando igual, no se agregan estáticos nuevos). Razón: nadie depende del conteo viejo, y los dos consumidores mejoran (hoy un PUSH+RET, un POP+JP o una ISR dejan la pila corrida y atribuyen mal la rutina y el caller para el resto de la corrida). Consecuencia esperada: cambian algunos nombres de rutina y filas C1 en las bases nuevas; se mide en la fase 1 con un juego (comparar `routineOf` antes/después). El SP se lee de `state.getRegister(RegisterName.SP)` sin tocar el núcleo. No se agregó test @Disabled: los casos (PUSH+RET, interrupción) van directo como tests de la fase 1 con `TinyZ80`.

**Línea base** (1500–2500, zona de color de la última medición, cuadros con caja de esa zona en el caché de cajas; techo de la búsqueda):

| Juego | Zona de color | Cuadros con caja (de 1000) | X/Y de la respuesta = verdad |
|---|---|---|---|
| Three Weeks | ~B700-B780 (partida) | 614 | sí/sí |
| Jet Set Willy | 9DF0-9E00 | 203 | sí/sí |
| Saboteur | EC10-EC20 | 456 | sin X / no (6B33) |
| Abu Simbel | D300-D380 | 88 | sí/sí |
| Renegade | B400-B480 | 96 | sí / no (BF00) |
| Saboteur 2 | F780-F800 | 476 | sí / sin Y |
| Draconus | 8000-8400 | 873 | sí/sí |
| Exolon | ~7BB0-7BC0 (partida) | 984 | sí/sí |
| King's Valley | BC00-BC80 | 262 | sí/sí |
| Switchblade | F000-F400 (1 KB, sin partir: puede estar mezclada) | 689 | sí/sí |
| Jack the Nipper II | D100-D180 | 366 | sí/sí |

Los 11 dan zona; ninguno da 0 cuadros. Los bajos (Abu Simbel 88, Renegade 96, JSW 203) limitan la fase 3 a esos cuadros. Las zonas grandes (Draconus y Switchblade 1 KB) pueden juntar al jugador con otra cosa: la fase 3 lo va a notar como "caja demasiado grande". Medición: `MeasureColoursBisection` con `medir-bis2.sh`, cachés `cache-bis`; Exolon, King's Valley, Switchblade y Jack se corrieron hoy (54–148 s cada uno), los otros 7 de `fin-1500.tsv`.

**Costo de anotar cada lectura** (prototipo fuera del repo: arreglo por cuadro `(dirección, Invocation)` que se vacía al cambiar de cuadro, nodo nuevo cada 64 lecturas): +13–15 µs por cuadro con 15 000 lecturas/cuadro y +58–60 µs con 40 000. El replay hoy cuesta ~0,7–2,3 ms por cuadro (1,7–5,8 s para 2500 cuadros en la medición de color), así que anotar suma ~1–8 %. No hace falta limitarlo a los cuadros con caja; sí conviene no guardar nada entre cuadros (la fase 2 ya lo pide). No incluye el costo del seguimiento por SP (una lectura de registro y una comparación por instrucción, menor).

**Correcciones al plan:** líneas de `TraceListener` son 168-179; también depende de la pila `methodOf` (l.130) y por ella `Trace.routineOf`, que la fase 1 tiene que mantener; `Tracer.currentCaller` es estático heredado: se deja como está (no se agregan otros).

## Fase 1 — Árbol de llamadas por cuadro seguido por SP (TDD) [paralela con 2]
- `Invocation` (objeto): rutina de entrada, padre, SP de entrada, hijos en orden. `CallTree`: raíz por cuadro, nodo actual, `enter(pc, sp)`, `leave(sp)`, `newFrame()`.
- Tests con programas Z80 chicos: llamada simple, RST, CALL condicional, RET condicional, salida por `POP`+`JP` (sin RET), `EX (SP),HL`, pila re-apuntada (LD SP para dibujar con PUSH: no debe crear nodos falsos, se reconoce por SP fuera del rango de la pila de entrada), interrupción en medio.
- Enchufar en `TraceListener` (decisión de fase 0) sin romper los tests existentes de zx-trace.

### Interfaz para la fase 2 (estable; `libs/zx-trace`, paquete `com.fpetrola.z80.analysis`)
- `TraceListener.calls()` → `CallTree` del cuadro que corre.
- `CallTree`: `Invocation current()` (la que corre ahora; nunca null después de la primera instrucción), `Invocation root()`, `int size()` (invocaciones del cuadro, raíz incluida), `void step(int pc, int sp, int len)` (una instrucción: pc, SP antes de correrla, largo), `void newFrame()` (árbol nuevo; se copia sólo el camino vivo: mismas rutinas y sitios, nodos nuevos).
- `Invocation`: `int routine()` (pc de entrada), `Invocation parent()` (null en la raíz), `int callSite()` (pc del CALL/RST/instrucción interrumpida; -1 en la raíz), `int ordinal()` (orden de creación en el cuadro, raíz 0), `List<Invocation> children()` (en orden).
- Regla: sólo cuenta cuando el PC salta (no es pc+largo anterior). Al saltar: se dejan todas las invocaciones cuya ranura de retorno quedó debajo del SP (POP+JP, RET, RETI), salvo si el SP quedó más arriba que la pila más alta vista (pila re-apuntada para leer/dibujar con POP); si además el SP bajó, es llamada (CALL condicional, RST, interrupción). PUSH/POP no saltan: nunca crean ni cierran. PUSH+RET queda como salto dentro de la misma rutina.
- Cableado de la fase 2: `TraceListener.accesses` (`FrameAccesses`) recibe cada lectura/escritura de datos con `calls.current()` desde `Z80Replay.hearReads/hearWrites`; las copias y comparaciones en bloque (LDIR/LDDR/CPIR, que el Tracer oye enteras con `bulk`) llegan byte a byte; los accesos a la pila de CALL/RET/PUSH/POP no. `TraceListener.onFrameEnd(FrameEnd)` con `ended(int frame, CallTree calls, FrameAccesses accesses)` se llama al cambiar de cuadro, ANTES de `calls.newFrame()`/`accesses.newFrame()` (el último cuadro de la corrida no se entrega: no hay cambio después).
- `TraceListener` hace `newFrame()` cuando cambia el cuadro del IO y `step` en cada `beforeExecution` (también en repeticiones de LDIR/HALT, que no cambian nada). `Tracer.currentCaller = current().callSite()`; `methodOf` = `"$" + current().routine()`.

## Fase 2 — Anotar nodo por lectura y por escritura en pantalla (TDD) [paralela con 1 usando un CallTree falso]
- Por cuadro: lecturas `(dirección, Invocation)` y escrituras en pantalla `(byte de pantalla, Invocation)`.
- Búfer que llega a pantalla: si un nodo escribe en RAM fuera de pantalla y esa dirección después se copia a pantalla en el mismo cuadro, la escritura en pantalla se atribuye también al nodo que escribió el búfer (mapa dirección-de-búfer → nodo, válido hasta fin de cuadro). Test con juego de doble búfer sintético.
- Ojo memoria: guardar sólo lo del cuadro y descartar; nada por cuadro acumulado salvo lo que pida la fase 3.

## Fase 3 — Elegir el nodo del jugador y juntar sus partes (puro, TDD) [necesita 1 y 2]
- Entrada: árbol del cuadro, lecturas/escrituras, zona del jugador y caja (por `PlayerZoneByFrame`).
- Paso a: invocaciones que leyeron la zona y que escribieron dentro de la caja (si hay varias, la que más bytes escribió dentro).
- Paso b: subir padres. Un nodo sirve si su caja de escritura ≤ 8 celdas × 48 filas y ≥ 20 % lleno. Parar al primer padre que llama a la misma rutina ≥ 2 veces (ahí cada hijo es un objeto: el jugador queda separado de enemigos aunque compartan rutina). Parámetros en un objeto `ThingShape` (no constantes estáticas).
- Ojo: `FrameAccesses` le acredita cada escritura en pantalla sólo a la **última lectura** antes de ella. Con máscara + gráfico + OR (leer pantalla, AND máscara, OR gráfico, escribir) el `bufferFiller` sale sólo del buffer del gráfico; la máscara y el fondo no quedan atados a esa escritura. El paso c no depende de eso (junta todas las lecturas del nodo), pero no usar `bufferFiller` para decir "esta parte no se dibujó".
- Paso c: todas las lecturas del nodo y sus descendientes → partes de memoria (rangos contiguos, con la cantidad de bytes leídos).
- Tests: árbol sintético "dibujar_todo → dibujar_obj ×3 → (máscara, gráfico)": da sólo las dos partes del objeto del jugador; árbol sin llamadas por objeto → informa "sin corte" (límite conocido).

### Resultado de la fase 3 (2026-12-22)
**Dónde vive:** `libs/zx-trace`, paquete `com.fpetrola.z80.analysis` (junto a `Invocation`/`FrameAccesses`). `zx-trace` pasa a depender (compile) de `coloured-boxes` sólo por `ZoneTag` y `Box`; sin ciclo (`coloured-boxes` depende de `framework-api`; `zx-map-techniques` ya dependía de él y `zx-trace` lo usaba en test). No toca `CallTree`/`TraceListener`/`ByColour` ni núcleo: sólo `Invocation.parent()/children()/routine()` y `FrameAccesses.forEachRead/forEachScreenWrite`.
**Objetos:** `PlayerDrawingSearch(ThingShape, tolerancia)` → `in(FrameAccesses, ZoneTag, Box)` → `PlayerDrawing` (`found()`, `reader()`, `object()`, `stop()`, `parts()`); `ThingShape` (8 col × 48 filas × 20 %, de lift, constructor sin argumentos); `ScreenPatch` (bytes de píxeles 4000-57FF, caja y llenado); `Climb` (`object`, `Stop`: `SAME_ROUTINE_TWICE`, `TOO_BIG_OR_SPARSE`, `ROOT`, `NO_CUT`); `MemoryPart(from, to, reads, writtenThisFrame)`.
**Reglas tal como quedaron:**
- a. Lector = invocación que leyó `[zone.from, zone.to)` y cuyo parche (escrituras propias + las que llevan su `bufferFiller`) tiene más bytes dentro de la caja agrandada por la tolerancia (un byte cuenta si sus 8 píxeles tocan la caja). Empate: el de menor `ordinal`. Sin lector que dibuje en la caja → `found()` falso. El banco de la zona no se mira (lecturas por dirección).
- b. Si el parche del lector (con su subárbol) ya no "parece una cosa" → `NO_CUT` (límite conocido: un solo dibujante). Si no, subir: parar si el padre llama a la rutina del nodo ≥ 2 veces (`SAME_ROUTINE_TWICE`), o si el subárbol del padre no cumple `ThingShape` (`TOO_BIG_OR_SPARSE`), o en la raíz (`ROOT`).
- c. Partes = lecturas de toda invocación del subárbol del objeto, por dirección, en tramos contiguos que se cortan también cuando cambia la marca `writtenThisFrame` (marcado, no filtrado).
**Tests** (`ThePlayersCallGathersItsPartsTest`, 8, árboles a mano): jugador y enemigo pegados con la misma rutina se separan y la máscara entra; para debajo de quien pinta la sala (grande) y de uno ralo; búfer vía `bufferFiller`; lectura de variable escrita marcada; un solo dibujante → `NO_CUT`; lector que dibujó afuera → no encontrado; tolerancia. La suite de zx-trace se corrió en un worktree aparte desde HEAD c535f06 más estos archivos, porque el árbol de trabajo tenía cambios a medias de otro agente (`Z80Replay` llama a un `ExecutionListener.finish()` que el núcleo instalado no tiene).
**Para la fase 4 (medir):**
- La regla "misma rutina ≥ 2 veces" corta también si una rutina dibuja un sprite fila por fila (llamada por fila): el objeto quedaría en una fila. Medir cuántos cuadros paran en `SAME_ROUTINE_TWICE` con parche chico (p. ej. 1 fila) frente a la caja de color.
- `ROOT` en un juego real casi no debería salir (la raíz pinta toda la pantalla); si sale, mirarlo.
- Las lecturas de tablas (posición, punteros) entran como partes; con `writtenThisFrame` se marcan sólo las que el cuadro escribió antes.
- Hay que llamarlo desde `TraceListener.onFrameEnd` con la zona y la caja de ese cuadro (`PlayerZoneByFrame`) y unir `PlayerDrawing.parts()` entre cuadros antes del `newFrame()` (las `Invocation` no sirven después).

## Fase 4 — Unir entre cuadros y medir en los 11 juegos [necesita 3]
- `PlayerDrawing`: partes de memoria con veces leídas y cuadros en que aparecen; partes vistas en < N cuadros se marcan dudosas (no se borran).
- Corrida en los 11 juegos (sobre todo Three Weeks, Draconus, JSW, Saboteur 2, Exolon), 1000–2000 cuadros, de a uno por el candado. Tabla: partes encontradas, ¿incluye la zona de color?, ¿hay máscara?, ¿hay cuadros de animación distintos?, juegos "sin corte".
- Capturas: pantalla con las escrituras de cada parte resaltadas, y la memoria de cada parte dibujada como gráfico (1 bpp, ancho probado 1–4 bytes) para ver a ojo que es el jugador. Es la prueba de aceptación.

### Resultado de la fase 4 (2026-12-22)
**Seguimientos de revisión:** `coloured-boxes` pasa a `provided` en `zx-trace` (tools/map lo declara; la suite incluida tools/map compila y pasa). Test nuevo: la subida pasa por una rutina distinta y para `TOO_BIG_OR_SPARSE` debajo de la escena.
**Unión:** `WholeDrawing(fewFrames)` (`add(frame, PlayerDrawing, Box)` dentro de `onFrameEnd`; `parts()` → `Part(from, to, reads, frames, writtenThisFrame, doubtful)`, frames = lo más que se vio un byte del tramo, dudosa si < fewFrames; `frames()` → `Seen(frame, stop, drawing, colourBox, coverage())`; `stops()`). `PlayerDrawing` guarda las lecturas por dirección (ralo) y `drawing()` (ScreenPatch del objeto, con `box()`/`forEach`). Tests: `TheFramesJoinIntoTheWholeDrawingTest` (5).
**Accesos opcionales en TraceListener** (default apagados, tests en `AReplayedFrameKnowsWhoReadAndDrewTest`): `stackData` (PUSH/POP cuentan como accesos: sprite movido por la pila) y `operandsRead` (operandos inmediatos como lecturas: sprite compilado).
**Medición** (`MeasureWholeDrawing`, tag games; detalle y tabla en `~/detodo/spectrum/investigacion/tools/dibujo-jugador/RESULTADOS.md`): con la zona de color se encuentra al jugador en 6/11 con `stackData` (Renegade y Jack sólo con él); 0 en Three Weeks (zona = código; dibuja a un búfer que se copia entero), Exolon (la zona no se lee en 1500-2500), Draconus y Switchblade (la zona se lee pero el dibujo va por otro búfer). `operandsRead` no rescata ninguno y agrega ruido. Sin pedir la zona ("box only") encuentra en los 11 pero mayormente `NO_CUT`. Abu Simbel: 30/30 cuadros con objeto de una fila (llamada por fila: riesgo confirmado). Búsqueda 0,1–0,2 ms/cuadro (árbol ≤ 572): no se optimizó el re-merge.
**Umbrales:** ninguna caja de color supera 8×48 (máx. Draconus 21×41 px); la forma derivada (mediana ×1,5) dio igual que lift en los 11 → se queda lift.
**Pendiente para decidir:** encender `stackData` por defecto; ancla alternativa cuando la zona no se lee en el tramo (seguir copias: zona → búfer, o "box only" con corte); regla contra la llamada por fila.

## Fase 5 — Mostrar y exponer [necesita 4; hacer después de rebase sobre el otro agente]
- En la ventana del mapa, "What it found": el dibujo completo (lista de partes, botón para ver cada una).
- Como dato: rol en `coloured-boxes` (`PlayerDrawingSource` o parecido) para que otros plugins lo pidan sin depender de tools/map.
- Única fase que toca `ByColour`: mínimo y coordinado.

## (Sólo si hace falta) Fase N — Cambio en el núcleo
Si para leer el SP/PC por instrucción o las lecturas de memoria hubiera que tocar oozx core, se aísla acá y **necesita la firma cerco de Fernando**. Hoy se espera que no haga falta (TraceListener ya ve cada instrucción).

## Paralelismo
- 1 y 2 en paralelo (2 con un árbol falso). 3 después de ambas. 4 después de 3. 5 al final.
- Fase 0 puede ir junto con escribir los tests de 1.

## Riesgos
- Juegos que dibujan con la pila (PUSH a pantalla) o salen de rutinas con JP: el seguimiento por SP los cubre si la pila re-apuntada se reconoce; probar con Saboteur 2 y Exolon.
- Un solo dibujante sin llamadas por objeto (límite excluido).
- Lecturas que no son gráfico (tablas de posición, variables del jugador) entran en la unión: separarlas por "leída por el nodo que escribió pantalla con ese valor" queda como mejora; en fase 4 se miden y se marcan.
- Costo de anotar cada lectura: medir; si pesa, anotar sólo dentro de cuadros con caja de color.

## Preguntas abiertas
1. ¿Arreglar `TraceListener` (recomendado) o tracker nuevo si algún test fija el conteo viejo?
2. Umbrales de lift (8 celdas × 48 filas, 20 %) para juegos con jugador grande (Three Weeks): ¿los dejamos fijos o los ajusta la caja de color?
3. ¿Las lecturas de no-gráfico (variables) se filtran ya en fase 3 o sólo se marcan?
4. ¿Dónde mostrar en la ventana: lista o miniaturas?

## Aprobación (Fernando, 2026-12-22)
Aprobado con estas respuestas a las preguntas abiertas:
1. Arreglar la pila de TraceListener para que siga por el SP; si algo depende del conteo viejo, tracker nuevo al lado.
2. Umbrales de lift (8 celdas × 48 filas, 20 %) como punto de partida; ajustar con la caja de color solo si el jugador es más grande. Se mide en la fase 4.
3. Las lecturas que no son dibujo se marcan, no se filtran.
4. En la ventana: lista de zonas con cuántas veces se leyó cada una; miniaturas más adelante.
