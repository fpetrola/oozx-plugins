# Estado: la sala, con X e Y ya conocidas
- **Current Phase**: Implementation (S3)
- **Plan Phases**: 3 de 6
- **Last Action**: b3af85d: el plugin en vivo sigue las teclas; la regla elige bien X/Y en 32 de 34.
- **Next Action**: Draconus aceptado con la regla de entradas (≥3), Antiriad pierde 2 salidas; falta arreglar el test roto de tools/map y la zona sin pasos de WaysOut, revisar y commitear. Three Weeks: implementando A' (preferir lo que eligen las teclas entre copia y original) y C (LiveMap no cambia kept por uno no mejor).

## Tabla de estado

| Fase | Objetivo | Estado |
|---|---|---|
| S1 | Medir lo que existe, con nuestras X/Y | ✅ 20 de 26 mapas al empezar S3 |
| S2 | Pasar X/Y a columna y fila de pantalla | ✅ Commit 1d7ca88; Nipper II gana su sala |
| S3 | Arreglar uno por uno los que fallen | 🔄 22 de 26; faltan Finders, JSW II, King's Valley y Dan Dare |
| S4 | Volver a medir todos, sin pérdidas | 🔄 En cada cambio; última s3i, sin pérdidas |
| S5 | Probar en juegos nuevos | ⬜ Pendiente |
| S6 | De punta a punta, con las X/Y elegidas | ✅ 23 de 26 mapas, X/Y por las teclas (b3af85d) |

## Notas
- Plan y reglas: `sala-con-xy-conocidas-plan.md`.
- La observación de pantalla no reconoce ni X ni Y en Switchblade, Jet Set Willy II y Bomb Jack; ni la X en Crimbo, Dan Dare, Horace, Wally y Jack the Nipper II.
- En este archivo, una sola tabla: el monitor toma como fila toda línea que empiece con una barra vertical.
- S1 (etiqueta base) y S2 (s2): probadas Abu Simbel 976A, Bruce Lee FE03, Camelot C4A2, Dynamite Dan CFCA, Exolon 8523, Jack the Nipper 8CF1, JSW 8420, Kokotoni 6183, Monty E315, Phantomas 5B86, Rex A0B8, Rick Dangerous ADAB/ADAC, Saboteur 7184/7185, Sir Fred 697D, Technician Ted A422, Terramex 5C01, Antiriad E47B, Three Weeks 6CD8, Zorro CD04, Jack the Nipper II 8845.
- Dan Dare 5F62: la da por probada con 8 valores en 97 estadías; sospechosa, sin contar.
- King's Valley F276: **probada falsa**. Es qué mitad de la pirámide (2 valores, 41 de 64). La prueba por grilla toma un bit que va y viene (+1 y -1) por un paso.
- Horace: la X se leyó mal (v & 31 le gana por nada a v / 8) y da 1082 salidas. Una posición no cruza la pantalla por un paso de uno.
- Sin salas que buscar: Bomb Jack, Bubble Bobble, Chuckie Egg, Manic Miner.
- Salas sin confirmar contra el desensamblado: casi todas; confirmar en S5.
- 2026-12-16, alcance: fuera Booty y Uwol (puertas), Horace y Crimbo (niveles en fila), Bomb Jack, Bubble Bobble, Chuckie Egg y Manic Miner (pantalla fija). Quedan 26.
- Switchblade 69DF/69E0 coincide con el desensamblado. Dan Dare cambia 5F62 por 6266 (49 de 53), sin confirmar.
- Horace: FC19 es la parte fraccionaria de la X; la columna es FC1A (la pantalla la sigue en 0,993) y FC17 la X en píxeles (0,996). En `xy-dadas.tsv` va FC1A; `verdad-ejes.tsv` sin tocar, falta el visto de Fernando.
- JSW II: 7004 es dato de la sala, no su número (varias salas comparten valor).
- Herramientas: `ciclo.sh <etiqueta> [antes]` compila, mide los 34 y compara; `porque.sh` dice por qué falla uno; `tras.sh` cuándo dibuja.
- 2026-12-17: X/Y por las teclas (PlayerByKeys) y sala con ellas en los 34: X/Y 32 (fallan Finders y Uwol en la Y); sala en 23 de los 26 mapas 2D (Abu Simbel… Zorro); faltan Finders, JSW II y King's Valley. Herramientas: `sala/teclas.sh`, `sala/volcar.sh` + `sala/elegir.py`.
- 2026-12-18, Draconus (fuera de los 34): X 63BD, Y 63BC (63AE sin el desfase del salto), sala ED59 (grilla de 20); ED46/ED58 son el dibujo. Según lo jugado la Y elegida pasa a 63B4, copia hecha solo al saltar. Causas: (1) `OnScreenPairs.together` cuenta la Y negativa (216..255) como fuera de pantalla y el par cae; (2) X leída `v & 31` estira el rango a 31 y no hay salidas por la derecha (`WaysOut`); (3) `WaysOut.leap` con 15 filas fijas pierde salidas por abajo; (4) `RoomCell` prefiere ED46 a ED59. Parches de prueba P2/V1/V2 en el scratchpad (137 de 154 cambios con salida, 1 falsa); falta medir en los 34.
- 2026-12-18, Three Weeks: la mira salta entre Wally y otro hombrecito porque la pantalla elige 6CBF/6CC0, X/Y de trabajo de la rutina que dibuja (copia de 6CB6/6CB7 que alterna con la del otro en la sala 30). 6CB6/6CB7 son las de Wally y nunca toman valores ajenos. Causas: `Pair.wins`/`PlayerPosition` prefieren la copia (menor waited) y no vuelven al original de `copy_of`; la Y tarda (rango > alto 33 recién en el tic 1241; 20 cajas lejanas en el 2200); antes se da PROVEN un par ajeno apenas gobernado; `LiveMap.java:171` cambia `kept` en cada leapAgain. Por las teclas elige bien 6CB6/6CB7 (370 s). Arreglos propuestos A (original de copy_of), A' (preferir lo que eligen las teclas), B (no PROVEN si una columna sin par está mucho más caminada), C (no cambiar kept por uno no mejor).
- 2026-12-18, Draconus por las teclas: el taint llega a ED80/ED81 y a 63BC/63BD; se corta después. (A) `KeyFlow.reach()` (zx-trace KeyFlow.java:1368-1374) descarta el alcance en la copia desenrollada búfer→pantalla (D06E–D0AD, 30 LDI por línea; copyGap nunca se repite). (B) con herencia forzada, el búfer de 30 bytes por fila mezcla X e Y (6600+30·Y+X): el eje sale mal. (C) `PlayerByKeys.toldOfTheKeys` mide por cuadro y `KeyTrace.played` pone teclas en 0 en cuadros sin lectura; el bucle dura ~5 cuadros y gana B586 (contador de animación); solo en los latidos gana ED80 (0,377). Límite ya anotado en flujo-tecla-tramo-2 (F6, test ScreenReachTest:396). Propuesta: squares sin eje en la copia, eje medido donde cae (regla 4 a 1), teclas solo en cuadros con lectura del puerto.
- 2026-12-18, Three Weeks A'+C implementado: 514 saltos de mira → 0 (teclas fijas en 6CB6/6CB7); en revisión.
- 2026-12-20, sala y mapa de 12 juegos con HEAD 72d73d4 y las X/Y de las teclas (tb4d/tb4e; solo Draconus cambia: ED80/ED81 en vez de 63BD/63BC). Resultados en `sala/resultados/sm11/` (lista de X/Y y script en `extra/`). Igual que antes: Abu Simbel 976A, Dynamite Dan CFCA, JSW 8420, Saboteur 7184/7185, Switchblade 69DF/69E0, Terramex 5C01, Three Weeks 6CD8 (probadas); King's Valley sigue F276 sin probar; Uwol no inventa sala (D535 sin probar). Mejor: Jack the Nipper II 8845 con 432 estadías caminadas (antes 423). Peor: Draconus con ED80/ED81 da ED46 probada (el dibujo) en vez de ED59 (con 63BD/63BC en HEAD sigue ED59): la X/Y del búfer cambia las estadías y ED46 empata a ED59 (`porque`: misma sala 74/85 contra 72/83). Exolon 8523 sigue probada pero misma sala 57/62 (antes 60/62) y una caminada menos.
- 2026-12-20, Renegade P1+P2 implementados (sin commit). P1 `OnScreenPairs`: la caja lejana vale si no toca ninguna caja del objeto entre el tic anterior y el último tic de la ventana (no solo la de ahora y la de antes: sin eso la X por dirección de pantalla de 1 columna perdía contra la X en píxeles, porque la caja de al lado atrapaba el paso siguiente). P2 `GovernedByKeys`: el paso se cuenta bajo cada tecla apretada (CAPS+3/CAPS+4); dos teclas juntas reciben los mismos pasos y sus proporciones se acercan, así que no hay gobierno falso. Renegade 128K cada 2500 tics: 12/12 X/Y del registro 0 (HEAD 0/12; solo P1 10/12, cae a BF00 en 15000 y 22500; solo P2 0/12). JSW, Three Weeks: igual (pantalla, teclas y sala). Draconus por pantalla cambia por P1: Y 63AE → 63BC (la verdadera) y sala [] → ED59; teclas y sala con X/Y dadas, igual. Datos en `sondas-flujo/renegade/impl/` (clases-rn12, rnp1, rnp2).
- 2026-12-20, WaysOut (w1 + d3 + margen por alto), APPROVED: Draconus ED80/ED81 ED59 probada, 146 caminadas; Exolon 165, 60/62; JNII arriba 80; Three Weeks +8 verticales reales; ninguna sala cambia (sm15). Pendientes: Finders Keepers (gana 2 izquierda, pierde 2 arriba; sin sala igual que antes); E3 (jugador alto estacionado en Y 256−alto..239 leído como fila sobre el tope); `aboveTheScreen` con corte seco `top <= 0`; prueba con offset real 24; javadoc del offset positivo.
- 2026-12-21, S5 (juegos nuevos): Game Over, Saboteur 2 y Avalon bajo RZX no dan X/Y; diagnóstico y fases en `xy-en-grabaciones-plan.md`, estado en `xy-en-grabaciones-status.md`.
