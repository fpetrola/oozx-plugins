# Taint por pasadas (la idea de Spec256 aplicada a encontrar al jugador)

> **Estado**: Borrador | **Creado**: 2026-12-21 | **Actualizado**: 2026-12-21
> Base: [taint-como-spec256-analisis.md](../plans/taint-como-spec256-analisis.md)

## Idea central

> **TL;DR**: Una sola sombra de etiquetas (no 8 CPUs) que viaja con los *valores*, con direcciones puestas por la máquina real, como Spec256 lleva el color. Se etiquetan zonas de memoria y se refina en varias pasadas hasta que las zonas = gráficos de sprites. Cada pasada usa lo que encontró la anterior: sprites → cuál es el jugador → celdas X/Y candidatas → confirmación por cambios.

- Spec256 nunca pierde el dato porque no modela direcciones: la máquina dice dónde cae el byte, el seguidor solo lleva qué vino.
- Lo nuestro hoy (KeyFlow) infiere el eje desde **qué bit de la dirección** tocó una tecla (`reach`, KeyFlow l.1450). Cada buffer/layout distinto es un caso nuevo (punto 10 del análisis).
- Cambio de pregunta: no "qué celda armó la dirección" sino "qué bytes de memoria terminaron en pantalla y dónde". Esa es una pregunta de valores, y la sombra la responde sin reglas por instrucción.


## Idea general: experimentar con el emulador (Fernando, 2026-12-21)

Aprovechar la velocidad del procesador para hacer una fuerza bruta ordenada: marcar o cambiar algo, correr, y mirar cómo repercute en la salida (pantalla, sonido, si el juego sigue, a qué rutina salta). En vez de deducir leyendo instrucciones, observar causa y efecto. El taint por pasadas es el primer caso.

Tres herramientas:
1. **Marcar**: etiquetas que viajan con los datos (como Spec256) → de dónde salió cada cosa.
2. **Cambiar**: una copia de la máquina con un valor tocado, uno o pocos cuadros → qué controla cada celda.
3. **Aproximar por zonas**: grupos grandes primero, refinar los que tienen efecto → de toda la memoria a pocos bytes en pocas pasadas.

| Qué buscar | Qué se marca o cambia | Qué se mira |
|---|---|---|
| Sprites | memoria por zonas (etiquetas) | qué llega a pantalla |
| Jugador / X-Y | valor de las candidatas | cómo se mueve su sprite |
| Vidas | celdas que bajan al morir; cambiar su valor | marcador en pantalla; fin del juego en 0 |
| Tiempo / energía | celdas que bajan con regularidad | barra o dígitos; se congela si se fija |
| Puntaje | celdas que suben al juntar algo | dígitos del marcador |
| Enemigos | etiquetas de sprites que no son el jugador | sus cajas; sus celdas como las del jugador |
| Colisiones | mover un enemigo sobre el jugador / cambiar una comparación | pérdida de vida o rebote → qué rutina decide |
| Menú / estados | celdas que solo cambian entre pantallas | qué pantalla aparece al cambiar el valor |
| Sala | la celda candidata | si se dibuja otra sala (confirma `RoomCell`) |

Cuidados: un cambio puede romper la lógica (jugador dentro de una pared) → cambiar poco y en copias de pocos cuadros; costo = una corrida por experimento, acotado por la aproximación por zonas; elegir el momento de la grabación que tenga el evento (una muerte para las vidas).

## Cadena de pasadas

| # | Pasada | Entrada | Salida |
|---|---|---|---|
| 1 | Sprites por zonas | memoria completa | zonas que llegan a pantalla, caja por cuadro |
| 2 | Cuál es el jugador | cajas + teclas del RZX | caja(s) del jugador |
| 3 | Candidatas X/Y | caja del jugador | celdas candidatas (3 caminos que votan) |
| 4 | Confirmar | finalistas | eje, escala, signo |
| 5 | Aproximación sobre lo que varía | toda la memoria que cambia | X/Y, scroll, sala, posiciones empaquetadas |

### 1. Sprites por zonas
**Enfoque**: etiquetar la memoria por zonas (bisección), correr, ver qué etiquetas llegan a pantalla; partir solo las zonas que llegaron y repetir.
- Converge en ~log2(64K) pasadas por zona viva; cada pasada es un replay del RZX.
- Resultado: rangos de bytes = gráficos, y por cuadro la caja exacta donde aterrizó cada uno, pase por buffer, LDI desenrollado, máscaras o espejo.
- Reemplaza la parte frágil: `reach`/`copyGap`/`copiedToTheBitmap` (puntos 1–3, 8 del análisis).

### 2. Cuál es el jugador
**Enfoque**: correlacionar el movimiento de cada caja con las teclas que ya trae el RZX.
- La grabación tiene todas las variantes que importan y su correlación con el dibujo: no inyectamos teclas.
- Se puede reusar la lógica de puntaje de `MovedByKeys` sobre cajas en vez de sobre pares.
- Inyectar ayudaría solo si: la grabación es corta o no ejercita un eje; un enemigo copia los movimientos del jugador (la correlación no los separa). Ahí un fork con tecla distinta desempata.

### 3. Candidatas X/Y (tres caminos que votan)
**Enfoque**: tres fuentes independientes; una celda con 2–3 votos pasa a finalista.
- **Teclas→celda**: la mitad de KeyFlow que lleva la tecla hasta la celda de coordenada. Funciona bien; se conserva.
- **Ajuste de valor**: antes el puente celda→pantalla era el taint de dirección; ahora es "valor de la celda ↔ caja exacta" (lineal, con escala 1/8 px y offset). La caja exacta de la pasada 1 lo hace mucho más firme que con píxeles sueltos (`OnScreenPairs`, `ScreenAxis`).
- **Dataflow hacia atrás**: desde las escrituras a pantalla (o buffer) del sprite del jugador hasta las celdas que formaron la dirección.

### 4. Confirmar con cambios
**Enfoque**: fork de 1 cuadro con la candidata alterada (X+1 en una copia), comparar el dibujo del sprite del jugador.
- Se corre 1 px/1 celda en un eje → confirma celda, eje y escala. Nada → no posiciona. Caos → decide otra cosa (sala, estado).
- Control de flujo: Z80 independiente (no lockstep con PC forzado), si no el clipping/pre-rotado da basura.
- Barato: pocas finalistas × pocos cuadros.

### 5. Aproximación sobre todo lo que varía
**Enfoque**: mismo método de zonas que la pasada 1, pero etiquetando solo las celdas que varían en la grabación (o las candidatas seguras).
- Converge sobre qué celdas influyen en dónde aterriza cada sprite: X/Y, scroll, número de sala, posiciones empaquetadas.
- Ojo: esto ya pide dependencia de dirección, no de valor. Se hace por cambios (pasada 4) o por modo sin `T`, no con la sombra de valores.

## Qué se reutiliza y qué se reemplaza

| Se conserva | Se reemplaza |
|---|---|
| KeyFlow teclas→celda | `reach` (eje por bits de dirección) |
| `RecordedTimeline` / `Z80Replay` para correr pasadas | `copyGap`, `sizeOfTheSquares`, cierre de caja en `copiedToTheBitmap` |
| `MovedByKeys`, `ScreenAxis`, `RoomCell` como consumidores | la travesía celda→pantalla por taint de dirección |
| `LandedLine` (consume cajas, ahora exactas) | |
| Spec256 `LockstepZ80`, `Alignment` (T), `Rules` como modelo/código de la sombra | |

## Casos pasados que resolvería

| Juego | Problema de hoy | Pasada que lo arregla |
|---|---|---|
| Draconus | LDI desenrollado sin gap repetido (punto 2) | 1: el valor llega igual |
| Switchblade | buffer de filas de 30 (punto 1) | 1: no mira layout de dirección |
| Saboteur | posiciones empaquetadas | 3 ajuste de valor + 4/5 |
| Three Weeks | (ver notas del caso) | 1+2 ❓ confirmar qué fallaba |
| Renegade | (ver notas del caso) | 1+2 ❓ confirmar qué fallaba |
| Borde de cuadro | caja partida (punto 8) | 1: caja por cuadro de pantalla, no por "pasada" de copia |

## Lecciones de Spec256 sobre merge de fuentes
- OR/AND/XOR "nivelados": un byte resultado se queda con **una** fuente (la del sprite), no la unión. Evita el sobre-teñido de `union` (punto 6).
- Tablas se leen por valor (dirección de la máquina, `Rules#readingWhereTheMachineReads`): la etiqueta del índice no contamina el dato leído.
- Máscaras AND que borran: la etiqueta sobrevive solo donde el sprite tiñe. Sirve igual para la caja.

## Riesgos ❓
- **Sprites comprimidos o generados**: si el gráfico se descomprime a un buffer al entrar a la sala, la zona que llega es el buffer, no el original. Probablemente alcanza (la caja es la misma), pero la pasada 1 debe correr después de la descompresión.
- **Merges**: sprite sobre fondo con OR/XOR; ¿una etiqueta por byte alcanza o hace falta prioridad?
- **Scroll/cámara**: la caja se mueve por scroll aunque el jugador quede quieto; el ajuste de valor tiene que admitir "X − cámara".
- **Costo**: bisección × replays completos. ¿Cuántas pasadas por juego? ¿Se puede hacer multietiqueta (64 bits por byte, como `PLACES`) para bajar pasadas?
- **Dataflow hacia atrás**: verificado qué hay. `Tracer` guarda un grafo **estático por sitio** (`edges`, `cfg`, `lastWriterMem`, `ioSites` "roots for backward slicing", Tracer l.241) y `TrackLog` un log rodante de 1M entradas solo para celdas vigiladas. **No hay traza dinámica por instancia**: un slice por cuadro (qué valor de qué celda en *esta* escritura) hay que agregarlo, o resolverlo por cambios (pasada 4).

## Preguntas abiertas
- Pasada 1: ¿bisección pura o etiquetas por página de 256 y luego bisección?
- ¿El ajuste de valor usa la caja del sprite o su esquina de anclaje (sprites con frames de distinto ancho)?
- Three Weeks / Renegade: falta anotar qué falló exactamente para saber si esta cadena lo cubre.
- ¿Pasadas 1–2 reemplazan `OnScreenPairs` o lo alimentan?

## Resultados del prototipo
Prototipo corriendo en `~/detodo/spectrum/investigacion/tools/sombra-zonas/`. Resultados en `RESULTADOS.md` de esa carpeta cuando termine. Pendiente volcar acá.

---

## Decisiones
- 2026-12-21 — No inyectar teclas: alcanzan las del RZX; inyectar solo si un caso concreto lo pide (grabación corta, enemigo espejo).
- 2026-12-21 — Se conserva la mitad teclas→celda de KeyFlow; se reemplaza solo el puente celda→pantalla.
- 2026-12-21 — Arreglar antes de cambiar: la sombra entra donde el taint actual está agotado (layout de direcciones), no lo tira entero.

## Cementerio
- 8 Z80 seguidores como Spec256 → no hace falta: una sola sombra de etiquetas da lo mismo para "qué llegó a pantalla".
- Puente celda→pantalla por bits de dirección (`reach`) → cada layout es un caso nuevo; reemplazado por ajuste de valor sobre caja exacta.

## Resultados del prototipo (2026-12-21)

Detalle en `~/detodo/spectrum/investigacion/tools/sombra-zonas/RESULTADOS.md` (PNG en `png/`).
- **Draconus funciona:** 3 pasadas llegan al dibujo del jugador (0x8160–0x8200); caja exacta a través del búfer de LDI desenrollados (filas de 30). La regla de **tabla** (valor leído con un índice etiquetado lleva la etiqueta del índice, como Spec256) es la gran mejora: de 158 a 2482 cuadros con el sprite entero. Ajuste valor→caja: X 63BD 0,95 y su copia ED80 0,91 (empatan, como se esperaba); punteros ≤0,19. Y baja a ~0,67 porque el borde de arriba sigue el cuadro de animación.
- **Three Weeks falla:** dibujo con máscara (AND con fondo + OR con sprite en A) → la unión deja ganar al fondo restaurado. Falta una mezcla con prioridad por instrucción (OR/XOR: etiqueta del sprite; AND: la otra).
- **Costo:** ~1–3 s por tanda de 64 zonas; Draconus entero < 2 min.
- **Pendientes:** caja por copia completa (no por cuadro), mezcla con prioridad, elegir zonas por acuerdo con teclas desde 256 B, H/D/B como índices de tabla, correr los 34 de `xy-dadas.tsv`.

## Resultados con Spec256 como taint (2026-12-21)

Detalle en `~/detodo/spectrum/investigacion/tools/sombra-spec256/RESULTADOS.md` (PNG en `png/`).
Corrección de Fernando: la sombra de etiquetas por unión **no** es lo mismo que Spec256; usar Spec256 tal cual,
con un `.gfx` sintético donde cada zona de memoria tiene un número de color.
- **Three Weeks se separa** con una sola corrida de zonas de 1 KB: el jugador llega con un color propio, distinto de las
  matas y del otro personaje; primero por teclas (0,71). Caja: arriba = Y 0,98, abajo = Y+31 0,93; izquierda = X 0,92 con ±2 px.
  Las copias 6CBF/6CC0 empatan con 6CB6/6CB7 (se separan por teclas, como ya hacemos).
- **Por qué funciona:** el bit a bit real resuelve la máscara píxel a píxel ((fondo AND máscara) OR sprite = sprite).
  Con OR/AND/XOR por niveles prendidos vuelve a fallar.
- **Draconus:** jugador limpio con color propio; X 0,89–0,91, Y 0,82 (0,90 con ±1). Por teclas queda tercero (la gravedad lo mueve sin teclas).
- **Refinar con números enteros por zona empeora** (los bits de varios números se mezclan): quedarse en 1 KB/256 B o usar etiquetas de un bit (8 zonas por corrida).
- **Costo:** ~3,5 veces una corrida normal; Three Weeks 6000 cuadros en ~25 s.
- **Pendientes:** no etiquetar zonas de variables; etiquetas de un bit para refinar; correr los 34 juegos.

### Tres juegos con problemas (zonas de 1 KB, 6000 cuadros, ~30 s cada uno)
| Juego | Color propio | Teclas | X | Y | Falsas | Hoy |
|---|---|---|---|---|---|---|
| Renegade | sí | 1º (0,80) | BF0F 0,94 | BF10 0,99 (±2 px) | enemigos ≤0,40 | la mira saltaba a enemigos |
| Saboteur 2 | sí | último (0,12) | 96D3 0,95 (±2 bytes) | 96D4 0,93 (±1 fila) | 664E ≤0,42, descartada | Y caía en 664E |
| Switchblade | no (mezclado con fondo) | — | ninguna >0,22 | ninguna >0,52 | — | ejes cruzados |

- Saboteur 2: el color aísla al ninja pero la caja casi no se mueve con Kempston; elegir el color cuya caja ajusta con una celda que mueven las teclas (KeyFlow), no por el desplazamiento de la caja.
- Switchblade: el dibujo sale de zonas que también pintan el fondo; X tiene 82 valores (¿coordenada del mundo con scroll?). Falta: etiquetas de un bit o seguir la copia desde el búfer.

### Corrección del orden por teclas y etiquetas de un bit
- **El orden por teclas estaba mal medido:** el juego lee el joystick cada pocos cuadros (Saboteur 2 cada 8) y la grabación solo tiene el valor en esos cuadros. Arreglo: un cuadro sin lectura conserva el último valor leído (la misma idea que la fase T1 de KeyFlow). Jugador 1º en los cinco juegos: Saboteur 2 0,12→0,77, Three Weeks 0,71→0,93, Draconus 0,58→0,83, Renegade 0,82, Switchblade 0,80.
- **Etiquetas de un bit** (8 zonas por corrida, cada una en su plano; lo no etiquetado igual que la máquina en los 8 planos para que la máscara deje pasar las etiquetas): en Switchblade el jugador queda aislado a 1 KB (zona 0xEF00–0xF2FF, caja 10×24, 0,87 por teclas). ~2 min con tramos de 3500 cuadros.
- **Switchblade sigue sin ajustar con 5D01/5D00** (≤0,38): la caja avanza 3 px por paso, 5D01 sube 2 y salta al cambiar de pantalla; no se encontró una celda de cámara en 5D00–5D3F. ¿5D01 es coordenada del mundo, o la verdad anotada no es la buena?

### Switchblade resuelto (barrido de toda la RAM contra la caja exacta)
Sin scroll ni cámara: 5D01/5D00 son coordenadas de pantalla. Fallaba la **escala** de la X: el sprite avanza 3 px por unidad
de 5D2A (1,5 px por unidad de 5D01, y 5D01 = 2·5D2A el 94 % del tiempo). Con ±2 px: izquierda = 3·5D2A + 8 → 0,88–0,98
(misma b en las 4 pantallas); 5D01 con 1,5·v + 8 → 0,81–0,94; arriba = 5D00 + 15 → 0,95–1,00.
**Lección para el ajuste de valor (ScreenAxis):** aceptar escalas 3 y 3/2, no solo 1, 2 y 8.

## Idea: etiquetar por el momento de lectura (Fernando, 2026-12-21)
Separa sprites que usan el **mismo dibujo** (enemigos iguales; en Three Weeks jugador y arbustos salían de la misma zona).
Con Spec256: cuando la máquina lee un byte de dibujo, antes de que lo lean los seguidores se escribe en sus planos el número
del "momento" actual (llamada a la rutina de dibujo, o salto en la lectura secuencial; 255 por cuadro alcanzan). Spec256 lo lleva
a la pantalla atravesando búfer, máscaras y copias → píxeles con el mismo número = una instancia dibujada.
Se combina con las zonas: zona = qué dibujo, momento = qué instancia (repartir bits o dos corridas).
Mejor que agrupar por momento de escritura en pantalla, que se pierde cuando el juego copia un búfer entero de una vez.
