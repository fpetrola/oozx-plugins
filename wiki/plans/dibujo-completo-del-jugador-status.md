# Dibujo completo del jugador: estado

Plan: `wiki/plans/dibujo-completo-del-jugador-plan.md`

- **Current Phase:** 0 (sin empezar)
- **Plan Phases:** 0-5 (más una fase de núcleo sólo si hace falta, con firma cerco)
- **Last Action:** plan escrito
- **Next Action:** Fernando responde las preguntas abiertas; después Fase 0

## Tabla de estado

| Fase | Objetivo | Estado |
|------|----------|--------|
| 0 | Decidir dónde vive el árbol (arreglar TraceListener) y línea base | ✅ Hecha |
| 1 | Árbol de llamadas por cuadro seguido por SP [paralelo con 2] | ✅ Commiteada |
| 2 | Nodo por lectura y por escritura en pantalla/búfer [paralelo con 1] | ✅ Commiteada |
| 3 | Elegir nodo del jugador, subir con la regla de lift, juntar partes | ✅ Commiteada |
| 4 | Unir entre cuadros, medir en los 11 juegos, capturas de aceptación | ⚠️ Medida: 6 de 11; esperan decisiones de Fernando |
| 5 | Mostrar en "What it found" y rol en coloured-boxes | ⬜ En pausa hasta decidir |

## Límite conocido (excluido)
- Corte por vuelta de bucle (un solo dibujante para todos, sin llamada por objeto).

## Para que decida Fernando (tras la fase 4)
1. Seguir las copias (zona → búfer → pantalla) para elegir la llamada — recomendado; Three Weeks, Draconus, Switchblade y Exolon fallan por eso.
2. ¿`stackData` prendido siempre? Rescata Renegade y Jack the Nipper II.
3. ¿Regla contra el dibujo fila por fila (Abu Simbel)?
