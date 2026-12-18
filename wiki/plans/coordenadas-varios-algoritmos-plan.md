# Coordenadas del jugador con varios algoritmos separados

**Objetivo:** encontrar X e Y (y después la sala) juntando algoritmos independientes, sin mezclar su código, sus pruebas ni sus resultados.

## Reglas
1. Un algoritmo no conoce a otro: no lo llama, no lee sus resultados y no se ajusta mirando sus fallas.
2. Todos entregan el mismo formato: `celda, eje (x, y, xy o -), puntaje, motivo`, un archivo por juego.
3. Cada uno tiene su carpeta, sus pruebas y su medición contra la misma vara (`sondas-flujo/verdad-ejes.tsv`).
4. Solo el combinador lee varios resultados, y no mira el juego.
5. Ningún algoritmo elimina celdas: suma o resta confianza. Un descarte equivocado pierde la respuesta.
6. Juegos reservados: no se ajusta nada con ellos. La elección se anota antes de mirar el código. Un juego que ya sirvió para ajustar un algoritmo no es reservado para ese algoritmo.

## Algoritmos
| Nombre | Pregunta | Entrada | Estado |
|---|---|---|---|
| Flujo de teclas (`KeyFlow` + `MovedByKeys` + elegir) | ¿la tecla llega a la celda y la celda al dibujo? | reproducción instrumentada | en uso |
| Movimiento humano (`HumanMoves`) | ¿cambia como lo movería una persona? | solo la secuencia de valores | existe, se mide sin tocarlo |
| Intervención (`Intervention`, rama `mapas-intervencion`) | si la cambio, ¿se mueve el dibujo? | dos partidas a la par | existe en otra rama, para más adelante |

## Fases
- **1. Medir lado a lado** (ahora): `HumanMoves` sin cambios sobre los 24 juegos. Tabla: si la X y la Y están entre sus celdas, cuántas deja, y cuántas quedan en común con el flujo de teclas.
- **2. Decidir si se complementan.** Sirve si rescata juegos donde el otro falla (Abu Simbel, Uwol, King's Valley, Camelot) o si el cruce deja muchas menos celdas sin perder la verdadera.
- **3. Segunda pasada: preguntas dirigidas** sobre las candidatas de cualquiera de los dos (la unión), sin reemplazar la primera pasada. El algoritmo recibe una lista de celdas y no sabe quién la armó; cada resultado guarda quién propuso la celda, para no contar dos veces la misma pista.
  - 3a. **Observar la pantalla**: cuando la candidata cambia, ¿algo dibujado se corre en ese eje? Sin seguir el rastro. Empezar por Abu Simbel y Camelot.
  - 3b. **Seguir hacia la pantalla** desde las candidatas del movimiento humano (`KeyFlow` con esas celdas): qué rescata.
  - 3c. **Seguir hacia atrás**, del cambio de la candidata a las teclas: a construir, para después.
- **4. Combinador**: lee la primera pasada (confianza) y la segunda (respuestas dirigidas). Regla simple y explicada, sin pesos ajustados a mano.
- **5. Intervención** solo sobre las pocas celdas dudosas.
- **6. Prueba final** en los reservados.

## Dónde está cada cosa
`investigacion/tools/mapas/coordenadas/`: `movimiento-humano/`, `flujo-de-teclas/`, `comparacion/`.
Lo de flujo de teclas sigue en `sondas-flujo/`; en la carpeta nueva solo se dejan sus resultados en el formato común.

## Resultados (2026-12-15)
- Primera pasada, 29 juegos: X en la unión 29, Y 28 (falta Uwol). Pantalla: 29 sin fallas.
- Combinador v1 (`coordenadas/combinar/combinar.py`, regla escrita antes de ver resultados): 20 bien + 2 con copia, 7 mal; la regla de teclas sola daba 22. Gana Abu Simbel, Camelot (copias) y King's Valley; pierde Rex, Bubble Bobble y Jet Set Willy II. Seguras: 8 de 8 bien, pero las teclas ya las acertaban.
- v2 (`combinar2.py`): el empate lo definen primero las teclas. Corregida después de ver v1, así que su número sobre estos 29 no vale como prueba; se mide en juegos no vistos.
- **v2 en cinco juegos nuevos** (elecciones congeladas en `combinar/elegidas-v2-nuevos.congelado.tsv` antes de mirar la respuesta): 3 de 5. Teclas solas (Y por cercanía): 2 de 5.
  - Rick Dangerous EAC6/EAC7 bien, segura. Technician Ted A406/A407 bien, segura (teclas solas: A455/A457, mal). Bomb Jack F999/F99B bien, dudosa (código: C2FF/C307 iniciales, C4DD-C4F7 suma la velocidad vertical).
  - Booty 5C84/5C88 mal, dudosa. Por el código es F231/F232 (registro IX=F231 de las rutinas de control, E30B; IX+0/IX+1 contra la lista de escaleras, EDAA/EE18). F231 la da el humano; F232 no está en la unión, aunque la pantalla sola la ve como fila.
  - Exolon A508/A509 mal, dudosa; es 82F5/82F6. info: A508 0,042; 82F9 0,542. 82F5 solo la da el humano, así que nunca se le midió info.
- Idea para v3 (sin hacer): medir la respuesta a las teclas (info) en TODAS las de la unión, no solo en las de flujo; y la pregunta de Fernando, si al soltar la dirección la celda se detiene. Se prueba en otros juegos nuevos.
