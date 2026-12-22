# Dibujo completo del jugador: estado

Plan: `wiki/plans/dibujo-completo-del-jugador-plan.md`

- **Current Phase:** 0 (sin empezar)
- **Plan Phases:** 0-5 (más una fase de núcleo sólo si hace falta, con firma cerco)
- **Last Action:** plan escrito
- **Next Action:** Fernando responde las preguntas abiertas; después Fase 0

## Tabla de estado

| Fase | Objetivo | Estado |
|------|----------|--------|
| 0 | Decidir dónde vive el árbol (arreglar TraceListener) y línea base | 🔄 En curso |
| 1 | Árbol de llamadas por cuadro seguido por SP [paralelo con 2] | ⬜ pendiente |
| 2 | Nodo por lectura y por escritura en pantalla/búfer [paralelo con 1] | ⬜ pendiente |
| 3 | Elegir nodo del jugador, subir con la regla de lift, juntar partes | ⬜ pendiente |
| 4 | Unir entre cuadros, medir en los 11 juegos, capturas de aceptación | ⬜ pendiente |
| 5 | Mostrar en "What it found" y rol en coloured-boxes | ⬜ pendiente |

## Límite conocido (excluido)
- Corte por vuelta de bucle (un solo dibujante para todos, sin llamada por objeto).
