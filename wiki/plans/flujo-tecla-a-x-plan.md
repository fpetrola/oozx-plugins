# Plan: dejar firme el seguidor de la tecla a la X (pasos 1 a 3 del estudio)

Fecha: 2026-11-29. Rama `mapas-analisis` del worktree `~/detodo/spectrum/versions/oozx-plugins-analisis`.
Fuente: `~/detodo/spectrum/investigacion/reports/Estudio - seguir el flujo de la tecla a la X (casos, variantes y qué implica).md` (secciones 2, 3, 4, 6, 7 y 8).

## 0. De qué se trata, con las palabras definidas

Cuando un juego mueve al personaje, la tecla casi nunca "le da" su valor a la X: **decide** si la X se incrementa. Para saberlo sin medir nada hay una clase, `KeyFlow` (`libs/zx-trace/src/main/java/com/fpetrola/z80/analysis/KeyFlow.java`), que acompaña a la ejecución instrucción por instrucción y le pega a cada bit de cada registro y de cada byte de memoria una **etiqueta**: "esto depende de tal tecla". Palabras que se usan abajo:

- **Etiqueta**: la nota "viene de la tecla K" (y aparte si K estaba apretada).
- **Tramo**: el pedazo de código que una decisión sobre una tecla gobierna (desde el salto condicional hasta donde se juntan sus dos caminos). Todo lo que se escribe adentro recibe la etiqueta.
- **Origen**: de qué variable salió el valor de un registro. Sirve para reconocer "la variable se sumó a sí misma" (`X = X + 1`), que el seguidor llama un paso "ella misma ± k" (`KeyWrite.self`).
- **Copia de trabajo**: una variable borrador donde el juego hace las cuentas y que después copia de vuelta a la X (Crimbo: `7604` es el borrador de `8385`).
- **Interrupción (ISR)**: la rutina que el procesador corre 50 veces por segundo; la dirección a la que tiene que volver queda en la pila. **HALT** es la instrucción con la que el juego espera la interrupción.
- **Pila de tramos por interrupción**: cada interrupción empieza con su lista de tramos vacía, y al volver se repone la del juego.
- **`KeyWrite`**: una escritura que las teclas alcanzaron (frame, dirección, antes, después, `self`, teclas, cuántos guardados lo separan de la tecla = `hops`, decisiones abiertas). Es lo que `KeyFlow` entrega y lo que `MovedByKeys` consume.
- **`MovedByKeys`** (`libs/zx-map-techniques/.../techniques/MovedByKeys.java`, 161 líneas): arma los hechos "la tecla P sube la celda C, la O la baja". Hoy, para cada tecla se queda solo con las celdas de menos `hops` ("gana la más cercana a la tecla").
- **Limpia**: una variable es limpia cuando, con una sola tecla apretada, una tecla la mueve siempre para un lado, otra siempre para el otro, y hay cero pasos en contra. Es el criterio de las sondas, más estricto que el de `MovedByKeys`.
- **Omisión (3.2)** y **pulsación que sigue (3.3)**: las dos variantes que Fernando dejó AFUERA de este plan (sección 2).

Dónde está lo que existe (todo verificado):

| Cosa | Dónde |
|---|---|
| Seguidor | `libs/zx-trace/src/main/java/com/fpetrola/z80/analysis/KeyFlow.java`: HEAD 751 líneas; árbol de trabajo sin commitear 846 |
| Pruebas | `libs/zx-trace/src/test/java/com/fpetrola/z80/analysis/MovedByKeysTest.java` (14 pruebas en HEAD + 4 nuevas sin commitear), `TinyZ80.java` (98 líneas), `KeysOfTheGamesTest.java` (grabaciones enteras de JSW y Dynamite Dan) |
| Consumidor | `MovedByKeys`; `KeyFlow` lo alimenta vía `KeyTrace` / `KeyedTrace`. No hay otro consumidor de los hechos `moved_by_key` en este worktree (los usará `doc/plan-coordenadas-del-personaje.md`) |
| `Trace.KeyWrite` | `libs/zx-method/src/main/java/com/fpetrola/z80/method/Trace.java` (record, línea ~425) |
| Variantes como parches | `~/detodo/spectrum/investigacion/tools/mapas/sondas-flujo/variantes/` : `e3.py` copias, `e2.py` pila por interrupción, `e4.py` omisión (AFUERA), `e6.py` EX + suma dada vuelta, `e7.py` LDIR, `e5.py` pulsación (AFUERA), `pruebas.java.txt` las 4 pruebas, `LEEME.md` |
| Corredores | `sondas-flujo/etapas.sh` (aplica parches y mide), `base.sh`, `alcance-banco.py` (24 juegos), `resumen-etapas.py`, `hechos.py --crudo` |
| Salidas de referencia | `~/detodo/spectrum/versions/analisis-salida/alcance-e0 … e5 e67` (una carpeta por etapa del estudio) |

## 1. Qué hay en el diff sin commitear, hunk por hunk

Se identificó contra los parches `e*.py`. Todo está en `KeyFlow.java` salvo lo que se indica.

| Variante | Hunks en el diff | Va en este plan |
|---|---|---|
| Arreglo del HALT | `interrupts.push(new int[]{mirror[sp & 0xffff] | mirror[(sp + 1) & 0xffff] << 8, spAfter})` en lugar de `{expected, spAfter}` (1 línea; el `sed` está en `base.sh`) | Fase 1 |
| Origen sobrevive a copias (e3, +18) | `keeps()`, `descends()`; `setMem(..., int origin)`; `copyToMemory` con `descends`; `writeTarget` pasa `origin`; `self` de `loadPair` con `keeps` | Fase 2 |
| Pila de tramos por interrupción (e2, +3) | `stretches` deja de ser `final`; campo `suspended`; el bloque de `beforeExecution`; se sacan los 4 `if (interrupts.isEmpty())` de `stretchKeys/Pressed/Hops/decided/in`; el Javadoc de la clase | Fase 3 |
| EX + suma dada vuelta (e6, +35) | `ex()`, rama `instruction instanceof Ex` en `afterExecution`, `originOfTheOther()`, `adds` y `origins[]` en `union()` | Fase 4 |
| Origen por LDIR (e7, +1) | el operador ternario de `setMem` en `union()` | Fase 5 |
| **Omisión (e4, +38)** | `import BitSet`; campo `could` en el record `Stretch`; `couldWrite`; `wouldHaveWritten()`; la versión con lista `met` de `closeStretches()`; `could.set(...)` en `setReg` y en `label`; `computeIfAbsent` en `decide()` | **SE SACA (Fase 0)** |
| Pruebas | `MovedByKeysTest` +4 pruebas y los helpers `kempston`, `key`, `stepsOf`, el import de `Keys` | ver sección 2 |

Control de cuentas: 846 − 38 (omisión) = 808 líneas esperadas al final de las fases 1 a 5, contra 751 de HEAD: +57 (0 + 18 + 3 + 35 + 1), lo que el estudio estimó para las cuatro variantes más el arreglo.

## 2. Qué pasa con las dos pruebas de lo excluido

Las pruebas `aKeyThatPressedJumpsOverTheInstructionThatWouldHaveMarkedItStillMoves` (omisión) y `aKeyThatSetsTheStepAddedLaterMovesThoughItsHalfRowIsReadAgainMeanwhile` (pulsación) **no se commitean**. Se sacan de `MovedByKeysTest` en la Fase 0 y quedan en `variantes/pruebas.java.txt`, donde ya están (el archivo tiene las cuatro). Motivos: (1) son las pruebas propias de variantes que no entran; una `@Disabled` queda en el código como ruido y se pudre; (2) una de las dos usa el helper `kempston` que sin ella queda muerto, así que sacarla también ahorra líneas; (3) cuando se haga "separar la base del paso" vuelven junto con las variantes, ya escritas. En la Fase 0 se anota en `variantes/LEEME.md` una línea que dice que quedan reservadas para eso.

## 3. Decisiones tomadas en el plan (Fernando las puede revertir)

1. **Cada fase es una variante, aplicada en el orden en que el estudio las midió** (HALT, copias, interrupción), para poder comparar contra las carpetas `alcance-e1`, `alcance-e3`, `alcance-e2` línea por línea. LDIR va al final y solo, porque el estudio lo midió junto con el intercambio y dijo que no podía repartir el efecto.
2. **Soporte de interrupciones en `TinyZ80`** (la máquina mínima de pruebas). Dónde va: `TinyZ80`, porque ya es el dueño de "el procesador desnudo con un teclado que contesta lo que dice el test", y `OOZ80.interruption()` ya existe y es público (empuja el PC, despierta del HALT y salta al 0x38). Por qué no va en otro lado: probar el arreglo del HALT sin interrupciones reales es imposible, y probarlo contra grabaciones enteras (KeysOfTheGamesTest) tarda 20 minutos. Es código de prueba (~15 líneas), no de `KeyFlow`. Lo usan las Fases 1 y 3.
3. **No se crea ninguna clase ni archivo nuevo en código de producción.** Todo entra en `KeyFlow`, `MovedByKeys` (y `Trace.KeyWrite` solo si Fernando elige la opción A de la Fase 10).
4. **No se instala nada en `~/.m2`** (ver riesgos, sección 4).

### Decisiones después de F6 (2026-11-30, Fernando)
- Orden de F7–F9 por peso con teclas (inventario de F6): 9a INC/DEC/CP/ADD/SUB → 9b 16 bits con acarreo → DJNZ (9e) → F8 par de 16 bits → F7 SET/RES → 9d/9c (EX (SP),HL, CPI/CPIR). Los nombres de las fases no cambian; cambia el orden en que se hacen.
- SET/RES: solo el bit tocado toma las etiquetas del tramo abierto; los otros siete conservan las suyas.

## 4. Cómo se mide y se prueba (vale para todas las fases)

**Pruebas unitarias** (rápidas, en cada fase):
```
cd ~/detodo/spectrum/versions/oozx-plugins-analisis
mvn -o test -pl libs/zx-method,libs/zx-map-techniques,libs/zx-trace -Dtest='MovedByKeysTest,CodeMapTest' \
  -Dsurefire.failIfNoSpecifiedTests=false '-DargLine=-Xmx3g -Doozx.plugins=off'
```
JDK 21 (no 25). Cada regla nueva: primero la prueba, corrida contra el código anterior y **vista en rojo** (anotar el mensaje del fallo), después el cambio, verde. Cada prueba es un programa de 10 a 20 bytes en el estilo de `MovedByKeysTest` (`follow(program, frames...)` sobre `TinyZ80`, `stepsOf(...)`).

**Medición de los 24 juegos** (8.000 cuadros cada uno; cuadros 40.000 y 30.000 para Uwol y Three Weeks, como ya está en `alcance-banco.py`):
- La corre `etapas.sh`/`alcance-banco.py` con `REHACER=1`; deja `alcance-<juego>.txt` en `analisis-salida/`, que se copia a una carpeta `alcance-<etiqueta>`. Etiquetas nuevas `p1 … p10` (no pisar las `e*` históricas, son la referencia). Agregar las etiquetas a `LABEL` de `resumen-etapas.py`.
- `etapas.sh` hoy aplica un parche por argumento. Para medir el árbol como está, hacerle aceptar `=etiqueta` que se saltea el `python3 $V/$e.py` (2 líneas; es modificar el corredor existente, no escribir otro).
- **Una sola JVM a la vez** (el `flock /tmp/claude-1000/jvm-pesado.lock` ya está en los corredores), `nice -n 19`, todo log por `head -c 200MB`, JDK 21. Una pasada completa: mediana 44 s por juego, de 14 a 208 s: unos 20 a 40 minutos.
- **Comparar los datos, no el resumen.** Después de cada medición: `diff -r alcance-<ref> alcance-<etiqueta>` archivo por archivo (cada línea `SONDA` trae por variable las escrituras alcanzadas, las "± k" y los pasos por tecla). Además la tabla de `resumen-etapas.py` y `hechos.py --crudo`. Un número que se mueve se explica con la línea que cambió, no con el total.
- `KeysOfTheGamesTest` (JSW `jsw-full.rzx`: O baja y P sube `85D3`; Dynamite Dan: 6 baja y 7 sube `C873`) corre al final de las fases 1, 3 y 10 y antes de pasar a Fernando (20 minutos cada una, fuera de la compuerta rápida).
- Las sondas `Sonda*Test` que `alcance.sh` copia a `libs/zx-trace/src/test/...` son archivos sin seguimiento de git: **nunca se agregan al commit** (`git add` siempre por ruta explícita de lo que toca la fase).

**Riesgo de `~/.m2` compartido.** Las sondas corren con `mvn -o test -pl libs/zx-method,libs/zx-map-techniques,libs/zx-trace` desde el worktree: esos tres módulos salen de la raíz del reactor, no de `~/.m2`. El resto (emulador, `zx-opcodes`) sale de `~/.m2`, que comparten todos los checkouts. Entonces: **no correr `mvn install`** en estas fases. Si la Fase 10 cambia `Trace.KeyWrite` (zx-method) y hay que probar `tools/map` (que resuelve zx-trace/zx-method desde `~/.m2`), se hace con `-pl ... -am` en el reactor del worktree, o con `-Dmaven.repo.local` apuntando a una copia, jamás instalando sobre el repositorio común.

**Informe de cada fase** (obligatorio, por la regla de achicar): líneas netas de `KeyFlow.java` y de cada otro archivo de producción (`git diff --numstat`), líneas de pruebas aparte, y qué se reusó (qué código ya existente cubre el caso nuevo). Si una fase suma líneas, decir qué otra se puede achicar al lado.

**Commits**: un commit por fase, con `git add` por ruta. Se dejan preparados; commitear lo decide Fernando.

## 5. Fases

Mapa de dependencias (qué puede ir en paralelo):

```
F0 ──► F1 ──► F2 ──┬─► F3 ──┐
                   ├─► F4 ──┼─► F5(LDIR, necesita F2) ──► F6 inventario ──► F7 SET/RES ─┐
                   │        │                                              ├► F8 par 16 bits ─┼─► F9 resto ──► F11 cierre
                   └────────┘                                                                  │
            F10a diagnóstico de MovedByKeys (solo lectura, desde que F5 está medida) ──► F10b ──┘
```

- **Paralelo en código**: F3 (interrupción) y F4 (EX + suma) tocan partes distintas de `KeyFlow` y se pueden hacer en dos worktrees; F7 y F8 también. F10a es solo lectura y puede correr durante cualquiera de las fases 6 a 9.
- **Serie en medición**: todas las mediciones comparten la JVM pesada, así que se hacen de a una aunque el código vaya en paralelo. Al unir ramas paralelas se vuelve a medir la unión.
- F5 depende de F2 (usa el parámetro `origin` de `setMem`). F3 depende de F1 (usa la lectura de la dirección de retorno desde la pila).

### F0 — Preparar el árbol: sacar la omisión y partir lo que queda

**Objetivo.** Dejar el worktree en un estado desde el cual cada fase se arma limpia, sin perder nada.

**Pasos.**
1. Respaldar: `git diff > ~/detodo/spectrum/investigacion/tools/mapas/sondas-flujo/variantes/pila-completa.diff` (más `KeyFlow.todo.java`, que ya existe). Estado de partida documentado en el estudio sección 8.
2. Volver `KeyFlow.java` y `MovedByKeysTest.java` a HEAD (`git checkout HEAD -- <las dos rutas>`; el respaldo ya está hecho).
3. Cada fase reconstruye su variante: aplicar el `sed` del HALT (de `base.sh`) y los parches `e3`, `e2`, `e6`, `e7` en ese orden, **sin `e4` ni `e5`**. Cada parche es un `rep` con aserción de texto único, así que si el contexto cambió, falla en vez de aplicar mal. Después de cada parche, revisar el hunk y buscar achicarlo antes de aceptarlo (regla de achicar).
4. Verificación final de la Fase 5: el `KeyFlow.java` resultante tiene que ser igual al respaldo menos los hunks de la omisión (tabla de la sección 1). Se comprueba con `diff` contra una copia del respaldo donde se quitaron esos hunks a mano. Si da distinto, hay un error de aplicación.
5. Quitar de `MovedByKeysTest` las dos pruebas excluidas y el helper `kempston` (se guardan en `pruebas.java.txt`). Anotar en `variantes/LEEME.md` que reservan para "separar la base del paso".
6. Medición de base, **la del estado HEAD**: ya existe como `alcance-e0`. No hace falta repetirla.

**Pruebas rojas.** Ninguna (es preparación).
**Aceptación.** `git status` limpio salvo las sondas sin seguimiento; el respaldo existe; las 14 pruebas de HEAD verdes.
**Líneas netas.** 0.
**Riesgo.** Perder el trabajo del árbol: por eso el respaldo va primero.

### F1 — El arreglo del HALT, con interrupciones en `TinyZ80`

**Objetivo.** Que la dirección de retorno de la interrupción se tome de la pila y no de "la próxima instrucción esperada". Con HALT, la CPU despierta y vuelve **después** del HALT (`State.wake()` hace `getPc().increment()` y recién ahí empuja), pero `expected` es la dirección del propio HALT. El seguidor nunca reconocía el retorno, creía que todo el juego corría dentro de la interrupción y suspendía todos los tramos. Estudio sección 2: la tecla llega a la X en 18 de 24 juegos en vez de 9, limpias 11 en vez de 6.

**Archivos.**
- `KeyFlow.beforeExecution`: la línea `interrupts.push(new int[]{expected, spAfter})` pasa a leer los dos bytes de `mirror[sp]`/`mirror[sp+1]` (el espejo de memoria que `KeyFlow` ya lleva). Cero líneas netas.
- `TinyZ80`: soporte de interrupciones. Contrato: un test dice en qué dirección ocurre (`interruptsAt(pc...)`); cuando el siguiente instrucción es un HALT, `run()` **ejecuta** el HALT (hoy lo toma como fin de cuadro sin ejecutarlo, y por eso este caso nunca se pudo probar), llama a `cpu.interruption()` (que despierta, empuja HALT+1 y salta a 0x0038) y sigue hasta volver al primer byte. El test carga su rutina de interrupción en 0x38 con `load`. La API exacta la define quien implemente, con el criterio de agregar lo mínimo y de no cambiar lo que hace `run()` para los 14 tests actuales.

**Pruebas rojas** (en `MovedByKeysTest`, estilo existente):
- `aKeyReadAfterAHaltWaitingForTheInterruptStillReachesTheCell`: bucle `HALT`; leer Kempston; `BIT`; `JR`; `INC (9000)`; con interrupción en el HALT cada cuadro; afirmar que el paso `+1` de `9000` llegó con la tecla. Rojo en HEAD (todo queda "dentro de una interrupción", ningún tramo cuenta); verde con el arreglo.
- `anInterruptTakenOutsideAHaltIsStillLeftWhenItsRetReturns` (interrupción en una instrucción cualquiera, retorno en la dirección de esa instrucción): debe pasar tanto antes como después, para que el arreglo no rompa el caso sin HALT.

**Efecto esperado en juegos.** Debe coincidir **línea por línea** con la carpeta `alcance-e1` del estudio (limpias del todo 11, con dos teclas 14, juegos con alguna 10; llega a la X en 9 juegos más; quedan limpias Monty on the Run, Kokotoni Wilf y Dan Dare). Nota del estudio: en `alcance-e1` Kokotoni Wilf y Three Weeks in Paradise se re-corrieron aparte (`e1b`); la carpeta ya trae esas dos corregidas.
**Aceptación.** `diff -r alcance-e1 alcance-p1` vacío (o cada diferencia explicada y revisada); 14 pruebas de HEAD + 2 nuevas verdes; `KeysOfTheGamesTest` (JSW y DD) sigue dando los hechos de hoy.
**Líneas netas.** `KeyFlow`: 0. `TinyZ80`: aprox. +15 (prueba). `MovedByKeysTest`: aprox. +35.
**Riesgos.** (a) `TinyZ80.run()` ya trata el HALT como fin de cuadro: cuidar que sin `interruptsAt` el comportamiento sea idéntico. (b) Leer la dirección de retorno del espejo supone que el espejo ya tiene lo que la CPU acaba de empujar; la prueba lo verifica. (c) El otro disparador de interrupción, IM2 con vector en I, empuja igual: no cambia nada.

### F2 — El origen sobrevive a las copias (3.1)

**Objetivo.** Que "ella misma ± k" se reconozca aunque el juego trabaje sobre una copia y escriba de vuelta (Crimbo `7604`→`8385`, Sir Fred, Finders Keepers). Cada byte de memoria recuerda de qué otro byte salió; la pregunta es si la variable **está en la cadena** de orígenes (`descends`), no cuál es la raíz; cuando un valor vuelve a la variable de la que salió, esta pasa a ser raíz (no se arman ciclos y la caminata termina).

**Archivos.** `KeyFlow`: `keeps()` y `descends()` nuevos; `setMem` recibe `int origin` en vez de `boolean self`; `copyToMemory` no copia el origen si `descends`; `writeTarget` pasa `origin`; el `self` de `loadPair` pasa por `keeps` por byte. Reusa el `memOrigin` y la regla de PUSH/POP que ya existían (la pila hacía lo mismo que una copia; ahora usan una sola regla). Antes de aceptar el parche `e3`, buscar la forma de bajar de las +18 líneas del estudio (por ejemplo, que `keeps` absorba el cuerpo repetido de `setMem` y `loadPair`).

**Pruebas rojas.** `aCellMovedOnACopyToWorkOnAndWrittenBackIsStillItself` (ya escrita: Crimbo `8385` / `7604`, tecla Q, paso +1). Agregar una segunda que cubra los tres detalles del estudio: (i) una variable inicializada desde una tabla sigue siendo "ella misma" (no cuenta solo la raíz más vieja); (ii) la escritura que cierra el círculo no arma un ciclo (la caminata termina: se afirma con un programa que copia A→B→A→B); (iii) el par de 16 bits (`LD HL,(nn)`/`LD (nn),HL`) con copia.
**Efecto esperado.** Igual a `alcance-e3`: limpias 13, con dos teclas 15, juegos con alguna 11. Cambian: Crimbo `8385` (2.587 de 2.587 como "± k", todavía sin tecla sola: falta la omisión, que está afuera), Sir Fred `8497` limpia (M la baja 37 veces, K la sube 7), Finders Keepers `AA70` (697 pasos con la tecla 7, un solo lado), Abu Simbel `976E` 202 como "± k". Sir Fred `8496` deja de ser limpia con dos teclas (tres pasos en contra: es el caso del par de bytes, que arregla la Fase 8).
**Aceptación.** `diff -r alcance-e3 alcance-p2`: las únicas diferencias admitidas son las que vienen de **no tener** la omisión... pero la omisión se aplicó después de e3 en el estudio (orden e1, e3, e2, e4), así que `alcance-e3` NO la incluye: el diff debe dar vacío. Tests verdes; DD y JSW iguales.
**Líneas netas.** `KeyFlow` +18 como máximo (meta: menos). Pruebas +~30.
**Riesgos.** Marcar de más: la cadena de orígenes puede unir variables que son copias de verdad pero no son "la misma" (la copia para dibujar). Es el punto que revisa la Fase 10.

### F3 — Una pila de tramos por interrupción (3.4)

**Objetivo.** Los tramos que decide la propia interrupción gobiernan solo adentro de ella (Bruce Lee lee el teclado dentro de la ISR y deja un byte; la ROM hace lo mismo con `KEY-SCAN`). Hoy el seguidor suspende **todos** los tramos mientras corre una interrupción, también los que ella misma abre. Al entrar: se guardan los del juego y se empieza una pila vacía; al volver (cuando el PC y el SP son los del retorno guardado en la Fase 1) se reponen.

**Archivos.** `KeyFlow` (variante `e2`): `stretches` deja de ser `final`; `suspended`; el bloque de `beforeExecution`; se sacan los `if (interrupts.isEmpty())` de `stretchKeys`, `stretchPressed`, `stretchHops`, `decided`, `in`; `closeStretches()` se llama siempre. +3 líneas netas según el estudio, y el Javadoc de la clase.

**Pruebas rojas** (usan lo de `TinyZ80` de la Fase 1; por eso esta es la fase donde se cubre el caso que el estudio dice que **no tiene prueba unitaria**):
- `aKeyReadInsideTheInterruptAndLeftInAByteMovesTheCellThatReadsTheByte` (la rutina en 0x38 lee Kempston, decide con `BIT`/`JR` y guarda un byte; el juego, después del HALT, consulta ese byte y toca `9000`). Rojo antes de la fase (la decisión de la ISR no gobierna nada porque los tramos estaban suspendidos), verde después. Es la forma exacta de Bruce Lee.
- `theStretchesTheGameHadOpenAreBackWhenTheInterruptReturns`: interrupción tomada con un tramo del juego abierto (`interruptsAt` en una dirección dentro del tramo); la rutina escribe una variable propia; afirmar que (i) esa variable NO recibió la etiqueta del tramo del juego, y (ii) una escritura posterior del tramo del juego sí la tiene. Cubre que la pila se repone.

**Efecto esperado.** Igual a `alcance-e2`: limpias 14, con dos teclas 16, juegos con alguna 12. Cambia Bruce Lee: `CCAB` limpia (P sube 180 veces, O baja 176, cero en contra), `CCAC` un solo lado (Q baja 61). Ningún otro juego cambia. Terramex no mejora (cambia de banco: infraestructura, fuera de este plan).
**Aceptación.** `diff -r alcance-e2 alcance-p3` vacío; pruebas verdes; DD y JSW iguales.
**Líneas netas.** `KeyFlow` +3 (la meta es que sea 0 o menos al fundir `stretchKeys/Pressed/Hops` con un solo recorrido, lo que de paso los hace más cortos). `TinyZ80` y pruebas: +~30.
**Riesgos.** Una interrupción anidada o una que nunca vuelve (el juego descarta el retorno): la pila `suspended` crece. Poner la prueba de una interrupción cuyo retorno nunca se ve y mirar que no se quede colgada la memoria.

### F4 — Intercambio de registros y suma dada vuelta (3.5)

**Objetivo.** Código compilado (Abu Simbel, King's Valley): `X = 2 + X` se escribe `HL=mem[X]; EX DE,HL; HL=2; HL=HL+DE; mem[X]=HL`. Dos reglas que faltaban: (1) `EX DE,HL` y `EX AF,AF'` intercambian etiquetas **y orígenes** (para `EXX` ya había regla; estas dos caían en la regla general "mezclar todo" y borraban el origen); (2) en una suma, si el destino no tenía origen (era una constante), el resultado toma el del otro sumando (2 + X es X + 2).

**Archivos.** `KeyFlow` (variante `e6`): `ex()`, la rama en `afterExecution`, `originOfTheOther()`, `adds`/`origins[]` en `union()`. Reusa `swap()` (el de `EXX`). Meta de líneas: el estudio da +35; `originOfTheOther` es el grueso (19 líneas): ver si se apoya en `valueSlots(info)`, que ya existe, en vez de volver a recorrer `readSlots`.

**Pruebas rojas.** `aCellAddedToAConstantThroughAnExchangeOfRegistersIsStillItself` (ya escrita). Más tres chicas que aíslan cada regla: (i) solo `EX DE,HL` (sin suma): el origen pasa de HL a DE; (ii) solo la suma `LD HL,2; ADD HL,DE` con `DE` de origen conocido; (iii) `EX AF,AF'` intercambia las etiquetas de A y de los flags.
**Efecto esperado.** No hay carpeta de referencia exacta: el estudio midió esto **encima de la omisión**. Esta fase se mide y su resultado es la **nueva línea de base** (se registra como `alcance-p4`). Se espera: King's Valley `F275` limpia (O baja 114, P sube 92); Abu Simbel `976E` reconoce el paso de caminar (de 202 a ~1.066 de 1.467 como "± k") y deja de contarse limpia (pasos en contra de otros sitios del código, que no se miraron: dejarlo anotado, no arreglarlo acá). El conteo de limpias no se puede derivar del estudio sin la omisión: se mide y se anota.
**Aceptación.** `diff -r alcance-p3 alcance-p4`: solo cambian King's Valley, Abu Simbel y, si aparecen, juegos compilados; cada diferencia se explica.
**Líneas netas.** `KeyFlow` ~+35 (meta menos). Pruebas +~25.
**Riesgos.** `EX (SP),HL` y `EX` con memoria (`stores`/`dataReads` no vacíos) quedan fuera de la rama nueva a propósito (`stores.isEmpty() && dataReads().isEmpty()`): el recorrido de la Fase 6 los decide.

### F5 — El origen pasa por la copia en bloque (3.6)

**Objetivo.** Kokotoni Wilf mueve fichas enteras con `LDIR`; el origen tiene que pasar por `LDI`/`LDIR`/`LDD`/`LDDR` para unir la X que mueve la tecla (`7929`) con la copia que el juego dibuja.
**Archivos.** `KeyFlow` (variante `e7`): el ternario en `setMem` dentro de `union()`. +1 línea. Depende de la Fase 2.
**Pruebas rojas.** Nueva (el estudio no tiene una para LDIR): `aCellCopiedByABlockMoveKeepsItsOriginSoItsStepIsItself`: la X sube con la tecla Q en `9000`, después `LD HL,9000; LD DE,9100; LD BC,1; LDIR` y de vuelta; afirmar el paso. Rojo antes, verde después. Una segunda para `LDIR` con BC > 1 (que dos bytes copiados conserven cada uno su origen).
**Efecto esperado.** Medido solo, por primera vez: se atribuye a Kokotoni Wilf (`7929`/`792A`) y a las variables copiadas en bloque. Si el diff `p4`→`p5` sale vacío, decirlo y dejar la regla igual (es correcta por la prueba), anotando que ningún juego del banco la necesita todavía.
**Aceptación.** diff `p4`→`p5` explicado. DD y JSW iguales.
**Líneas netas.** +1 (código), +~15 (prueba).
**Riesgos.** Que el contador BC y el HL/DE de la instrucción mezclen orígenes de más: la prueba con BC > 1 lo cubre.

### F6 — Recorrido del juego de instrucciones: inventario (sin cambios de producción)

**Objetivo.** Saber, antes de tocar nada, **qué instrucciones caen hoy en la regla general** (`union()`: "mezclar todo", sin regla propia de etiqueta ni de origen) y cuáles tienen regla exacta. Es la lista que el estudio pide en la sección 6 (riesgo 2) y que decide el orden de las fases 7 a 9.

**Cómo (sin código nuevo en el repo).** Una sonda descartable en `~/detodo/spectrum/investigacion/tools/mapas/sondas-flujo/src-trace/` (no se commitea al repo): recorre los códigos de operación (los sin prefijo, `CB`, `ED`, `DD`/`FD`, `DDCB`/`FDCB`), con `Z80OpcodeInfo.of(...)` que `KeyFlow` ya usa, y para cada uno informa por qué rama de `afterExecution` pasa (stack, in, logic, bit, rotation, exx, ex, load, loadPair, union). **Primero contar, después muestrear**: la salida es el conteo por rama y tres ejemplos de `union`; recién si hace falta, la lista completa de los de `union`. Con eso se arma una tabla (instrucción o familia → regla de etiqueta por bit → regla de origen → hoy) que se guarda en `~/detodo/spectrum/investigacion/reports/` como nota del estudio, no en `doc/` del repo.

**Familias que ya se sabe que hay que decidir** (se confirma con el conteo): `SET`/`RES` (hoy regla general), `NEG`, `CPL`, `DAA`, `CCF`/`SCF`, `ADD A,A` y los 8 bits aritméticos con etiqueta de acarreo (`ADC`/`SBC`), `CP`/`SUB` y sus flags, `INC`/`DEC` de 8 bits sobre memoria, `RLD`/`RRD`, `EX (SP),HL`, los de bloque (`CPI`/`CPIR`/`INI`/`OUTI`...) con su `BC`, `LD A,I`/`LD A,R`, `DJNZ` (que ya tiene `BNotZeroCondition`), y los 16 bits (`ADD`/`ADC`/`SBC HL,rr`, `INC`/`DEC rr`).
**Aceptación.** El conteo y la tabla escritos; Fernando elige el orden de las fases 7 a 9 sobre esa tabla.
**Líneas netas.** 0 en el repo.

### F7 — `SET` y `RES` bit por bit (pendiente 3 del estudio)

**Objetivo.** Hoy `SET n,r` / `RES n,r` esparcen la etiqueta por los ocho bits del registro. La regla exacta: el bit `n` pasa a ser **constante** (pierde las etiquetas de los datos que traía) y recibe solo las de los tramos abiertos; los otros siete bits **conservan** las suyas. Con dos teclas apretadas a la vez (Crimbo arma un byte al revés con `SET` por tecla) la regla general las junta; con la regla exacta, cada bit lleva la suya. Para el origen: `SET`/`RES` no es un paso "± k", así que borra el origen del registro (igual que hoy lo borra `XOR A`, que tiene su prueba `aCellClearedWithXorAIsNotAStepOfItsOwn`).

**Archivos.** `KeyFlow`: una rama nueva en `afterExecution` junto a `bit(...)` (que ya conoce el número de bit), que reusa `setReg`/`writeTarget`/`operand` como las usa `rotation`. Variante con memoria (`SET n,(HL)`, `(IX+d)`) por `writeTarget`. Meta: que la regla nueva sea más corta que lo que hace la general para estos casos; si la Fase 9 deja `union()` sin `SET`/`RES`, la comparación de líneas se hace sobre las dos fases juntas.
**Pruebas rojas.**
- `aSetBitTakesOnlyTheLabelOfTheKeyThatDecidedIt`: dos teclas leídas, cada una decide un `SET` distinto sobre B; leer con `BIT` cada bit de B por separado; afirmar que cada bit lleva solo su tecla. Rojo con la regla general (los ocho bits llevan las dos).
- `aResetBitLeavesTheOtherBitsOfTheRegisterAsTheyWere`.
- `aSetBitOfACellThatWasASelfStepStopsBeingASelfStep` (el origen).
- Las tres para `SET n,(HL)`.
**Efecto esperado.** Crimbo no cambia con una sola tecla (el estudio lo dice); aparece con dos a la vez. Medir y mirar el diff por juego: tiene que ser chico y explicable; cualquier juego que cambie sin que `SET`/`RES` aparezca en su cadena es una señal de error.
**Aceptación.** Pruebas verdes; diff `p5`→`p7` revisado línea por línea; limpias no bajan.
**Líneas netas.** Informar. Objetivo: ≤ +10 en `KeyFlow` o neutro con la Fase 9.
**Riesgos.** La etiqueta de los tramos: ¿el bit que no cambia debe recibir la etiqueta del tramo? Con esta regla no (porque no se escribió). Es un cambio de semántica respecto de `setReg`, que etiqueta los ocho bits de lo escrito; ver preguntas.

### F8 — El par escrito de una vez se parte en sus dos bytes (pendiente 6; Sir Fred)

**Objetivo.** Sir Fred guarda X (`8496`, byte bajo) e Y (`8497`, byte alto) con una sola instrucción de 16 bits. Hoy es una variable de 16 bits con pasos `±514`/`±510` (= ±512 ± 2: los dos bytes cambiaron a la vez). Si **no hay acarreo entre los dos bytes** son dos variables de un byte que viajan juntas y la escritura se parte en dos `KeyWrite` de un byte, cada una con su paso y su origen.

**Qué quiere decir "no hay acarreo" de forma exacta** (sin umbral): que ningún dato del byte bajo haya pasado al alto en la operación que produjo el valor. Cada mitad del registro tiene su propio origen (`regOrigin` del byte bajo y del alto) y el par solo se parte si las dos mitades vienen de bytes distintos de memoria, cada una "ella misma ± k" por separado. Si la operación es una suma de 16 bits (`ADD HL,rr`) la regla pide que el byte bajo no se haya desbordado (suma de los bajos ≤ 255; en una resta, que no haya pedido prestado), cosa que se ve con los valores de antes y después. Si hay acarreo, la escritura queda de 16 bits, como hoy.

**Archivos.** `KeyFlow`: el `writes.add(new KeyWrite(... 2 ...))` de `loadPair`/`union` (hoy una sola escritura de ancho 2). Dueño de este concepto: `KeyFlow`, que es quien decide cómo se anotan las escrituras; `MovedByKeys` no debe saber de pares (ya tiene `width()` y `stride` para ancho 2 y no se toca).
**Pruebas rojas.** (i) `aPairStoredAtOnceWithNoCarryBetweenItsBytesIsTwoCells`: `LD HL,(9000); LD DE,0202; ADD HL,DE; LD (9000),HL` bajo una tecla; afirmar un paso `+2` en `9000` y un paso `+2` en `9001`, no uno de `+514`. (ii) `aPairStoredAtOnceWithACarryBetweenItsBytesStaysOneCell`: con el byte bajo en FF, el par sigue siendo una escritura de ancho 2. (iii) un caso con Y que sube y X que no (`+0x0100`).
**Efecto esperado.** Sir Fred `8496` vuelve a ser limpia con dos teclas (hoy: M +136/−3, X +90/−9, Z +4/−87; los `−3`, `−9` y `−4` son los de las escrituras del par). Cualquier otro juego que escriba pares (Abu Simbel con `ADD HL`, juegos compilados) se mira en el diff.
**Aceptación.** Pruebas verdes; `diff -r` contra la fase anterior: Sir Fred cambia y el resto cambia solo con una explicación escrita.
**Líneas netas.** Informar. Es la fase con más riesgo de sumar líneas: si pasa de +15, parar y buscar la abstracción común con `loadPair`.
**Riesgos.** Es la regla con más criterio dentro de las tres: el estudio dice "no lo comprobé; es lo que hay que mirar". Esta fase empieza por mirar con la sonda del grafo si en Sir Fred nunca hay acarreo entre X e Y.

### F9 — El resto del juego de instrucciones, por grupos

Depende de la tabla de la Fase 6. Un commit por grupo; cada grupo con sus programas chicos, su rojo y su medición. La regla general `union()` solo se achica: lo que se mueve a regla propia sale de ella, y el neto de líneas se informa por grupo. Orden propuesto (se ajusta con el conteo de la Fase 6):

- **9a. Aritmética y lógica de 8 bits**: `NEG`, `CPL` (cada bit conserva la etiqueta de su bit, se invierte), `ADD A,A` (corre un bit), `ADC`/`SBC` (el acarreo trae su etiqueta), `CP`/`SUB` (qué bits de los flags y del resultado), `DAA`, `CCF`/`SCF`.
- **9b. 16 bits**: `ADD`/`ADC`/`SBC HL,rr`, `INC`/`DEC rr` (el origen ya pasa por `keepsOrigin`; falta la etiqueta por byte: el acarreo del bajo al alto).
- **9c. Memoria y pila**: `EX (SP),HL`, `INC (HL)`/`DEC (HL)`/`(IX+d)`, `RLD`/`RRD`.
- **9d. Bloque y E/S**: `LDI`/`LDIR`/`CPI`/`CPIR`/`INI`/`OUTI` con el `BC` (cuenta de vueltas: una tecla puede decidir cuántas, como en la ROM).
- **9e. Salto y control**: `DJNZ`, `RET cc`, `JP (HL)`, `RST`, `RETI`/`RETN` (en especial qué hacen con los tramos y con la pila de interrupciones de la Fase 3).

Cada instrucción o familia deja **una tabla de verdad en la propia prueba** (programa de 10-20 bytes + qué bits deben llevar qué etiqueta y qué origen), en el estilo `MovedByKeysTest`.
**Aceptación por grupo.** Pruebas verdes; diff de datos explicado; limpias no bajan sin explicación.
**Líneas netas.** Objetivo explícito: el conjunto 7 a 9 debe dejar `KeyFlow` ≤ 808 líneas (el punto de llegada de la Fase 5). El estudio dice que la regla "mezclar todo" es la parte que se puede recuperar.

### F10 — Revisar "gana la celda más cercana a la tecla" en `MovedByKeys`

**Qué dice hoy.** En `MovedByKeys.run`, para cada tecla se calcula `fewest` = el menor `hops` entre todas las celdas que esa tecla alcanzó con un paso "ella misma ± k", y se descartan las celdas con más `hops` (línea `if (writes.stream()...min() > fewest) return;`). La idea original: lo que está más lejos es una consecuencia (una caída después de caminar fuera de un borde). El problema que el estudio señala (sección 4, "Lo que concluye hoy MovedByKeys"): de las 15 variables que el seguidor deja limpias, `MovedByKeys` da el hecho completo en 6. En Crimbo la más cercana es la copia de trabajo (que ya con la Fase 2 el seguidor sabe que es copia de `8385`); en Monty on the Run la tecla pasa primero por un byte intermedio.

**Atención: el conjunto de variables cambia con lo que se sacó.** La lista de 15 del estudio se midió **con la omisión**. Sin ella, Crimbo `8385` y Antiriad `F904` ya no están limpias. El conjunto objetivo se vuelve a derivar de la línea de base de la Fase 9: las variables que `hechos.py --crudo` marca LIMPIO y que `hechos.py` no da como SI. Esa diferencia es la métrica de la fase.

**10a. Diagnóstico (solo lectura, puede correr en paralelo desde la Fase 5).** No se supone la causa. Una sonda descartable (en `sondas-flujo/`, no en el repo) imprime, para cada variable de ese conjunto, por tecla y por celda alcanzada: `hops`, pasos, `stride`, si hay decisión que dirige (`steering`), y **qué línea de `MovedByKeys` descartó el hecho**: (a) `fewest` (la regla en revisión), (b) el `stride` borra los pasos, (c) el signo del paso no es único, (d) `steering` no cierra. Primero contar (cuántas variables caen en cada causa) y después muestrear tres. Solo las que caen en (a) las resuelve esta fase; el resto se anota como otra regla pendiente, sin mezclar.
**10b. Regla de reemplazo (la elige Fernando, ver preguntas).** Candidatas, todas deterministas y sin umbrales:
- **A. La raíz gana entre una variable y sus copias.** Un `KeyWrite` lleva de qué celda es copia (`copyOf` = `memOrigin` al escribir, -1 si es raíz); en `MovedByKeys`, si la tecla alcanza a una celda y a una copia de ella, la copia se descarta y se queda la raíz; la regla de `fewest` sigue valiendo **entre familias**. Cambia `Trace.KeyWrite` (record público de `zx-method`: ver riesgo de API binaria).
- **B. Los guardados que son copias no cuentan como distancia.** En `KeyFlow.storesAway`, un guardado cuyo destino es copia del origen (o que cierra el círculo) no suma un `hops`. `MovedByKeys` no cambia y `KeyWrite` tampoco; la regla de la distancia queda donde ya vive (`KeyFlow`, único dueño de contar guardados). No resuelve Monty (un byte intermedio no es una copia de la X).
- **C. La distancia se mide a la decisión, no al guardado**: rankear las celdas por cuántas decisiones/guardados hay entre la tecla y la celda *sin contar los pasos por un intermedio que solo recibe la tecla y no es "ella misma ± k"*. Cubre Monty; es la más cercana al texto del estudio ("la tecla pasa primero por un byte intermedio") y la que más hay que confirmar con 10a.
La elección se hace sobre el diagnóstico: la regla que sale es la que explica la causa (a) observada en cada variable.

**Pruebas rojas** (en `MovedByKeysTest`, estilo `follow(...)` + `new MovedByKeys().run(...)`, como las que ya hay): `aCellMovedOnACopyIsReportedAsTheRootNotTheCopy` (Crimbo reducido: copia `9100`, X `9000`, tecla Q; afirmar el hecho `moved_by_key` sobre `9000` y ninguno sobre `9100`), y `aCellBehindAnIntermediateByteOfTheKeyIsStillReported` (Monty reducido: tecla → byte intermedio → decisión → X). Rojas contra el `MovedByKeys` actual con el seguidor de la Fase 9; verdes con la regla elegida. Las 14 pruebas actuales de `MovedByKeysTest` deben seguir como están (la regla de `fewest` debe conservar su caso: `aKeyKeptInMemoryBeforeItIsUsedMovesThroughOneStore`).
**Efecto esperado.** Sube la cantidad de variables con hecho completo SI en `hechos.py`, sin que baje ninguna de las 6 de hoy (DD `C873`, Bruce Lee `CCAB`, King's Valley `F275`, Kokotoni Wilf `7929` y `792A`, Dan Dare `C013`) ni cambie el hecho de JSW (`85D3`, por el estado `85D0`). **Diff por juego y por variable** del conjunto `hechos.py` antes/después; ninguna variable sale de SI a otra categoría.
**Aceptación.** Pruebas verdes; `KeysOfTheGamesTest` (JSW y DD) intacto; el diff de hechos por variable escrito en el informe de la fase.
**Líneas netas.** Informar. `MovedByKeys` hoy tiene 161 líneas; objetivo: que la regla nueva reemplace la de `fewest` y no se sume a ella.
**Riesgos.**
- API binaria: `Trace.KeyWrite` (opción A) es un record público de `zx-method`, que los plugins publicados llevan (memoria "Plugin binary API"): agregar un campo al constructor canónico hace que un plugin ya publicado que lo construya falle con `NoSuchMethodError`. Hay que comprobar con `javap` contra `~/.oozx/plugin-cache` si algún plugin publicado construye `KeyWrite` (hoy solo `KeyFlow` lo hace) y, si sí, dejar el constructor anterior como sobrecarga en vez de quitarlo. Las opciones B y C no tocan la API.
- Marcar de más (riesgo 1 del estudio): cada regla que hace llegar más lejos a la tecla puede traer contadores y animaciones; el criterio estricto y el diff por variable lo vigilan.

### F11 — Cierre

1. Corrida completa de los 24 juegos con el estado final; `resumen-etapas.py p1 p2 p3 p4 p5 p7 p8 p9 p10` arma una tabla comparable con la sección 7 del estudio **sin la fila de la omisión**; agregar a ese estudio (o a una nota nueva en `investigacion/reports/`) la tabla real. No integrar como "notas al final" sino reescribiendo la parte de la sección 7 que cambia.
2. `KeysOfTheGamesTest` completo, `MovedByKeysTest` y `CodeMapTest` verdes.
3. Informe de líneas netas totales (producción y pruebas), fase por fase, y lista de qué se reusó.
4. Actualizar `variantes/LEEME.md` y la memoria del proyecto (`dataflow-study-keys-to-x`): qué quedó firme, qué quedó afuera (omisión, pulsación, separar la base del paso) y dónde están sus parches y pruebas.

## 6. Tabla de referencias para comparar cada fase

| Fase | Contra qué se compara (carpeta de `analisis-salida`) | Resultado esperado |
|---|---|---|
| 1 HALT | `alcance-e1` | igual; limpias 11 / dos teclas 14 / juegos 10 |
| 2 copias | `alcance-e3` | igual; 13 / 15 / 11 |
| 3 interrupción | `alcance-e2` | igual; 14 / 16 / 12 (Bruce Lee `CCAB` limpia) |
| 4 intercambio y suma | `alcance-p3`; **nueva base** | King's Valley `F275` limpia; Abu Simbel `976E` reconoce el paso de caminar; conteos nuevos, a medir |
| 5 LDIR | `alcance-p4` | diferencia a explicar (probable Kokotoni Wilf); si vacío, anotar que ningún juego la necesita |
| 7 a 9 | fase anterior | diferencias explicadas por la cadena de cada juego; limpias no bajan sin causa |
| 10 | `hechos.py` antes/después | más variables SI; ninguna de las 6 actuales pierde |

El estudio no tiene ninguna fila que sea la "pila sin omisión", así que para las fases 4 en adelante **no hay números previos** y la comparación es contra la fase inmediata anterior.

## 7. Qué NO entra

- La omisión (3.2, +38) y "la pulsación que sigue no vence" (3.3, +6): afuera hasta hacer "separar la base del paso". Sus parches (`e4.py`, `e5.py`) y pruebas quedan guardados.
- Separar la base del paso, salidas no locales, contexto de llamada del vencimiento, el otro sentido de la variable al dibujo, la sala, el corte diferencial (pendientes 1, 2, 4, 5, 7, 8, 9 del estudio).
- Paginado de 128K en la repetición (Terramex, Three Weeks in Paradise): infraestructura aparte.
- El estado que dura (Saboteur) y la Y de los saltos.

## 8. Preguntas para Fernando

1. **Regla de reemplazo de "gana la más cercana" (Fase 10).** Las tres candidatas (A raíz sobre copias con campo nuevo en `KeyWrite`, B guardados-copia que no suman distancia, C distancia que no cuenta el intermedio) se eligen después del diagnóstico 10a, que dice cuántas variables caen en cada causa. ¿Querés ver el diagnóstico antes de elegir, o me dejás elegir la que explique la mayoría? Si la elección es A, ¿aceptás tocar `Trace.KeyWrite` (API binaria publicada) con una sobrecarga de constructor?
2. **Semántica de las etiquetas de tramo en `SET`/`RES` (Fase 7).** Con la regla exacta, los bits que no cambian no reciben la etiqueta del tramo abierto (porque no se escribieron). Hoy `setReg` etiqueta los ocho bits de todo lo que escribe. ¿Está bien que `SET`/`RES` sean la excepción, o preferís que valga para todas las escrituras de un registro que cambian solo algunos bits? Esto último es más grande y se dejaría para la Fase 9.
3. **Dónde queda la tabla del recorrido (Fase 6)**: propongo una nota en `investigacion/reports/`, no en `doc/` del repo. ¿OK?
4. **Partir el par (Fase 8) en `KeyFlow`** (dos `KeyWrite` de un byte) y no en `MovedByKeys`: es el dueño de cómo se anotan las escrituras. Si preferís que el seguidor entregue una sola de 16 bits y `MovedByKeys` la parta, es más código en la técnica; lo desaconsejo.
5. **LDIR (Fase 5) como commit aparte**, aunque sea una línea, para poder atribuirle el efecto. Si preferís foldearlo en la Fase 2 (copias), se pierde esa medición.
6. **Commits**: dejo cada fase lista (con su informe de líneas); ¿commiteo yo al terminar cada una, o esperás a revisarlas todas?
7. **Un caso que el plan no resuelve y conviene que lo sepas**: sin la omisión, Crimbo (`8385`) no queda limpia ni con todas las fases (sigue sin una tecla sola), así que no sirve de prueba de juego real de la Fase 10 con la copia; la prueba de esa fase es la reducida de `TinyZ80`. Los juegos reales que la ejercitan son los que salgan del diagnóstico 10a.
