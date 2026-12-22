# Cajas por color: estado

Plan: `wiki/plans/cajas-por-color-plan.md`

- **Current Phase:** 0 (sin empezar)
- **Plan Phases:** 0-7 (la 7 es opcional)
- **Last Action:** plan escrito
- **Next Action:** Fernando responde las preguntas abiertas; después Fase 0 (arnés)

## Tabla de estado

| Fase | Objetivo | Estado |
|------|----------|--------|
| 0 | Arnés de medición, nota de Switchblade, línea base | ✅ Hecha |
| 1 | Jugador por teclas y cajas por etiqueta (puro) [paralelo con 2 y 4] | ✅ Aprobada y commiteada (15301b1) |
| 2 | Puente por valor en ScreenAxis: escalas 3 y 3/2, ±2 px, b por pantalla | ✅ Aprobada y commiteada |
| 3 | Desempate: teclas, cambia primero, sigue siempre | ✅ Aprobada y commiteada |
| 4 | Productor Spec256: gfx de un bit, pasadas de 1 KB, bisección | ✅ Aprobada y commiteada (06839ab) |
| 5 | Conectar a consumidores, segundo plano y caché, tests RZX reales | ✅ Aprobada y commiteada |
| 6 | Medir en los 6 juegos problema y en un set corto | ✅ Medida (recomendación en el plan) |
| 7 | (Opcional) Seguidores en la CPU generada | ⬜ pendiente |

## Pendientes para Fernando (fase 4)
- **Carrera en el núcleo:** crear dos máquinas a la vez falla en `dev.plugdesk.app.Configuration.of` (Configuration.java:110, vía EmulatorModule.java:81, ConcurrentModificationException). Esquivado en `Spec256Tags` con un candado por instancia (máquinas de a una, cuadros en paralelo). El arreglo real va en el núcleo y necesita firma cerco.
- Menores: documentar en `Spec256Tags` que dos instancias no deben correr a la vez (o pasar el candado por constructor); la pantalla mostrada desde el banco 7 no tiene grabación que la pruebe.
- Compilar: `devices/spec256` depende de `zx-map-techniques`; la copia en `~/.m2` es vieja, compilar las dos juntas (`-pl libs/zx-map-techniques,devices/spec256`).
- Fase 5: hacer públicos `PixelLines` y `PixelFit` al empezar.
- Fase 6: medir el margen de vaivén con sprites lentos (1–2 px por cuadro): pasos en ventana o solo vaivenes que cambian de sentido.

## Después de la fase 6 (2026-12-22, de noche, autónoma)
- `a303737`: plugin librería `coloured-boxes` (el mapa no encontraba a Spec256: cada plugin llevaba su copia de la interfaz).
- `8825b03`: fila "By colour" con el estado y opción "Use the X/Y found by colours" (apagada).
- `1694ae5`: repetición sin colores (Game Over tardaba por usar 9 procesadores), avance visible, bisección de zonas mezcladas (Saboteur 2, Abu Simbel y JSW ya encuentran la etiqueta del jugador; las celdas todavía fallan por causas de la fase 6).
- Jars instalados en ~/.oozx/plugins (02:33).

### Para que decida Fernando
1. Regla de adopción de los colores por el mapa (las dos condiciones de la fase 6) — hoy solo con la opción manual.
2. Carrera en el núcleo al crear dos máquinas a la vez (`Configuration.of`) — necesita firma cerco.
3. Usar el `.gfx` del juego como etiquetas cuando existe.
4. Siguientes ajustes medidos en fase 6: tramo de 2000 cuadros, pesar el acuerdo por la cantidad de pasos, X que no alcanzan LEAST (Saboteur, Saboteur 2, JSW), desempate de la Y en Saboteur 2.
