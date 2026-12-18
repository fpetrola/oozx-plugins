## Phase R2 Complete: Un juego nuevo empieza limpio

Al cerrar el emulador y abrir otro juego, el minimapa, la tarjeta, la numeración de salas y los caminos ya no muestran nada del juego anterior. La causa era el hilo del mapa publicando el mapa viejo después de detenerse, y los efectos (instancias compartidas) que solo se limpiaban si se dibujaba un cuadro vacío.

**Files created/changed:**
- tools/map/.../Sighting.java (generación; javadoc: es global)
- tools/map/.../LiveMap.java (constructor limpia; at/mapped/lost bajo el candado `told` con `stopped`)
- tools/map/.../PlayerSight.java, RoomSign.java, RoomSlide.java, Minimap.java (olvidan al cambiar la generación; la leen antes que los datos)

**Functions created/changed:**
- `Sighting.generation()`, `Sighting.lost()`
- `LiveMap` constructor, `lookAtTheScreen`, `leapAgain`, `stop`
- `apply()` de los cuatro efectos

**Tests created/changed:**
- ANewGameStartsCleanTest (4)
- ALiveMapStoppedTellsNothingTest (2, grabación de Dizzy)
- Sin el arreglo fallan las 6.

**Review Status:** APPROVED with minor recommendations (la última aserción del test de stop no ejercita el candado de `at`; `stopped` no vuelve a false, LiveMap es de un solo uso; relecturas de `map()` en el mismo apply). Sin cubrir: otro juego en la misma máquina (reset o carga de cinta), dos máquinas a la vez, test del Minimap.
