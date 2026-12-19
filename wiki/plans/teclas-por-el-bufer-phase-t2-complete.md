## Phase T2 Complete: La copia que no conserva la forma lleva los lugares

Cuando una copia del búfer a la pantalla no conserva la forma (LDI desenrollados de Draconus), los lugares del byte pasan a la pantalla como squares sin eje en vez de perderse. En Draconus ED80/ED81 ya llegan a la pantalla; ninguna elección, número ni candidata cambia en los juegos medidos y Saboteur conserva sus sumas packed.

**Files created/changed:**
- libs/zx-trace/src/main/java/com/fpetrola/z80/analysis/KeyFlow.java
- libs/zx-trace/src/test/java/com/fpetrola/z80/analysis/ScreenReachTest.java

**Functions created/changed:**
- KeyFlow.reach
- KeyFlow.onTheScreen

**Tests created/changed:**
- aCopyUnrolledIntoOneInstructionForEachByteBringsItsCellsWithNoAxis
- theFirstByteAnInstructionCopiesBringsNothing
- aCopyThatKeepsTheLayoutStillBringsTheAxes
- aCopyFromTheScreenToTheScreenWithAnotherLayoutBringsNoSquares
- aBufferWithAnotherLayoutCopiedToTheScreenDoesNotBringTheAxesOfItsOwnAddresses (afinado)

**Review Status:** APPROVED with minor recommendations (recorte `| noAxis` sin test, anotado)

**Git Commit Message:**
fix: la copia desenrollada no pierde lo que trae
