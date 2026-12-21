## Phase F6 Complete: Spec256 usa los colores de otra copia

Si no hay colores elegidos, llevados ni con el mismo nombre, Spec256 pide otras copias del mismo juego, mide cuánto encajan (fitNonZero ≥ 0,5 contra el banco de arriba de cada copia) y usa la mejor; la ventana dice de dónde salieron.

**Files created/changed:**
- devices/spec256/.../Spec256Peripheral.java, Planes.java, Spec256Frame.java
- tools/games/.../TheSameGameOnThisMachine.java
- devices/spec256/src/test/.../TheColoursOfTheSameGameTest.java, OtherCopiesAsATestSays.java
- devices/all/src/test/.../TheColoursOfAnotherCopyTest.java, TheSameGameOnATestsShelf.java, TheSameGameElsewhereTest.java

**Functions created/changed:**
- Planes.fitNonZero; Spec256Peripheral.ofAnotherCopy, theMemoryOfTheGame, coloursSaid, coloursCameFrom; TheSameGameOnThisMachine.withoutWritingItDown

**Tests created/changed:**
- TheColoursOfTheSameGameTest (19), TheColoursOfAnotherCopyTest (punta a punta), aFileOnlyAskedAboutIsNotWrittenDown, aFileTheLibraryKnewStaysInIt

**Review Status:** APPROVED with minor recommendations; límite conocido de colores de otro momento documentado en el estado.

**Git Commit Message:**
feature: Spec256 toma colores de otra copia del juego
