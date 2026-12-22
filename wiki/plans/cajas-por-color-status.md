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
