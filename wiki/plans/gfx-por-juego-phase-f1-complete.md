## Phase F1 Complete: Elegir un .ezx en la ventana de Spec256

La ventana de Spec256 acepta .gfx, .ezx y .szx; de un snapshot toma el gfx que lleva y trae su cfg, ROM (gfb/gfa), bancos y fondos. Nunca toma name ni regs del archivo elegido.

**Files created/changed:**
- devices/spec256/.../Spec256Peripheral.java
- devices/spec256/.../Spec256Frame.java
- tools/rzx/.../RzxFrame.java
- devices/spec256/src/test/java/model/tests/devices/TheChosenColoursTest.java

**Functions created/changed:**
- Spec256Peripheral.coloursIn (búsqueda por terminación), over(first, second), take, colouredBy, stillTheChosenOnes
- Spec256Frame: filtro gfx/ezx/szx; RzxFrame: Associate Colours acepta ezx

**Tests created/changed:**
- aChosenEzxColoursTheGameWithWhatItCarries
- aChosenEzxStillColoursTheNextLoad
- whatTheChosenFileBringsComesAlong
- aChosenSnapshotThatCarriesNoColoursIsToldAndThePreviousColoursStay

**Review Status:** APPROVED with minor recommendations (cfg a mitad de partida mezcla ajustes; rom0.gfx no se busca junto al elegido; mensaje engañoso para un snapshot sin colores; doble lectura del .ezx; faltan pruebas de respaldo y de .ezx desaparecido) — pasan a F6 o a un seguimiento.

**Git Commit Message:**
feature: elegir un .ezx en la ventana Spec256
