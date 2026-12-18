# Estado: flujo-tecla-tramo-2
- **Current Phase**: F6 cerrada hasta bc93256; sigue la sala en su plan
- **Plan Phases**: F0–F8 (F4 = F4a/F4b/F4c; F4–F6 viejas reemplazadas el 2026-12-03)
- **Last Action**: f7c completo (X 25/26, Y 24/25, eje 44, cambiados 0, sin pérdidas) y commit bc93256.
- **Next Action**: las X/Y que siguen en los dos ejes (Terramex, Three Weeks, King's Valley, Rex); volver a medir la regla de elección.

## Cómo retomar
`claude --agent dodo` y pedir: "ejecutá el plan wiki/plans/flujo-tecla-tramo-2-plan.md desde wiki/plans/flujo-tecla-tramo-2-status.md".

## Dónde está cada cosa
- Código: worktree `~/detodo/spectrum/versions/oozx-plugins-analisis`, rama `mapas-analisis`, HEAD `debf83c` (libs/zx-trace: KeyFlow, MovedByKeysTest, TinyZ80; libs/zx-map-techniques: MovedByKeys, RoomCell).
- Plan anterior: `wiki/plans/flujo-tecla-a-x-plan.md`, `-status.md`, `-complete.md`.
- Informes: `~/detodo/spectrum/investigacion/reports/` (Estudio, Flujo de la tecla a la X - resultado de la implementación, Diagnóstico F10a, Inventario).
- Herramientas de medición: `~/detodo/spectrum/investigacion/tools/mapas/sondas-flujo/` (etapas.sh, alcance.sh, alcance-banco.py, resumen-etapas.py, hechos.sh, hechos.py, variantes/LEEME.md).
- Variantes guardadas: `sondas-flujo/variantes/` (e4.py omisión, e5.py pulsación, pruebas.java.txt, f10b-sin-fewest.diff, f10b-opcion-c.diff, p9a-acumulador-completo.diff).
- Mediciones: `~/detodo/spectrum/versions/analisis-salida/` (base: `alcance-p9c`; nuevas `alcance-q1…q8`, `hechos-qN/`).
- Línea de base estricta: limpias 11, dos teclas 13, juegos 9. Pruebas: 64 en MovedByKeysTest + 4 de CodeMapTest. KeyFlow 911 líneas, MovedByKeys 161.

## Decisiones de Fernando
- F4b: tandas sin criba (tope 32 tandas, solo toca Wally). Regresión de F3 en KeysOfTheGamesTest (JSW 85D3 O [-2,-1,1] vs [-1]; 1,18M→8,7M escrituras; DD timeout; OOM): arreglar antes de seguir, commit fix aparte; F4b espera sin commit.
- F4a: lugares de etiqueta → criba (pasada con conjuntos sin límite que marca qué candidatas llegan a pantalla) + tandas de 19 por bit; Wally atípico (tope o deuda). Las 7 filas en conflicto de verdad-ejes.tsv (Wally BC70/B09D, JSW II 5081, Dan Dare C014, Switchblade 5D00/5D01, Antiriad F8D2) se miden pero no cuentan para aceptar/frenar hasta que Fernando las confirme. Bits 11–12 verticales por hecho de hardware, se prueban en F4b.
- 2026-12-03 plan nuevo aprobado con los valores recomendados: hechos de posición en MovedByKeys; candidata = cualquier celda self con alguna tecla; nombres position_x/y/xy; ScreenReach aditiva; vertical = bits 5–12; commit por fase. Etiquetas: reciclar o tandas (sin segundo plano). Signo de Wally: deuda. Juegos «no llega»: fuera de este tramo (variante solo-pantalla para el próximo).
- (2026-12-03) **Cambio de estrategia para hallar X e Y**: F0–F3 quedan; se reemplazan F4 (pulsación), F5 (filtro + sacar fewest) y F6 (Y como salto) por un enfoque de dos lados. Hacia adelante `KeyFlow` (tecla → celdas que mueve) solo para no perder X/Y; hacia atrás desde cada escritura a pantalla (4000–57FF, atributos 5800–5AFF) se sigue qué determinó la DIRECCIÓN (registros, copias, tablas de filas, búfer doble con LDIR); el cruce da la posición del jugador; el eje sale de los bits de la dirección (0–4 y desplazamiento = X; 5–12 = Y); la raíz es la celda que sobrevive entre cuadros. Casos de borde a configurar: scroll, solo atributos, posición empaquetada, filas por IX. F7 y F8 se mantienen (F7 adaptada). Plan revisado en flujo-tecla-tramo-2-plan.md.
- F3: se acepta la omisión aunque Wally BC6C/BC70 salgan de SI (pasos en contra con las teclas de dirección; hechos de Wally 368→42). Queda como deuda que F5 tiene que recuperar; si F5 no la recupera, se vuelve a discutir. Reintento p9a (Antiriad F8D2) no corrido.
- (2026-11-30) Orden: base/paso → omisión → pulsación → recién después filtro de ruido y sacar `fewest`.
- (2026-11-30) Filtro: grupo de control (paso que también aparece con la tecla leída sin apretar) + escrito por código de la ROM; sin rangos de direcciones.
- (2026-11-30) Sala: filtro de candidatos dentro de RoomCell (un solo dueño); las celdas que RoomCell prueba en Monty, Abu Simbel y Sir Fred valen como verdad secundaria.
- (2026-11-30) Commit al final de cada fase aprobada y seguir; parar solo en decisiones de Fernando o si una variable sale de SI.
- (2026-11-30) F2: la forma mínima se descarta (variante t2-f2-base-paso-minima.diff); se prueba con dos juegos de etiquetas (base y paso separados hasta el guardado).
- (pendiente) Nombre del hecho de salto (pregunta 6, se decide en F6); KeyWrite sin cambios salvo que F1 muestre lo contrario (pregunta 7).
- (pendiente, para F5) Definición de (d): amplia («mismo signo con toda tecla que llega, ≥2 teclas»), recomendada; la literal deja (e) en 49 %. Y si (b) se acepta en forma `ge-none` (compara cantidades: el plan pedía sin umbrales; es una comparación, no un número fijo).
- Heredadas: criterio estricto de resumen-etapas.py, no el conteo `dos teclas` de tabla.md; 24 juegos con -Dmax.frames=8000 (Uwol 40000, Three Weeks 30000); una JVM pesada a la vez con flock; nada de mvn install; ninguna variable sale de SI sin razón escrita.

## Notas arrastradas (de revisiones)
- (F10a/f10b) Sacar `fewest` da 1.837 → 4.248 hechos; solo 201 en 5B00–5CFF; JtN II 25 → 841 (787 de `[-1]` en FB00–FDFF, 3 guardados). El filtro de rango no alcanza.
- (F10a) Switchblade 5E1D: una sola escritura desplaza a otras tres; Wally BC70 teclas 1 y 2 con una muestra.
- (F8) Sir Fred 8496: M/K en 8A4A, 8B74, 94F1 son ruido de etiquetas.
- (9a) CPL/SCF/CCF exactos rompen Antiriad F8D2 (hueco de tramos: la decisión de salida del bucle de lectura cierra en su propio join) y Uwol 9.489 → 230.829; reintento solo en F3.
- (F7 del plan anterior) Zorro CD06: RIGHT nunca escribe el bit 3 de CD08 en la grabación.
- alcance.sh corta líneas a 260 caracteres y hechos.py trunca (Wally BC6C): se arregla en F0.
- e4.py/e5.py: los anclajes de texto parecen seguir, pero se reescriben sobre el código actual, no se aplican a ciegas.
- Sala: `Decided.cell` es el origen exacto; los 0 candidatos de Monty/Abu Simbel/Sir Fred/Rex pueden ser una decisión sobre una copia de la X.

## Fases reemplazadas
- F4 vieja (la pulsación que sigue no vence, `e5.py`): reemplazada; queda como contingencia de recall (si una maestra con alcance de pantalla no es candidata por etiqueta vencida).
- F5 vieja (filtro de ruido + sacar `fewest`): absorbida por el cruce con la pantalla; `fewest` se saca en la F5 nueva; el filtro por grupo de control/ROM no se escribe (el control queda solo como medición).
- F6 vieja (la Y como salto): absorbida por el eje vertical del cruce (F5 nueva) y los casos de borde (F6 nueva). La deuda de Wally `BC6C`/`BC70` se recupera en F5 nueva como celda hallada; la dirección por tecla sin pasos en contra queda pendiente de Fernando.

## Tabla de estado

| Fase | Objetivo | Estado |
|---|---|---|
| F0 | Herramientas de medición | ✅ Solo sondas |
| F1 | Diagnóstico del ruido | ✅ Solo lectura |
| F2 | Separar la base del paso | ✅ Commit debf83c |
| F3 | La omisión de la tecla | ✅ Commits c40a37f y dbbfde2 |
| F4a | Censo de candidatas y verdad de ejes | ✅ Solo lectura |
| F4b | Etiquetas de dirección: caso directo | ✅ Commit 679c80b |
| F4c | Tablas de filas y búferes | ✅ Commit 0a007a5 |
| F5 | Cruce entre tecla y pantalla | ✅ Commit f392368 |
| F5r | Rendimiento | ✅ Commits ab0fa10 y ce4fb5b |
| FK1 | La relectura no borra lo que la tecla sostiene | ✅ Commit db52493 |
| FK2 | Código automodificado | ✅ Commit 1d8870a |
| FK3 | Control indirecto: saltos por tabla | ✅ Commit f0311d7 |
| FK4 | Grabaciones de 128K | ✅ Commit 33d23fe |
| F6 | Casos de borde hasta dced95a | ✅ Último commit dced95a |
| F6b | Joystick, pila, multiplicación y ROM | ✅ Commit 390ce24 |
| F6c | Ancho del mapa (Uwol) | ✅ Commit bc93256 |
| F6d | Posición guardada como suma (Saboteur) | ✅ Commit bc93256 |
| F7 | La sala | ⬜ Sigue en el plan sala-con-xy-conocidas |
| F8 | Cierre | ⬜ Pendiente |

### Decisiones F5 (2026-12-05)
- Celdas H+V simétricas: quedan position_xy en F5; el eje y el signo por escritura en KeyFlow van en F6.
- Antiriad: la pasada de alcance deja de retener las KeyWrite (KeyTrace), en F5.
- Compañera V-sola: tiene que ser una celda self movida por otra tecla.
- Los alcances solo a atributos van en F6; una raíz ambigua cuenta como hallada.

### Oráculo y fases FK (2026-12-10, decisión de Fernando)
- Verdad corregida desde el código (agentes que leyeron cada desensamblado, direcciones verificadas): King's Valley X F275/Y F273, Kokotoni 7929/792A, Terramex 5B04/5B05, Abu Simbel 976E/9786, Dan Dare X C013/Y C012, Switchblade 5D00/5D01, JSW II Y 5081, JSW Y 85CF, Wally una celda por personaje (BC6C..70 / BC71..75; el controlado lo da B09D), Three Weeks 6CB6/6CB7. Las celdas viejas quedan como «otra» con su nota de copia. Respaldos `*.antes-oraculo-2026-12-10` y `*.antes-tw-2026-12-10` en sondas-flujo.
- `alcance-banco.py` pide las celdas nuevas.
- Con q5 viejo contra la verdad nueva: X 13/20 → 17/26, Y 8/18 → 16/24, eje cambiado 0.
- Fases FK1–FK4 agregadas al plan entre F5r y F6 (causas: relectura, automodificado, control indirecto, ventana/128K).
- FK4, sonda de Three Weeks sobre la grabación entera (`SondaTresSemanasCuandoTest`, 120.000 cuadros, salida `analisis-salida/sonda-tres-semanas-cuando.txt`): ninguna instrucción de la cadena (A9DF, AA10, 9659, 9784, 97AF, ni la rutina de sprites B8C2) se ejecuta nunca; `6CB6`/`6CBF` cambian 4 veces en los cuadros 0–1999 y después nunca. Casi toda la ejecución está en la ROM (páginas 03, 0B, 10, 15: 0300–15FF) y nada por encima de 83xx. En nuestro emulador esta grabación no llega a jugar el juego (se queda en ROM: carga, menú o la reproducción se desincroniza). La causa no es KeyFlow ni la ventana de cuadros: es la reproducción. Three Weeks sale de la vara de KeyFlow hasta que se arregle o se cambie la grabación (decisión de Fernando).

### Revisión 1 de F5 (2026-12-10, Fable): corregido
- Compañera V-sola: ahora exige que la mueva una tecla que no mueve a la celda (antes la condición era solo «hay alguna en filas sola»). La prueba del «límite conocido» se invirtió (misma tecla → position_xy + position_y); nueva: compañera de admisión débil no cuenta.
- Raíz ambigua: ejes que se cruzan (no iguales), mismo sitio de dibujo y una tecla en común; `Integer` comparados con equals. Pruebas nuevas: xy + x en cadena, dos X de una tecla en sitios distintos, puntero de 2 bytes (H bajo, V alto).
- Diferido (anotado, sin código): bits alcanzados por eje en el Proof (F6); hechos de posición fuera de `data`; asimetría (no hay regla espejo de compañera H-sola); teclas débiles (`w.keys()`) en el Proof; la prueba `aKeyKeptInMemoryBeforeItIsUsedMovesThroughOneStore` se mantiene (sigue pasando sin fewest; decidir en el informe).
- La unión por pc puede quitar la Y de un empaquetado por la Y de otra entidad movida por otra tecla en la misma rutina: medir en q5b como causa de eje perdido.

### Decisión rendimiento (2026-12-06)
- Perfil (Caterpillar/Fable): KeyFlow ~87 % de cada pasada; emulación 6-11 %. Traza grabada y core rápido descartados.
- Fase F5r tras el commit de F5 y antes de F6: A no repetir writes(), B seis ediciones mecánicas en KeyFlow (scratchpad parche.py), C tandas en paralelo. D (criba por grupos) queda para después.
- Ojo: el argLine del pom fija -Xmx2g y pisa el -DargLine de los scripts.

## Aceptación de F5 (2026-12-10, q5b contra la verdad corregida)

- Posiciones: X 17/26, Y 16/24, eje cambiado 0, eje limpio 8, xy 25, raíz ambigua 32, sobrantes 241 (q5: igual salvo ambigua 29). La regla de la compañera corregida no separa ningún xy.
- Las «SI» de q3: ninguna pierde `moved_by_key`; sacar `fewest` suma teclas (Monty FF02/FF03, Crimbo 8385, Finders AA70, Wally BC6C/BC70). Estricto `resumen-etapas.py q3 q5`: 12/14/10 = q3.
- Única SI sin posición: Jack the Nipper II 88E2/88E3. Razón (código): dibuja en un búfer y un volcador de celdas sucias (BC72–BD19, puntero BDED) arma la dirección de pantalla; la posición no decide la dirección. Las que salen (BDED/BDEE/BDF1) son del dibujador.
- Sobrantes: las 241 explicadas desde el desensamblado por tres agentes, ninguna sin clase: `sondas-flujo/sobrantes-q5b-clasificados.tsv`. Por clase (filas, algunas agrupan tablas): a copia 6, b otro byte del jugador 23, c otro objeto 31 (69 celdas de Dynamite Dan son objetos de sala en tablas de 8 bytes), d dibujador 27, e sala 6, f otra 20. Ningún sobrante es la X/Y del jugador.
- `KeysOfTheGamesTest` verde (2 pruebas, 585 s).
- Parada: no se dispara.
- Pendiente de decisión de Fernando: Antiriad. El código dice jugador = objeto 1, X F8D2 / Y F8D3 (los enemigos lo persiguen en `$B892 LD IY,$F8D2`); F8D2 se mueve con 6/7. La verdad tiene X maestra F904 (objeto 2, solo «afectada»).
- Notas para F6/FK: Rex A1F3 y Sir Fred 6AA2 son operandos automodificados (FK2); King's Valley F274 es la fracción de la X de 24 bits; Three Weeks: las teclas llegan al cursor de la ROM (5C86/5C8A/5C8B), coherente con FK4.

## F5r (2026-12-10)
- A: `KeyTrace.writes()` guarda su resultado (la sonda hacía dos pasadas completas). C: las tandas de `screenReaches()` corren de a `-Dkeytrace.threads` (3 por defecto) en un ForkJoinPool propio; el orden de los alcances se mantiene; las uniones de `CodeMap` se calculan antes de repartir el mapa.
- Prueba nueva: `theBatchesAreFollowedAtTheSameTimeAndTheirReachesKeepTheOrderOfTheBatches` (roja antes). ScreenReachTest 31, MovedByKeysTest 92, CodeMapTest 4.
- Medición (etiqueta f5r): Sir Fred y Zorro idénticos a q5b; segundos del análisis 321→198 y 619→356; memoria 733/859 MB (q5b 750/471).
- B (seis ediciones en KeyFlow): el script `parche.py` estaba en el scratchpad de la sesión del 2026-12-06 y se perdió; rehacerlo pide perfilar de nuevo. Queda sin hacer.
- Antiriad: verdad corregida a X F8D2 / Y F8D3 (objeto 1); F904/F905 «otro objeto». Recuento q5b: Y 17/25.

### FK1 medido (2026-12-11, etiqueta fk1) — FRENADO, sin commit
- Regla: la relectura vence lo escrito solo si la tecla cambió de estado (`keyWas`/`readAs` en KeyFlow).
- Gana: Rex X, Crimbo Y, Horace Y, Terramex Y, Switchblade X e Y. Total X 18/26, Y 18/25 (q5b 17/26, 17/25).
- Pierde: Zorro X e Y, Wally Y (2/2 → 0/2). Causa: las candidatas explotan y pasan el tope de 32 tandas;
  quedan SIN-EXAMINAR (Zorro 530, Wally 3412, King's Valley 2754, Rex 1761; en q5b 0–22).
- Ruido: sobrantes 241 → 457; hechos totales ~5.300 → ~20.000 (King's Valley 20 → 4940, Rex 55 → 2652, Wally 793 → 4799).
- Se cumple la parada del plan: se discute con Fernando antes de seguir. Código FK1 sin commitear en el árbol.

### FK1 rehecho (2026-12-11/12): fk1b → fk1e
- fk1b (memoria escrita este cuadro o el anterior conserva la tecla apretada; registros/tramos con la regla vieja):
  igual explosión que fk1. Causa: Rex mueve un búfer de mapa EB00–ECFF con la tecla 6 (≈2.100 celdas); es efecto
  real de la tecla, no ruido, y llena el tope de 32 tandas.
- fk1c: `KeyTrace.candidates` ordena las sueltas primero (por cuántas celdas mueve la instrucción que las escribe).
  Vuelven Zorro y las Y de Wally. X 19/26, Y 20/25.
- fk1d: solo conserva la tecla que sigue APRETADA (una suelta no). Switchblade (ganada en fk1c) se pierde: su caso es
  FK2 (operando automodificado); la ganancia venía de la tecla suelta. Respecto de q5b no es pérdida.
- fk1e: `MovedByKeys` toma el sentido mayoritario (≥ 4 a 1) cuando no hay estado que dirija: Monty FF02 vuelve a
  moved Q −2 / W +2 (la inercia de AFDC daba algunos pasos al revés).
- Resultado fk1e vs q5b: X 18/26 (17), Y 19/25 (17), eje correcto 12 (8), cambiado 0, sobrantes 418 (241), segundos 5.469 (8.069).
  Gana Rex X A0B6, Crimbo Y 8386, Horace Y FC18. Ninguna maestra deja de hallarse.
  Pasan de affected a moved: Abu Simbel 976E, Sir Fred 8496, JSW II 5080, Dan Dare C012. De xy a x: JSW 85D3, Zorro CD05.
- Razón escrita (regla: ninguna SI pierde hechos sin razón): Monty FF03 (Y) pasa de moved (K −, O +) a affected con
  Q/W/O/K/SPACE en los dos sentidos; sigue position_y. La velocidad vertical vive en el par AFDC/AFDD (`$ACDD LD
  ($AFDC),HL`), que se conserva entre cuadros y que FK1 deja a nombre de la tecla apretada; caer/saltar mezcla sentidos.
- Sobrantes nuevos de fk1e (177, vs q5b) clasificados desde el desensamblado (2 agentes, evidencia muestreada):
  `sondas-flujo/sobrantes-fk1e-clasificados.tsv` (44 filas, tablas agrupadas). Ninguno es la X/Y del jugador.
  Rex 111: disparos y enemigos (5B60, 5D22, 5E66), sus velocidades/estados, copias A093/A095, A0BC = velocidad de caída
  (`$D152 LD A,($A0B7)` / `$D158 ADD A,(HL)` con HL=A0BC). Resto: salto/caída de Horace (FC1E/FC1F) y Zorro (CD33/CD34),
  objetos de Wally, Monty, King's Valley, Finders, Dan Dare, Bruce Lee; cursores de dibujadores.
  Posible copia nueva para la verdad: King's Valley F243 (fuente del LDIR a F180).

### FK1 — revisión Fable y medición final `fk1f` (2026-12-12)

- Revisión (queen-of-hearts, Fable): NEEDS_REVISION. Corregido:
  - MAYOR: límite de cuadro corrido en uno (lo escrito tras la última lectura del cuadro conservaba la tecla tres cuadros). `serial++` antes de abrir cuadro; prueba nueva `whatIsWrittenAfterTheOnlyReadingOfAFrame…` (roja con el orden viejo); guarda ajustada a first+1.
  - Menores: comentario de `KeyTrace.candidates`, cuenta `against` en la prueba de `moved_by_key`, javadoc de «cuadro».
- Anotado sin cambiar: (a) la tecla apretada renueva la memoria cuadro a cuadro (es lo que hace andar el salto; efecto medido); (b) sin joystick Kempston, si el puerto da 0xFF las teclas 40–44 quedan «apretadas» y lo que escriben no vence — revisar; (c) Rex deja 1.703 celdas SIN-EXAMINAR (búfer EB00–ECFF), pero su X sale.
- `fk1f`: X 18/26, Y 19/25, eje correcto 12, cambiado 0, xy 25, ambigua 36, sobrantes 414, 5.427 s (q5b: 17/26, 17/25, 8, 0, 26, 34, 241, 8.069 s).
- Pérdida de hechos de maestras/SI contra q5b: ninguna. Los cambios son todos mejoras: JSW 85D3 y Zorro CD05 xy→x; Wally BC6C, Abu Simbel 976E y JSW II 5080 affected→moved. Monty FF02 y FF03 vuelven a `moved_by_key` (la razón de FF03 escrita arriba ya no hace falta).
- SIN-EXAMINAR: JSW 0, Monty 0, Rex 1.703.
- Sobrantes nuevos: clasificados en `sobrantes-fk1e-clasificados.tsv`; ninguno es X/Y del jugador.

### FK2 — código automodificado (2026-12-12, sin commit todavía)

- Cambios: (a) el inmediato de una instrucción lleva las teclas que tiene su byte en memoria (`immediate()`, con atajo si el byte no tiene etiquetas), también en `LD rr,nn` (`loadPair`); (b) `CodeMap` marca `decides` un salto cuyo destino cambió en la corrida (no CALL ni RET), y `decide()` toma las teclas de los bytes propios del salto; el `Decided` de ese salto no toma celda del flag.
- Pruebas: `aKeyStoredInTheOperandOfALoadReachesTheCell`, `aKeyThatPicksTheTargetOfAJumpGovernsWhatItRuns`, `aKeyStoredInTheOperandOfALoadOfAPairReachesTheCell` (las tres rojas antes), `aKeyInTheOperandOfAJumpThatAlwaysGoesTheSameWayDecidesNothing`; CodeMapTest `aJumpWhoseTargetCodeRewroteDecides…`, `aJumpThatAlwaysGoesTheSameWayDecidesNothing`. MovedByKeysTest 104, ScreenReachTest 32, CodeMapTest 6.
- Primera tanda (`fk2`, antes de la revisión): Switchblade X 5D00 e Y 5D01 halladas; JSW, Monty y Rex iguales a `fk1f`.
- Saboteur: la tecla ya llega a 9C41 (X, tecla 8), 9C40 (Y, CAPS) y 9C42 (desplazamiento 30Y+X); antes a ninguna. No sale posición porque dibuja en un búfer fuera de pantalla (`$B8E0 LD HL,($9C42)` + `$6991`) y después lo copia: mismo caso que Jack the Nipper II, es del lado de la pantalla, no de FK2.
- Revisión Fable: NEEDS_REVISION, corregido: `LD rr,nn` perdía las teclas (MAYOR); atajo de rendimiento en `immediate()`; celda del `Decided` en saltos sin flag; pruebas que faltaban.
- Anotado sin cambiar: `CALL nn` con destino reescrito no decide (fuera de FK2 tal como está escrito; barato de agregar, decidir); `JP cc,nn` con operando reescrito solo mira el flag; un operando que es la posición no queda `self`; `memKeys` no distingue bancos 128K (ya pasaba con datos).
- Medición completa en curso: `fk2b`.
- `fk2b` (con la revisión): X 19/26, Y 20/25, eje correcto 12, cambiado 0, xy 27, ambigua 38, sobrantes 433, 5.936 s. Solo cambia Switchblade (X e Y halladas, `xy`). Ninguna maestra pierde hechos contra `fk1f` ni contra `q5b`.
- Otros cambios de hechos: Saboteur gana 9C40/9C41/9C42 `moved_by_key`; Abu Simbel 97E4 (no maestra) pasa de `position_y` a `position_xy`; Jack the Nipper gana 7D87 `moved_by_key` 7; Monty gana 5C78 (FRAMES de la ROM) `moved_by_key` O/Q/W +1 — ruido de la ROM, anotado.
- Sobrantes nuevos (19, todos Switchblade): clasificados en `sobrantes-fk2b-clasificados.tsv`; ninguno es X/Y del jugador (páginas de los otros objetos que mueve la misma rutina $9B71, y un cursor de tabla).

### FK2 commiteado (`1d8870a`, 2026-12-12)

### FK3 — control indirecto (2026-12-12): commiteado por decisión de Fernando

- Las tres Y que FK3 debía traer ya salían tras FK1/FK2 (King's Valley F273, Zorro CD06, Horace FC18): la aceptación del plan ya se cumple sin FK3.
- Cambio: `decide()` en un salto sin condición toma también las teclas del registro al que salta (`addrReads`: JP (HL)/(IX)/(IY)), así un despachador por tabla indexada con la tecla abre tramo.
- Pruebas: `aJumpThroughATableIndexedByTheKeyGovernsWhatItRuns` (roja antes), negativa `aJumpThroughATableIndexedByACounterDoesNotTakeTheKey`, `aStepReadThroughAPointerAKeyDecidedCarriesTheKey` (ya pasaba). MovedByKeysTest 107, ScreenReachTest 32, CodeMapTest 6.
- Revisión Fable: APPROVED; sugerencias aplicadas (solo `addrReads`, prueba negativa, nombre de prueba).
- `fk3`: X 19/26, Y 20/25, igual que `fk2b`; sobrantes 433 → 437 (King's Valley F1AC `position_xy`, F36A; Dan Dare C041, C046, C06B `position_y`, C01A, C06E). Ninguna pérdida. 5.828 s.
- Decisión pendiente: es ruido sin maestras (la parada de FK1 diría no commitear). Opciones: (1) commitear igual por ser el mecanismo correcto y el ruido chico (+4); (2) dejarlo fuera. El diff completo está en `wiki/plans/fk3-control-indirecto.patch` y sigue en el árbol sin commit.

### F6 — arranque (2026-12-12): el acarreo que inventa el eje vertical

- Medido: 27 maestras halladas salen `position_xy`. En Bruce Lee la X `CCAB` aparece en las filas en todas las escrituras.
- Causa en el código: `KeyFlow.ripple` sube la etiqueta de un bit a todos los de arriba, haya o no acarreo real. Bruce Lee copia el sprite con `INC E`/`INC D` (`$C316–$C329`): E lleva la columna en 0–4 y fila en 5–7, y `INC E` pasa la X a la fila aunque el acarreo de la columna casi nunca ocurra.
- En curso: acarreo según los valores reales (sensibilidad de un bit en el sumador completo), con pruebas, implementado por un agente Fable. Después: medición `f6a`, revisión, commit.
- Revisión Fable 1: NEEDS_REVISION — al sumar un valor consigo mismo (`ADD A,A`, `ADD HL,HL`) la tecla podía perderse del bit al que se corre (Y×32 se arma así). Medición `f6a` cortada y descartada. Corregido por el agente: caso «mismo registro» como desplazamiento exacto, término de giro conjunto, flag C con el acarreo real; 8 pruebas más (CarryChainTest 18) y 3 pruebas viejas de flags ajustadas para que el acarreo dependa de verdad de la tecla (lo esperado no cambió).
- `f6b`: X 19/26, Y 20/25, **eje correcto 12 → 19**, cambiado 0, **xy 27 → 20**, ambigua 38, sobrantes 436, 6.519 s. Pasan a un eje: Rex A0B6 x, Crimbo 8385 x, Wally BC6C x, BC71 y, BC75 y, Abu Simbel 9786 y, Finders AA71 y. Ninguna maestra pierde hechos.
- Reparto por escrituras (columna contra fila) de las maestras que siguen `xy`: el eje dominante acertaría 27 y erraría 4 (Dynamite Dan C873 y Zorro CD05 alcanzan las dos en las mismas escrituras; Switchblade 5D00/5D01). Con `fk3` eran 23 contra 13.
- Bruce Lee CCAB: en la escritura principal (`$C2AA`) ya es solo columna; queda `xy` por 28 escrituras de `$C317`, cuyo destino sale de `IX+8/IX+9` (columna/fila en celdas armadas con topes en `$D2C3–$D2E6`, después de un `JP (HL)`).
- Verdad a corregir: JSW `85D2` figura como X (derivada/extra) pero es el byte alto del puntero de Willy (fila); el análisis la da como fila.
- Commit `b2df7bf` (acarreo según los valores reales).
- Siguiente causa de `xy`: el idioma de mezcla de bits `XOR r / AND n / XOR r` = (A & n) | (r & ~n). Por valor r se cancela donde n=1, pero las etiquetas no: la columna pasa a la fila y la fila a la columna. Bruce Lee `$C302–$C305` (`XOR L / AND $E0 / XOR L`), ROM PIXEL-ADDR `$22AA` (Kokotoni: `XOR B / AND $F8 / XOR B`, `XOR B / AND $C7 / XOR B`). En curso: regla exacta para las tres instrucciones seguidas (agente Fable).

### F6 — por qué la X de Kokotoni (7929) sigue `xy` en f6c (2026-12-12, lectura de código)
- Alcanza las filas solo en las escrituras de `$7089` y `$715A` (≈ 370 de 3.000), que vienen justo después de `INC HL` sobre el puntero de pantalla `7530` (bits 0–4 de L = columna, 5–7 = fila dentro del carácter).
- El acarreo «sensible» de b2df7bf cuenta el bit de la X en el bit 5 cuando cambiar UN bit haría acarrear: con `INC`, eso pasa cuando a la columna le falta exactamente un 1 (columnas 15, 23, 27, 29, 30: 5 de 32 ≈ 15 %, coincide con el 12 % medido). Es una dependencia contrafáctica real, pero el juego nunca la recorre (el sprite no cruza de fila por ese INC).
- Opción a medir: que la etiqueta suba al bit siguiente solo si el acarreo ocurrió de verdad en esa escritura (acarreo real), no si ocurriría con un bit distinto. Con la tecla apretada el paso es ≠ 0 y el acarreo real lleva la tecla adonde corresponde; los cuadros sueltos dejan la tecla en su bit. Riesgo: perder alcance que hoy sale; se mide como fase propia de F6.

### F6 — mezcla XOR r / AND n / XOR r (2026-12-12)
- Regla: en esas tres instrucciones seguidas cada bit de A queda solo con las teclas del valor del que salió (máscara 1: A de antes; 0: r). r es un registro o el mismo byte de memoria; n una constante sin tecla (un registro con una constante también vale). Casos: PIXEL-ADDR de la ROM `22AA` (Kokotoni), Bruce Lee `$C302`.
- `f6c` (24 juegos): X 19/26, Y 20/25, **eje correcto 19 → 24**, cambiado 0, **xy 20 → 15**, ambigua 38, sobrantes 436 (igual). Ganan eje solo: Bruce Lee CCAB x / CCAC y, Antiriad F8D2 x / F8D3 y, Kokotoni 792A y. Ninguna maestra pierde hechos. 7.965 s (f6b 6.519; corrió compartiendo la máquina con otra sesión tras el reinicio).
- Revisión Fable: APPROVED. Aplicado: si un tramo de decisión se cierra en medio de la mezcla, se cancela (`closeStretches`); 7 pruebas más (interrupción en medio, máscara con tecla, máscara en registro, otro byte de memoria, constante primero, tecla apretada, decisión que se junta en medio — esta falló sin el arreglo).
- Siguen `xy` (15): Dynamite Dan C873, Rex A0B7, Horace FC19, Zorro CD06, Wally BC70, JSW II 5080/5081, Sir Fred 8496/8497, King's Valley F275/F273, Kokotoni 7929, Finders AA70, Switchblade 5D00/5D01.
- KeysOfTheGamesTest verde (2 pruebas, 505 s). Commit 2e597c2.

### F6 — reparto de las 15 `xy` de f6c (escrituras que alcanzan columna H / filas V)
- Fuga chica al otro eje: Kokotoni 7929 (H 12.048 / V 757, tras `INC HL`: el acarreo «sensible»). Fable implementa ahora el acarreo real (solo bits del resultado; el flag C sigue sensible).
- Fuga de 20–50 %: Wally BC70, Sir Fred 8496/8497, Rex A0B7, Horace FC19, Finders AA70, JSW II 5080/5081, Zorro CD06. A medir si el acarreo real las limpia.
- Mezcla total en una sola escritura: Dynamite Dan C873 (`D23E`), King's Valley F275/F273 (`D059`): H = V en el mismo pc; otra causa (posiblemente un puntero de 16 bits que arma X e Y juntas).
- Switchblade: la «X» 5D00 alcanza casi solo filas (H 36 / V 85.812) y la «Y» 5D01 sobre todo columnas. Dibuja en un búfer (`$6F08`, rutina automodificada `$8C9D`/`$8CB0`) que después se copia; el eje que hereda el byte copiado depende de cómo está armado el búfer, así que puede ser artefacto del búfer y no verdad cambiada. No toco la verdad; pregunta para Fernando si se quiere verificar.

### F5r parte B — pistas de la sesión del traductor (2026-12-12)
- Perfil JFR de la reproducción RZX del traductor (mismo modelo OOZ80): el núcleo es ~20 %; los listeners por instrucción/acceso son 50–62 % (HashMap<Integer,…> por dirección con boxing, objetos nuevos por paso: int[], List.of, visitantes; cadenas de instanceof). Arreglo previsto allá: arrays por dirección, visitantes reusados, cero objetos por paso.
- Herramientas: `investigacion/tools/traduccion/nightly/runs/speed-prof/` (agg.py, incl.py sobre `jfr print --events jdk.ExecutionSample`); medir con `-XX:StartFlightRecording=filename=x.jfr,settings=profile`.
- Sin Maven por juego: compilar una vez y copiar classes/test-classes/jars (`nightly/prepare.sh`), correr con `java -cp ... RunOne <ClaseTest> <método>` (`nightly/check/RunOne.java`).
- Heap vivo ~350 MB con -Xmx3g: bajar -Xmx permite 2 JVM a la vez.
- La traducción a Java y el núcleo `generated` no sirven tal cual (sin efectos por lectura/escritura).
- Próximo: perfilar KeyFlow con JFR en un juego (después de f6d) y decidir los arreglos por el perfil.

### F6 — acarreo real (f6d, 2026-12-12)
- Regla: los bits del resultado de una suma llevan la tecla solo por un acarreo que hubo de verdad en esta corrida; el flag C sigue «sensible» (todo acarreo que habría habido) y las restas no se recortan (6 pruebas fijan «hasta donde llegaría el préstamo»; invertir la condición del préstamo queda para cuando haga falta).
- Medición f6d (24 juegos): TOTAL igual a f6c (X 19/26, Y 20/25, eje correcto 24, xy 15, ambigua 38, sobrantes 436). Ninguna maestra cambia ni pierde hechos; se limpian celdas no maestras de xy a x (Finders 23677/43640-43664, Kokotoni 30015, Switchblade 24065…25601).
- Kokotoni 7929: V 757 → 24 (H 12.048); sigue `xy` por 24 escrituras sueltas en 7075/7089.
- Revisión Fable: NEEDS_REVISION solo de pruebas → arreglado (vuelve la variante 00FE con 4 escrituras, la 00FF con nombre propio; sacada la aserción CP 1 que no pasaba por el acarreo; javadocs; término «sensible» calculado una vez).
- Suites verdes: CarryChain 23, LogicMerge 13, MovedByKeys 107, ScreenReach 33, CodeMap 6, KeyFlowArithmetic 16.

### F5r parte B — velocidad (2026-12-12)
- Perfil JFR de Sir Fred (8000 cuadros): KeyFlow ~81 % (readSince 15 %, getRegister 9 %, couldWrite, sumas de tramos). Arreglos sin cambiar resultados: registro de lecturas en orden, tramos sumados hasta que cambian, registros buscados una vez, closeStretches sin trabajo si nada cierra. 360 s → 255 s, salida idéntica byte a byte; KeysOfTheGamesTest 505–686 s → 426 s. Revisión Fable: un `if` sin llaves en `decide()` (arreglado). Commit ce4fb5b.
- Corredor nuevo sin Maven por juego: `sondas-flujo/rapido/preparar.sh <etiqueta>` compila una vez y copia las clases a `analisis-salida/clases-<etiqueta>/`; `RAPIDO=1 hechos-banco.py <etiqueta>` corre cada juego con java directo (-Xmx2g). El árbol se puede editar mientras mide.
- Herramientas en el scratchpad (`volcar/`): `Volcar <rzx> <pc> <salida>` vuelca los 64K la primera vez que corre pc (para desensamblar código que el juego arma después del snapshot); `Mirar <rzx> <pc> <celdas> <veces> <desde>` (-Dcon.lugar=true) muestra las teclas y lugares de cada bit de cada registro y los tramos abiertos antes de pc.

### F6 — Dynamite Dan D23E (2026-12-12)
- Código real (volcado en el cuadro 282): DE = (C872) → E8D2/E8F7 arma la dirección: E = (Y&7)<<5 + X con `ADD A,D`; D = 40|tercio + (Y&7). X (C873) siempre < 32.
- Causa de la mezcla: la etiqueta de lugar va en los 8 bits de la celda; los bits 5-7 de X valen siempre 0 pero llevan la etiqueta, y `ADD A,D` la pone en los bits 5-7 de E (filas). No es acarreo.
- Regla (Fable implementando): un bit de la celda que nunca cambió en la corrida no lleva el lugar; el CodeMap (primera pasada) anota qué bits de cada byte cambiaron.

### F6 — King's Valley D059 (2026-12-12)
- `D059 LD (DE),A` sirve a dos cosas: el dibujo del jugador (DE con X en E0-4 e Y en E5-7/D: ejes bien) y la copia de pantalla completa `D042` desde un búfer (`D968`) ordenado por columnas: dentro de una fila de pantalla el origen avanza `C0` por byte y el destino 1.
- Causa de la mezcla: `reach()` hereda en la escritura a pantalla el alcance que tenía el byte del búfer (`memReach[origin]`), medido sobre la dirección del búfer; en un búfer por columnas X queda en los bits altos e Y en los bajos, así que los ejes llegan cruzados y mezclados (las REACH con H = V = valor de 100.000 escrituras).
- Regla propuesta: heredar el alcance solo si la copia conserva la forma de la pantalla: la misma instrucción repite la diferencia destino−origen de su copia anterior (pantalla en sombra, LDIR). Sin números. Probablemente explica también Switchblade (búfer `6F08`).
- f6e (ce4fb5b con el corredor nuevo, sin cambios de lógica): idéntica a f6d en los 24 juegos byte a byte; cómputo 7.507 s → 6.001 s con la máquina compartida.

### F6 — reglas implementadas (Fable, sin commitear, 2026-12-13)
- Lugar solo en los bits que cambiaron (CodeMap.changedBits; memKeysOf también saca el lugar de los bits fijos aunque alguien lo haya guardado en la celda).
- Herencia del alcance solo si la instrucción repite la distancia destino−origen de su copia anterior (copyGap por pc; un byte cambiado en su lugar conserva su alcance). Límites anotados: copia desenrollada no hereda; búfer de filas más angostas hereda dentro de la fila. Alternativa a evaluar si hace falta: `gap & 0x1f == 0`.
- Revisión Fable NEEDS_REVISION → arreglado (LogicMergeTest vuelve a fijar la mezcla, prueba de changedBits, quitar lugar guardado de bits fijos). Suites 187 verdes; KeysOfTheGamesTest verde (514 s). Medición f6f en curso.
- f6f (reglas 1 con CodeMap.changedBits + 2): TOTAL igual salvo sobrantes 436 → 408; King's Valley F275 (X): V 552.359 → 1.599 (casi limpia). Dynamite Dan sin cambio: C873 toma 00..1D jugando, pero dos escrituras sueltas sin tecla (2B, CD, armado del nivel) marcaban los bits 5-7 como cambiados. Wally BC6E/BC6F (personajes 2 y 3, no maestras ni controlados) pierden position_x: bien, no son el jugador.
- Regla 1 afinada (Fable): la máscara son los bits que movió la tecla (OR de before^after de las KeyWrite self con teclas, `KeyTrace.movedBits`, compartido con las pruebas); CodeMap vuelve a su estado. Suites 187 verdes.
- Aceleraciones baratas (BitSet por rango en couldWrite; sin copiar tramos si no hay abiertos): Sir Fred idéntico a f6f, 238 s → 196 s.
- King's Valley F273 (Y) en columnas: no es la copia; en una pasada de la rutina de redibujo (CEA4–CEF8, IX recorre la tabla de objetos de a 4) la columna E = (IX+1) ya llega con X e Y desde la tabla; la copia D04C solo la lleva. Pendiente: de dónde saca esa entrada de la tabla las dos posiciones.
- Medición f6g (reglas 1 afinada + 2 + aceleraciones) en curso.
- f6g parcial (cortada por un reinicio en Rex, retomada): Dynamite Dan resuelto (eje correcto 1 → 2, xy 1 → 0). El scratchpad se borró: `fuga.py` vive ahora en `sondas-flujo/` y Mirar/Volcar/Valores en `sondas-flujo/rapido/herramientas/` (`compilar.sh <etiqueta>`; Mirar acepta `-Dsi=H5:P0` y `-Drastro=N -Dregs=H,L`).
- Sir Fred 8496/8497: dos causas. (1) `DEC L` en 80ED (08 → 07): la resta lleva la tecla «hasta donde llegaría el préstamo» y pone X en los bits 5-7 de L; el préstamo real no pasa del bit 3. Fable implementa el préstamo real (simétrico a la suma; cambian las 6 pruebas que fijaban lo viejo). (2) Otro llamador de 8056 trae L con X+Y en todos los bits (como la tabla de objetos de King's Valley): pendiente.
- f6g completa (regla 1 afinada + 2 + aceleraciones): TOTAL X 19/26, Y 20/25, eje correcto 24 → 25, xy 15 → 14, ambigua 38 → 36, sobrantes 436 → 407. Ninguna maestra pierde hechos (Dynamite Dan C873 xy → x). Wally BC6E/BC6F pierden position_x: no son maestras (personajes 2 y 3, no controlados). KeysOfTheGamesTest verde con el préstamo real (317 s).
- Préstamo real implementado (Fable): 6 pruebas viejas reescritas a la regla nueva, 2 nuevas; suites 189 verdes. Medición f6h en curso; revisión Fable en curso.
- f6h parcial (préstamo real): Horace FC19 limpia (eje correcto 1 → 2), Wally BC70 limpia (3 → 4), Sir Fred X en filas 44.805 → 13.148 (lo que queda es la causa 2). Revisión Fable del préstamo: APPROVED; agregadas las pruebas de NEG sin préstamo y del flag C sensible en la resta (CarryChain 24).
- Jet Set Willy II 5080/5081: X e Y en píxeles (no empaquetada). La copia 75E4 (sombra 6000 → pantalla por LDIR, distancia 2000 constante) hereda bien. La mezcla viene del dibujo en el búfer (7CBD): L = (IX+0) OR columna, H = (IX+1), con IX en la tabla de filas 5E00 indexada por Y. La lectura de la tabla deja Y en los 8 bits del byte leído aunque sus bits 0-4 valen siempre 0, e Y llega a las columnas. Regla propuesta: la lectura por un índice pone el lugar del índice solo en los bits del valor leído que varían entre las lecturas de esa instrucción (como la regla 1, para lecturas indexadas).
- f6h completa: TOTAL X 19/26, Y 20/25, eje correcto 25 → 28, xy 14 → 11, sobrantes 404. Solo ganancias (Wally BC70, Horace FC19, Kokotoni 7929: xy → x). Cómputo 4.585 s (f6d 7.507). Commit 97cfa34 (reglas 1 afinada, 2, préstamo real, aceleraciones baratas).
- Quedan xy: Sir Fred (causa 2), Rex A0B7, King's Valley F273 (tabla de objetos), Zorro CD06, JSW II (lectura de tabla de filas: Fable implementando la regla de lecturas indexadas), Finders AA70, Switchblade.
- JSW II, medido (herramienta Variacion, rapido/herramientas): la regla de lecturas indexadas ya existe (KeyFlow.variation). varied[7CC4] termina en FF por un solo episodio en el cuadro 202 con IX = 0000/0004 (índice fuera de la tabla, la rutina corre antes de armar la sala): lecturas 5EEE=C0 → 0000=F3 y 0002=11 → 0004=FF. Fable implementando la variación por instrucción y por página de la dirección leída.
- f6i (variación de lecturas por página): TOTAL igual a f6h salvo sobrantes 403; JSW II 5081 Y en columnas 849.991 → 2 (las 2 son del cuadro 202 con el índice en la ROM, sus escrituras caen en pantalla), Zorro CD06 112.064 → 25.102, KV F275 V 1.599 → 1.452. Ningún hecho cambia. Cómputo 4.131 s. Commit (ver git log). JSW II 5080 sigue con X en filas por 75FC (176.153): pendiente mirar.
- JSW II 5080 (X) en filas es flujo real: el índice de la tabla de filas es 5E00 + 2·(528F + Y), y 528F (desplazamiento fino 0-7) lo fijan 76F4/7703 según el tipo de baldosa bajo Willy, buscada por X (rampas). La tecla de X sí mueve la fila dibujada; no es una fuga. Se separaría solo por dominancia (H 1.008.740 vs V 177.508), que el plan no permite con umbrales.
- Zorro CD06 (Y) en columnas (25.102 tras a606415): no es fuga del flujo. La tabla de filas CDE1 (2 bytes por fila, cruza las páginas CD/CE/CF) tiene en la página CF entradas cuyo byte bajo no es múltiplo de 32 (CF5F=E0, CF61=08): el byte leído varía de verdad en el bit 3, así que la regla de lecturas indexadas pone Y ahí con razón y la suma columna + fila (F4DD) la lleva a las columnas. Pendiente ver qué filas son (¿recorte fuera de la zona de juego?) antes de decidir.
- F6d desempate por cantidad (Fernando lo aprobó 2026-12-14): implementado (MovedByKeys, 3 pruebas, suites verdes), medición f6j en curso.
- Jack the Nipper II (88E2/88E3, la tecla llega, no sale posición): el juego no dibuja al jugador con una dirección calculada desde X/Y. Escribe códigos de baldosa en un mapa (F800) y marca la celda sucia en otro (FB00) en la posición de X/Y; el redibujador BC62 recorre FB00 con HL (INC HL; OR (HL); JP Z), y por cada celda sucia la dirección de pantalla sale del puntero del recorrido (BDED = HL, BCB2-BCC6). La posición pasa a la pantalla por *en qué vuelta* del recorrido aparece un byte distinto de cero, no por el valor de la dirección. Para seguirla hace falta: la escritura por un puntero con lugar deja el lugar en el byte (la marca), y la decisión del recorrido que lee ese byte lleva el lugar al puntero del recorrido. Mecanismo nuevo ("mapa de celdas sucias"); a diseñar.
- Herramienta nueva: Escritores <rzx> (-Dlimite=N): las instrucciones que escriben la pantalla de píxeles, con cuántas veces.
- Abu Simbel X (976E, 16 bits, la tecla llega): el dibujo (DEF7 LDIR, destino = tabla de filas + (IY+2)) toma la columna de un registro de sprite que arma DC6C: (IX+1) >> 3 → (IY+2). En DC76 el valor (X en píxeles, p. ej. C6) llega sin ninguna etiqueta, ni tecla ni lugar: la X se pierde entre 976E y el byte (IX+1) del registro. El juego es BASIC compilado (aritmética de 16 bits con SBC HL,DE, ROM 0E5C/0BBC en uso): falta encontrar quién copia 976E al registro y por qué no pasa la etiqueta (¿calculadora de la ROM?, ¿copia por otra vía?).
- Abu Simbel X, causa encontrada: 9700/9701 = 976E·256 + 9786 (ACF6-AD04), y la multiplicación del BASIC compilado (A25C: SRL C / RRA / JR NC / ADD HL,DE, 16 vueltas) pasa X al resultado solo por decisiones (qué vueltas suman). KeyFlow.decide hace `keys &= KEYS` (línea 367): una decisión lleva las teclas pero no los lugares, así que X llega a 9701 sin etiqueta (Mirar en AD04: H=63 sin x). Jack the Nipper II necesita lo mismo (la vuelta del recorrido del mapa sucio). Decisión para Fernando: dejar que las decisiones lleven lugares (riesgo: cada CP sobre una X etiquetaría todo lo que se escribe después en el tramo), quizás solo dentro de tramos cortos (la multiplicación es un tramo de una instrucción).
- Uwol, Terramex y Three Weeks (la tecla no llega): las tres grabaciones son de 128K y Z80Replay usa memoria plana (MockedMemory), sin paginado del puerto 7FFD. En los cuadros medidos las maestras casi no se escriben (Uwol 1 vez en 40.000 cuadros, Three Weeks 3 en 30.000, Terramex ~12 en 8.000): la reproducción no sigue el juego real. Arreglo: paginado de 128K en la reproducción (lo que el plan lista en "Qué NO entra" como infraestructura). libs/formats ya modela páginas (Pages, PageField, Ram).
- f6j (desempate F6d): TOTAL X 19/26, Y 20/25, eje correcto 28 → 35, cambiado 0 → 2, xy 11 → 2. Pasan a un eje: Sir Fred 8496 x / 8497 y, KV F275 x, Zorro CD06 y, JSW II 5080 x / 5081 y, Finders AA70 x. Switchblade 5D00 → y, 5D01 → x (cruzados contra la verdad: dibuja en un búfer; revisar la verdad con Fernando). Commit del desempate.
- Paginado 128K (Fable, sin commit): PagedBanks sobre Paging de la máquina, RecordingStart.banks(), OUT 7FFD en Z80Replay, device-spectrum128 dependencia de libs/rzx. Uwol escribe CBEF/CBF1 cientos de veces en 2000 cuadros (antes 0). preparar.sh ahora compila libs/rzx y suma sus dependencias. Ventanas de Uwol y Three Weeks bajadas a 8000 cuadros. Medición f6l (los 3 juegos de 128K) en cola tras f6k.

## Noche del 2026-12-15
- **Paginado de 128K**: commit 33d23fe. Terramex 1/1 X y 1/1 Y (xy las dos), Three Weeks 1/1 y 1/1 (6CB7 en eje, 6CB6 xy). Medido en f6l, que tenía adentro los saltos cortos.
- **Saltos cortos (f6k)**: Abu Simbel gana la X, pero eje correcto 35 → 30 y xy 2 → 9 (Monty, KV, Finders, Zorro, Switchblade). Fuera del árbol; guardado en `wiki/plans/saltos-cortos.patch`.
- **Casilla anotada** (`regArea`/`memArea` en KeyFlow): el byte lleva dónde fue puesto; pasa a "zona de dibujo" solo cuando se usa para armar la dirección de otra lectura (código → dibujo), incluida LD SP,HL + POP. La copia directa sigue con la regla 2. Jack the Nipper II: 88E2 X y 88E3 Y en su eje (f6n, con saltos cortos adentro), 21 sobrantes.
- **Posición guardada dos veces** (`MovedByKeys.packed`): P = ancho*Y + X + cte con los valores reales por cuadro (`Trace.heldBy`). Saboteur: 9C42 = 30*9C40 + 9C41, X e Y PROVEN, 0 sobrantes (f6p).
- **Instrucción vieja por dirección**: KeyFlow guardaba la info de la primera instrucción vista en cada pc; con código reescrito o paginado daba NPE y `emulate` cortaba la corrida en silencio. Corregido. `correr.sh` deja las corridas cortadas en `analisis-salida/cortadas-<label>.txt`.
- **Suma de dos celdas** (`regOther`): velocidad + X guardada en X es X movida, esté del lado que esté. Uwol: CBF0 sale (xy, ambigua), 381 sobrantes: falta el ruido.
- **Switchblade**: la vara está bien (9571 cambia la columna de sala con 5D00; 9514 cae con 5D01). El desempate lo cruza porque dibuja en un búfer.
- f6q = banco sin saltos cortos con casilla anotada + posición doble + instrucción vieja. f6r = f6q + suma de dos celdas.
- Error de proceso: `flock jvm-pesado.lock` por fuera de `hechos-banco.py` se traba solo (correr.sh lo toma adentro).
- **f6q completo**: X 23/26, Y 24/25, eje correcto 39, cambiado 2, xy 6, sobrantes 868. No se commiteó: Finders AA70 pasaba a xy y Dynamite Dan C872/C873 de PROVEN a AMBIGUOUS. f6r se paró (superada).
- **King's Valley** (cambian hechos de F273/F275 contra f6j): es una grabación de 128K y f6j la reproducía sin paginar. Con las clases de f6j + solo el paginado da los mismos hechos que f6q en esas dos celdas. No es pérdida de la casilla anotada.
- **Pantalla releída**: un byte leído de la pantalla (XOR/máscara con el fondo) ya no trae las casillas de lo dibujado antes. Dynamite Dan vuelve a PROVEN.
- **Casilla de otro formato**: si un lugar cae en columna y fila de una casilla fuera de la pantalla, el mapa no tiene 32 por fila y no dice eje. Finders AA70 vuelve a X; Uwol 381 → 29 sobrantes, Terramex 12 → 4. Esa celda va aparte (`ScreenReach.squares`) y solo sirve de candidata para `packed` (Saboteur: mapa de 30 por fila).
- Uwol en f6u: CBF0 (X) sale como y; CBF2 (Y) sale como y. La X queda cruzada: pendiente.
- f6u = banco con todo lo anterior + suma de dos celdas.
- **f6u completo (24 juegos)**: X 24/26, Y 24/25, eje correcto 40, cambiado 3, xy 5, sobrantes 518. Sin commitear: la suma de dos celdas pasa de moved a affected a Abu Simbel 976E (FIRE) y Horace FC18 (K.RIGHT); falta la razón.
- **Los sobrantes no son copias** (`Parecidas`): de 577 candidatas, 52 son la verdad, 3 iguales a ella, 522 con otro valor (476 coinciden en menos del 30 % de los cuadros con cambio).
- **Elegir al jugador** (`sondas-flujo/elegir/`, fuera de la técnica): X = la candidata cuyo sentido de cambio más explica el estado de las teclas (información mutua por cuadro, atraso 0 a 3); Y = la candidata y/xy más cercana en dirección. X 19/24; Y sola por teclas 9/24; par X+Y 17/24 (18 por la vara, pero en Wally la Y es la de otro personaje). Fallan Abu Simbel (la X no es candidata), King's Valley (elige F274, la fracción de X), Uwol (la velocidad CBF3), Saboteur (9C42, pero `packed` ya la prueba), Switchblade (el par es correcto con los ejes cruzados), Jet Set Willy (Y: elige 85D2), Wally (Y). Regla pensada sobre estos mismos 24: falta probarla en otros.
- **Commit dced95a** (todo lo de f6u). Abu Simbel 976E y Horace FC18: las escrituras son las mismas en f6q y f6u; antes las de X + velocidad guardada no contaban como propias. Van en los dos sentidos, así que "affected" es lo correcto.
- **Regla de elegir, en 5 juegos nuevos** (elecciones anotadas antes de mirar el código, `elegir/elecciones.tsv`): Chuckie Egg 72D8/72D9 bien; Bubble Bobble FD85/FD86 bien; Manic Miner X 806C bien, Y mal (806E es el contador del salto, la Y es 8068); Camelot Warriors X mal (C494 es el cuadro de animación, la X es C46A), Y C46C bien; Phantomas sin candidatas por un error nuestro. Arreglado el error, Phantomas CD8B/CD8C bien. Par: 2/5 al primer intento, 3/5 con el arreglo; X 4/5, Y 4/5. **No se incorpora todavía a la técnica.**
- **Joystick en otros puertos**: KeyFlow solo veía el Kempston en 1F; Phantomas lee DF. Ahora usa `Keys.ofThePlayer`. Sin commitear: midiendo f6v (24 juegos).
- Camelot C46A no llega a la pantalla con lugar: arma 256*X + Y con una multiplicación general (C202); probable pérdida ahí, sin confirmar.
- Encadenados detrás de f6v: Rick Dangerous, Technician Ted, Booty, Bomb Jack, Exolon.
- **Y elegida junto con la X** (`elegir/juntas.py`): de las y/xy, la que decide la fila en las mismas escrituras en que la X elegida decide la columna (por instrucción, suma de mínimos / suma de máximos; redondeado a 0,01, desempata la cercanía). Par correcto: banco 18/24 (cercanía 17), nuevos 4/5 (cercanía 3). Con la X bien elegida acierta la Y en 22 de 23; falla Finders Keepers (A169 0,41 contra AA71 0,12).
- Parecido de la Y elegida: 0,66 o más en todos los pares correctos; 0,41 o menos en Finders, Abu, Uwol y Camelot. No avisa en King's Valley (F274, 0,81) ni Switchblade (ejes cruzados, 1,00). Posible señal de "no estoy seguro": falta probarla en juegos nuevos, el corte se vio después.
- **Finders Keepers, Y perdida**: AA71 llega a la fila en la primera línea de cada dibujo (4.603 escrituras contra 41.980 de la X) y se pierde en las demás: A165 (puntero a la tabla de filas) se modifica sobre sí mismo, y `setMem` guardaba solo los lugares del paso. Ahora el paso decide las teclas y los lugares del valor se conservan (`withPlacesOf`). Prueba: falla sin el arreglo, pasa con él. Midiendo f6w (Finders, Uwol, Abu Simbel, Switchblade); sin commitear.

### PENDIENTE: retomar f6v (parado por Fernando el 2026-12-15, 12:22)
- f6v = dced95a + joystick en cualquier puerto (`Keys.ofThePlayer`). Terminados 8 de 24, los 8 iguales a f6u en las celdas de la vara: Jet Set Willy, Dynamite Dan, Wally, Monty, Abu Simbel, Sir Fred, Saboteur, Bruce Lee. Jack the Nipper II quedó a medias: se borró su salida, se corre de nuevo.
- **Retomar**: `sondas-flujo/seguir-f6v.sh` (en segundo plano, sin flock por fuera). Saltea los terminados y al final compara con f6u.
- **Después**, los juegos nuevos (no se corrió ninguno): `cd sondas-flujo/elegir && python3 nuevos.py "Rick Dangerous" "Technician Ted" "Booty" "Bomb Jack" "Exolon"`. Anotar también la elección de "dibujando juntas" y su puntaje (segura desde 0,66) ANTES de mirar el código.
- Sin commitear: joystick y `withPlacesOf` (f6w), los dos en `KeyFlow.java` con sus pruebas. Si f6w queda bien, un solo banco con las dos cosas (f6w completo) reemplaza a terminar f6v.
- **Varios algoritmos separados**: plan en `wiki/plans/coordenadas-varios-algoritmos-plan.md`. Fase 1 corriendo: `coordenadas/movimiento-humano/medir.py` (HumanMoves solo, 29 juegos, saltea hechos) y después `coordenadas/comparacion/comparar.py`. Rick Dangerous, Technician Ted y Exolon ya tienen respuesta en `verdad.json`, y HumanMoves se ajustó con esa lista: para él no son reservados.
- **f6w (`withPlacesOf`) apartado**, en `wiki/plans/lugar-en-el-paso.patch` (incluye la prueba); fuera del árbol. Finders: AA71 coincide 1,00 con AA70 y el par se elige bien, pero AA70 pasa de x a xy. Causa (Mirar en 9AF8): la Y nueva es Y + avance, y el avance (9A39, D) depende de la X porque el piso se busca en el mapa con la X. Es una dependencia real (cuánto baja), no de dónde se dibuja. Uwol: CBEF y CBF1 pasan a candidatas, pero elige CBFB como Y. Abu Simbel: elige 5C84/5C89, peor. Retomar solo si hace falta después de combinar algoritmos.
- En el árbol sin commitear queda solo el joystick, pendiente de f6v.

## 2026-12-15 (tarde) — arreglar el flujo de teclas donde falla (pedido de Fernando: no taparlo combinando)
- **La pila olvidaba la otra celda de una suma** (`KeyFlow.memOther`): Exolon 82D2-823A hace X = paso + X, dibuja (PUSH DE/POP DE en 7C5F) y guarda. Prueba `aCellAddedToItsStepIsStillItselfAfterAPushAndAPop`. f6x: 82F5 aparece como X (izq -1, der +1), 82F6 pasa de xy a y; 187 a 200 candidatas. Rick Dangerous, Manic Miner, Camelot y Booty sin cambios.
- **En los que fallan, las teclas llegan a la variable; se corta de la variable a la pantalla.** Camelot: C400 = X*256+Y con una multiplicación bit a bit (C202), que pasa la X solo por saltos, y los lugares no viajan por decisiones (a propósito). La misma rutina está en Abu Simbel A25C, Uwol CD33 y Switchblade 858F/8EDD.
- **Arreglo `sumOrNot`**: solo para un salto por acarreo que saltea un único ADD HL,rr; el lugar va a los bits en que difieren HL y HL+rr (exacto). Pruebas `aCellMultipliedBitByBitReachesWhatItsBitsAdd` y la contraria. Medición f6y en esos cuatro, en curso.
- Anotado: hay un tope de 32 tandas (608 celdas); en 8 de 24 juegos quedan celdas sin examinar y muchas candidatas son bytes de la propia pantalla (Camelot 735 de 861). Sacarlas ahorraría tiempo y tope; sin hacer.
- Booty: solo 31 cuadros con teclas (76-180, menú) en los 8000; falta saber cuándo empieza la partida.
- Todo sin commitear, pendiente del banco completo (parado por Fernando).
- **f6y medido**: Camelot C46A aparece como X (4 a 5 candidatas); Abu Simbel 976E aparece como X (10 a 13; 976A, la sala, pasa de y a x). Uwol y Switchblade iguales: la multiplicación no era su causa.
- **Booty: la reproducción se rompía**. DE056-E061 copia 100 bytes a FFFB, da la vuelta y pisaba la ROM en `Z80Replay` (en la máquina real no se escribe); desde el cuadro 197 corría basura. `MemoryWithRom` ignora lo escrito bajo 4000 tras el arranque; prueba `TheRomIsNotWrittenTest`. La línea de tiempo (humano, pantalla) corre en la máquina entera y no tenía el problema. Medición f6z de Booty en curso.
- Exolon (f6x), regla de teclas: 82F9 y 82F5 empatan en info (0,542). Con 82F5, juntas da 82F6 con 0,94; con 82F9, 0,00.
- 16:41: la máquina se quedó sin memoria y mató una medición; los guiones ahora esperan memoria libre antes de cada juego.
- **f6z Booty**: 4796 cuadros con tecla (antes 31). F231 X (6 = +1, 7 = -1), F232 Y (8 = -1, 9 = +1); la regla elige F231/F232, juntas 1,00. 8 candidatas.
- **Regla de teclas con los arreglos**: Abu Simbel elige 976E/9786 (bien, juntas 1,00). Camelot C494 (0,122) antes que C46A (0,090): mal; con C46A juntas da C46C 1,00, con C494 0,00. Exolon empata 82F9/82F5. En los dos, pedir que la X comparta dibujo con alguna Y lo resolvería: idea vista DESPUÉS, sin hacer, a probar en juegos nuevos.
- Cuatro arreglos sin commitear (joystick, pila, multiplicación, ROM); falta el banco de 24 con los cuatro (clases-f6z), espera el visto bueno de Fernando.
- **Banco f6z lanzado** (24 juegos, cuatro arreglos, `sondas-flujo/seguir-f6z.sh`, retomable; un juego sin hechos ya no se da por terminado).
- **Switchblade: la planilla está cruzada, no el algoritmo.** 9000 hace 5D00>>3 y lo usa como fila (732C, 83E6); 8FDD convierte 5D01 en columna (732A, 8828). 5D00 baja de 4 en 4 sin teclas al arrancar (caída); 5D01 avanza con la tecla apretada. Correcto: 5D00 = Y, 5D01 = X. La nota anterior «la vara está bien» era un error: 9571 cambia 69DF, que se suponía columna de sala. Corregir `verdad-ejes.tsv` (y revisar 69DF/69E0) SOLO con el visto bueno de Fernando.
- **Uwol: dónde se corta (leído en el código, verificando con Mirar)**. X/64 → CB48; E334-E38A elige una ficha CF7D + 10 x (fila x 32 + columna) y la encola; E6AE-E7F2 recorre la cola y dibuja en la dirección que la ficha trae fija. X llega a la pantalla 12 veces por instrucción, Y 26.144 (f6y).
- **verdad-ejes.tsv corregida** (visto bueno de Fernando, 2026-12-15): Switchblade 5D00 Y, 5D01 X. Con hechos f6u, Switchblade 2/2 en su eje. Pendiente de su visto bueno: 69DF cambia cuando 5D00 (Y) cruza el borde, así que es la FILA de sala, y 69E0 la columna; las notas dicen lo contrario.
- **Uwol, causa (corrige lo anotado antes)**: la ficha NO trae la dirección. CF7D es un mapa con forma de pantalla de 4 bytes por casilla (fila = 128 bytes); E5C1 lo recorre con HL += 4 y E += 1 y mira un bit por casilla en DE9E. Mirar en E38B: la X (CBF0) llega viva, en los bits 2 a 6 de L; la Y (CBF2) en L7 y H. `KeyFlow.reach`/`held` parten la dirección del mapa como la pantalla (bits 0-4 columna, 5-12 fila): la X cae en las dos y `mixed` le quita el eje (a propósito, por Finders y Saboteur).
- Idea para el arreglo, sin hacer: no suponer 32 bytes por fila; aprender del bucle que dibuja cuántos bytes del mapa avanza por cada columna de pantalla y partir ahí la dirección. Parte aparte de los cuatro arreglos. Cuidado: Finders AA70 y Saboteur (mapa de 30 por fila) deben quedar igual.
- Notas de sala corregidas: 69DF fila, 69E0 columna (visto bueno de Fernando).
- **Ancho del mapa (f7a), hecho, sin commitear, aparte de los cuatro** (`cuatro-arreglos.patch` guarda el estado previo). Mapas de 2, 4 u 8 bytes por casilla: el bucle que dibuja dice cuántos bytes avanza por casilla de pantalla (`sizeOfTheSquares`, por instrucción; dos pares que no coinciden lo anulan para siempre), y cada lugar es columna o fila según su bit más bajo en la dirección (los de arriba pueden ser solo acarreo de sumar la base). Otros anchos quedan sin eje, como antes. La prueba de columna falla sin el arreglo (queda en `squares`); la de fila y la de 3 bytes ya pasaban. Todas las suites rc=0. Midiendo Uwol, Finders, Saboteur y Terramex contra f6z.
- **Saboteur también tenía la partida rota**: en f269 B66D/B679 escribe la ROM (8 bytes cambiados) y el personaje quedaba clavado en 9/18 desde el cuadro 800. Todo lo medido antes en Saboteur (f6p `packed` PROVEN con 0 sobrantes, elección de 9C42, coordenadas) salió de esa partida. Con la ROM protegida juega los 8000 cuadros: escrituras 55 mil → 1,05 millones; 9C41 X y 9C40 Y siguen en su eje, pero AMBIGUOUS y con 30 sobrantes: razón escrita del cambio de veredicto. La cuenta 9C42 = 30*9C40 + 9C41 (mod 256) se cumple en las muestras. Pendiente: por qué `packed` no la prueba sola. Herramienta `PisaRom`; corriendo sobre los 24.
- **f7a Uwol**: CBF0 y → x, CBF2 sigue y, 31 candidatas como antes. Falta ver qué elige la regla (antes CBF3, la velocidad).
- **PisaRom sobre toda la colección** (f6y, 8000 cuadros): 78 juegos, 32 escriben la ROM. Volver a medir Rick Dangerous (192 bytes cambiados) con f6z.
- **f7a (ancho del mapa) medido en 4**: Uwol CBF0 y → x; Finders, Saboteur (contra f6z) y Terramex idénticos. Falta el banco de 24.
- **La cuenta (`packed`) con celdas que ya son candidatas**: antes `moved.removeAll(placed)` las salteaba; ahora una X o Y ambigua del mismo eje pasa a probada si la cuenta da. Prueba `anXAndAYNotToldFromOthers...`: falla sin, pasa con. f7b en Saboteur: NO cambió nada, porque hay dos posiciones guardadas así (9C42 = 30*9C40 + 9C41 y A3AE = 30*A3B2 + A3B3, comprobadas por fuera en los 70 momentos quietos) y la duda se contaba sobre todas juntas. Ahora se cuenta por celda dibujada; prueba `twoCharactersKeptTwice...`. Midiendo f7c.
- Para después: Terramex (las dos xy), Three Weeks 6CB6 y King's Valley (xy); Turbo the Tortoise corre código en la pantalla desde f97 (sin escribir la ROM); volver a medir Rick Dangerous con la ROM protegida.
- **f7c Saboteur**: la duda por cuenta funciona: 9C41, 9C40, 9C42, A3B3, A3B2, A3AE pasan de AMBIGUOUS a PROVEN; mismas 33 posiciones. Suites rc=0; la prueba de dos personajes falla sin el cambio.

## Detalle que estaba en la tabla de estado
- **F0** — Herramientas: que la medición no mienta: ✅ Completa (solo sondas, sin commit)
- **F1** — Diagnóstico del ruido de MovedByKeys (solo lectura): ✅ Completa (solo lectura)
- **F2** — Separar la base del paso: ✅ Commit debf83c — JtN 8800 mejora, sin pérdidas
- **F3** — La omisión (3.2): ✅ c40a37f + fix dbbfde2 (solo registros): estricto 12/14/10; Crimbo 8385 limpia; Wally BC6C/BC70 vuelven a SI; pierde Finders AA70 (ganada en F3); ruido baja
- **F4a** — Censo: candidatas, escrituras a pantalla, verdad de ejes (solo lectura): ✅ Completa (solo lectura) — 12 SI candidatas; criba + tandas
- **F4b** — Etiquetas de dirección en KeyFlow: caso directo (ScreenReach): ✅ Commit 679c80b — 10/12 SI por dirección; X=H, Y=V
- **F4c** — Tablas de filas, copias y búfer doble con LDIR: ✅ Commit 0a007a5: búferes y tablas llegan por dirección
- **F5** — Cruce, eje y raíz en MovedByKeys; sacar fewest: ✅ Commit f392368 — aceptada con q5b: X 17/26, Y 16/24, cambiado 0
- **F5r** — Rendimiento: no repetir writes(), KeyFlow más liviano, tandas en paralelo: ✅ A+C commit ab0fa10 (−40 %); B sin hacer (script perdido)
- **FK1** — Relectura que no borra lo que la tecla sigue sosteniendo (Rex X, Y de salto): ✅ Commit db52493 — fk1f: X 18/26, Y 19/25, sin pérdidas
- **FK2** — Código automodificado (Switchblade, Saboteur): ✅ Commit 1d8870a — fk2b: X 19/26, Y 20/25 (Switchblade); Saboteur queda del lado de la pantalla
- **FK3** — Control indirecto: JP (HL) y tablas por puntero (King's Valley Y): ✅ Commit f0311d7 (decisión de Fernando) — sin maestras nuevas, +4 sobrantes
- **FK4** — Ventana y 128K: Three Weeks y Uwol (sonda primero): ⏸ Three Weeks: la grabación no llega a jugar en el emulador (decisión de Fernando); Uwol sin medir
- **F6** — Casos de borde (scroll, atributos, empaquetada, IX) y medida de las Y: 🔄 En curso — acarreo commit b2df7bf (f6b: eje correcto 12→19, xy 27→20); mezcla XOR/AND/XOR commit 2e597c2 (f6c: eje correcto 24, xy 15); acarreo real commit 83821a9 (f6d: igual, limpia no maestras); lugar en bits movidos + búfer de otra forma + préstamo real commit 97cfa34 (f6h: eje correcto 28, xy 11)
- **F7** — La sala (solo lectura), adaptada a la X hallada y a decisiones por etiqueta: ⬜
