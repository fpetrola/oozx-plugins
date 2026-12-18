## Phase 5 Complete: El origen pasa por la copia en bloque

Las copias en bloque (LDI/LDIR/LDD/LDDR) ya no se saltean: cada byte copiado lleva como origen la celda de donde salió, las marcas de ese byte y las del tramo abierto, sin mezclar las de HL/DE/BC. Antes el destino se quedaba con la marca vieja. La regla del estudio sola no hacía nada, porque esas instrucciones iban a `stack()`, que no las maneja.

**Files created/changed:**
- libs/zx-trace/src/main/java/com/fpetrola/z80/analysis/KeyFlow.java (+4/-4, neto 0)
- libs/zx-trace/src/test/java/com/fpetrola/z80/analysis/MovedByKeysTest.java (+63)
- (fuera del repo) sondas-flujo/resumen-etapas.py etiqueta `p5`

**Functions created/changed:**
- KeyFlow.afterExecution: las copias en bloque van a union() (`suppressMem && !bulk`)
- KeyFlow.union: en bloque no lee ni escribe HL/DE/BC; el origen del byte es la celda leída

**Tests created/changed:**
- aCellCopiedByABlockMoveAndWrittenBackByAnotherIsStillItself (rojo → verde)
- aBlockMoveCarriesTheKeysOfEachByteNotOfTheRegistersItAdvances (LDIR BC=2; rojo con la mezcla → verde)
- aBackwardsBlockMoveCarriesTheKeysOfEachByteNotOfTheRegistersItAdvances (LDDR; rojo con la mezcla → verde)
- Batería: zx-method 35/0, zx-trace 48/0 (1 saltada que ya venía de antes)
- 24 juegos, alcance-p5 (la versión con mezcla quedó en alcance-p5-mezcla): tabla igual a p4 salvo JSW 85D3 (O +22 → +20) y Zorro CD05/CD06 (más escrituras alcanzadas, mismos pasos); 20 variables con dos teclas; ningún juego pierde una variable ni gana pasos en contra en las de la tabla
- Kokotoni Wilf: 22.221 → 27.183 escrituras alcanzadas (con mezcla eran 335.381); 7929/792A sin cambios
- Everyone's a Wally: 250.091 → 485.148 escrituras alcanzadas, todas de copias en bloque (156.216 por las marcas del byte, 124.068 por el tramo abierto, 45.227 por las dos). Es legítimo: cualquier otra escritura dentro de un tramo ya toma sus teclas. BA61 copia el búfer 7800–7A00 a la pantalla. Costo ~2x escrituras; grabación entera ~1,0–1,2 GB

**Review Status:** APPROVED (después de una revisión: sacada la mezcla de HL/DE/BC)

**Git Commit Message:**
feature: el origen de la X pasa por la copia en bloque

- Las copias en bloque llevan a cada byte el origen y las marcas de la celda leída
- Los registros que avanza la copia no mezclan sus marcas con los bytes
- Pruebas de LDIR y LDDR de varios bytes y de la copia que vuelve
