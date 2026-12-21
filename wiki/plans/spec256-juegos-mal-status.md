# Estado: juegos que se ven mal con Spec256
- **Current Phase**: Complete
- **Plan Phases**: 0 de 8 (F0, F1, F2, F3a–F3e)
- **Last Action**: plan escrito en `wiki/plans/spec256-juegos-mal-plan.md` a partir de `spec256-juegos-mal-pedido.md` y `HALLAZGOS.md`.
- **Next Action**: Fernando revisa los pendientes al final de este archivo y prueba en el emulador.

## Tabla de estado

| Fase | Objetivo | Estado |
|---|---|---|
| F0 | Arnés de regresión: la sonda pasa a pruebas del repo con huellas del par propio | ✅ Aprobada y commiteada |
| F1 | Reconciliar colores ajenos (elegidos, otra copia) con pantalla y bytes sin dibujo de la máquina | ✅ Aprobada y commiteada |
| F2 | Gun Runner: EzxFormat lee bien el `.ezx` | ✅ Aprobada y commiteada |
| F3a | Letra T en Alignment (o sacarla del tooltip) | ✅ Aprobada y commiteada |
| F3b | BkOverFF por defecto, solo si la medida lo justifica | ✅ Cerrada sin cambios: ZX-Poly también usa 0 por defecto y en ningún juego medido cambia un píxel |
| F3c | UpMixChgBright y otras claves cfg usadas | ✅ Cerrada sin cambios: ninguna referencia define UpMixChgBright; las demás claves valen 0 en toda la colección |
| F3d | IN en seguidores con el valor leído | ✅ Aprobada y commiteada |
| F3e | Inmediatos desde el byte de la máquina | ✅ Commiteada (banderas tras IN r,(C)); inmediatos sin cambio |

## Notas
- Fuera de alcance: Game Over 1 en núcleo Generated diverge desde el cuadro 190.
- No tocar libs/rzx, tools/rzx, libs/zx-trace, TheGamesKnown (otra sesión).
- JVM pesada solo bajo `flock /tmp/claude-1000/jvm-pesado.lock nice -n 19`, ≥ 2 GB libres.

## Aprobación
Aprobado por Dodo (2026-12-21) por encargo de Fernando, que pidió ejecutar este plan de forma autónoma. Se arranca con F0 y F2 en paralelo.

## Seguimiento (revisión de F2)
- 128K: carried() toma el banco de arriba de LOCK+38 (byte de pantalla); Port7ffd usa +37 como banco. Probablemente debería ser +37; ningún .ezx de 128K de la colección lo decide (los dos tienen 0). Para Fernando.
- Ver a Gun Runner jugando con colores (no se vio en pantalla).
- F3c para Fernando: UpMixChgBright=50 en 9 juegos (Atom Ant, Silk Worm, Three Weeks 128K…) sin semántica documentada; resolver comparando capturas en EmuZWin con 50 y 0.
- F3a para Fernando: probar Game Over con alineación 1PSsT (tabla vieja de ZX-Poly); T hoy solo alcanza las instrucciones que recorren memoria.
- F1 desvío del plan: en el bitmap de pantalla, planos todos en cero también toman el byte de la máquina cuando enciende píxeles (con la regla del plan seguían 4686/6345 píxeles sin color). Solo colores ajenos. Riesgo: un .GFX elegido con una zona de pantalla en cero a propósito muestra píxeles monocromos hasta que el juego redibuja.
- F1 pendientes menores: aserción positiva de que lo reconciliado es igual a la RAM; imprimir las cuentas de píxeles perdidos; confirmar que recolorear corre en el hilo de la máquina.
- F3b medida (sin cambio de defecto): la premisa "ZX-Poly 1" era falsa: `FormatSpec256.java:334` lee `BkOverFF` con defecto "0", y `spec256appbase.txt` no lo pone para ningún juego. La semántica coincide con la nuestra (`VideoController.java:474`: con fondo, el color 0 y con BkOverFF también el 0xFF dejan ver el fondo); EmuZWin_Eng.htm y el README de Sp256 no la documentan. Medido con BkOverFF en 0 y 1 (mismo guion que TheGamesAsTheyLookTest): Game Over 1/2, Phantis, Army Moves 1, Jetpac, Knight Lore, Sabre Wulf, Underwurlde y Abu Simbel tienen fondo pero 0 píxeles de color 0xFF en pantalla → CRC idéntico. Cybernoid 2 tiene 2776 píxeles 0xFF y BkOverFF=1 en su cfg, pero no tiene .B00 → tampoco cambia. Los fallos de Game Over/Phantis no vienen de BkOverFF. PNG on/off: `~/detodo/spectrum/investigacion/tools/spec256-juegos/out/bkoverff/`.
- F3d pendientes: copiar también F a los seguidores tras IN r,(C); prefijos DD/FD antes de DB; INI/IND/INIR/INDR siguen dando 0xFF.
- F3e pendientes: inmediatos sin verificar contra ZX-Poly (falta el código de Z80Gfx; hoy un número en una instrucción es del plano, fijado por aNumberWrittenIntoAnInstructionIsThisPlanesOwn); prueba de que cada seguidor conserva su acarreo.
