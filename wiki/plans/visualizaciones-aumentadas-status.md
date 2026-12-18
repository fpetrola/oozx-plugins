# Estado: visualizaciones aumentadas mientras se juega

- **Qué es**: cosas que se dibujan encima del juego en vivo, en el emulador, con lo que deducimos del juego: dónde está el jugador (X/Y), en qué sala está (la celda de la sala), cuándo sale y por qué lado, la zona de juego y el mapa que se va armando.
- **Estado actual**: hechas y commiteadas en la rama `mapas-analisis` (de `64c630a` a `d061a4c`). Probadas solo sobre partidas grabadas (Jet Set Willy, Bruce Lee, Saboteur), **nunca en el emulador**. Del plugin solo se compiló; no se corrieron sus pruebas.
- **Al retomar**: probarlas en el emulador y resolver los pendientes de la lista del final.

- **Current Phase**: Review (R aprobada)
- **Plan Phases**: 9 de 11
- **Last Action**: commit 12f0067 (fase R y juego nuevo limpio).
- **Next Action**: arreglar el cuelgue de LeapMap.cut en Zynaps; después V10 en el emulador.

## Tabla de estado

| Fase | Objetivo | Estado |
|---|---|---|
| V1 | Mira sobre el jugador y estela de los últimos segundos | ✅ `64c630a`, corrimiento arreglado en `b200d98`, estela suave en `ae11e3b` |
| V2 | Minimapa en una esquina | ✅ `82884ee` |
| V3 | Caminos de cada sala, tenues, de todas las visitas | ✅ `5a2b982` |
| V4 | Transición de cámara al cambiar de sala | ✅ `3662dc1`, resorte suave en `82449cc` |
| V5 | Cartel de sala al entrar | ✅ `196e0fb` |
| V6 | Niebla de guerra en el minimapa | ✅ `82449cc`, fondos dibujados en `8be44f5` |
| V7 | Indicadores alrededor de la mira | ✅ `8be44f5`, colores en `fb59782` |
| V8 | Mapa de calor en el minimapa | ✅ `84bd9e8` |
| V9 | Tarjeta YOU con datos del jugador | ✅ `d061a4c` |
| R | Arreglos de la revisión y juego nuevo limpio | ✅ Commit 12f0067 |
| V10 | Probar todo en el emulador | ⬜ Pendiente |
| V11 | Pendientes conocidos (lista al final) | ⬜ Pendiente |

## Cómo está armado

Todo vive en el plugin del mapa: `tools/map/src/main/java/com/fpetrola/oozx/speccy/tools/map/`.

- **El enganche en oozx**: oozx ya tenía los *efectos de pantalla* (`ScreenEffect`, el mismo mecanismo que la curvatura del tubo). Un efecto se anuncia con `@Offers(value = "The screen/...")`, el emulador lo encuentra solo y sus perillas aparecen en los ajustes de pantalla. No hizo falta tocar el emulador.
  - `ON_THE_PICTURE`: se aplica a la imagen chica del juego, antes de agrandarla.
  - `ON_THE_SCREEN`: se aplica a la imagen ya agrandada al tamaño de la ventana. Todas las visualizaciones van acá, para que queden nítidas.
  - **El orden entre efectos lo decide el emulador**, por orden de llegada. Si la transición queda después de la mira o del minimapa, esos se deslizan junto con la sala.
- **`Sighting`**: el único lugar compartido entre el mapa en vivo y los efectos, porque un efecto se crea vacío y no recibe nada. Guarda:
  - los últimos 500 cuadros: cuadro, caja del jugador en píxeles de pantalla y número de sala (`-1` si no se conoce);
  - el mapa (`LeapMap`) más reciente;
  - el calor: cuadros pasados en cada cuadradito de 8×8 de cada sala;
  - el tamaño de la imagen antes de agrandarla, que mide `PictureMeasured`. Sirve para saber si se muestra el borde y ubicar la pantalla del juego en la ventana: `placing()`.
- **`LiveMap`** publica en `Sighting` en cada cuadro:
  - la caja del jugador, con `PlayerPosition.Kept.boxIn(memoria)`;
  - el número de sala, leído de las celdas de la sala con la misma convención que el mapa: la primera celda es el byte bajo.
  - Cada medio segundo publica también el mapa nuevo.
- **Sin mapa enganchado no se ve nada**: todo aparece solo con la ventana "Map" abierta y enganchada, y después de que encontró al jugador. En los juegos que necesitan seguir las teclas, eso tarda unos minutos.

## Cada visualización

- `PictureMeasured`:
  - (sin ajustes): Mide la imagen antes de agrandarla. **Tiene que estar activo**: sin él, la mira cae bien solo en el centro.
- `PlayerSight`:
  - *Player sight*: Mira: anillo con dos arcos que giran, esquinas y rayitas. Se fija ("LOCK") al aparecer y al cambiar de sala, y sigue al jugador con un pequeño retraso.
  - *Player's trail, Trail seconds*: Estela ámbar de los últimos segundos. Es una curva suave: junta los puntos a menos de 4 píxeles y redondea las esquinas tres veces.
  - *Paths in the room*: Todos los caminos hechos en la sala actual, tenues. Hasta 4000 puntos por sala.
  - *Card by the sight*: Tarjeta "YOU" con un dato cada 4 segundos: WENT (pantallas recorridas), PACE (pantallas por minuto), PLAYED, IN ROOM, ROOMS, VISIT. Abajo, la velocidad de los últimos 4 segundos.
  - *Numbers by the sight*: La X/Y en números dentro de la tarjeta (antes era la etiqueta sola). Apagado por defecto.
  - *Rulers*: Reglas verdes abajo y a la izquierda de la zona de juego, con la posición del jugador marcada.
  - *Heading*: Arco ámbar sobre el anillo hacia donde va, más largo cuanto más rápido.
  - *Room gone over*: Anillo exterior de 24 segmentos, de verde a naranja, según cuánto de la sala recorriste (un tercio de la sala lo llena). Debajo, puntitos rosas: uno por visita.
  - *Towards the unknown*: Flecha violeta hacia el "?" más cercano de la niebla.
- `Minimap`:
  - *Minimap, Corner, Size, Opacity*: El mapa en una esquina, con la sala actual encuadrada y un punto que late donde está el jugador. Muestra el mapa entero si entra; si no, sigue la sala con inercia. La esquina por defecto ("Away from the game") es la que menos tapa la zona de juego.
  - *Heat*: Calor sobre el mapa: tiempo por cuadradito, de azul a rojo, en escala logarítmica y difuminado.
  - *(siempre)*: Niebla: recuadros con "?" al lado de salas con un lado abierto, donde todavía no hay nada. Viene de `LeapMap.unexplored()`.
- `RoomSlide`:
  - *Room slide, Slide frames*: Al salir caminando, la zona de juego se desliza hacia ese lado, como un resorte sin rebote, en unos 24 cuadros. Si el jugador fue llevado (muerte, puerta), funde una sala en la otra. El panel queda quieto. Toma la sala vieja de 3 cuadros antes.
- `RoomSign`:
  - *Room sign, Sign seconds*: Cartel al entrar: "ROOM n" (el orden en que se encontró en esta partida) y "FOUND" en ámbar o "3RD VISIT".

**Agregados en las librerías:**
- `PlayerPosition.Kept.boxIn` y `Screen.Line.now`: la caja del jugador leída de la memoria actual, incluido el caso empaquetado de Saboteur.
- En `LeapMap`:
  - `cutFrom()`, `numbered()` y `unexplored()`;
  - `open()`, que decide si un lado está abierto: hay una tira del cuadradito de fondo de la sala, del alto o ancho del jugador;
  - `square()`.

## Cómo probar sin emulador

- Herramienta: `~/detodo/spectrum/investigacion/tools/mapas/mira/Mira.java`, fuera del repositorio. Reproduce una grabación, arma la pantalla con borde a 960×720 y aplica los efectos en este orden: RoomSlide → PlayerSight → Minimap → RoomSign.
- Saca una imagen PNG cada `-Dcada` cuadros.
- Rehace el mapa cada 25 cuadros con `timeline.first(tick)`, igual que el plugin. Avanzar un solo mapa deja la sala actual sin cerrar y suelta: eso fue la "sala suelta" de Jet Set Willy.
- Uso:
  `java -Dcada=4 -Dantes=100000 ... com.fpetrola.oozx.speccy.tools.map.Mira <rzx> <lineas-de-tiempo> <X> <Y> <desde> <cuántos> <carpeta>`
  - el classpath es `out` + `tools/map/target/classes` + `zx-map-techniques/target/classes` + `clases-vivo7/cp.txt`;
  - `-Dantes` dice cuántos cuadros antes de `desde` se acumulan (caminos, calor) sin sacar imágenes.
- Las X/Y de cada juego están en `~/detodo/spectrum/investigacion/tools/mapas/sala/xy-dadas.tsv`.
- **Grabación larga de Jet Set Willy**: `~/detodo/spectrum/jsw/jsw-full.rzx`. La de la planilla es corta.
- Para instalar en el emulador: `mvn install -pl tools/map -am -DskipTests`.

## Pendientes conocidos

- **Probar en el emulador** (V10). Revisar en especial:
  - el orden de los efectos: que la transición no arrastre la mira, el minimapa o el cartel;
  - el rendimiento: la transición copia la ventana entera en cada cuadro;
  - que la mira caiga bien con el borde prendido y apagado.
- En Bruce Lee y Saboteur el minimapa tapa parte del juego, porque no hay ninguna esquina libre.
- En dos fotos de Bruce Lee no se vio el recuadro de la sala actual en el minimapa. Sin investigar.
- Durante la transición, la mira ya salta a la entrada de la sala nueva.
- Sin celda de sala conocida, el cambio de sala se detecta por un salto grande: una muerte en el medio también provoca la transición.
- La tarjeta y el cartel de sala a veces se superponen arriba.
- Las cuentas (calor, distancia, visitas) empiezan cuando se engancha el mapa y se pierden al desengancharlo.
- La niebla y el calor están solo en el minimapa, no en la ventana grande del mapa.
- La niebla es una suposición: un hueco en el borde puede no llevar a ningún lado.
- Necesitan la celda de la sala: caminos, sala recorrida, visitas, calor y cartel. No funcionan en King's Valley ni en Finders Keepers.
- "Un tercio de la sala llena el anillo" es un número elegido a mano.

## Ideas que quedaron sin hacer

- Rastro congelado en rojo un momento al morir, y calor de muertes en vez de solo de tiempo. Hace falta detectar las muertes.
- Las mismas visualizaciones en la ventana grande del mapa.
- Más datos para la tarjeta: salida preferida de cada sala, la sala más visitada, la racha sin morir.

## Revisión (2026-12-18): NEEDS_REVISION

Bloqueantes:
1. `Sighting.placing()` supone borde parejo; en oozx la imagen es 320×236 con pantalla en (32,24): todo queda 2 px arriba.
2. Resorte de `RoomSlide` diverge con Slide frames 6–9 (estable solo si 8/frames < 0,83); se traba y no hay más transiciones.
3. `PlayerSight.paths()`/`trail()`: 25–27 ms por cuadro con ~1300 puntos (presupuesto 20 ms).
4. `RoomSlide.side()` mide contra 256×192 y no contra la zona de juego.
5. `RoomSlide` copia la ventana en cada cuadro aunque no haya mapa; retiene 6 buffers de ventana.
6. Cero pruebas de lo nuevo; suite pesada de `tools/map` sin correr.

Menores: carrera en `LiveMap.stop()`; `Sighting` estático compartido entre ventanas; cuentas por cuadro dibujado y no emulado; mapas por sala sin tope y valores transitorios de celda; `Minimap.take()` pesado en el hilo de pintado; punto del minimapa con sala vieja; duplicaciones varias.
