# Cajas por color: plan

Fuente nueva para el mapa: pasar el RZX por la maquinaria de Spec256 con un `.gfx` sintético que etiqueta zonas de memoria y leer de qué color sale cada píxel. Con eso se arma una caja exacta por etiqueta y se elige al jugador por las teclas. Después se busca la celda de memoria que encaja con esa caja.

Evidencia: `~/detodo/spectrum/investigacion/tools/sombra-spec256/` (RESULTADOS.md, Taint.java, jugador2.py, evaluar.py, barrer.py, bits.sh), `wiki/workshop/taint-por-pasadas.md`, `wiki/plans/taint-como-spec256-analisis.md`, `wiki/plans/spec256-cpu-generado-analisis.md`.

Política: primero arreglar lo existente. KeyFlow no se saca: esto es una fuente más que alimenta a los mismos consumidores.

## Cómo funciona (resumen)

1. **Etiquetas de un bit.** Cada pasada etiqueta 8 zonas: la zona k va al plano k. La memoria sin etiqueta lleva el byte de la máquina en los 8 planos, así las máscaras dejan pasar las etiquetas. Se usan `LockstepZ80`, `Planes` y `Rules` de `devices/spec256` tal cual, con operaciones bit a bit simples y las operaciones niveladas apagadas.
2. **Color por frame.** Se lee `Spec256Peripheral.colourIn` en cada frame. Cada bit encendido marca una etiqueta, y con eso se arma una caja exacta por etiqueta y por frame.
3. **Jugador por teclas.** Se elige la etiqueta cuya caja se mueve como dicen las teclas del RZX. Las teclas salen solo del RZX, nunca se inyectan. Un frame sin lectura de joystick o teclado conserva el último valor leído.
4. **Puente celda → caja por valor.** Igual que ScreenAxis: borde = a·v + b. Las escalas son 1, 2, 8, 3 y 3/2 (agregar 3 y 3/2). Tolerancia de ±2 px, vuelta del byte, y se permite un b distinto por pantalla.
5. **Desempate entre celdas que encajan igual** (original contra copias). Se prueba en este orden y nunca se decide por el ajuste:
   1. la celda que escriben las teclas (KeyFlow tecla→celda; la regla de HeldAnswer de preferir lo que eligen las teclas);
   2. la que cambia primero (la fuente va antes que la copia);
   3. la que nunca deja de seguir al jugador (las copias de trabajo compartidas toman posiciones de enemigos).
6. **Salida.** Se agrega como fuente extra para Landed/LandedLine (cajas), OnScreenPairs, ScreenAxis, PlayerAndRoom/PlayerPosition y LiveMap.

## Decisiones de diseño

- **Dónde vive.**
  - En `libs/zx-map-techniques` va un rol nuevo, p. ej. `ColouredBoxes`/`BoxesByTag` ("dame las cajas por etiqueta por frame para esta grabación"), junto con la lógica pura que no depende de Spec256: elegir al jugador, el puente por valor y el desempate.
  - La implementación que corre Spec256 va en `devices/spec256` (el plugin responde el rol), o en un módulo de análisis que dependa de `devices/spec256`.
  - La lib no depende del plugin. No se usan estáticos.
  - Si el rol tiene que quedar en la superficie del core (oozx), hace falta la firma de cerco de Fernando. Lo preferido es evitarlo: rol dentro de zx-map-techniques y cableado en `tools/map`.
- **Offline, no en vivo.** LiveMap reconstruye cada 0,5 s y esto cuesta entre 20 y 35 s. Se corre en segundo plano sobre la grabación acumulada y el resultado se guarda en caché por juego (huella del juego + largo de la grabación). LiveMap lo consume cuando ya está.
- **Zonas.** Primera pasada con zonas de 1 KB (RAM 48 KB = 6 pasadas de 8 zonas). Se bisecciona solo dentro de la zona que ganó, hasta llegar al byte. Para retocar, tramos cortos de 1500 a 3500 frames en lugar del RZX entero.
- **Memoria.** Regla de los 2 GB: candado flock para JVM pesadas y una sola corrida pesada a la vez.

## Fases

| Fase | Objetivo | Paralelo | Cerco |
|------|----------|----------|-------|
| 0 | Arnés de medición | — | no |
| 1 | Elegir al jugador y armar cajas (lógica pura) | con 2 | no |
| 2 | Puente por valor (escalas 3 y 3/2, b por pantalla) | con 1 | no |
| 3 | Desempate en tres pasos | después de 2 | no |
| 4 | Productor Spec256 (pasadas, zonas, bisección) | con 1-3 | no (cerco solo si el rol sube al core) |
| 5 | Conectar a los consumidores y a la caché | después de 3 y 4 | no |
| 6 | Medir en los 6 juegos problema y en un set corto | después de 5 | no |
| 7 | (Opcional) Seguidores en la CPU generada (≈2x) | después de 6 | no |

### Fase 0: arnés de medición
- Extender `ciclo.sh` / `xy-dadas.tsv` con la columna "fuente" (KeyFlow / color / ambas) y el tiempo por juego.
- Corregir la nota de Switchblade: 5D01 a 1,5 px por unidad, o 5D2A a 3 px por unidad (las dos valen).
- Fijar la línea base actual de los 6 juegos problema.

### Fase 1: jugador y cajas (TDD, sin emulador)
- Tests con colores sintéticos por frame: caja por etiqueta, etiqueta mezclada, frames sin lectura de teclas (conserva la última).
- Elegir la etiqueta por coincidencia con las teclas, reusando MovedByKeys / GovernedByKeys donde se pueda.

### Fase 2: puente por valor
- Arreglar primero ScreenAxis: agregar las escalas 3 y 3/2, la tolerancia de ±2 px, la vuelta del byte y b por pantalla.
- Test: escala de Switchblade (las dos variantes de la Fase 0).
- **Hecho (decisión):** las cajas por color se miden en **píxeles**, aparte, con el objeto `PixelLines` (`fit(valores, px)`, `fitByScreen(valores, px, pantallas)`; `PixelLineTest`). Escalas: las de siempre más 3/2 y 3 (y negativas); en columnas quedan 3/16 y 3/8 (`Line.OF_THREE_BY_COLUMNS`) pero el eje por columnas **no** las prueba, así que lo que dice hoy no cambia. Perillas en `ScreenAxis`: `pixels.tolerance` = 2, `pixels.screen.samples` = 8, `pixels.screen.gain` = 0,1. Vuelta del byte: solo cuando la línea elegida deja el valor fuera de la pantalla por la derecha, se prueba v−256. b por pantalla: misma pendiente que la b única; pantallas con menos de 8 cambios conservan la b única; se toma solo si gana al menos 10 % de los cambios.

### Fase 3: desempate
- Tests unitarios por paso. Un test asegura que el ajuste nunca desempata.
- Usar KeyFlow y HeldAnswer existentes. "Cambia primero" y "nunca deja de seguir" se calculan sobre la historia de las celdas candidatas.
- TieBreak (`colour/TieBreak`) solo ve celdas con ajuste igual: la fase 5 tiene que tratar como empate los ajustes cercanos (dentro de la tolerancia de la fase 2 o con proporción casi igual) para que Draconus ED80 contra 63BD llegue al desempate.

### Fase 4: productor Spec256
- `.gfx` sintético con etiquetas de un bit, operaciones niveladas apagadas y lectura de `colourIn` por frame.
- Pasadas de 1 KB y bisección. Tramos cortos para retocar.
- Portar desde `Taint.java` del prototipo.
- Test con un RZX real chico (Three Weeks): la etiqueta del jugador cae en la zona de 6CB6.

### Fase 5: conexión
- El rol se resuelve en `tools/map` y corre en segundo plano con caché por juego.
- Alimenta LandedLine, OnScreenPairs, ScreenAxis y PlayerPosition como fuente extra. Cuando la fuente de color y KeyFlow no coinciden, se registra el desacuerdo; no se pisa.
- Tests con RZX reales:
  - Three Weeks: 6CB6 (original) le gana a 6CBF (copia).
  - Draconus: ED80 le gana a 63BD en el desempate.
  - Renegade: BF0F/BF10 contra los lugares de enemigos.
  - Saboteur 2: 96D3/96D4, descartando el falso 664E.
  - Switchblade: la escala correcta.

- **Hecho (decisiones, 2026-12-21, sin Fernando):**
  - Rol `colour.ColouredBoxes` (`@RoleInterface`) en `zx-map-techniques`: `of(File rzx, from, to)` → `BoxesByTag<String>` (etiqueta = zona, `~` = complementada). La lib toma `framework-api` solo como `provided` (quien use la lib no recibe el framework). Sin cambios en el core.
  - Lo responde `devices/spec256` con `tags.Spec256ColouredBoxes` (registrado por el procesador; RAM 4000-FFFF en zonas de 1 KB, 1 hilo). `devices/spec256` pasa a depender de `rzx` en compilación (abre el archivo con `RzxSession`; `rzx` está en `crystal.carry`). `tools/map` no depende de `devices/spec256` (solo en test).
  - Lógica pura en la lib: `colour.PlayerCells` (jugador por teclas probando `ControlKeys.USUAL` = Kempston, QAOP, cursor, Sinclair 1 y 2, y además cada par de teclas sostenidas como izquierda/derecha, porque Three Weeks usa Q/W; ajuste `PixelLines` (ahora público) por celda contra el borde izquierdo/superior; empates cercanos → `TieBreak`). Perillas con motivo en el código: `TIE` = 0,1 de los cuadros (empate cercano), `LEAST` = 0,7 (se le pide solo a la mejor; un empate puede quedar debajo), `VALUES` = 4, `MOST_TIES` = 8 (TieBreak es cuadrático), `DELAY` = 2. Empate que queda: gana la línea más simple (como PixelLines), no la que ajusta más.
  - `tools/map`: `ByColour` (segundo plano, hilo de baja prioridad, uno a la vez, de nuevo solo cuando se jugó el doble; desde 1500 cuadros; tramo = últimos 1000; necesita 600 MB libres de heap) y `ColourCache` (`~/.oozx/map/colours`, clave = huella SHA-256 de la instantánea inicial + tramo; guarda las cajas, que es lo caro). Memoria y teclas del tramo: se vuelve a reproducir la grabación (RAM 5B00-FFFF por cuadro). keyWritten = respuesta de `KeysFollowed` (KeyFlow).
  - `LiveMap`: solo pregunta si `Twins.colouredBoxes()` dice quién responde (por defecto nadie, así los tests de LiveMap no corren Spec256); `MapFrame` usa `Plugins.found(ColouredBoxes.class)`. Lo que dice se agrega a `leapsTold()` ("by colour …: agrees with the map / differs from the map's …"); nunca cambia la elección.
  - Medido (cuadros 1500-2500): Three Weeks, 8 zonas, 17 s: 6CB6 (empata 6CBF) / 6CB7 (empata 6CC0, misma historia: gana la dirección menor). Draconus, 8 zonas, 14 s, y RAM entera (48 zonas, 1 hilo, como lo pide LiveMap), 69 s (gana la zona 8000-8400, el sprite queda partido; 63BD ajusta 0,72 y ED80 0,69, empate): X ED80 (empata 63BD, gana por "cambia primero"), Y ED81 (empata 63BC).
  - Revisión: arreglo genérico de la regla 3 (`TieBreak(jitter)`, `CellHistory.breaksWith(track, jitter)`): un paso de la caja de hasta la tolerancia del ajuste (2 px) en un eje no es paso en ese eje (el sprite animado sube y baja, el jugador no se mueve). Antes Draconus Y daba 63BC (la copia de trabajo que sigue al dibujo); ahora ED81. Sin perillas por juego; `new TieBreak()` sigue con jitter 0 (tests de la fase 3 iguales).
  - Revisión: etiquetas como objeto `colour.ZoneTag(from, to, bank, complemented)` (texto `~B700-BB00` solo en la caché, mismo formato); `ByColour` guarda su hilo, `stop()` lo interrumpe y nada se guarda ni se dice después; los pares de teclas sostenidas solo se prueban con hasta 12 teclas.
  - **A medir en la fase 6** (valores elegidos sin medir): `TIE` 0,1, `LEAST` 0,7, `MOST_TIES` 8, desempate final por la línea más simple, jitter = tolerancia (2 px), tramo 1000 cuadros, `FIRST` 1500.
  - Pendiente: Renegade, Saboteur 2, Switchblade (fase 6); bisección (no se usa todavía: la zona de 1 KB alcanzó en los dos).

### Fase 6: medición
- Primero los 6 juegos problema. Después un set corto (unos 10 a 15 juegos), no horas de corrida.
- Tabla de aciertos y tiempos, comparada con la línea base.
- **Medido (2026-12-22, sin Fernando).** Como lo pide LiveMap: RAM entera en 48 zonas de 1 KB, 1 hilo, cuadros 1500-2500 (`FIRST` y tramo de hoy); sin KeyFlow (keyWritten vacío) y con KeyFlow (las celdas `teclas:leidas` de cc0). Datos en `investigacion/tools/mapas/sala/resultados/cc6/` (`resumen.tsv`; `t` = sin KeyFlow, `k` = con KeyFlow, `d` = 3000-5000, `j0/j1/t05/m16` = perillas).

| juego | verdad | color X/Y | empates x/y | seg | coincide con el mapa (Vivo) | contra hoy |
|---|---|---|---|---|---|---|
| Saboteur | 9C41/9C40 | 5C01!/7138! (etiqueta equivocada, 11 pasos) | 8/8 | 60 | no | peor |
| Switchblade | 5D01/5D00 | 5D2A(=)/6071!; con KeyFlow 5D01/5D00 | 2/8 | 95 | no (Vivo 6646!/602C!) | mejor con KeyFlow |
| Three Weeks | 6CB6/6CB7 | 6CB6/6CB7 | 2/8 | 108 | X sí, Y no (6CC0!) | mejor |
| Draconus | ED80/ED81 | ED80/ED81 | 2/2 | 110 | no (Vivo 63BD/63BC, la copia) | mejor |
| Renegade | BF0F/BF10 | -/BF00! (KeyFlow no dice) | 0/5 | 156 | no | peor; en 3000-5000 BF0F/BF10 (mejor) |
| Saboteur 2 | 96D3/96D4 | ninguna | - | 57 | - | peor |
| Abu Simbel | 976E/9786 | ninguna | - | 70 | - | peor |
| Exolon | 82F5/82F6 | 82F5/82F7!; con KeyFlow 82F5/82F6 | 1/8 | 80 | sí con KeyFlow | igual |
| Jack the Nipper II | 88E2/88E3 | 88E2/88E3 | 1/1 | 71 | Y sí, X no (BDED!) | mejor |
| JSW | 85D3/85CF | ninguna | - | 53 | - | peor |
| King's Valley | F275/F273 | F275/F243!; con KeyFlow F275/F273 | 3/3 | 92 | no (Vivo F181!/F180!) | mejor con KeyFlow |

Con KeyFlow (como lo corre LiveMap): 6 de 11 bien en los dos ejes (Switchblade, Three Weeks, Draconus, Exolon, Jack, King's Valley), 5 mal o sin respuesta. Vivo acierta 3 (Saboteur, Exolon, JSW). Teclas (cc0) acierta 10 de 11; el color no le gana a Teclas en ninguno.

- **Fallas y causas (no hay arreglo genérico chico; solo se documenta, el código no cambió):**
  - Sin respuesta (Saboteur 2, Abu Simbel, JSW, también en 3000-5000): ninguna etiqueta sigue las teclas (Abu Simbel: la mejor, D400, 0,43 de 190 pasos; Saboteur 2 y JSW, ninguna ≥ 0,4). Lo más probable: etiquetas mezcladas (la zona de 1 KB tiene el dibujo del jugador y el de enemigos u otro objeto, la caja junta las dos). Lo resuelven la bisección (pendiente) o la etiqueta por momento de lectura (idea de Fernando).
  - Etiqueta equivocada con pocos pasos (Saboteur 1500-2500: FC00, 0,91 de 11 pasos; el jugador casi no se mueve en ese tramo). `Agreement.beats` mira primero la proporción; con 8 pasos mínimos una etiqueta casi quieta gana. En 3000-5000 sale bien la etiqueta (EC00, 0,85 de 382) y Y = 9C40.
  - Celda en columnas (Saboteur X, 3000-5000): 9C41 ajusta solo 0,41 a 8v+15 (con ±2 px; la posición fina está en otra celda), queda bajo `LEAST`. Un arreglo sería tolerancia de una unidad para escala 8, pero `PixelLines` lo comparte `ScreenAxis` (cambiaría el mapa): no se tocó.
  - Scroll / pocos cuadros (Renegade 1500-2500: 366 cuadros con caja, mejor X 0,60): en 3000-5000 sale BF0F/BF10.
  - Desempate de Y sin KeyFlow (Switchblade, Exolon, King's Valley, Renegade): la verdad está en los empates pero "cambia primero"/"sigue siempre" eligen otra. Con KeyFlow (regla 1) sale bien.
- **Perillas:** `TIE` 0,05 y `MOST_TIES` 16 no arreglan ninguna (16 empeora Switchblade Y: 5B50). Jitter 0 rompe Draconus Y (63BC); 1 y 2 dan lo mismo en los 11. `LEAST` 0,7 solo importa en Saboteur X (0,41). Tramo: 2000 cuadros desde 3000 arreglan Renegade y la etiqueta de Saboteur; `FIRST` 1500 con 1000 cuadros es corto para los juegos lentos.
- **Vaivén con sprites lentos (Renegade, Saboteur 2, Switchblade):** jitter 0/1/2 no cambia ninguno de los tres; sus fallas vienen de otro lado (arriba). No se ve daño del margen de 2 px.
- **Costo:** 53-156 s por juego (1000 cuadros, RAM entera); con caché de cajas, 2-9 s.
- **Recomendación (decisión para Fernando):** el mapa **no** adopta la elección por color en general. Sí cuando: (a) el color responde con KeyFlow dentro de los empates del eje (regla 1 aplicada) y (b) Vivo elige una celda que está entre los empates del color pero no es la elegida (copia: Draconus 63BD, Three Weeks 6CC0) o Vivo no tiene línea. Con eso se ganan Draconus, Three Weeks, Jack, Switchblade y King's Valley sin perder ninguno de los medidos. Sin KeyFlow, solo registrar. Antes de más: subir el tramo a 2000 cuadros (o desde 3000) y exigir más pasos o pesar la proporción por los pasos en `Agreement.beats`; después bisección o etiqueta por momento de lectura para las mezcladas.

### Fase 7 (opcional)
- Seguidores en la CPU generada, a partir de `spec256-cpu-generado-analisis.md`.

## Riesgos
- **Costo:** entre 20 y 35 s por juego. Por eso corre en segundo plano, con caché y tramos cortos.
- **Memoria:** JVM pesadas. Se aplica la regla de los 2 GB y el flock.
- **Etiquetas mezcladas:** cuando un sprite se compone desde varias zonas, la caja junta etiquetas. Se resuelve con bisección y con la coincidencia de teclas sobre combinaciones de bits.
- **Juegos con scroll:** la caja es relativa a la pantalla y b cambia. El b por pantalla cubre parte; hay que medirlo.
- **Sprites generados por código:** si no hay datos gráficos que etiquetar, no hay color. La caja queda vacía y la respuesta queda en KeyFlow.
- **Atributos:** el color sale de los planos de píxeles; hay que asegurar que los atributos no ensucien la caja.

## Preguntas abiertas para Fernando
1. ¿El rol de cajas por color queda en `zx-map-techniques`, cableado en `tools/map` y sin cerco, o lo querés en la superficie de oozx?
2. ¿Dónde va la caché: junto a los datos por juego (plan el-juego) o en el JSON de `tools/map`?
3. Cuando la fuente de color y KeyFlow no coinciden, ¿solo se registra o gana alguna?
4. ¿Qué juegos van en el set corto amplio?

## Aprobación (Dodo, por pedido de Fernando, 2026-12-21)

Fernando pidió aprobarlo y empezarlo en su ausencia. Respuestas conservadoras a las preguntas abiertas (revisables):
1. El rol queda en `zx-map-techniques`, sin superficie nueva en oozx (sin cerco).
2. Caché en `tools/map` por ahora (el plan el-juego está en pausa); se mueve a los datos por juego cuando se retome.
3. Si la fuente de color y KeyFlow no coinciden: solo se registra; la fase 6 mide y decide.
4. Set corto: JSW, Exolon, Jack the Nipper II, King's Valley, Abu Simbel (medidos antes, rápidos).
Nota: el plan se escribió sin leer el código; cada fase verifica nombres y ubicaciones antes de implementar.

## Paralelismo (pregunta de Fernando, 2026-12-21)
Hoy los 9 procesadores de Spec256 corren en el mismo hilo, por instrucción (LockstepZ80); paralelizar por instrucción no conviene.
- **Fase 4:** correr en paralelo las tandas independientes (8 zonas por corrida) en hilos de una misma JVM, respetando la regla de memoria.
- **Fase 7:** la máquina graba por cuadro registros y accesos por instrucción; los 8 seguidores repiten el cuadro cada uno en su hilo leyendo esa grabación (se combina con los seguidores en CPU generada).

## Correcciones de la fase 0 (verificado contra el código, HEAD 37d990a)

- **`colourIn`**: está en `Planes.colourIn(bank, offset, pixel)`; `Spec256Peripheral.colourIn` solo delega (`planes.colourIn`). Cualquiera de los dos sirve; el prototipo `Taint.java` usa el del periférico.
- **`Landed` no existe**: es solo `LandedLine` (`libs/zx-map-techniques/.../techniques/LandedLine.java`).
- **KeyFlow no está en `zx-map-techniques`**: vive en `libs/zx-trace` (`com.fpetrola.z80.analysis.KeyFlow`), y `zx-trace` depende de `zx-map-techniques`, no al revés. La lógica pura de la fase 3 (desempate "la que escriben las teclas") no puede llamar a KeyFlow: tiene que recibir su resultado como hechos del `Blackboard` (como hoy `MovedByKeys`/`PlayerByKeys` con `KeyedTrace`) o resolverse en `tools/map`.
- **`HeldAnswer` está en `tools/map`** (`com.fpetrola.oozx.speccy.tools.map.HeldAnswer`, package-private, junto con `KeysFollowed` y `LiveMap`), no en la lib. La regla "preferir lo que eligen las teclas" se reusa desde ahí (fase 5) o se baja a la lib si la fase 3 la necesita.
- **Escalas del puente**: están en `Screen.Line.SLOPES` (`libs/zx-map-techniques/.../Screen.java`), solo potencias de 2 (±1, 1/2, 2, 1/4, 4, 1/8, 8) y empaquetado; `ScreenAxis` y `OnScreenPairs` las usan. Las columnas están en **unidades de 8 px** (bytes) y las filas en píxeles: la X de Switchblade (3 px por unidad de 5D2A, 1,5 por unidad de 5D01) en columnas es 3/8 y 3/16, no 3 y 3/2. La fase 2 tiene que decidir si la caja por color se mide en píxeles (con escalas 3 y 3/2) o en columnas (con 3/8 y 3/16).
- Existen tal cual: `LockstepZ80`, `Planes`, `Rules`, `Alignment`, `Spec256Peripheral` (`devices/spec256/.../spec256/`); `ScreenAxis`, `OnScreenPairs`, `LandedLine`, `PlayerAndRoom`, `PlayerPosition`, `MovedByKeys`, `GovernedByKeys`, `PlayerByKeys`, `RoomCell`, `WaysOut` (`libs/zx-map-techniques/.../techniques/`); `LiveMap` (`tools/map`). `tools/map` ya depende de `zx-map-techniques`; no depende de `devices/spec256`.
- **Sexto juego problema**: el plan nombra cinco (Three Weeks, Draconus, Renegade, Saboteur 2, Switchblade). Se tomó **Saboteur** (posiciones empaquetadas, de la tabla de `taint-por-pasadas.md`).
- **Arnés**: no se agregó columna a `xy-dadas.tsv` (unos 20 scripts lo leen con `read s x y r` y la quinta columna se pegaría a la ruta). La "fuente" y la nota de Switchblade van en `xy-dadas-notas.tsv`; la lista de la línea base es `cajas-color.tsv` (mismo formato, sirve como `LISTA=` de los scripts viejos); el arnés es `linea-base.sh` + `resumen-base.py`, todo en `investigacion/tools/mapas/sala/`.
- **Switchblade**: se dejó 5D01/5D00 como verdad, con la escala anotada (1,5 px por unidad; equivalente 5D2A a 3 px).

## Opcional: un solo procesador de 64 bits (bit slicing) en vez de 8 seguidores (idea de Fernando, 2026-12-21)
Registros y memoria con 8 bytes (uno por plano) en un `long`; cada instrucción opera los 8 planos a la vez:
cargas/guardados/bloques = mover 64 bits; AND/OR/XOR/CPL directos; rotaciones con máscara y acarreo de 8 bits (uno por plano);
sumas/restas por carriles (SWAR); saltos y direcciones de la máquina como hoy; lecturas de tablas con valor propio = 8 lecturas sueltas;
DAA y banderas por plano caso por caso. Las reglas de alineación (letra T, IN, F después de IN) se mantienen.
Podría generarse con el generador del procesador generado (variante de 64 bits del `switch`).
Verificación: comparar instrucción por instrucción contra los 8 seguidores actuales sobre varias grabaciones.
Alternativa a la fase 7; antes de elegir, una investigación corta que estime la ganancia de cada una.

## Mejora posterior a la fase 4: etiqueta por momento de lectura (idea de Fernando)
Ver wiki/workshop/taint-por-pasadas.md. Escribir en los planos, en el instante en que la máquina lee un byte de dibujo, el número
de la llamada de dibujo actual; separa instancias que comparten dibujo. Se evalúa tras la fase 6.

## Después de la bisección (2026-12-22, autónoma, sin commit)
Arnés `MeasureColoursBisection` con KeyFlow (`lista-con-keyflow.tsv`), RAM entera con bisección, tramos 1500-2500 (el que usa LiveMap hoy) y 3000-5000. Datos en el scratchpad de la sesión (`bis.tsv` = antes; `bis-3000.tsv` = 3000-5000 antes de los arreglos; `fin-1500.tsv`, `fin-3000.tsv` = después).

Cambios que quedan (TDD, rojo visto en cada uno):
- **Celda de columnas (`PixelLines.withinTheStep`, solo `PlayerCells`):** una línea de paso mayor a un píxel (8 * v) dice en qué columna está la caja, no dónde dentro: la caja puede estar desde donde la pone la línea hasta el final del paso (más la tolerancia). Causa medida en Saboteur 2: la caja se mueve 16 px cada dos columnas (v par en 8v+16, v impar en 8v+8) y 254/255 dan la vuelta a la izquierda; con ±2 px solo ajustaba la mitad (0,51). `ScreenAxis` no cambia (sigue al píxel). Arregla X de Saboteur 2 (96D3) y de Saboteur (9C41, que la fase 6 dejaba en 0,41).
- **Columna empaquetada en una dirección, solo en X:** JSW 85D3 es el byte bajo de una dirección de atributos: x = 8 * (v & 31) + 8 en todos los cuadros (las filas cambian los bits altos). Dentro del paso se prueba también esa línea (`Line.PACKED` por columnas de 8), la última, nunca para la Y (`rowsWithinTheStep`; en 3000-5000 sin esto salía 8102 como fila).
- **Acuerdo pesado por los pasos (`Agreement.weighed`, cota inferior de Wilson, `SURE` = 1,96):** 10 de 11 pasos (0,62) pierde contra 85 de 100 (0,77). `least` y `fewestSteps` siguen sobre la proporción. Arregla la etiqueta de Abu Simbel en 1500-2500 (D300-D380 de 37 pasos en vez de D500-D580 de 10: Y = 9786) y la de Draconus en 3000-5000 (antes C100-C180 de 20 pasos).
- **Eje quieto sin respuesta (`PlayerCells.still`):** si ninguna línea ajusta más cuadros que una celda que nunca cambia (la caja en su lugar de siempre, con la tolerancia), ese eje no se responde. Causa: Three Weeks 3000-5000, la parte de arriba de la caja queda en 88 en 1959 de 1962 cuadros y 5C01 (v / 4 + 86, un contador lento) "ajustaba". Lo mismo es la Y de Saboteur 2 en 1500-2500: 5C79 ajustaba 476 de 476 porque la caja no se movía en Y (por eso perdía 96D4; en 3000-5000, donde sí se mueve, sale 96D4). Una versión con margen `TIE` le quitaba a Three Weeks la Y buena en 1500-2500: quedó la estricta.

Cambio que **no** queda: tramo de 2000 cuadros desde 3000 (`ByColour.FIRST`/`STRETCH`). Con los arreglos de arriba gana Saboteur (9C41/9C40) y la Y de Saboteur 2, pero pierde en tres: JSW Y (sin respuesta), Abu Simbel X (5BFE en vez de 976E) y Three Weeks Y (sin respuesta: el jugador no cambia de piso en ese tramo). Siguen 1500 y 1000 cuadros.

| juego | verdad | antes 1500-2500 | después 1500-2500 (vivo) | después 3000-5000 | s (cajas en caché) |
|---|---|---|---|---|---|
| Saboteur 2 | 96D3/96D4 | -/5C79! | 96D3/- | 96D3/96D4 | 2 |
| Abu Simbel | 976E/9786 | 976E/976E! | 976E/9786 | 5BFE!/9786 | 2 |
| JSW | 85D3/85CF | -/85CF | 85D3/85CF | 85D3/- | 2 |
| Draconus | ED80/ED81 | ED80/ED81 | ED80/ED81 | ED80/ED81 | 4-7 |
| Three Weeks | 6CB6/6CB7 | 6CB6/6CB7 | 6CB6/6CB7 | 6CB6/- | 6-10 |
| Renegade | BF0F/BF10 | -/BF00! (fase 6) | BF0F/BF00! | BF02!/BF00! | 3-5 |
| Saboteur | 9C41/9C40 | 5C01!/7138! (fase 6) | -/6B33! | 9C41/9C40 | 2-3 |

Falta: Renegade Y (BF10 está en los empates, gana BF00 por el desempate; en 3000-5000 también la X), Saboteur en 1500-2500 (el jugador casi no se mueve: X sin respuesta, Y falsa 6B33), Abu Simbel X en 3000-5000 (5BFE, 976E fuera de los empates). Tiempo sin caché: como la fase 6 más la bisección (1-3 min por juego); con las cajas en caché, 2-10 s.
