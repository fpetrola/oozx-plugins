# Las técnicas de zx-lift en el plugin de mapas, y un banco para afinarlas con muchos juegos

Relevado el 23 de noviembre de 2026 sobre zx-lift `78f80dec0` y oozx-plugins `0d040c3`, leyendo el
código y las hojas (`deducido.json`) que ya están en disco. No se corrió nada de zx-lift para
escribirlo: lo que falta medir está al final, en «Lo que no se verificó».

**Estado (23 de noviembre de 2026):** aprobado por Fernando, con las recomendaciones de «Lo que
hay que decidir antes» y dos ajustes suyos: primero se aíslan las técnicas y después se prueban con
juegos, y el plugin no usa base de datos. La etapa 0 se saltea: Fernando regeneró las hojas hace poco
y daban bien, así que la referencia son las versionadas.

**Etapa 1 hecha (23 de noviembre de 2026), sin commit:** la traza se arma en memoria
(`CaptureSource.inMemory`), sin escribir ningún archivo, y guarda solo las tablas que se le piden.
Las trazas en archivo de JSW (8.000 frames y completa) y de Dynamite Dan salen iguales, fila por
fila, a las del código anterior. Las tres técnicas dan los mismos hechos sobre la traza en memoria
que sobre la del código anterior. Una traza completa tarda 31 s en JSW y 45 s en Dynamite Dan, con
unos 300 MB de memoria. `valueChangesOf` sigue sin datos en los dos caminos, como hoy en zx-lift.

**Etapa 2 (23 de noviembre de 2026), sin commit, falta comparar las hojas.** Fernando eligió que
cerco mude también los topes de largo: `CeilingReconciler` empareja un tope cuyo archivo ya no está
con la medida del mismo código en el mismo lugar de otra raíz de fuentes (`Key.place`, lo que sigue a
`/java/`), con su test. Va como cerco 0.34.2, instalado solo en `~/.m2`, sin commit ni publicar.
zx-lift pasó a esa versión (la disposición de `.cerco` migró sola).
Hecho en zx-lift, todo en verde y con cerco acompañando cada hallazgo congelado a su módulo nuevo:
- `zx-method` quedó con el motor; `TraceStub` es su jar de tests.
- `zx-map-techniques`: `Rebuilds`, `DispatchCascade`, `KeyData`, `MapScenario` (y `MapScenario.TABLES`, las
  tablas que leen), con `RebuildsTest`, `KeyDataTest`, `PortedDispatchTest` (que estaba en `zx-finders`,
  fuera del reactor, y no corría) y `MapScenarioTest`.
- `zx-techniques`: las otras 120 técnicas; usa `zx-map-techniques` porque `GameText` y `RecordLayout`
  consultan `Rebuilds`.
- `zx-trace` tomó de `zx-analysis-db` `AnalysisDB`, `Rows`, `SqliteTrace`, `MemoryImage` y `Db`; ahora
  `zx-analysis-db` depende de `zx-trace` y no al revés, y `zx-trace` dejó minizx (toma emulador y RZX por
  `integration`).
- `tools/frontera-check.py`: las técnicas, igual que el motor, no importan SQL.
Cambio respecto del plan: `zx-trace` sigue teniendo el lector y el escritor de SQLite, porque zx-lift los
usa. El plugin no los ejecuta; solo tiene que no llevar `sqlite-jdbc`.

**Etapas 3 y 4 (23 de noviembre de 2026, noche), sin commit.** Fernando pidió aislar todo en el plugin
antes de la etapa 5, para achicar lo que se toca: sin base, sin las transformaciones y sin las otras técnicas.

- En el worktree `versions/oozx-plugins-mapas` (rama `mapas-deduccion`, para no pisar a la sesión que
  publicó la 0.1.7), `libs/` tiene cuatro bibliotecas nuevas, todas en 0.1.7 y sin SQL ni archivos:
  - `zx-opcodes`;
  - `zx-method`, el motor, con `TraceStub` en su jar de tests;
  - `zx-map-techniques`: `Rebuilds`, `DispatchCascade`, `KeyData` y `MapScenario`;
  - `zx-trace`: `Z80Replay`, `TraceListener`, `Tracer`, `AnalysisDB`, `AnalysisDump`, `AnalysisTrace` y
    `Z80Trace`, que va de la grabación a la traza.

  El emulador y el RZX van como `provided`.
- Tests de las bibliotecas: 14 de técnicas y 8 de la traza. Uno va de la grabación de JSW a la sala `0x8420`
  y a las teclas sin escribir nada. Otros dos prueban que una segunda traza en el mismo proceso sale igual
  a la primera: `Tracer.reset()` no olvidaba la instrucción anterior, los rangos de destino ni el orden
  de los llamadores.
- `tool-map` lleva las cuatro (`crystal.carry`). `Deduced` corre el escenario sobre una copia fija de lo
  grabado (`RzxRecorder.recordedSoFar`); `LiveMap` lo lanza al arrancar cada gemela, en un hilo de baja
  prioridad, y la ventana dice en su línea de estado la celda de sala de la traza y si coincide con la
  del mapa. Es testigo: no reemplaza nada.
- Banco chico: `verdad.json` (JSW, Dynamite Dan, Dizzy) y `TheTraceAndTheMapAgreeTest`, que deja
  `target/banco-mapas.tsv`.
- zx-lift toma las cuatro de `~/.m2` (`com.github.fpetrola.oozx`, `oozx.libs.version` = 0.1.7). Su
  módulo `zx-trace` y los dos que se mudaron desaparecieron. Lo que es SQLite y archivos quedó en
  `zx-analysis-db`: el `main` de `Z80AnalysisRunner`, `CaptureSource`, `SqliteRows`, `TraceFile` (el
  lector, que extiende `AnalysisDB`), `SqliteTrace` (extiende `AnalysisTrace`), `MemoryImage` y `Db`.
  Las técnicas restantes, en `zx-techniques`. Todo en verde con cerco 0.34.2, salvo las 2 fallas
  viejas de `CodeSegmentsTest`.
- `tools/verificar-fijadas.py` compara la huella de cada jar con `fijadas.sha256`; ya está fijado.
- **zx-lift llega al mismo resultado:** las hojas de JSW (259 s, 9 vueltas) y de Dynamite Dan (982 s, 7
  vueltas), regeneradas con el código final sobre las bibliotecas, son iguales salvo orden a las que da
  HEAD con los mismos argumentos. Las de Abu Simbel y Emlyn no se compararon: con HEAD, Abu Simbel no
  terminó en 30 minutos (`AddressEquation`), y las dos hojas versionadas son de antes de esa técnica.
- **El banco chico** (`target/banco-mapas.tsv`), sobre las grabaciones completas:

  | juego | sala | selectores de la traza | el mapa la tiene | segundos |
  |---|---|---|---|---|
  | Jet Set Willy | `0x8420` | `0x8420` | sí | 32 |
  | Dynamite Dan | `0xCFCA` | `0x62A2`, `0xC875`, `0xCFCA`, `0xDBED` | no | 45 |
  | Dizzy | `0xD1EC` | `0xD1EC` | sí | 7 |

  La traza encuentra la sala en los tres; en Dynamite Dan, entre cuatro candidatas (la etapa 5 la elige
  por el salto de borde). El que falla en Dynamite Dan es el detector del plugin, con esta grabación: su
  test (`DynamiteDanIsMappedTest`) apunta a `dynamitedan/dynamitedan.rzx`, que ya no existe, y se saltea.

**Etapa 5 agregada (23 de noviembre de 2026):** de la tecla a la coordenada siguiendo el flujo, sin
estadística. Diseñada contra las trazas reales de JSW y de Dynamite Dan.

**Etapa 5, pasadas A y B escritas (24 de noviembre, sin commitear):** `CodeMap` (post-dominadores),
`KeyFlow` (etiquetas por bit, tramos de control, pila, orígenes), `KeyTrace`, `KeyedTrace` en zx-trace;
`MovedByKeys` en zx-map-techniques; 10 tests chicos con programas Z80 (`TinyZ80`) y
`KeysOfTheGamesTest` sobre las grabaciones enteras (JSW 1,5-3 min, DD 4 min, ~400 MB).
Resultado (24 de noviembre, verificado por `KeysOfTheGamesTest`): en Dynamite Dan 7 mueve C873 en +1
y 6 en −1; en JSW O mueve 85D3 en −1 y P en +1 a través del estado 85D0 & 01, que decide en $8FCE.
Decidido con Fernando: (1) cuando un estado decide el sentido de la celda (una decisión abierta en
todas sus escrituras cuyos bits probados separan −1 de +1), manda el estado: una tecla mueve la celda
si todos sus cambios de esos bits apuntan a un mismo lado; en el aire la tabla no gira el estado y esa
escritura no es de la tecla; (2) el paso se cuenta módulo el *stride* de la celda (la menor potencia de
dos que no deja ningún paso en cero): en un puntero de pantalla ±32 es la otra coordenada.
Errores del seguimiento encontrados en el camino, cada uno con su test: `valReads` indexado por
registro; el RET borraba la pila; un XOR A conservaba el origen; los tramos y el propio IN arrastraban
la marca de apretada de una lectura anterior (en JSW la cinta transportadora parecía una tecla).

**Pasada C, en curso (24 de noviembre, sin cerrar):** `PlaceFlow` (zx-trace) sigue en dos planos de
qué celdas está hecho cada valor y dónde se puso cada byte, con el valor de cada celda al leerse, los
pares byte a byte y de qué se hizo cada celda; `PlacedOnScreen` (zx-map-techniques) busca qué celda
ubica el dibujo. Lo que funciona: las escrituras del personaje se encuentran (JSW $89FE con 85CF y
85D3; DD $E98F/$E990, la rutina común, con C873 leída de la tabla de objetos por `IX`); con
la comparación por pares JSW dio 85D3 & 31 = columna y DD dio C872 = fila. Lo que no cierra: ninguna
regla exacta sobrevive a los datos reales, porque el conjunto de cada escritura trae celdas viejas
(pila, `IX`, punteros) y en algunos cuadros toda la pantalla queda "ubicada por" la X (DD: 31 columnas
por 184 filas en un cuadro). Probado y descartado: borde mínimo por cuadro; pares donde solo cambió la
celda; separar el sprite del fondo por las celdas que eligen el gráfico; "el dibujo se mueve con la
celda". Lo que falta decidir: cómo limpiar el conjunto (que una celda vieja salga cuando el registro se
recalcula, o seguir la dirección por sitio de escritura en vez de por caja).

## Qué se busca

Tres resultados, cada uno con su medida:

1. **El plugin de mapas corre el motor de zx-lift con un conjunto chico de técnicas** sobre la
   partida que se está jugando. Medida: en JSW, Dynamite Dan y Dizzy el selector de sala deducido
   coincide con la variable de sala que el plugin ya encuentra.
2. **Un banco que corre ese mismo conjunto sobre muchas grabaciones** y deja un tablero que se
   compara juego por juego entre una corrida y la siguiente. Es lo que permite retocar una técnica
   por un caso raro y saber qué otros juegos movió.
3. **zx-lift sigue llegando al mismo resultado.** Medida: `tools/hoja-igual.py` da IGUALES en sus
   cuatro juegos al final de cada etapa, y sus gates siguen en PASS. Después de la separación, un
   cambio a las técnicas de mapas no le llega hasta que zx-lift lo pida.

## Lo que hay

**El motor ya es una herramienta que se configura.** `Engine.run(Scenario, Capture)` corre las
técnicas que un `Scenario` declara, por fases y hasta el punto fijo. `GameAnalysis` es el escenario
de zx-lift: 115 técnicas en 8 fases. El motor son 22 clases y 3.673 líneas más `terms` (563), no
depende de ningún otro módulo y no importa ninguna técnica. Las técnicas son 123 archivos y 34.764
líneas, y solo se hablan por la pizarra, por tipo de hecho.

**Hay dos tuberías de datos, y solo una es liviana.**

| | la traza | la captura semántica |
|---|---|---|
| quién la produce | `Z80AnalysisRunner` y `Tracer` (`zx-trace`) | `SemanticCapture` sobre `TaintReplay` y `OriginTaint` |
| qué guarda | agregados por instrucción: lecturas, escrituras, copias en bloque, flujo de datos con rol, saltos, comparaciones | de dónde vino cada byte dibujado, perfiles por dirección, valores, puertos |
| tamaño por juego | 0,5 a 4 MB, 14 tablas | 35 a 354 MB en las grabaciones completas |
| costo | sin medir | unos 4 minutos y 3 GB de pico |
| quién la lee | `Trace` (`SqliteTrace` sobre `AnalysisDB`, que son mapas en memoria) | `Capture` (`SqliteCapture`) |

**66 de las 115 técnicas usan la traza y ningún dato de la captura semántica.** De esas, 36 (9.100
líneas) además solo leen de la pizarra hechos de otras técnicas de traza: son un conjunto cerrado.
Ahí están `Rebuilds` (el selector de sala), `DispatchCascade`, `KeyData`, y otras que pueden servir
a un mapa: `GameText`, `ScreenGeometry`, `LayoutField`, `PhaseLadder`, `RecordLayout`, `MainLoop`.
Esto sale de leer el código; la corrida que lo confirma es la etapa 1.

**Las demás necesitan la captura semántica**, directo o por lo que leen de la pizarra:
`RoomRebuilder`, `ProgramModes`, `Ports`, `StateRecords`, `ValuePlane`, `MortalContact`,
`CheckpointPair`, `RoomFields`, `TileContact`, `PrototypeTable`, `Names`. `TaintReplay` y
`OriginTaint` son el núcleo que `doc/CLAUDE.md` de zx-lift pide no tocar sin discutir.

**El corredor de la traza no usa la máquina de oozx ni minizx.** Arma una CPU suelta (`OOZ80`), 64K
de memoria (`MockedMemory`) y la grabación (`RZXPlayerIO`, `RecordingStart`, `DefaultEmulator`).
Todo eso está en el jar del emulador y en `zx-rzx` y `rzx`, que oozx-plugins ya tiene en `libs/` y
el plugin de mapas ya lleva. Las cuatro clases que `zx-trace` importa de paquetes `minizx` salen de
esos jars. `CaptureSource` es la costura que ya existe para «quién reproduce».

**El emulador tiene dos coordenadas y una sola API.** zx-lift compila contra
`com.fpetrola:emulator:0.0.2-alu-SNAPSHOT` y la aplicación corre
`com.github.fpetrola.oozx:emulator:0.1.6`. Los dos jars tienen las mismas 335 clases; de 3.016
líneas de firmas difiere una (`runFetches`, que solo está en el segundo).

**Lo que hoy impide usar la traza adentro de un plugin:**

- `Tracer` y `TrackLog` guardan todo en campos estáticos: una captura por vez por proceso.
- La carpeta de salida es una propiedad (`analysis.out`) que `MemoryImage.DIR` lee una sola vez, y
  el corredor escribe ahí cinco archivos.
- La grabación entra como ruta de archivo.
- El paso de `Tracer` a `Trace` pasa por SQLite: `AnalysisDump` escribe y `AnalysisDB` lee.
  `tools/catalogue` ya lleva `sqlite-jdbc` 3.45.1.0, la misma versión que usa zx-lift.

**Los tests de las técnicas no están con las técnicas.** `zx-method` no tiene carpeta de tests: están
en `zx-scenario`, `zx-semantic` y `zx-finders`. Las trazas sintéticas se arman con `TraceStub` (214
líneas, en los tests de `zx-scenario`), que solo depende del motor: se le dice qué instrucción hay
en cada dirección, qué lee, qué escribe y qué alimenta a qué. `Rebuilds` no tiene ningún test que la
nombre; su `frozenIn` apunta a `RebuildFinderTest`, el del buscador viejo del que se portó.

**zx-lift ya tiene con qué comparar:** las hojas versionadas, `tools/hoja-igual.py` (dos hojas
salvo el orden), `tools/gate.sh` (`JSWInvariant`), `Lift5Gate`, `tools/jvm-guard.sh` (no arranca
una JVM sin memoria), `tools/verificar-capas.py` y `tools/frontera-check.py`.

**Qué dicen hoy esas técnicas en los juegos que zx-lift analizó.** En JSW `Rebuilds` da 0x8420,
con valores de 0 a 60: es la sala. En Dynamite Dan da cuatro candidatas y no elige: `25250` (un contador que
solo sube, de 1 a 80), `C875` (la fase del paso), `CFCA` (la sala verdadera, la que usa el plugin) y
`DBED`. En Abu Simbel da 23551, que toma dos valores: no parece la sala.

**Material para el banco, ya en disco.** En `~/detodo/spectrum/rzx-archive` hay 1.176 grabaciones;
615 tienen ficha en el índice y son 611 juegos. De los 377 que están en el ZXDB que se distribuye,
200 tienen mapa publicado y 190 de esos corren en 48K. Hay direcciones verdaderas comprobadas para
tres: JSW, Dynamite Dan y Dizzy.

**El plugin de mapas** son 1.842 líneas: `Mapper`, `RoomVariable`, `PlayerVariable`, `Rooms`,
`LiveMap` y `Twin`. Su arnés sin pantalla (`Mapping.twice`) está en los tests y recorre una
grabación dos veces con los detectores propios.

## La idea

**Se comparte la tubería de la traza; la del taint se queda en zx-lift.** Es la única que entra en
un plugin por tamaño y por costo, no toca el núcleo sensible, y tiene adentro 36 técnicas que ya
funcionan sin la otra.

**El plugin no usa base de datos.** Las técnicas solo ven `Trace`, y lo que hay detrás ya son
mapas en memoria: `Tracer` junta los agregados en arreglos, y `AnalysisDB` los tiene como mapas.
SQLite está en el medio solo como archivo. En el plugin `Tracer` llena esos mapas directo. zx-lift
conserva su camino con archivo, sin cambios, porque ahí separa la captura de la deducción.

**Y solo se junta lo que las técnicas elegidas leen.** Las tres iniciales usan seis cosas de la
traza: qué instrucción hay en cada dirección, lecturas y escrituras por instrucción, copias en
bloque, flujo de datos, comparaciones y a qué rutina pertenece cada instrucción. No usan las
muestras, los intervalos, los llamadores ni los rangos de destino, que son la otra mitad de las 14
tablas. Al sumar una técnica se suma lo que ella lea.

## Cómo queda

```
oozx-plugins/libs/                      (los construye el CI de plugins; el plugin los lleva)
  zx-opcodes           qué lee y escribe cada instrucción            <- zx-lift base/zx-opcodes
  zx-method            el motor: Engine, Scenario, Capture, Trace…   <- el paquete method de zx-method
  zx-trace             Tracer, el corredor y la Trace en memoria     <- zx-trace sin AnalysisDump,
                       (AnalysisDB sin su carga desde SQLite)           y AnalysisDB de zx-analysis-db
  zx-map-techniques    las técnicas de mapas, sus tests              <- de zx-method/techniques,
                       y el escenario de mapas                          una por una
oozx-plugins/tools/map                  usa las cuatro
zx-lift                                 las toma de ~/.m2, fijadas; conserva las otras técnicas
                                        (zx-techniques), GameAnalysis, toda la captura semántica,
                                        y todo lo que es SQLite: AnalysisDump, la carga de
                                        AnalysisDB y el resto de zx-analysis-db
```

Los paquetes Java no cambian de nombre en ningún paso: se mudan directorios, no clases. El
emulador entra en las bibliotecas como `provided`, para que cada lado ponga el suyo.

## Lo que hay que decidir antes

1. **Dónde viven las bibliotecas.** Recomiendo `oozx-plugins/libs`, como se hizo con `zx-rzx`: el
   CI de plugins las tiene que construir y no puede leer zx-lift. La alternativa es un repositorio
   propio con etiquetas; fija mejor las versiones y agrega un paso de publicación más.
2. **Cómo se aísla zx-lift.** Recomiendo que guarde la huella (sha256) de cada jar compartido con el
   que validó sus hojas, y que un chequeo suyo la compare antes de correr. Si el jar cambió, lo dice
   y pide revalidar. No impide el cambio: impide que pase callado.
3. **Los nombres** de las cuatro bibliotecas y del módulo que queda en zx-lift (`zx-techniques`).

Ya decidido: el plugin no usa base de datos, y las pruebas con juegos empiezan después de aislar,
con pocos juegos, sumando técnicas si faltan.

## El orden

| etapa | qué | dónde se toca | cambia el código de zx-lift |
|---|---|---|---|
| 0 | línea base: las hojas se regeneran iguales hoy | nada | no |
| 1 | la traza en memoria, sin SQLite | zx-lift | sí, agrega un camino; el suyo no cambia |
| 2 | separar motor, traza y técnicas de mapas | zx-lift | sí, solo módulos |
| 3 | mudanza a `oozx-plugins/libs` y fijado | los dos | sí, solo poms |
| 4 | el plugin y el banco chico | oozx-plugins | no |
| 5 | de la tecla a la coordenada, siguiendo el flujo | `zx-trace` y `zx-map-techniques` | no |
| 6 | las iteraciones, sumando juegos y técnicas | `zx-map-techniques` | no, salvo que él suba de versión |

Una etapa no empieza hasta que la anterior cumplió su salida. 

## Cada etapa

### 0. Línea base

- Regenerar las hojas de JSW, Dynamite Dan, Abu Simbel y Emlyn desde las bases que están en disco,
  a una carpeta aparte (`--out`), con los argumentos de `analysis/LEEME.md` y
  `doc/guias/CADENA-JSW.md`. Compararlas con las versionadas con `tools/hoja-igual.py`.
- Correr los gates (`tools/gate.sh`, `Lift5Gate`) y las suites de `zx-scenario`, `zx-finders` y
  `zx-semantic`. Anotar los números de hoy.
- Guardar copia de las trazas de referencia de JSW y Dynamite Dan.

**Salida:** todo igual y verde antes de tocar nada. Si una hoja no se regenera igual hoy, se frena
y se resuelve eso primero: si no, más adelante no se sabe qué lo rompió.

### 1. La traza en memoria

Cambios en zx-lift que no cambian lo que produce.

- **Test de congelamiento para `Rebuilds`**, con una traza sintética para cada una de sus dos
  formas (selector que indexa una copia, como JSW; selector que indexa lecturas de tablas, como
  Dynamite Dan). Revisar que el `frozenIn` de las otras dos nombre un test que existe.
- **De `Tracer` a `Trace` sin archivo.** `AnalysisDump` ya sabe pasar de los arreglos de `Tracer` a
  las tablas; se le da un segundo destino, los mapas de `AnalysisDB`, en vez de escribir un segundo
  traductor. `AnalysisDB` se parte en la estructura y quien la carga desde SQLite.
- **Solo lo pedido.** El volcado en memoria recibe qué partes llenar; el escenario de mapas pide
  las seis de arriba.
- **`valueChangesOf` en memoria:** hoy consulta por SQL una tabla que solo llena el rastreador viejo
  de sprites. Para el selector alcanza con contar los cambios de valor al escribir.
- **El corredor como operación.** Hoy es un `main` que lee una ruta y escribe cinco archivos en una
  carpeta fija. Pasa a recibir la grabación y a no escribir nada si no se le pide; el `main` queda
  como quien la llama. Va en `Z80AnalysisRunner`, detrás de `CaptureSource`.
- **El estado estático se deja**, y se escribe el límite: una captura por vez.

**Salida:** para JSW y Dynamite Dan, las tres técnicas dan los mismos hechos por el camino con
archivo y por el de memoria; la traza con archivo, antes y después, igual tabla por tabla.

### 2. Separar adentro de zx-lift

Todavía en su reactor, para no mezclar los problemas de partir con los de mudar.

- `zx-method` queda con el motor; las técnicas pasan a `zx-techniques`.
- `TraceStub` se va con el motor, como jar de tests, y los tests de zx-lift lo toman de ahí. Es la
  herramienta de las iteraciones: con ella un caso raro se escribe en diez líneas.
- `zx-map-techniques`: las técnicas iniciales, sus tests (`KeyDataTest`, `PortedDispatchTest` y el
  nuevo de `Rebuilds`, que solo dependen del motor) y el escenario de mapas. El escenario va acá y
  no en el plugin porque también lo corre el banco.
- `zx-trace` queda con `Tracer`, el corredor y la `Trace` en memoria, sin `java.sql` y sin
  depender de `zx-minizx`. `AnalysisDump` hacia SQLite, la carga de `AnalysisDB` y `SqliteTrace`
  quedan del lado de zx-lift. `zx-opcodes` queda como está.
- Extender `tools/frontera-check.py` a los módulos nuevos: ninguno de los que se mudan importa
  `java.sql`.

**Salida:** `tools/verificar-capas.py` sin quejas, suites verdes, hojas IGUALES en los cuatro
juegos, gates en PASS. Y la prueba que pide el `CLAUDE.md` de zx-lift: apartar de `~/.m2` los jars
viejos y recompilar, porque que compile no prueba que la dependencia se fue.

### 3. Mudanza y fijado

- Mover los cuatro directorios a `oozx-plugins/libs`, con su `groupId` y su versión. `libs/pom.xml`
  sigue sin padre. Agregar a `crystal.carry` los que el plugin lleva.
- En zx-lift: sacarlos del reactor y de los tres perfiles que nombran `pipeline/zx-method` y
  `pipeline/zx-analysis-db`, tomarlos de `~/.m2`, y corregir guiones y documentos. Leer antes
  «Lo que una mudanza de directorios rompe en silencio», en `doc/arquitectura/MODULOS.md`.
- Fijar: guardar las huellas y agregar el chequeo (decisión 2).
- Comprobar con `javap` que las bibliotecas no llaman nada que le falte al jar del emulador de
  zx-lift.

**Salida:** lo de la etapa 2, más el reactor de plugins construido como lo construye su CI, y el
chequeo de huellas en rojo cuando se le cambia un jar a propósito.

### 4. El plugin y el banco chico

- `LiveMap`, que ya tiene la política, decide cuándo deducir: con la grabación que lleva
  `RzxRecorder`, en un hilo aparte y de baja prioridad. Reproducir en la CPU suelta y deducir es
  otra cosa que lo que hace `Twin` (reproducir en una máquina para el `Mapper`), así que es una
  clase aparte, chica.
- **Qué se hace con lo deducido:** el selector entra como testigo de `RoomVariable`. No reemplaza
  nada hasta que el banco muestre que acierta más.
- Solo grabaciones de 48K; con otra máquina no se deduce.
- Probarlo en el escritorio real antes de darlo por bueno, y publicar en el orden de siempre.
- **El banco chico:** una entrada por lote que, para cada grabación de una lista, reproduce,
  deduce con el escenario de mapas y corre también los detectores del plugin (`Mapping.twice`).
  Deja un tablero con una fila por juego: no se reprodujo, ninguno responde, solo el plugin, solo
  las técnicas, coinciden, difieren. Empieza con los tres juegos con verdad y crece de a pocos.
- **`verdad.json`:** las direcciones comprobadas de cada juego, con su fuente. Se versiona junto al
  plugin.
- **Sin caché:** cada corrida vuelve a reproducir. Con pocos juegos alcanza; si el banco crece y
  reproducir pesa, ahí se decide si guardar las trazas.

**Salida:** en JSW, Dynamite Dan y Dizzy, jugados en vivo, el selector deducido y la variable de
sala del plugin coinciden; el tiempo y la memoria de cada deducción, medidos.

### 5. De la tecla a la coordenada, siguiendo el flujo

**24 de noviembre de 2026: cambia el camino.** Qué mueve cada tecla (pasada B) quedó resuelto por
flujo de datos en JSW y Dynamite Dan. Ubicar el dibujo por flujo de datos (pasada C) no cerró. Las
coordenadas del personaje se buscan ahora mirando cómo cambian la memoria y la pantalla tic a tic,
con técnicas y punto fijo: el plan está en `plan-coordenadas-del-personaje.md`. Lo que sigue en esta
sección queda como registro de lo hecho.

Pedido de Fernando (23 de noviembre de 2026): que se pueda seguir el flujo desde la tecla apretada
hasta el cambio de la coordenada del personaje, sin confirmar nada por estadística. Ninguna técnica
de zx-lift lo hace: `KeyData` solo encuentra los bytes que se comparan con el teclado. Es trabajo
nuevo, en `zx-trace` y en `zx-map-techniques`.

**Qué deduce:**

1. qué celdas mueve cada tecla, y en qué sentido;
2. cuál de ellas ubica un dibujo en pantalla, qué otras celdas lo ubican con ella (la otra
   coordenada) y dónde queda el personaje en cada frame;
3. cuál es la celda de la sala, entre las candidatas de `Rebuilds`;
4. por qué borde se sale de cada sala y a cuál se va.

**Por qué no alcanza la traza.** Suma por instrucción lo que pasó en toda la partida: sabe que un
sitio alimentó a otro, no con qué valor ni en qué frame. Para unir una tecla apretada con una
escritura hay que llevar etiquetas instrucción por instrucción mientras se reproduce la grabación.

**Lo que mostraron las trazas reales**, leídas sitio por sitio:

| | JSW | Dynamite Dan |
|---|---|---|
| la lectura | cinco medias filas en `$8EFD`–`$8F2B`, mezcladas bit a bit en un byte con `AND`, `OR`, `RLC` y `RRC`: veinte teclas | una media fila en `$E9DD`, una vez cada 3,3 frames; no se lee mientras salta o cae |
| de la tecla a la decisión | `E & 42 == 42` (izquierda) y `E & 21 == 21` (derecha); bajo cada salto, `C := 4` o `SET 3,C` | cinco `CP n` con `RET Z` seguidos que cuentan en `C` las comparaciones falladas: un código de 0 a 5 |
| de la decisión al movimiento | `85D0 := tabla[85D0 + C]`; después `85D0 & 2` con `RET Z`, y `85D0 & 1` elige el lado | quien llama compara `C` y hace `CALL` a mover a la derecha (`$D4B5`) o a la izquierda (`$D3EC`) |
| la escritura | `85D3`, un puntero de 16 bits al buffer de atributos: −1 en `$9035`, +1 en `$90AA` | X `C873`: se carga en `L`, a veces `INC L` o `DEC L`, y se guarda siempre; la mayoría de las escrituras no cambian nada |
| la otra coordenada | `85CF`: la mueven el salto y la caída, no una tecla | Y `C872`: +2 mientras cae, sin leer teclas |
| el dibujo | en un buffer (`6000`) que se copia entero a la pantalla en cada vuelta | directo a pantalla, con una rutina de copia que usa todo el juego (`$E990`, 8 millones de escrituras) |
| la sala | `8420`, escrita en cuatro sitios (`$948D`…), cada uno junto a una reescritura de `85D3` | `CFCA`: en X = 29, `X := 0` y sala −1 o +7; en Y = 132, `Y := 2` y sala −8 |

**Lo que eso obliga:**

- **Etiquetas por bit.** JSW separa veinte teclas de un mismo byte con máscaras.
- **La decisión viaja sobre todo por control,** no por datos: saltos condicionales, retornos
  condicionales, y llamadas hechas dentro del tramo que la decisión gobierna.
- **Lo que se asigna bajo una decisión la lleva después como dato** (el `C` de los dos juegos),
  también a través del índice de una tabla (JSW).
- **Hay un paso por memoria dentro de la misma vuelta** (el `85D0` de JSW). La memoria tiene que
  llevar etiquetas, y esas etiquetas tienen que vencer.
- **La segunda coordenada no tiene tecla.** Se encuentra por lo que ubica el mismo dibujo.
- **Hay escrituras que no cambian nada, y asignaciones en los bordes.** Si una escritura es «ella
  misma ± k» se decide por instancia.
- **El dibujo puede pasar por un buffer y por una rutina compartida.** La ubicación se sigue por
  instancia y a través de las copias.
- **La sala se escribe junto con el salto de la coordenada de un borde al otro,** en los dos juegos.

**El algoritmo.** Cada pasada es una reproducción de la grabación.

*Pasada A: el mapa del código.* Por instrucción ejecutada, su clase (decisión, llamada, retorno,
salto calculado, otra) y a dónde siguió; y de cada dirección de memoria, cuándo se escribió por
última vez. De ahí sale, para cada decisión, dónde se vuelven a juntar sus caminos (el
post-dominador inmediato), con la llamada unida a su retorno y el retorno como salida de la rutina.

*Pasada B: las teclas.*

- **Fuentes:** cada `IN` del teclado (el byte alto dice las medias filas; cada bit, una tecla) y del
  Kempston. La etiqueta es la tecla y su estado en esa lectura: apretada o suelta.
- **Datos, por bit.** `LD` copia. `AND`, `OR`, `XOR`, `CPL`, `BIT`, `SET`, `RES`, los giros y los
  corrimientos mueven o filtran bits exactamente. Un operando sin etiquetas cuenta por su valor: un
  `AND` contra un bit en 0 borra la etiqueta. Sumas, restas y comparaciones propagan hacia los bits
  altos. Las banderas se llevan por separado: un `RRA` deja la tecla en el acarreo. Para el resto de
  las instrucciones, la unión de lo que leen.
- **Índices:** lo leído de memoria toma también las etiquetas de la dirección.
- **Control:** una decisión tomada con banderas etiquetadas abre un tramo, y todo lo que se escriba
  ahí, registros o memoria, toma sus etiquetas. El tramo se cierra en el post-dominador, dentro de
  la misma activación, o cuando esa activación sale de la pila. Las activaciones se siguen por SP,
  como en el taint de zx-lift. Una interrupción suspende los tramos abiertos hasta que vuelve.
- **Memoria:** lo guardado conserva sus etiquetas y cuenta un paso más; la pila no cuenta. Una
  etiqueta vence cuando el mismo sitio vuelve a leer la misma media fila.
- **Origen propio:** un registro cargado de una celda y tocado solo con `INC`, `DEC`, sumas y restas
  recuerda esa celda, de 8 o de 16 bits.
- **Se anota** cada escritura en memoria que tenga etiquetas: la celda, el valor anterior y el
  nuevo, si es «ella misma ± k» o una asignación, las teclas apretadas entre sus etiquetas, los
  pasos por memoria, el sitio y el frame.

*Qué mueve cada tecla.* Cuentan las escrituras «ella misma ± k» con k distinto de cero y una sola
tecla apretada entre sus etiquetas. Para cada tecla, las celdas alcanzadas con menos pasos por
memoria son las que mueve; las de más pasos son consecuencias, como la caída después de caminar
hasta un borde. Si todas esas escrituras tienen el mismo signo, la tecla mueve la celda en ese
sentido. Una sola en contra, y queda como «la afecta», que es lo que pasa con un salto.

*Pasada C: dónde se dibuja.*

- **Fuentes:** las lecturas de las celdas que mueven las teclas.
- **Dos planos por valor:** qué se dibuja y dónde. Una escritura hereda en «dónde» las celdas de
  las que salió su dirección, y lo copiado conserva su «dónde», sea por `LDIR` o por un bucle. Una
  tabla que ya no se escribe deja pasar el índice.
- **Se anota** cada escritura en pantalla (`4000`–`5AFF`) que tenga «dónde».
- **El dibujo del personaje** son las escrituras en pantalla ubicadas por una celda que mueven las
  teclas. Su posición en cada frame es la caja de esas escrituras.
- **La otra coordenada:** las candidatas salen de la traza, yendo hacia atrás por dirección desde
  los sitios de ese dibujo, como hace `Rebuilds`. Una reproducción más, con ellas como fuentes,
  deja las que ubican las mismas escrituras instancia por instancia.
- **La relación exacta** entre el valor de cada celda y la posición en pantalla, lineal o puntero
  empaquetado. Un caso que no cierre la refuta.

*Pasada D: la sala y las salidas.* Las fuentes son las coordenadas. Se buscan las instancias en que
una coordenada recibe una asignación dentro de un tramo cuya decisión la comparó con una constante:
es el salto de borde. La sala es la candidata de `Rebuilds` que se escribe en ese mismo tramo. Cada
instancia da el borde (qué coordenada, contra qué constante) y la sala nueva: «ella misma ± k», o
leída de un dato. Si sale de un dato de la sala y `Rebuilds` da la tabla de salas, las salidas de
todas las salas se leen de la imagen, también las de las que nadie visitó.

**Dónde va cada cosa:**

- `zx-trace`: el seguidor de etiquetas, junto a `Tracer` y sobre `Z80Replay`, con el mapa del código
  y los post-dominadores. Es la otra mitad de «qué pasó en la reproducción».
- `Trace`: tres datos más, opcionales como los demás: las escrituras con teclas, las escrituras en
  pantalla con su ubicación y los saltos de borde.
- `zx-map-techniques`: `MovedByKeys`, `PlacedOnScreen` y `RoomExits`.

**Tests,** uno por forma, con programas Z80 de pocas instrucciones y teclas guionadas:

- máscara y salto (JSW);
- cascada de comparaciones con retorno (Dynamite Dan);
- tabla de estado;
- llamada dentro del tramo;
- escritura que no cambia nada;
- puntero de 16 bits;
- buffer copiado entero;
- rutina de dibujo compartida;
- teclas leídas en la interrupción y guardadas;
- velocidad;
- tabla de alturas de un salto;
- dos teclas a la vez.

**Salida,** sobre las grabaciones completas y sin decirle nada del juego:

- **JSW:** las teclas de izquierda mueven `85D3` en −1 y las de derecha en +1; `85CF` ubica el
  mismo dibujo; la sala es `8420`; cuatro salidas.
- **Dynamite Dan:** la tecla 7 mueve `C873` en +1 y la 6 en −1; `C872` ubica el mismo dibujo; la
  sala es `CFCA`, elegida entre las cuatro de `Rebuilds`; salidas en X = 29 y en Y = 132.
- **Dizzy:** `E76D` y `D1EC`, las que conoce el plugin. Todavía no hay traza de Dizzy: es lo
  primero a mirar.
- **El costo medido:** tiempo y memoria de cada pasada.

**Lo que puede fallar:**

- **Teclas leídas por la ROM** (`LAST_K`): el barrido de la ROM mezcla las cuarenta. Habría que
  tomar esa celda como fuente por su valor. Queda fuera del primer alcance; se detecta y se dice.
- **Juegos que apuntan la pila a los datos para dibujar:** las activaciones por SP se suspenden
  mientras SP está fuera de la pila.
- **Código que se modifica o salta por tabla:** el post-dominador sale de lo observado. Si una
  decisión no tiene dónde juntarse, su tramo dura hasta que su activación sale.
- **Las tres reglas de clasificación** (una sola tecla apretada, menos pasos por memoria,
  vencimiento al releer) salen de estos dos juegos. Cada una queda atada a un test. Si un juego
  nuevo las contradice se cambia la regla; no se agrega un umbral.
- **El costo:** son cuatro o cinco reproducciones con más trabajo por instrucción, sin medir. Lo
  deducido se guarda por juego; no se recalcula en cada partida.

### 6. Las iteraciones

Recién acá se cambian técnicas. Cada vuelta:

1. Elegir del tablero la clase de falla más grande que tenga una causa común, no un juego suelto.
2. Reproducir la forma rara en una traza sintética: un test rojo.
3. Cambiar la técnica.
4. Tests verdes; después el banco, y comparar el tablero con el anterior juego por juego.
5. Anotar en `verdad.json` lo que se comprobó de los juegos mirados, con su fuente.

Si a un juego le falta un dato que ninguna técnica del conjunto da, se suma la técnica que lo
da (y lo que lea de la traza), con el mismo ciclo.

## Cómo se sabe que zx-lift quedó igual

- Ninguna etapa cambia el código de una técnica ni `GameAnalysis`. Las etapas 1 a 3 agregan un camino,
  mueven y parametrizan; la 5 agrega técnicas que zx-lift no declara; la 6 cambia técnicas que zx-lift ya tiene fijadas.
- La prueba es la misma al final de cada etapa: las cuatro hojas IGUALES contra las versionadas, las
  trazas de referencia iguales tabla por tabla, y los gates en PASS.
- Cuando zx-lift quiera las mejoras, sube la versión, corre esa misma prueba y vuelve a fijar. Si
  una hoja cambia, ese diff es lo que hay que leer, hecho por hecho.

## Reglas para las iteraciones

- **Sin perillas por juego.** `Knob.forGame` existe, pero el plugin no sabe qué juego corre. Un
  umbral nuevo lleva su razón y vale para todos, o se cambia por una señal que no necesite umbral.
- **Un caso raro entra como test antes que como arreglo.**
- **El tablero se compara por juego, no por total.**
- **Una técnica se muda a `zx-map-techniques` cuando el banco muestra que aporta.** Hasta entonces
  se queda en zx-lift.
- **Lo que es de la grabación no es del juego:** desde dónde arranca, cuántas muertes tiene.
- Código y comentarios en inglés, textos de salida en castellano, como en zx-lift.

## Riesgos, y cómo se ven a tiempo

| riesgo | dónde aparece | qué se hace |
|---|---|---|
| el corredor de zx-lift no reproduce muchas grabaciones del archivo | etapa 4 | una `CaptureSource` sobre la máquina de oozx, que sí las reproduce |
| las tres técnicas no alcanzan | etapa 6 | sumar otra de las 36 de traza; si el dato solo está en la otra tubería, se decide ahí |
| una hoja de zx-lift no se regenera igual hoy | etapa 0 | se frena y se resuelve primero |
| la máquina tiene 6,7 GB | todas | una JVM pesada por vez, con `jvm-guard.sh` y el candado compartido |
| el estado estático de `Tracer` | etapa 4 | una captura por vez |
| los juegos de 128K: la traza indexa por dirección de 64K | etapa 4 | quedan fuera del banco por ahora |

## Fuera de este plan

- **Las técnicas que necesitan la captura semántica** (quién arma y quién borra la sala, modos del
  programa, muertes, tipos de baldosa). Hay tres caminos: agregarle a la traza el dato que les
  falta, traer los colectores del núcleo sensible, o dejar eso a los detectores del plugin. Se elige
  con el tablero en la mano.
- Volver `Tracer` una instancia.
- Que zx-lift migre a las coordenadas del emulador de oozx.

## Lo que no se verificó

- Que las hojas de zx-lift se regeneren iguales hoy. Es la etapa 0.
- Que las seis partes de la traza alcancen para las tres técnicas: sale de leer qué métodos
  llaman, no de correrlas con el resto apagado.
- Cuánto tarda y cuánta memoria usa una traza. zx-lift tiene trazas hechas de cinco juegos y
  grabaciones preparadas de doce; del resto del archivo no se sabe cuántas reproduce.
- Qué da cada técnica solo con la traza en un juego que zx-lift no analizó. Los números 66 y 36
  salen de leer el código, no de correrlo.
- De dónde toma la ROM el reproductor de zx-lift, y si eso sirve tal cual adentro de la aplicación.
- Que ese reproductor arranque del snapshot que guarda `RzxRecorder`, el grabador del plugin.
- La etapa 5 está corrida sobre JSW y Dynamite Dan nada más. No se miró Dizzy, ni un juego que lea
  las teclas en la interrupción.
- `valueChangesOf` lee una tabla (`frame_cells`) que hoy solo llena el rastreador viejo de sprites;
  sin ella `Rebuilds` informa el selector sin cuántas veces cambió.
