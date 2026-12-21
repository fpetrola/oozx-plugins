# Pedido de Fernando (2026-12-21, antes de dormir)

Tarea para después de terminar el plan gfx-por-juego (F6, F7). Todo autónomo: armar el plan, aprobarlo sola y ejecutarlo.

> hay algunos juegos que no se estan viendo bien con spec256, imagino que es algo del seguimiento de los colores, algunas instrucciones que pierden el taint del color, no me funcionaron bien game over, dizzy, creo que phantis tampoco y habia otros mas pero no me acuerdo.

- Juegos: Game Over, Dizzy, Phantis (probable), y buscar otros que fallen.
- Hipótesis de Fernando: instrucciones que pierden el seguimiento (taint) del color en los procesadores seguidores.
- Política: arreglar el algoritmo existente (seguimiento de colores de Spec256) antes que buscar alternativas.
- Sin corridas de horas; candado flock para JVM pesadas.

## Investigación (oruga, 2026-12-21)
Hallazgos completos: ~/detodo/spectrum/investigacion/tools/spec256-juegos/HALLAZGOS.md
- Con su propio snapshot + gfx, Game Over 1/2, Dizzy 1/2 y Phantis se ven bien (headless, 48K). Los seguidores no pierden el color ahí.
- El síntoma se reproduce al poner un .gfx sobre una memoria de otro momento del juego (elegir archivo, o colores de otra copia — F6). Las copias de Fernando de esos juegos son cintas: probable camino.
- Arreglos propuestos: (1) reconciliar el tercio de pantalla con la memoria real cuando los colores no vienen del snapshot cargado; (2) reconciliar bytes "sin dibujo" (planos iguales) salvo todos en cero; (3) Gun Runner: EzxFormat lo lee mal (pantalla de la ROM).
- Diferencias con ZX-Poly sin defecto visible aún: puertos (0xFF vs valor real), inmediatos por plano, AND/OR/XOR nivelados, claves de cfg sin implementar (UpMixChgBright x9 juegos, BkOverFF por defecto false vs 1), letra T rechazada por Alignment, tabla de alineación por juego.
- Game Over 1 en el núcleo Generated diverge del OOP desde el cuadro 190 (no es color).
