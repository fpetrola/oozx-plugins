## Phase R Complete: Arreglos de la revisión

Se arreglaron 5 de los 6 bloqueantes de la revisión de V1 a V9 (mira con borde, resorte, rendimiento de caminos, lado de salida, copias sin mapa) y la carrera de `LiveMap.stop()`; el sexto (pruebas) quedó parcial.

**Files created/changed:**
- tools/map/.../Sighting.java
- tools/map/.../RoomSlide.java
- tools/map/.../PlayerSight.java
- tools/map/.../LiveMap.java
- tools/map/.../RoomPaths.java (nuevo)

**Functions created/changed:**
- `Sighting.placing()`: origen (32,24) con 320×236, centrado en otros tamaños, (0,0) sin borde
- `RoomSlide.eased()`: amortiguado crítico en forma cerrada; `side()` contra la zona de juego; `apply()` sale sin avistamientos y guarda solo la zona
- `RoomPaths`: curva por sala en tramos de 48 puntos guardados; `PlayerSight.paths()` sobre imagen guardada, `trail()` con strokes reutilizados (18,8 → 2,5 ms/cuadro)
- `LiveMap.leapAgain()`/`stop()`: candado y bandera `stopped`

**Tests created/changed:**
- WhereTheSightingsLandTest (6)
- TheRoomSlidesTest (7)
- ThePathsInARoomTest (6)
- Suite de tools/map: 32 pruebas, 0 fallas, 8 saltadas (corrida del implementador)

**Review Status:** APPROVED with minor recommendations (la reina no pudo correr la suite por memoria). Menores para V11: candado también en `Sighting.at`; test de tiempo fuera de la suite por defecto; picos al soltar tramos pasado el tope de 4000; desempate de `side`; blit limitado a la zona; tests de `RoomPaths` e invalidación, `LeapMap.unexplored/open/numbered` y `boxIn` empaquetado; para V10, ver si la sala que entra arrastra borde y panel.

**Git Commit Message:**
fix: mira con borde real, resorte estable y caminos rápidos

- La mira toma el origen real de la pantalla con borde (32,24)
- El deslizamiento entre salas usa un resorte que no se desboca
- Los caminos de la sala se guardan por tramos: 18,8 a 2,5 ms
- El lado de salida se mide contra la zona de juego
- Sin mapa enganchado el deslizamiento no copia nada
- Al desenganchar el mapa no se publica uno muerto
