# El juego: un objeto que viaja en lugar de un texto con la ruta

## Para qué

Hoy por oozx viaja un `String` con la ruta. Cada parte que lo recibe vuelve a averiguar lo mismo: si es zip, si es rzx (y saca la foto de adentro otra vez), si hay que bajarlo, qué extensión tiene, qué hay al lado, qué juego es. Elegimos la opción A: **un objeto "el juego"** que se arma en un solo lugar del núcleo y que después reciben todos: el buscador de juegos, abrir, recientes y favoritos, la sesión del emulador, los dispositivos, los plugins de análisis (mapas) y Spec256.

El juego sabe:
- **su archivo real**: ya descomprimido, ya sacado del rzx, ya bajado;
- **sus compañeros**: lo que está al lado y lo que trae adentro (un rzx trae su foto; un zip trae varios archivos), todo junto;
- **quién es**: huella (fingerprint por la RAM), id del catálogo, título, máquina;
- **sus otras copias**: el mismo juego en otro lado (TheSameGameElsewhere);
- **lo que cada plugin tiene de él**: datos que el núcleo guarda y lista sin entenderlos (el gfx de Spec256, el JSON del mapa).

## Lo que hay hoy (verificado)

Núcleo (`/home/fernando/detodo/spectrum/versions/oozx/machine`):
- `devices/kit/.../Desk.java:53`: `record Game(String file, String machine, String id, String title)`. Ya existe un "juego", pero es un registro de textos.
- `core/.../plugins/BesideTheGame.java:34`: rol más métodos estáticos (`whatIsBeside`, `whoWouldSay`, `kindsBeside`, `anythingBeside`) y una caché estática.
- `core/.../peripherals/FilesOfItsOwn.java:29`: `beside(String url)`.
- `core/.../media/DownloadAndUnzip.java`: estático; baja, descomprime, guarda en caché en `~/.oozx/downloads` y decide por extensión.
- `ZXSpectrumDesktopApp`: open/load/openRecording (l.395, 1095, 982, 816) deciden zip/rzx por su cuenta.
- `SnapshotFormat.carriedBy` (estático), `TheSameGameElsewhere.with(String,String)`, `WhatGameThisIs.gameIn(String)`.
- cerco sella la superficie pública: cualquier miembro público nuevo o cambiado necesita una propuesta en `.cerco/surface/pending/proposal.md` que Fernando firma con `mvn cerco:approve`. No se permiten métodos estáticos.

Plugins (este repo): `tools/catalogue` (LocalGames singleton estático, GameLibrary, GameFingerprint), `tools/games` (TheGamesKnown vuelve a leer el rzx y usa temporales; TheSameGameOnThisMachine), el buscador (GamesFrame, API, Zxdb), `libs/rzx` RzxSession.snapshotFileOf, `devices/spec256` (Spec256Peripheral, `ColoursOfAGame` nuevo y sin commitear), `tools/map` (lo que se sabe por juego: X/Y conocidas, celda de sala; ver `~/detodo/spectrum/investigacion/tools/mapas/sala/xy-dadas.tsv`), y dispositivos que abren archivos por su cuenta (TapeMapping, Beta128Mapping, Interface1Mapping, IdeChannel, MmcCard).

Cosas duplicadas que esto tiene que sacar:
1. tres búsquedas distintas de "mismo nombre al lado";
2. chequeos de extensión con texto en más de 10 lugares;
3. la decisión de si es zip en 4 lugares;
4. la foto del rzx sacada dos veces (núcleo y RzxSession/TheGamesKnown);
5. la identidad, que a veces es la ruta, a veces el id del catálogo y a veces la huella.

## Decisiones de diseño (aprobadas por Fernando)

**D1. Nombre `TheGame`; `Desk.Game` evoluciona de a poco.** (`Game` ya existe en translation.) `Desk.Game` es un `record` público del que dependen plugins publicados: (a) aparece `TheGame` en el núcleo y `Desk.Game` pasa a ser la ficha que el juego da cuando se la piden; (b) cuando ningún plugin publicado use los componentes del record, se retira. Nunca se rompe un plugin publicado.

**D2. Los objetos se piden cosas, no se pasan ids.** El juego no expone `file()` para que cada uno decida. Ofrece mensajes como "abrite en esta máquina", "¿sos el mismo que este otro?", "entregá tu archivo real a quien lo pida como archivo". Los tipos de archivo son value objects (`KindOfFile`: snapshot, cinta, disco, rzx, zip…) con su regla de reconocimiento; reemplazan los `endsWith(".z80")` sueltos. El núcleo no tiene un `KindOfFile` "gfx": eso es de Spec256.

**D3. Un solo lugar arma el juego.** Un armador en el núcleo (por ejemplo `GamesAtHand`) recibe lo elegido (ruta, URL o entrada del catálogo) y devuelve el juego; adentro baja, descomprime, saca la foto del rzx y usa la caché. `DownloadAndUnzip` pasa a ser colaborador del armador, sin estáticos.

**D4. Identidad.** Un rzx **nunca** es otro juego que su foto: la grabación es un compañero del juego. El juego tiene una sola identidad; cuando las identidades no coinciden, **manda la huella de la RAM**, después el id del catálogo, después el contenido del archivo. Por eso los datos de un plugin para un juego valen igual para la cinta, el .z80 y el rzx de ese juego.

**D5. Un solo mecanismo: lo que cada plugin tiene de un juego.** No hay "tipos de archivo al lado" ni "cajón de plugin" por separado. El núcleo solo **guarda, encuentra y lista los datos de un plugin para un juego**, con la identidad del juego (huella) como clave; no entiende el contenido.
- El `.gfx` de Spec256 (con sus gf0-7/cfg/b00) es la configuración de Spec256 para ese juego.
- El JSON precalculado del mapa (X/Y, celda de sala, salidas) son los datos del plugin de mapas para ese juego.
- Cada dato lleva su **origen** como metadato: al lado de una copia, adentro del archivo (zip), guardado por el plugin, remoto. El origen solo sirve para informar (por ejemplo, el combo de Spec256 dice de dónde sale cada gfx).
- Pueden convivir varios datos del mismo plugin para el mismo juego (el de al lado, el elegido, uno remoto); elige el plugin o la persona.
- Spec256 guarda **el gfx elegido para cada juego** con este mecanismo (reemplaza el gfx elegido global de hoy).

**D6. Los orígenes son enchufables.** El núcleo solo pregunta "¿quién tiene datos del plugin P para el juego G?" a todos los que responden ese rol (una fuente). Fuentes de hoy, en el núcleo: **al lado de una copia** (lo encuentra el recorrido de la biblioteca), **adentro del archivo**, **guardado por el plugin** (en `~/.oozx/games/<huella>/<plugin>/`). Fuente futura: **el repo de GitHub con todos los gfx de Spec256**, la implementa Spec256 (o un plugin aparte de "colores de la comunidad"); baja a pedido a la caché y desde ahí se comporta como local y sin red. Para reconocer el juego en el repo: (1) un índice huella → archivos del repo, armado una vez; o (2) nombre/catálogo más el chequeo que ya existe de que el gfx calce con la memoria.

**D7. Preguntas entre plugins.** Si un plugin necesita algo calculado de otro (el buscador pregunta "¿tiene 256 colores?"), es un rol que responde el plugin dueño leyendo sus propios datos. Solo cuando hace falta algo calculado; si no, alcanza con listar datos.

**D8. El núcleo solo recibe mecanismos genéricos.** Ningún saber nuevo de un plugin obliga a cambiar el núcleo ni a firmar cerco de nuevo: no hay firmas por tipo de dato.

**D9. Puentes para los roles con `String`.** `FilesOfItsOwn.beside(String)`, `BesideTheGame.isBeside`, `TheSameGameElsewhere.with(String,String)` y `WhatGameThisIs.gameIn(String)` reciben una versión con el juego, con `default` cruzados (la nueva llama a la vieja con la ruta real y al revés), `@Deprecated`, y se retiran en la última fase. `BesideTheGame` queda como el lado viejo de la fuente "al lado de una copia".

**D10. Sin estáticos.** Armador, cachés (incluida `WHO_WOULD_SAY`), el almacén de datos por juego y `LocalGames` se consiguen por `Configuration.shared()` / Plugins.

**D11. Recientes y favoritos** pueden cambiar de formato, con migración automática de las listas viejas.

**D12. Varios medios por juego** (cinta más disco, varias cintas en un zip): sí, en una fase posterior (fase 7b).

## Fases

Leyenda de firma: **[cerco]** = cambia la superficie pública del núcleo, hace falta la propuesta firmada por Fernando con `mvn cerco:approve`. **[plugins]** = solo este repo.

### Fase 0: inventario (sin código) [plugins + lectura del núcleo]
Objetivo: la lista completa de quién podría usar el juego y de qué firmas públicas dependen los plugins publicados.
- Recorrer los dos repos y anotar cada consumidor: buscador (GamesFrame, API, Zxdb), abrir/cargar/openRecording, recientes y favoritos (OOZxConfiguration, `getRecentFiles`), sesión del emulador, cada dispositivo que abre archivos, RzxSession, TheGamesKnown, TheSameGameOnThisMachine, tools/map, Spec256Peripheral, ColoursOfAGame.
- Por cada uno: qué recibe hoy (String, File, Desk.Game), qué vuelve a averiguar (zip, rzx, extensión, identidad) y qué le pediría al juego.
- Lista de firmas públicas del núcleo que usan plugins publicados (`Desk.Game` y sus componentes, los cuatro roles con String, `DownloadAndUnzip`, `SnapshotFormat.carriedBy`).
- Los cinco lugares duplicados con archivo:línea.
Entregable: tabla en `wiki/plans/el-juego-inventario.md`. Criterio de listo: cada duplicación de la lista tiene a qué fase le toca sacarla.

### Fase 1: el juego, `KindOfFile` y los datos de cada plugin por juego [cerco]
- TDD del armador: una ruta a `.z80` da un juego cuyo archivo real es ese; un `.zip` con un `.tap` da el `.tap` descomprimido en la caché; un `.rzx` da la foto como archivo real y la grabación como compañero, con la misma identidad que la foto suelta; una URL se baja una sola vez; `KindOfFile` reconoce sin importar mayúsculas.
- TDD de los datos por juego: un plugin guarda un dato para un juego y lo vuelve a encontrar con el mismo juego abierto como rzx, como z80 y desde otra carpeta; listar devuelve todos los datos del plugin con su origen; la fuente "al lado de una copia" encuentra un archivo al lado de cualquier copia conocida del juego; la fuente "adentro del archivo" encuentra lo que trae el zip; la fuente "guardado por el plugin" escribe y lee en `~/.oozx/games/<huella>/<plugin>/`; un plugin de prueba agrega una fuente propia y aparece en la lista sin tocar el núcleo.
- Implementar `KindOfFile`, `TheGame`, el armador, el rol de fuente de datos (la pregunta "quién tiene datos de P para G") y las tres fuentes locales. `DownloadAndUnzip` queda como colaborador interno sin estáticos.
- Una sola propuesta cerco (Need/Considered/Removes/Contract tests) con todos los miembros nuevos; después de esta firma, los saberes nuevos de plugins no piden firma (D8).
- Todavía nadie lo usa: se puede mergear sin riesgo.

### Fase 2: Spec256 usa los datos por juego [plugins, depende de 1]
- `ColoursOfAGame` (lo está escribiendo otro agente en `devices/spec256`, sin commitear) pasa a ser **el lado de Spec256** de este mecanismo: le pide al juego los datos de Spec256 y decide cuáles son gfx válidos (incluido el chequeo de que calcen con la memoria). Esta fase empieza cuando ese trabajo esté commiteado.
- El combo de Spec256 lista los gfx del juego con su origen ("al lado", "en el zip", "elegido antes"); una sola opción "sin colores" en el mismo combo, no dos checks. Apagar los colores nunca impide volver a elegirlos.
- El gfx elegido se guarda **por juego** con la fuente "guardado por el plugin"; reemplaza el gfx elegido global.
- Migración: si hay un gfx global elegido y el juego abierto calza con él, se guarda como el elegido de ese juego; después el global se deja de leer.
- Spec256 responde el rol "¿tiene 256 colores?" (D7) leyendo sus datos, para el buscador.
- TDD: `WhichColoursAGameHasTest` y `TheColoursBackOnTest` arman el juego con el armador; casos nuevos: gfx dentro del mismo zip; rzx cuya foto tiene gfx al lado; el mismo juego en otra carpeta; elegido para un juego no aparece elegido en otro; migración del global.
- Criterio: cargar un rzx con gfx, apagar los colores y volver a elegirlos desde el combo funciona en el emulador de verdad.

### Fase 3: abrir pasa por el juego [cerco, depende de 1]
- `ZXSpectrumDesktopApp` open/load/openRecording (l.395, 1095, 982, 816) piden el juego al armador y lo cargan. Se borran los chequeos de zip y rzx de ahí.
- `SnapshotFormat.carriedBy` estático se reemplaza por lo que el juego sabe de lo que trae.
- TDD: tests de las tres entradas (snapshot, zip, rzx) contra la app sin ventana, si ya existe un arnés; si no, contra el armador más el cargador.

### Fase 4: puentes para los roles con String [cerco, puede ir en paralelo con 3]
- Versiones que reciben el juego de `FilesOfItsOwn.beside`, `BesideTheGame.isBeside`, `TheSameGameElsewhere.with`, `WhatGameThisIs.gameIn`, con defaults cruzados (D6).
- `BesideTheGame` pierde sus estáticos y su caché estática (pasa a un objeto y queda como el lado viejo de la fuente "al lado de una copia").
- Las tres búsquedas de "mismo nombre al lado" quedan en una: la de los compañeros del juego.
- TDD: un plugin de prueba que implementa solo la versión vieja sigue respondiendo; uno que implementa solo la nueva también.

### Fase 5: rzx y catálogo en plugins usan el juego [plugins, depende de 3 y 4]
- `RzxSession.snapshotFileOf` y `TheGamesKnown` dejan de sacar la foto y de crear temporales: se la piden al juego.
- `TheGamesKnown` implementa la versión con juego de `WhatGameThisIs`.
- Identidad: `GameFingerprint` es quien calcula la huella que el juego usa (D4, manda la huella); `TheSameGameOnThisMachine` compara juegos, no rutas.
- TDD: el mismo rzx abierto dos veces no crea temporales nuevos; un rzx y su foto suelta son "el mismo juego".

### Fase 6: buscador, recientes y favoritos [plugins + cerco si cambia OOZxConfiguration; depende de 1]
- El buscador (GamesFrame/API/Zxdb) vuelca cada resultado en un juego (id de catálogo, título, máquina, de dónde bajarlo) y lo entrega abierto; ya no pasa la URL suelta.
- Recientes y favoritos guardan lo necesario para rearmar el juego (de dónde vino más su identidad), así un favorito bajado no se vuelve a bajar y un juego movido de carpeta se reconoce por la huella.
- Migración: las listas viejas de rutas se leen como juegos armados desde esa ruta.
- `LocalGames` deja de ser singleton estático.
- Puede ir en paralelo con 5.

### Fase 7: dispositivos que abren archivos [cerco para el kit si cambia; plugins para cada dispositivo; depende de 1]
- TapeMapping, Beta128Mapping, Interface1Mapping, IdeChannel, MmcCard: se les entrega el archivo real del juego o del compañero que les corresponde por `KindOfFile`; se borran sus chequeos de extensión.
- Respetar [formats-over-visitable-machine]: el dispositivo no sabe de formatos, el módulo de formato hace el mapeo; el juego solo entrega el archivo correcto.
- Un dispositivo por commit, cada uno con su test.

### Fase 7b: varios medios por juego [cerco si cambia lo que da el juego; depende de 7]
- El juego entrega "todos los de este tipo" (cinta más disco, varias cintas en un zip) y el dispositivo elige.
- TDD: un zip con dos cintas da dos medios; un juego con cinta y disco entrega cada uno a su dispositivo.

### Fase 8: el mapa guarda y lee su JSON por juego [plugins; depende de 2 y 5]
- Sin cambios en el núcleo (D8): `tools/map` guarda su JSON precalculado (X/Y conocidas, celda de sala, salidas) con la fuente "guardado por el plugin" y lo lee de los datos del juego. Mirar antes lo que ya existe en sala (RoomCell/WaysOut) para no rehacerlo.
- Pasar lo que hoy está en `xy-dadas.tsv` a datos del plugin por huella.
- TDD: el análisis de mapas de un juego abierto como rzx y como z80 recibe el mismo JSON; si no hay JSON, calcula y guarda; si hay, no recalcula.

### Fase 9: retirar lo viejo [cerco]
- Con el inventario actualizado: borrar las versiones con String de los roles, los componentes de texto de `Desk.Game` (o el record entero, D1), los estáticos que queden de `DownloadAndUnzip`/`SnapshotFormat`.
- La propuesta cerco va con la sección Removes completa.
- Criterio: `grep` de `endsWith(".` sobre extensiones de juego y de `.zip`/`.rzx` en los dos repos da solo `KindOfFile`.

### Fase 10: fuente remota, el repo de GitHub con los gfx de Spec256 [plugins; después de 2]
- Fuera del primer entregable. La implementa Spec256 o un plugin aparte de "colores de la comunidad", como una fuente más del rol de la fase 1; el núcleo no cambia.
- Baja a pedido a la caché (`~/.oozx/games/<huella>/spec256/` con origen "remoto") y desde ahí funciona sin red.
- Reconocer el juego: (1) índice huella → archivos del repo armado una vez (y guardado), o (2) nombre/catálogo más el chequeo de que el gfx calce con la memoria. Empezar por (2) si el índice es caro; medirlo.
- TDD con un repo falso local: un juego sin gfx local ve uno remoto en el combo; al elegirlo se baja una vez; sin red sigue apareciendo lo ya bajado.

## Qué puede ir en paralelo

- 0 primero (es barata y define el resto).
- 1 sola (es la base; una sola firma cerco que incluye el mecanismo de datos por juego).
- Después de 1: 2, 3, 4, 6 y 7 son independientes. 3 y 4 tocan el núcleo: juntarlas en una sola propuesta cerco.
- 5 espera a 3 y 4; 7b espera a 7; 8 espera a 2 (para que el mecanismo ya tenga un usuario real) y a 5; 10 espera a 2; 9 va al final.
- Necesitan firma cerco: 1, 3+4, 6 solo si cambia `OOZxConfiguration`, 7 solo si cambia el kit, 7b si cambia lo que entrega el juego, 9. No necesitan: 0, 2, 5, 8, 10.

## Riesgos

- **Plugins publicados que usan `Desk.Game` o los roles con String**: puentes con default (D9) y retiro recién en la fase 9.
- **Choque con `ColoursOfAGame`** (sin commitear): la fase 2 empieza después de ese commit y lo adopta como el lado de Spec256.
- **Dónde se guardan los datos**: `~/.oozx/games/<huella>/<plugin>/`. Si la huella cambia (por ejemplo, se corrige cómo se calcula) los datos guardados quedan huérfanos: versionar la huella en el nombre o guardar un índice de alias. Los datos bajados (remotos) y los guardados por el plugin van separados para poder limpiar la caché sin perder elecciones.
- **Migrar el gfx global elegido**: solo se asigna a un juego si calza con su memoria; si no calza con ninguno, se deja como está y no se usa más (no se borra).
- **Conflictos entre orígenes**: el mismo gfx al lado y en el repo remoto, o dos distintos. Regla: se listan todos con su origen; el elegido por la persona manda; si no hay elegido, el plugin decide (Spec256: el que calce con la memoria, prefiriendo local sobre remoto). Archivos idénticos por contenido se muestran una vez.
- **La caché de descargas cambia de dueño**: lo ya bajado en `~/.oozx/downloads` tiene que seguir encontrándose. Test con una caché existente.
- **Huella cara de calcular**: calcularla tarde, cuando alguien la pide, y guardarla en el juego.
- **El juego se vuelve un objeto dios**: el juego delega; los datos los entienden los plugins, los formatos sus módulos, el almacén solo guarda.

## Preguntas abiertas

1. **Clave de los datos cuando no hay huella** (un juego que no se pudo cargar para leer la RAM): ¿se guardan por id de catálogo / contenido y se mudan a la huella cuando aparezca, o no se guarda nada hasta tener huella?
2. **GitHub (fase 10)**: ¿en Spec256 mismo o en un plugin aparte de "colores de la comunidad"?

## Aprobación (Fernando, 2026-12-21)

Plan aprobado con estos cambios:

- **D13 — Origen remoto genérico.** Bajar datos de un repo remoto (p. ej. GitHub) no es de Spec256: es un servicio genérico, en un plugin propio (no en el núcleo, para que el núcleo no dependa de la red), que responde el rol de origen de la fase 1. Hace lo común: bajar, cachear y andar sin red, actualizar, reconocer a qué juego va cada archivo (índice por huella, o nombre/catálogo), limpiar la caché sin tocar lo elegido. Cada plugin solo **declara** su origen remoto (repo, qué archivos, cómo reconocer el juego) y puede aportar una verificación propia (Spec256: encaje contra la memoria). Cualquier plugin puede usarlo (p. ej. el mapa con JSON precalculados). No pide firma cerco.
- **Fase 10** pasa a ser: el servicio de origen remoto, con Spec256 como primer plugin que lo declara.
- **Pregunta abierta 1 resuelta:** sin huella todavía, la clave es el contenido del archivo; los datos se migran a la huella cuando se la conoce.
- **Pregunta abierta 2 resuelta** por D13.
