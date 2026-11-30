## Phase 1 Complete: F0+F1 — arreglo del HALT con interrupciones en TinyZ80

KeyFlow anotaba la dirección del HALT como retorno de la interrupción, y la CPU apila HALT+1, así que los juegos que esperan con HALT corrían enteros «dentro de la interrupción». Ahora el retorno se lee de la pila. TinyZ80 genera interrupciones a pedido, y eso permite probarlo.

**Files created/changed:**
- libs/zx-trace/src/main/java/com/fpetrola/z80/analysis/KeyFlow.java (+1/-1)
- libs/zx-trace/src/test/java/com/fpetrola/z80/analysis/TinyZ80.java (+23/-1)
- libs/zx-trace/src/test/java/com/fpetrola/z80/analysis/MovedByKeysTest.java (+34/-2)
- (fuera del repo) sondas-flujo/etapas.sh acepta `=etiqueta` para medir sin parchear; resumen-etapas.py etiqueta `p1`
- (fuera del repo) variantes/respaldo-pila-completa.diff: respaldo de la pila de variantes anterior

**Functions created/changed:**
- KeyFlow.beforeExecution: el retorno de la interrupción sale de mirror[sp], mirror[sp+1]
- TinyZ80.interruptsAt(int...), TinyZ80.interrupt(), TinyZ80.run()
- MovedByKeysTest.followOn(program, data, interruptsAt, frames...) (el followOn viejo delega)

**Tests created/changed:**
- aKeyReadAfterAHaltWaitingForTheInterruptStillReachesTheCell (rojo con el KeyFlow del repo, verde con el arreglo)
- anInterruptTakenOutsideAHaltIsStillLeftWhenItsRetReturns (guarda: la interrupción fuera de un HALT sigue igual)
- Batería: zx-map-techniques 35/0, zx-trace 35/0
- 24 juegos (8.000 cuadros), salida alcance-p1: todas las líneas SONDA de alcance-e1 iguales; difieren solo tiempos y las líneas que la sonda agregó después de e1

**Review Status:** APPROVED with minor recommendations (aplicados: revertido un cambio colado en una prueba existente; Set en lugar de IntStream en TinyZ80)

**Git Commit Message:**
fix: retorno de la interrupción leído de la pila

- KeyFlow toma el retorno de la interrupción de la pila: desde un HALT la CPU apila HALT+1, no la dirección del HALT
- TinyZ80 genera interrupciones en las direcciones pedidas y ejecuta el HALT
- Pruebas de la tecla leída tras un HALT y de la interrupción fuera de un HALT
