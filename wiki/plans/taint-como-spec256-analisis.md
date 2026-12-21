# El taint de teclas visto desde Spec256

Análisis, sin cambios de código. Pregunta: qué se puede copiar de Spec256 (o de su idea) para que la info de "dónde está el jugador" llegue a la pantalla sin perderse, y qué errores comete hoy nuestro taint. No reemplaza teclas→coords: busca una mejor fuente de "reach" / "dónde aterriza".

## 1. Cómo propaga Spec256

`devices/spec256/.../LockstepZ80.java`: 8 Z80 seguidores, cada uno con su copia de memoria (un plano de bits, `Planes.java`) y registros. Antes de cada instrucción `Alignment.Aligned.now()` les copia el PC (y por defecto SP y flags menos el carry, `Alignment.BY_DEFAULT = "1PSs"`); después **re-ejecutan la misma instrucción** sobre sus datos (`takenByAll`, l.188).

- **No hay reglas por instrucción.** Aritmética, lógicas, rotaciones, tablas, LDIR/LDI desenrollados, código automodificado, pila, buffers de cualquier ancho: todo lleva el dato porque *es* la misma ejecución. Nunca hubo que "parchar un caso".
- **Control de flujo:** lo decide la máquina (PC forzado). El seguidor nunca diverge; si un salto dependía del color, el seguidor igual va por donde fue la máquina.
- **Direcciones:** con `T` (l.43 de Alignment) o cuando la máquina apunta a una imagen (`Rules#readingWhereTheMachineReads`, `Addressing.read()`), el seguidor usa los punteros de la máquina. O sea: **los planos llevan valores, no direcciones.** Dónde cae el byte lo decide la máquina.
- **IN/OUT:** el seguidor no lee puertos; se le copia el valor leído (`toldToAll`, l.120) y las flags de IN r,(C) salvo carry (`flagsToldToAll`, l.112).
- **Cómo falla (lo que ya arreglamos):** punteros que "se van" porque llevan color (→ letra T / regla de imagen); IN sin valor; F después de IN; colores ajenos (otra copia de .gfx, pantalla vieja) que no reconcilian con lo que la máquina ya dibujó (F1 de spec256-juegos-mal). Todos los fallos están en el **borde** entre la máquina y el seguidor (sincronización/estado inicial), nunca en "la instrucción X no propaga".

## 2. Cómo propaga nuestro taint (KeyFlow)

`libs/zx-trace/.../analysis/KeyFlow.java`: cada bit de registro/memoria lleva una máscara `long` de teclas (bits bajos) + "places" (bits altos, una por celda candidata, `PLACES = 64 - Keys.COUNT`, l.76). Reglas escritas a mano por familia de instrucción (`afterExecution`, l.408: logic, bit, rotation, arithmetic con `ripple`, load, loadPair, stack, y `union` como comodín, l.1149). Aparte, `reach()` (l.1450) mira **qué bits de los pares que forman la dirección** llevan places y los clasifica columna/fila por la posición del bit en la dirección de pantalla; `memReach`/`memArea`/`memSplit` arrastran eso por buffers; `land()`/`copiedToTheBitmap()` (l.297–330) arman cajas para `Landed` → `LandedLine`; `OnScreenPairs` prueba pares columna/fila contra los cambios de píxeles.

### Puntos donde se pierde (concretos)

| # | Dónde | Qué se pierde |
|---|---|---|
| 1 | `reach` l.1478 (`half*8+b < 13`, bit<5 → columna, resto → fila) | Supone layout de la pantalla Spectrum en la *dirección*. Buffers con otro ancho (Switchblade, filas de 30), direcciones empaquetadas (Saboteur) → eje equivocado o "squares" sin eje. |
| 2 | `reach` l.1456–1458 (`copyGap[pc] == gap`) | "Conserva el layout" se infiere por instrucción comparando el salto con el anterior. Un LDI desenrollado (Draconus) no repite gap → el primer byte no trae nada y el resto llega "sin eje". |
| 3 | `reach` l.1472 (`ofTheBuffer`) y `held` l.499 (`mixed`) | Si columna y fila vienen del mismo place, se degrada a "squares" sin eje. |
| 4 | `sizeOfTheSquares` l.1531–1546 | Solo mapas de 2/4/8 bytes por cuadro; otro tamaño → -1 para siempre. |
| 5 | `fromMemory`/`variation` l.1309–1347, l.1322 | Una lectura indexada pasa places solo en los bits que *ya se vieron variar* en esa página para ese pc: las primeras lecturas de una tabla pierden el place. |
| 6 | `union` l.1149 | Comodín: une todo lo leído a todo lo escrito. Sobre-tiñe (ruido) en lo no modelado. |
| 7 | `expire` l.1675, `stale` l.1617, stretches l.358/375 | Lo que lleva teclas caduca por tiempo (nueva lectura del teclado). Un sprite dibujado más tarde que la siguiente lectura pierde la tecla. |
| 8 | `copiedToTheBitmap` l.297–309 | La caja se cierra por "pasada" de copia; un sprite dibujado cruzando el borde de cuadro o en tiras parte la caja (`LandedLine` ya filtra `piece.share`). |
| 9 | `PLACES` l.76/l.221 | Tope de celdas candidatas (64 − teclas). |
| 10 | Diseño general | Todo el eje (columna/fila) sale de **qué bit de la dirección** tocó un place. Es una dependencia de *dirección*, y por eso cada transformación de direcciones (tablas de filas, buffers, desplazamientos, empaquetado, vuelta de byte) es un caso nuevo. |

## 3. La analogía, precisa

- Spec256 lleva **valores** por el camino de datos; las direcciones las pone la máquina. Por eso nunca pierde: no tiene que entender ninguna aritmética de direcciones.
- Nosotros necesitamos lo contrario: **qué celda decidió la dirección** (dependencia de dirección/control). Spec256 eso no lo lleva, a propósito (letra T).
- Pero hay una forma de convertir nuestra pregunta en una pregunta de valores, que es la de Fernando:

### a) Seguidor marcador de gráficos ("el píxel llegó")
Un seguidor (o 1 plano) con memoria = la de la máquina, pero con los bytes del **gráfico del sprite** cambiados por un marcador (p.ej. todo en 1, o invertidos), en modo `T` (direcciones de la máquina). Al final de cada cuadro, `pantalla_seguidor XOR pantalla_máquina` = **exactamente los píxeles que vinieron de ese gráfico**, pasen por buffer, LDI desenrollado, máscaras AND/OR, rotaciones de shift, tablas de espejo, scroll, filas de 30 o lo que sea. Gratis: caja exacta por cuadro, y por lo tanto el movimiento entre cuadros.
- Requiere saber cuáles bytes son gráfico del jugador. Fuentes: las lecturas que hace el código de dibujo que KeyFlow ya identifica (el `pc` de los `ScreenReach` con places), o los bytes cuya dirección se armó con una celda candidata (`memReach` con place).
- Falla igual que Spec256: máscaras que borran (el marcador sobrevive solo donde el sprite tiñe), XOR-sprites (sí sobrevive), datos marcados que también son tablas (por eso la regla "si es imagen" de `Rules`).

### b) Seguidor perturbado (taint diferencial de dirección)
Un seguidor con la celda candidata X = X_máquina + 1, **sin** T (usa sus propios punteros para escribir en su propia memoria). Re-sincronizar cada cuadro desde la máquina (copiar memoria/registros), perturbar, correr el cuadro, comparar pantallas: si la diferencia es la misma figura corrida 1 px (u 8 px / 1 celda) en horizontal → X es columna, con escala; vertical → fila; nada → la celda no posiciona; caos → la celda decide otra cosa.
- Esto **sí** lleva dependencia de dirección, por cualquier aritmética, porque de nuevo es re-ejecución.
- Problema: control de flujo. Con PC forzado (LockstepZ80 tal cual), si X decide una rama (clipping, borde, "¿es par?" para el sprite pre-rotado) el seguidor va por la rama de la máquina con datos ajenos → basura local. Con divergencia libre se necesita un Z80 independiente (no lockstep) que corre su cuadro solo; más simple y más robusto: es un "fork" del emulador por 1 cuadro.
- Hay que reproducir el cuadro con las mismas entradas (teclas/IN): con RZX/`Z80Replay` es directo.

### Costos
- Spec256 ya corre 9 Z80 y se banca tiempo real. (a) = 1 seguidor extra continuo (~2× CPU), o en modo análisis offline sobre el replay. (b) = 1 fork por celda candidata × eje probado, solo en los cuadros que se muestrean (no todos): p.ej. 2–3 celdas finalistas × 10 cuadros = barato. Memoria: 64K/128K por seguidor.
- Se enchufa en el análisis, no en el emulador de usuario: correr sobre `RecordedTimeline`/`Z80Replay` como hoy se corre KeyFlow.

## 4. Conclusiones

### (a) Lecciones / errores que expone Spec256
1. **Modelamos instrucciones en vez de re-ejecutarlas.** Cada regla a mano (`ripple`, `variation`, `copyGap`, `split`) es un lugar donde se cae el dato; Spec256 no tiene ninguna.
2. **Inferimos el eje desde los bits de la dirección** (punto 10): eso hace que cada buffer o layout distinto sea un caso. Spec256 nunca mira direcciones; mira dónde *terminó* el valor.
3. **Heurísticas por pc** (`copyGap`, `drewAt`, `lastRead`): asumen que una instrucción hace siempre lo mismo; el código desenrollado o compartido las rompe.
4. **Caducidad por tiempo** (expire/stale/pasadas): Spec256 no caduca nada; el dato vive mientras no lo pisen. Nuestro "frame" artificial es la causa del caso del sprite cruzando el borde de cuadro.
5. Lo que **sí** hacemos bien y Spec256 no puede: teclas → celda (control + datos) y elegir candidatas. Eso se queda.
6. Los fallos de Spec256 están en la sincronización máquina↔seguidor; si copiamos la idea, el riesgo está ahí (IN, interrupciones, paginado 128K), y ya está resuelto en `LockstepZ80`.

### (b) Opciones, por valor/costo
1. **Marcador de gráficos como fuente de `Landed` (recomendada primero).** Un seguidor `T` con los bytes del dibujo del jugador marcados; diff de pantalla por cuadro → caja exacta. Mejora: `LandedLine` (cajas sin pasar por `land()`/`copiedToTheBitmap`) y las cajas de `OnScreenPairs`. Hubiera resuelto: Draconus (buffer + LDI), Switchblade (filas de 30), frame-boundary (la caja es del cuadro de la pantalla, no de la pasada), Renegade jugador alto (caja entera, no tiras), probablemente Jack the Nipper II. Riesgo: elegir bien los bytes de gráfico; sprites armados por código (sin datos en memoria) no se marcan.
2. **Perturbación de celda con fork de 1 cuadro (verificador).** Para las 2–3 celdas finalistas que ya da KeyFlow/OnScreenPairs: X+1 en un emulador clonado, diff de pantalla → eje y escala. Mejora: reemplaza la inferencia de eje de `reach` (l.1478) y `split` como *confirmación*, no como búsqueda. Hubiera resuelto: Saboteur (empaquetado), Switchblade, vuelta de byte (perturbar en el medio del rango), Jack the Nipper II. Riesgo: la celda perturbada cambia la lógica del juego (colisión, "no puede moverse ahí") → diff vacío o raro; mitigar perturbando hacia donde el jugador ya se movió, y mirando solo el cuadro inmediato.
3. **Shadow en lockstep con PC forzado para X/Y** (lo literal de la propuesta). Más barato que fork pero diverge en ramas de clipping/pre-rotado. Lo dejaría para después de ver qué tanto falla 2.
4. **Arreglos puntuales en KeyFlow inspirados en 1–2** (no cambiar algoritmo, según "arreglar antes de cambiar"): usar el diff de 1 como test de verdad para los casos de `reach`, e ir quitando heurísticas por pc donde el oráculo muestra que pierden. Barato, mejora incremental, pero sigue siendo caso a caso.

Orden sugerido: 1 como oráculo/fuente de cajas → 2 como verificación de eje → 4 guiado por lo que muestren.

## Archivos
- `devices/spec256/src/main/java/com/fpetrola/oozx/speccy/devices/spec256/LockstepZ80.java` (reutilizable: necesita 1 seguidor, memoria marcada, `startingFrom`)
- `.../spec256/Alignment.java` (letra T = `machinesPointers`), `Rules.java`, `Planes.java`
- `libs/zx-trace/src/main/java/com/fpetrola/z80/analysis/KeyFlow.java` (reach l.1450, held l.496, land/copiedToTheBitmap l.297–330, variation l.1333)
- `libs/zx-map-techniques/.../techniques/LandedLine.java`, `OnScreenPairs.java`, `ScreenAxis.java`

## Dudas abiertas
- Cómo identificar de forma confiable los bytes de gráfico del jugador (¿lecturas del pc que dibuja con place? ¿bytes leídos con dirección teñida por la celda?).
- Si `Z80Replay` permite clonar estado completo a mitad de corrida para el fork de 1 cuadro.
- Juegos que generan el sprite por código o lo descomprimen a un buffer cada cuadro: el marcador tendría que ir en la fuente comprimida.
