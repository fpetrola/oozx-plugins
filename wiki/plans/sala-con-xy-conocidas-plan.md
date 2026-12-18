# La sala, con X e Y ya conocidas

**Objetivo:** usar las X/Y del flujo de teclas para que la búsqueda de sala que YA existe funcione donde fallaba por culpa de X/Y. No se hace un algoritmo nuevo.

## Reglas (Fernando, 2026-12-16)
1. **Un solo algoritmo de sala, exprimido al extremo**: el de los saltos de coordenadas (`WaysOut` + `Stays` + `RoomCell`). La meta son todos los juegos de plataformas 2D con salas.
2. Si falla en un juego, se busca la causa y se mejora ESE algoritmo. No se lo deja de lado por otro.
3. Los resultados de un algoritmo pueden ser entrada de otro (X/Y → sala), como dato: ni su código ni sus pruebas se mezclan.
4. Otro algoritmo de sala, si aparece, corre a lo sumo en paralelo, para achicar los casos dudosos.
5. Se mide por separado: (a) la sala con las X/Y verificadas de la planilla, así una falla es de la sala y no de X/Y; (b) aparte, de punta a punta, con las X/Y que elige la regla.
6. Cada mejora es general, con una prueba que falle sin ella, y se vuelve a medir en todos: ninguno puede perder su sala.

7. **Alcance (Fernando, 2026-12-16)**: mapas 2D de plataformas donde se cambia de sala al llegar a un extremo. Los teletransportes aislados se toleran; un juego que es todo teletransporte o puertas (Booty) queda fuera de esta etapa. Lo hecho para Booty está en `puertas-booty.patch`.

## Lo que ya hay (noviembre 2026)
- `WaysOut` (salidas), `Stays` (estadías) y `RoomCell` (la celda), en `libs/zx-map-techniques`. `RoomCell` toma X/Y de `PlayerPosition.keptOn(board)`.
- `RoomCell` prueba: cambia solo al salir; al repetir un valor la pantalla muestra la misma sala; el juego sabía la sala antes de salir (tabla de vecinos o paso por lado); dos celdas como dirección (Saboteur) o como columna y fila (Preliminary Monty); una segunda celda si un número son varias salas.
- Salas encontradas: JSW 8420, Dynamite Dan CFCA, Dynamite Dan II 5BD9, Equinox 9EC1, Camelot C4A2, Zorro CD04, Kokotoni 6183, Jack the Nipper 8CF1, Terramex 5C01, Preliminary Monty 6013/6012, Brian Bloodaxe 6158, Metal Army DB8E, Doctum D764, Phantomas 2 7D6F.
- Fuente de los resultados: `investigacion/mapas-automaticos/tandas/notas.md`.

## Por qué ahora puede andar mejor
Las notas culpan a X/Y o a las salidas en King's Valley, Switchblade, Uwol y Horace. Las X/Y que usaban son otras que las de ahora: KV F181/F180 (ahora F275/F273; luego quedó una celda de media pirámide, F276), Switchblade dudosa 0,33/0,03 (ahora 5D01/5D00), Uwol CB48/CB49 (ahora CBF0/CBF2). JSW II 7021/7019 (ahora 5080/5081). Booty F23E/F23F, una sola sala (ahora F231/F232).

## Fases
- **S1. Medir lo que existe, con nuestras X/Y.** `RoomCell` sin tocar, 34 juegos, X/Y verificadas. Se compara con lo anotado en noviembre.
- **S2. Traducir X/Y a columna y fila de pantalla** en los juegos donde la observación de pantalla no reconoce la celda.
- **S3. Arreglar uno por uno los que fallen**: salidas que no ve, salidas falsas, celda mal elegida. Siempre en el mismo algoritmo.
- **S4. Volver a medir todos**: ninguno pierde su sala.
- **S5. Juegos nuevos**, con la respuesta anotada antes de mirar el código, y confirmación cambiando la celda.
- **S6. De punta a punta**: la sala con las X/Y que elige la regla sola.

Herramientas y resultados: `investigacion/tools/mapas/sala/` (`Sala.java`, `medir.sh`, `xy-dadas.tsv`, `resultados/`). Estado: `sala-con-xy-conocidas-status.md`.

## Cuidados
- Las X/Y pueden estar en otra unidad que la columna de pantalla (píxeles, 1/64, dirección): `WaysOut` mira saltos de punta a punta de la columna DIBUJADA. Ver qué espera antes de conectar.
- Switchblade: el código da la respuesta, 69DF fila y 69E0 columna de sala; sirve de control, no de juego no visto.
- Sin sala que buscar: scroll (Cobra, Nebulus) y pantalla fija por nivel (Bomb Jack, Bubble Bobble, Manic Miner).
- Una medición pesada a la vez.
