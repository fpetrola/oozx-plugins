## Phase 6 Complete: Inventario de reglas por instrucción

Conteo, sobre los 24 juegos a 8.000 cuadros, de qué rama de KeyFlow maneja cada instrucción. La regla general «mezclar todo» toma el 59,5 % de las ejecuciones, pero casi la mitad no escribe nada (HALT, NOP, saltos). Quedan 466 M de ejecuciones que escriben, 87 M de ellas con teclas. La nota arma los grupos de F7 a F9.

**Files created/changed:**
- (fuera del repo) ~/detodo/spectrum/investigacion/reports/Inventario de reglas de KeyFlow por instrucción.md
- (fuera del repo) sondas-flujo: inventario.sh, inventario-*.py, inventario-plantilla.md, src-trace/SondaInventarioTest.java
- (fuera del repo) analisis-salida/inventario/, inventario-resumen.json

**Functions created/changed:**
- ninguna en el repo (KeyFlowContado es una copia con contadores, solo en la sonda)

**Tests created/changed:**
- ninguna

**Hallazgos:**
- Lo que más pesa en la regla general con teclas: DEC r, DEC rr, DJNZ, INC rr, INC r, ADD HL,rr, CP n
- No hacen nada (van a stack() por suppressMem, sin caso): EX (SP),HL / EX (SP),IX, CPI, CPIR
- DJNZ no está en keepsOrigin: borra el origen de B
- LD A,I / LD A,R van a loadPair y limpian A y F (correcto)
- Corregido en la verificación: LDI/LDD sí son copias en bloque (Z80OpcodeInfo.java:127)

**Review Status:** APPROVED (fase de solo lectura; cuatro afirmaciones verificadas contra el código, una corregida)

**Git Commit Message:**
(sin commit: no cambia el repo)
