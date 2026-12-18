# Estado: la sala, con X e Y ya conocidas
- **Current Phase**: Implementation (S3)
- **Plan Phases**: 3 de 6
- **Last Action**: b3af85d: el plugin en vivo sigue las teclas; la regla elige bien X/Y en 32 de 34.
- **Next Action**: margen de filas, opción (a) elegida por Fernando: el extremo es la fila más lejana con al menos ~13 ticks; remedir los 6 y explicar Saboteur 45→43.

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
