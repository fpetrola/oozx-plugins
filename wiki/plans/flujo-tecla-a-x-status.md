# Estado: flujo-tecla-a-x
- **Current Phase**: Complete (espera revisión de Fernando)
- **Plan Phases**: 12 de 12 (F0–F11)
- **Last Action**: F11: tabla final (limpias estrictas 14 → 11, dos teclas estrictas 16 → 13, juegos 12 → 9; las caídas son limpias falsas salvo Abu Simbel 976E), estudio secciones 7–8 reescritas, nota de resultado, LEEME de variantes, memoria, flujo-tecla-a-x-complete.md.
- **Next Action (al retomar)**: Fernando revisa el cierre. Pendientes: filtro de ruido para MovedByKeys, CPL/SCF/CCF exactos, RLD/RRD, CPI/CPIR, secciones 1–4 del estudio con números viejos.

## Cómo retomar
`claude --agent dodo` y pedir: "retomá el plan wiki/plans/flujo-tecla-a-x-plan.md desde wiki/plans/flujo-tecla-a-x-status.md".

## Dónde está cada cosa
- Código: worktree `~/detodo/spectrum/versions/oozx-plugins-analisis`, rama `mapas-analisis` (libs/zx-trace: KeyFlow, MovedByKeysTest, TinyZ80).
- Estudio: `~/detodo/spectrum/investigacion/reports/Estudio - seguir el flujo de la tecla a la X (casos, variantes y qué implica).md`.
- Variantes y sondas: `~/detodo/spectrum/investigacion/tools/mapas/sondas-flujo/` (variantes/e*.py, respaldo-pila-completa.diff, pruebas.java.txt; etapas.sh `=pN` mide sin parchear).
- Mediciones: `~/detodo/spectrum/versions/analisis-salida/alcance-pN/` (p4-antes = F4 sin el arreglo de la máscara).

## Decisiones de Fernando
- (F10b, 2026-11-30) Se saca la regla `fewest` de MovedByKeys sin reemplazo (ni A, ni B, ni C).
- (F10b, 2026-11-30) Sacar `fewest` daba mucho ruido (JtN II 23 → 830 hechos, variables de sistema 5C78/5C61…): no se commitea (variante sondas-flujo/variantes/f10b-sin-fewest.diff, hechos en analisis-salida/hechos-f10b/). Se prueba la opción C.
- (F10b, 2026-11-30) La opción C da casi el mismo ruido (+12 líneas): F10 se cierra sin cambio. Variantes: sondas-flujo/variantes/f10b-sin-fewest.diff y f10b-opcion-c.diff (las dos traen la prueba aCellBehindAnIntermediateByteOfTheKeyIsStillReported); hechos en analisis-salida/hechos-f10b/{antes,despues,c}.tsv. El filtro de ruido (± k que se repite, sin variables de sistema) queda como trabajo aparte.
- Alcance: pasos 1-3 de la sección 6 del estudio.
- Fuera hasta separar base/paso: la omisión (3.2) y la pulsación que sigue no vence (3.3).
- Sin objeción: tabla de F6 en investigacion/reports; par de 16 bits en KeyFlow; LDIR en su propio commit; pausa por fase; los commits los hace Dodo.
- Orden de F7–F9 por peso (9a → 9b → DJNZ → F8 → F7 → 9d/9c). SET/RES: solo el bit tocado toma el tramo abierto.
- Pendiente: regla que reemplaza «gana la más cercana» (A/B/C, después del diagnóstico F10a).

## Notas arrastradas (de revisiones)
- (F11) Los «20 variables de dos teclas» de los phase files son la cuenta laxa de tabla.md; con el criterio estricto de resumen-etapas.py es 16 → 13. La revisión de 9c dijo «ninguna limpia perdida» pero resumen-etapas da 12 → 11 en p9c (Zorro CD06): revisar.
- (F10a) Switchblade 5E1D: una sola escritura desplaza a 6625/663E/89F6; ni A, B ni C lo arreglan (otra regla: contar ± k solo si se repite). Sir Fred 8496 Z/X y Wally 0/9 caen por signo no único (c). alcance.sh corta líneas a 260 caracteres y hechos.py trunca listas (Wally BC6C).
- (9c) Pendiente: RLD/RRD (~14 líneas) y CPI/CPIR/CPD/CPDR (Cpir es RepeatingInstruction: decide() no ve la salida del bucle; hace falta diseño). JtN 8800: fila nueva de la tecla 2 (+8/−8) por los tramos que POP toma, sin sonda.
- (F7) Zorro CD06 «sin tecla clara»: la sonda muestra que RIGHT nunca escribe el bit 3 de CD08 en esta grabación; si el juego real debería, no lo dice la sonda. Limpias estrictas 13 → 12 (JtN 8801). KeyFlow +11 (meta +10).
- (F8) Sir Fred 8496 no quedó limpia: M/K en 8A4A, 8B74, 94F1 son ruido de etiquetas (decisiones/tramos), mirar en F10a. 8497 limpia estricta 14 → 13 es una «limpia» falsa que se fue. carried() exacto solo con |delta bajo| ≤ 127; faltan pruebas de préstamo y de delta ≥ 128.
- (9e) DJNZ: Z80OpcodeInfo marca la lectura de B con rol 'C' y no 'V'; KeyFlow lo salva con instanceof DJNZ. Arreglarlo en zx-opcodes cuando se pueda instalar.
- (9b) Uwol: C10F/CCC9 no desensamblado; la fuga se juzgó por SondaCaminoTest (CB46/CB49 sin teclas). ADD HL,SP se trata como HL+HL (SP sin teclas).
- (9b) Tamaño: KeyFlow 882 vs meta ≤808 de los grupos 7–9; buscar achique en F11.
- (9a) Switchblade 4 → 1 hechos: 5E1D nueva (pc 8489, decisión 8487) baja el mínimo de saltos de P y MovedByKeys.java:86-88 descarta las otras cuatro (alcance sin cambio). Revisar en F10a; no se confirmó por qué 5E1D aparece ahora.
- (9a) CPL/SCF/CCF exactos: Antiriad F8D2 pierde «dos teclas» (hueco de tramos en IN; CPL; AND 1F; RR H), Uwol 9.489 → 230.829. Variante en sondas-flujo/variantes/p9a-acumulador-completo.diff. Decisión de Fernando.
- (9a) Sonda de hechos: sondas-flujo/hechos.sh + src-trace/SondaHechosTest.java; salidas analisis-salida/hechos-*.txt.
- F1: TinyZ80.interrupt termina cuando SP vuelve; una ISR que empieza con POP cortaría antes (tope 10000 pasos).
- F2: no se aplicó «keeps reescribe siempre el origen»: rompe la copia de trabajo (`INC (HL)` sobre la copia).
- F4: 5C65 es STKEND (calculadora de la ROM, ± 5 parejo), no FRAMES (5C78, sin cambios); filtrar lo parejo más adelante. Falta prueba de que `EX (SP),HL` no entra en ex().
- F2/F4 → F10: MovedByKeys todavía elige la copia (Q@37120) en la copia de trabajo.
- F5: la regla e7 sola no hacía nada (las copias en bloque iban a stack(), que no las maneja). Primera versión mezclaba las marcas de HL/DE/BC en cada byte copiado: Kokotoni 22.221 → 335.381 escrituras alcanzadas; sin la mezcla 27.183. 7530-7556 en Kokotoni es una tabla de objetos.
- F5 → F10: un «± k» de una sola muestra por tecla (Wally 77FE/783E/785E, copia de búfer BA61) puede dar una lectura casual de «dos teclas, una por lado»; contar un ± k solo si se repite con la misma tecla, o ignorar deltas de escrituras en bloque.
- F5 → costo: Wally ~2x escrituras alcanzadas (una KeyWrite por byte copiado). Si la memoria aprieta, registrar una por copia en bloque; no sacar las teclas del tramo.
- Las mediciones p4/p5 son con -Dmax.frames=8000.

## Tabla de estado

| Fase | Objetivo | Estado |
|---|---|---|
| F0 | Preparar el árbol: sacar la omisión y partir lo que queda | ✅ Aprobada y commiteada (con F1, 8e93a04) |
| F1 | El arreglo del HALT, con interrupciones en TinyZ80 | ✅ Aprobada y commiteada (8e93a04) |
| F2 | El origen sobrevive a las copias | ✅ Aprobada y commiteada (fa3809a) |
| F3 | Una pila de tramos por interrupción | ✅ Aprobada y commiteada (116af6b) |
| F4 | EX y la suma con la constante primero | ✅ Aprobada y commiteada (a68e8bc) |
| F5 | El origen pasa por la copia en bloque | ✅ Aprobada y commiteada (9f01db1) |
| F6 | Inventario del juego de instrucciones | ✅ Completa (solo lectura, sin commit) |
| F7 | SET y RES bit por bit | ✅ Aprobada y commiteada (6063e8f) |
| F8 | El par de 16 bits escrito de una vez se parte en sus dos bytes | ✅ Aprobada y commiteada (759f7e5) |
| F9 | El resto del juego de instrucciones, por grupos | ✅ Hecha en lo posible: 9a (9008c83), 9b (778c7ec), DJNZ (06c12a0), 9c (2c42fdf); RLD/RRD y CPI/CPIR pendientes |
| F10 | Revisar «gana la celda más cercana a la tecla» en MovedByKeys | ✅ Cerrada sin cambio de código (diagnóstico + 2 variantes medidas) |
| F11 | Cierre | ✅ Completa |
- 9a: copyFromMemory (POP) — arreglado en 9c.
- 9a: la medición de p9a se corrió con JDK 25 la primera vez; se rehace con 21.
