## Phase 3 Complete: F3 — una pila de tramos por interrupción

Cada interrupción abre su propia pila de tramos: lo que la rutina de interrupción decide mirando el teclado gobierna dentro de ella, y vuelve al juego por lo que deja en memoria (Bruce Lee). Antes, mientras había una interrupción, no se manejaba ningún tramo. La medición de los 24 juegos da igual a alcance-e2 del estudio.

**Files created/changed:**
- libs/zx-trace/src/main/java/com/fpetrola/z80/analysis/KeyFlow.java (+23/-20)
- libs/zx-trace/src/test/java/com/fpetrola/z80/analysis/MovedByKeysTest.java (+43)
- (fuera del repo) sondas-flujo/resumen-etapas.py etiqueta `p3`

**Functions created/changed:**
- KeyFlow.beforeExecution: al entrar en una interrupción guarda los tramos en `suspended` y abre una pila vacía; al volver los repone
- KeyFlow.stretchKeys, stretchPressed, stretchHops, decided, in: sin la guarda `interrupts.isEmpty()`; closeStretches siempre

**Tests created/changed:**
- aKeyReadInsideTheInterruptAndLeftInAByteMovesTheCellThatReadsTheByte (rojo antes: expected <[KEMPSTON RIGHT@36864 [1]]> but was <[]>; verde)
- theStretchesTheGameHadOpenAreBackWhenTheInterruptReturns (guarda; la revisión verificó que se pone en rojo si se saca la reposición)
- Batería: zx-map-techniques 35/0, zx-trace 40/0 (1 saltada que ya venía de antes)
- 24 juegos, alcance-p3: 0 líneas de e2 faltan, 0 de más (fuera de «pasos de»), tabla.md igual; Bruce Lee CCAB P:+178/-0 O:+0/-168

**Review Status:** APPROVED with minor recommendations (aplicados: comentario de la clase reacomodado, comentario de campo quitado)

**Git Commit Message:**
feature: cada interrupción con su pila de tramos

- Al entrar en una interrupción se guardan los tramos del juego y se reponen al volver
- Lo que la rutina de interrupción decide mirando el teclado marca lo que ella escribe
- Pruebas de la tecla leída en la interrupción y de los tramos repuestos
