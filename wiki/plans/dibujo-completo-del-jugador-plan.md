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

## Fase 1 — Árbol de llamadas por cuadro seguido por SP (TDD) [paralela con 2]
- `Invocation` (objeto): rutina de entrada, padre, SP de entrada, hijos en orden. `CallTree`: raíz por cuadro, nodo actual, `enter(pc, sp)`, `leave(sp)`, `newFrame()`.
- Tests con programas Z80 chicos: llamada simple, RST, CALL condicional, RET condicional, salida por `POP`+`JP` (sin RET), `EX (SP),HL`, pila re-apuntada (LD SP para dibujar con PUSH: no debe crear nodos falsos, se reconoce por SP fuera del rango de la pila de entrada), interrupción en medio.
- Enchufar en `TraceListener` (decisión de fase 0) sin romper los tests existentes de zx-trace.

## Fase 2 — Anotar nodo por lectura y por escritura en pantalla (TDD) [paralela con 1 usando un CallTree falso]
- Por cuadro: lecturas `(dirección, Invocation)` y escrituras en pantalla `(byte de pantalla, Invocation)`.
- Búfer que llega a pantalla: si un nodo escribe en RAM fuera de pantalla y esa dirección después se copia a pantalla en el mismo cuadro, la escritura en pantalla se atribuye también al nodo que escribió el búfer (mapa dirección-de-búfer → nodo, válido hasta fin de cuadro). Test con juego de doble búfer sintético.
- Ojo memoria: guardar sólo lo del cuadro y descartar; nada por cuadro acumulado salvo lo que pida la fase 3.

## Fase 3 — Elegir el nodo del jugador y juntar sus partes (puro, TDD) [necesita 1 y 2]
- Entrada: árbol del cuadro, lecturas/escrituras, zona del jugador y caja (por `PlayerZoneByFrame`).
- Paso a: invocaciones que leyeron la zona y que escribieron dentro de la caja (si hay varias, la que más bytes escribió dentro).
- Paso b: subir padres. Un nodo sirve si su caja de escritura ≤ 8 celdas × 48 filas y ≥ 20 % lleno. Parar al primer padre que llama a la misma rutina ≥ 2 veces (ahí cada hijo es un objeto: el jugador queda separado de enemigos aunque compartan rutina). Parámetros en un objeto `ThingShape` (no constantes estáticas).
- Paso c: todas las lecturas del nodo y sus descendientes → partes de memoria (rangos contiguos, con la cantidad de bytes leídos).
- Tests: árbol sintético "dibujar_todo → dibujar_obj ×3 → (máscara, gráfico)": da sólo las dos partes del objeto del jugador; árbol sin llamadas por objeto → informa "sin corte" (límite conocido).

## Fase 4 — Unir entre cuadros y medir en los 11 juegos [necesita 3]
- `PlayerDrawing`: partes de memoria con veces leídas y cuadros en que aparecen; partes vistas en < N cuadros se marcan dudosas (no se borran).
- Corrida en los 11 juegos (sobre todo Three Weeks, Draconus, JSW, Saboteur 2, Exolon), 1000–2000 cuadros, de a uno por el candado. Tabla: partes encontradas, ¿incluye la zona de color?, ¿hay máscara?, ¿hay cuadros de animación distintos?, juegos "sin corte".
- Capturas: pantalla con las escrituras de cada parte resaltadas, y la memoria de cada parte dibujada como gráfico (1 bpp, ancho probado 1–4 bytes) para ver a ojo que es el jugador. Es la prueba de aceptación.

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
