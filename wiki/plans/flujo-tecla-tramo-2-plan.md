# Plan: tramo 2 del seguidor de la tecla a la X (encontrar X/Y en más juegos y empezar la sala)

Fecha: 2026-11-30; revisado 2026-12-03 (cambio de estrategia: F4–F6 reemplazadas). Rama `mapas-analisis` del worktree `~/detodo/spectrum/versions/oozx-plugins-analisis`, HEAD `debf83c` (F2).
Sigue a `wiki/plans/flujo-tecla-a-x-plan.md` (cerrado). Fuentes: `~/detodo/spectrum/investigacion/reports/Flujo de la tecla a la X - resultado de la implementación.md`, `Estudio - seguir el flujo de la tecla a la X (casos, variantes y qué implica).md` (secciones 3.2, 3.3, 3.7, 3.10, 3.13, 7 y 8), `Diagnóstico F10a - qué regla de MovedByKeys descarta cada hecho.md` e `Inventario de reglas de KeyFlow por instrucción.md`.

## 0. De qué se trata, con las palabras definidas

Pregunta de Fernando: «¿quedó funcionando el mecanismo para encontrar X/Y y la sala?». Respuesta de hoy, con el criterio estricto: la X llega con un hecho completo (una tecla sube, otra baja) en 9 variables de 7 juegos (más JSW y Wally, que son hechos de `MovedByKeys` pero no «limpias»). La Y como salto, la sala y muchos juegos todavía no. Este tramo apunta a eso.

Palabras (las del plan anterior valen igual: etiqueta, tramo, origen, `KeyWrite`, limpia) y estas:

- **Base y paso**: en `X = X + paso`, la **base** es lo que la X ya traía (dónde estaba) y el **paso** es lo que se le suma (por qué se mueve ahora). Hoy el seguidor mezcla las etiquetas de los dos, y por eso una X que se «presta» (Jack the Nipper `8800`: +15 y −15 sin decisión abierta) hereda la tecla de la escritura anterior.
- **Hecho completo (SI)**: `hechos.py` lo da cuando `MovedByKeys` entrega dos teclas, cada una con pasos de un solo signo y signos opuestos. **Limpia estricta**: lo que mide `resumen-etapas.py` sobre la salida de la sonda (una tecla sola, un lado cada una, cero pasos en contra). **No usar** el conteo `dos teclas` de `tabla.md`: es más laxo y el plan anterior los confundió.
- **Grupo de control**: las escrituras alcanzadas por una lectura de teclado en las que la tecla se leyó pero **no estaba apretada** (`pressed == 0` con `keys != 0`). Hoy `KeyFlow` ya las emite y `MovedByKeys` las ignora. Son el testigo natural de «esto también pasa sin la tecla» (un contador, la gravedad).
- **Variable de sala**: ver F7. Definición operativa propuesta, a confirmar con datos.

Dónde está lo que existe (verificado):

| Cosa | Dónde |
|---|---|
| Seguidor | `libs/zx-trace/src/main/java/com/fpetrola/z80/analysis/KeyFlow.java` (911 líneas) |
| Consumidor | `libs/zx-map-techniques/.../techniques/MovedByKeys.java` (161 líneas): `byKey`, `fewest`, `stride`, `Steering` |
| `KeyWrite` | `libs/zx-method/.../method/Trace.java` (record: frame, pc, address, width, before, after, self, keys, pressed, hops, by) |
| Pruebas | `MovedByKeysTest` (64), `CodeMapTest` (4), `TinyZ80`, `KeysOfTheGamesTest` (JSW y DD, 20 min cada una) |
| Variantes guardadas | `~/detodo/spectrum/investigacion/tools/mapas/sondas-flujo/variantes/`: `e4.py` (omisión, +38), `e5.py` (pulsación, +6), `pruebas.java.txt` (sus 2 pruebas), `f10b-sin-fewest.diff`, `f10b-opcion-c.diff`, `p9a-acumulador-completo.diff` |
| Sala ya existente | técnica `RoomCell` (`zx-map-techniques`, por la pantalla: celdas que solo cambian al dejar una sala), `WaysOut`; verdad en `tools/map/src/test/resources/verdad.json` (campo `sala`: JSW `8420`, Dynamite Dan `CFCA`); el seguidor da gratis «lo que se escribe bajo decisiones que miran la X» (línea `SONDA bajo decisiones que miran...` de `SondaAlcanceDeTeclasTest`) |
| Medición de referencia | `~/detodo/spectrum/versions/analisis-salida/alcance-p9c/` (estricto: limpias 11, dos teclas 13, juegos 9) |

### Lo que dicen los datos (antes de ordenar)

1. **El ruido de sacar `fewest` no es de variables de sistema.** En `hechos-f10b/despues.tsv` (4.248 hechos) solo 201 caen en 5B00–5CFF (22 de ellos, Monty). Jack the Nipper II pasa de 25 a 841 hechos: 816 son nuevos y 787 son pasos `[-1]` con 3 guardados de distancia, repartidos en 393 celdas de FB00–FDFF (un búfer o tabla que baja de a 1). Un filtro por rango de direcciones no lo toca. Lo que lo describe es «no depende de qué tecla: la misma baja pasa con cualquiera». Eso es el grupo de control, no una lista de direcciones.
2. **Monty FF02/FF03** las descartaba `fewest` frente a `5C01`–`5C06`, que escribe la ROM (pc `02CB` y `0314`, el escaneo de teclado). Un filtro por «quien escribe es código de ROM (pc < 0x4000)» las saca sin tocar `fewest` por rango.
3. **Muchas X quedan «mixtas»** (JSW `85D3`, JSW II `5080`/`5081`, Jack the Nipper `8800`, Horace `FC19`, Abu Simbel `976E`, Sir Fred `8496`, Wally): son las que separar la base del paso apunta a arreglar (el préstamo de Jack the Nipper es el caso del estudio). Es la mayor reserva de «SI» nuevos y la fase más grande.
4. **Las Y** (p9c): 5 llegan sin «± k» (Dan Dare `C014`, Switchblade `5D00`/`5D01`, Abu Simbel `97B8`, Wally `B09D`), 4 son «un solo lado» con un solo paso inicial (Rex `A0B7` tecla 9 −38, Bruce Lee `CCAC` Q −61, Zorro `CD06`, Dynamite Dan `C872`) y 3 son mixtas con una misma tecla para los dos lados (Sir Fred `8497` M +116/−36, K +7/−42; JSW II `5081`; Wally `BC70`). O sea que «Y como salto» son dos cosas distintas: la Y que se calcula de una tabla o contador (no es «ella misma ± k») y la Y que sube con la tecla y baja sola.
5. **La sala por decisiones que miran la X** hoy da: JSW 3 candidatas (`8420` entre ellas); Dynamite Dan 1.173 (`CFCA` entre ellas, falta la condición); Monty, Abu Simbel, Sir Fred y Rex 0; Bruce Lee 3.100; Wally 4.403. Los 0 pueden venir de que `Decided.cell` es el origen **exacto** y la decisión compara una copia de la X: a mirar antes de concluir nada.


## Cambio de estrategia (2026-12-03, decisión de Fernando)

F0–F3 quedan como están (F2 commit `debf83c`; F3 «la omisión» aprobada y terminándose, estricto 12/14/10, con la deuda de Wally `BC6C`/`BC70`). **Se reemplazan F4 (la pulsación que sigue no vence), F5 (filtro de ruido + sacar `fewest`) y F6 (la Y como salto)** por un enfoque de dos lados sobre el flujo de datos. F7 (la sala) y F8 (cierre) se mantienen, F7 adaptada.

La idea, en una frase: **la tecla no tiene que probar sola que una celda es la X o la Y; la pantalla lo prueba del otro lado.**

- **Hacia adelante (lo que ya existe, `KeyFlow`)**: tecla → celdas que la tecla mueve. Su trabajo pasa a ser **no perder la X ni la Y** (recall). Ya no se le pide precisión: puede traer ruido.
- **Hacia atrás desde la pantalla (nuevo)**: desde cada escritura a memoria de pantalla (bitmap `4000–57FF`; atributos `5800–5AFF` como región secundaria) se sigue **qué determinó la DIRECCIÓN de la escritura**, no el valor. Cuenta lo que llegó por registros, por copias a memoria, por tablas (la tabla de direcciones de filas indexada por Y) y por búferes dobles copiados con `LDIR`.
- **Cruce**: las celdas que están en los dos conjuntos (las mueve una tecla y alimentan la dirección de la pantalla) son los candidatos a posición del jugador.
- **Eje**, por los bits de la dirección Spectrum a los que llegan (la dirección es `010TT SSS RRR CCCCC`): bits 0–4 (columna) y el desplazamiento de píxel = **horizontal → X**; bits 5–12 (fila dentro del tercio, línea de escaneo y tercio) = **vertical → Y**. (La indicación original decía 5–10; los bits 11–12 son el tercio y también son verticales: se toman 5–12, a confirmar en F4a con un ejemplo.) En atributos: bits 0–4 columna, bits 5–9 fila.
- **Raíz**: la X/Y verdadera es la raíz de la cadena, la celda que sobrevive de un cuadro al siguiente (se lee antes de escribirse dentro del cuadro). Es lo que hoy ya marca `KeyWrite.self` (la celda se escribe a partir de sí misma): una copia de la X (`oldX`) no es `self`.
- **La Y como salto sale sola**: a la tecla solo se le pide que toque la Y de forma débil (por control o implícita: «un solo lado», «un solo paso inicial», «mixta»); que sea vertical lo prueba la pantalla por flujo de datos puro. Los enemigos caen solos porque sus direcciones de pantalla no dependen de ninguna tecla.

### Palabras nuevas

- **Etiqueta de dirección**: la misma marca que hoy lleva cada bit de registro y cada byte de memoria para las teclas (`label`, `setReg`, propagación por bit y por origen), pero cuya fuente no es un `IN` sino la **lectura de una celda candidata**. No es un seguidor paralelo: es el de siempre con otra fuente (ver F4b).
- **Candidata**: celda con alguna escritura `self` que `KeyFlow` etiquetó con alguna tecla, sin pedir signo, ni una sola tecla, ni que la tecla estuviera apretada. Es el «recall».
- **Alcance de pantalla** (`ScreenReach`): para una escritura a pantalla, qué candidatas llegan a cada clase de bit de la dirección (horizontal, vertical) y cuáles solo al valor escrito.
- **Alcance por valor**: la candidata llega al byte que se escribe pero no a la dirección (cuadro de animación, tabla de desplazamientos, scroll). No es posición salvo configuración (F6).

### Qué pasa con las fases viejas y con lo que dejan

| Vieja | Destino | Por qué |
|---|---|---|
| F4 pulsación (`e5.py`) | **Reemplazada.** Queda guardada en `variantes/` como contingencia de recall, no agendada | Su razón (no perder la X de Rex) es de recall; si en F5 una maestra con alcance de pantalla no aparece como candidata por una etiqueta vencida, se rescribe sobre el árbol de ese momento |
| F5 filtro + sacar `fewest` | **Absorbida.** `fewest` se saca en la nueva F5; el filtro por grupo de control y por ROM **no se escribe**: el cruce con la pantalla descarta lo que no llega a la dirección (variables de sistema `5C01…` de la ROM, contadores, búferes que no se dibujan) | El ruido de F1 deja de ser un problema de `MovedByKeys`; el grupo de control queda solo como instrumento de medición |
| F6 la Y como salto | **Absorbida** por el eje vertical del cruce (F5) y los casos de borde (F6 nueva) | La verticalidad la da la pantalla, no el patrón «sube con la tecla, baja sola» |
| Pregunta 6 (nombre del hecho de salto) | **Cae**; reaparece como el nombre de los hechos de posición (pregunta 4 de abajo) | |

`MovedByKeys.moved_by_key` y `affected_by_key` **siguen** (dicen qué tecla mueve la celda y para qué lado, que es lo que miden las 12 variables «SI»); los hechos de posición son una capa nueva al lado.

## 1. Orden vigente y por qué

F0 (herramientas), F1 (diagnóstico), F2 (base/paso) y F3 (omisión) ya están hechas o terminándose y no cambian. Lo que sigue:

1. **F4 — el lado de la pantalla en `KeyFlow`**, en tres pasos: F4a censo (solo lectura, decide el diseño con datos), F4b etiquetas de dirección con el caso directo, F4c tablas, copias y búfer doble. Primero se mide cuántas candidatas hay por juego, porque el espacio de etiquetas libre (bits 45–63, 19 lugares) es el riesgo técnico mayor.
2. **F5 — el cruce, el eje y la raíz** en `MovedByKeys`, y sacar `fewest`. Acá aparecen los números que importan (X/Y encontradas, eje, ruido que se va).
3. **F6 — los casos de borde y la Y**: scroll, solo atributos, posición empaquetada, filas por tabla en IX; y la medición de las Y que hoy no llegan (Y de salto, de tabla o de contador).
4. **F7 — la sala**, de solo lectura, ahora con la X hallada por F5 y con «decisiones que miran la X» vistas por etiquetas y no por origen exacto.
5. **F8 — cierre.**

Cambios de criterio respecto del plan viejo: el filtro de ruido ya no es una fase; el ruido se mide por cuánto saca el cruce (se reusa el clasificador de F1 con una columna más). La Wally de F3 se recupera acá, ver F5.

## 2. Decisiones tomadas en el plan (Fernando las puede revertir)

1. Una fase = una variante, medida contra la anterior. Etiquetas de medición nuevas `q1 … q8` (no pisar `p*` ni `e*`), agregadas a `LABEL` en `resumen-etapas.py`.
2. Ninguna clase nueva en producción salvo que una fase lo diga en una línea y Fernando lo acepte. Dueños: `KeyFlow` (cómo se etiqueta y qué se emite), `MovedByKeys` (qué se cree de lo emitido), sondas y herramientas fuera del repo.
3. No se toca `~/.m2` (nada de `mvn install`). `Trace.KeyWrite` no cambia salvo que la F4 lo pida y Fernando lo apruebe (API binaria publicada).
4. Pruebas rojas primero, vistas en rojo, mensaje anotado. Las de `MovedByKeys` pueden armarse con `KeyWrite` a mano (rápidas); las de `KeyFlow` con `TinyZ80`.
5. Sin comentarios nuevos en el código; sin umbrales numéricos. «Se repite» significa «al menos dos veces con la misma tecla», que es la definición de repetir y no un parámetro.

## 3. Cómo se mide (vale para todas las fases)

**Pruebas rápidas** (cada fase):
```
cd ~/detodo/spectrum/versions/oozx-plugins-analisis
mvn -o test -pl libs/zx-method,libs/zx-map-techniques,libs/zx-trace -Dtest='MovedByKeysTest,CodeMapTest' \
  -Dsurefire.failIfNoSpecifiedTests=false '-DargLine=-Xmx3g -Doozx.plugins=off'
```
JDK 21. Hoy: 68 verdes. `KeysOfTheGamesTest` al final de F2, F3, F4c, F5, F6 y del cierre.

**24 juegos**: `-Dmax.frames=8000` (Uwol 40000, Three Weeks 30000, como ya está en `alcance-banco.py`). Se corre `etapas.sh =qN` (mide el árbol tal como está, sin parche) con `qN` agregado a `LABEL` de `resumen-etapas.py`; deja `analisis-salida/alcance-qN/`. Una sola JVM a la vez (`flock /tmp/claude-1000/jvm-pesado.lock`), `nice -n 19`, logs por `head -c 200MB`, nunca `pgrep -f` sin corchete. Pasada completa: 20 a 40 minutos. Corridas cortas solo con 2 GB libres (memoria compartida entre sesiones).

**Criterio estricto, solamente**: `python3 sondas-flujo/resumen-etapas.py p9c q1 …` (limpias, dos teclas, juegos, y la lista de las que se perdieron) y `hechos.py --crudo p9c qN`. Cada informe de fase pone esa tabla y dice que **no** usa el conteo de `tabla.md`.

**Hechos por variable**: `hechos.sh` (sonda `SondaHechosTest`) vuelca todos los hechos de `MovedByKeys`. F0 agrega el corredor por banco. Se compara por juego: conteo de hechos antes/después, y **primero contar, después tres ejemplos** de lo que cambió.

**Regla de salida de SI**: ninguna variable sale de SI (ni de limpia) sin una razón escrita en el informe de la fase (qué línea de la salida cambió y por qué).

**Líneas netas**: `git diff --numstat` de cada archivo de producción, pruebas aparte, qué se reusó. Si una fase suma, decir qué achicar al lado. Referencia: `KeyFlow` 911, `MovedByKeys` 161.

**Commits**: un commit por fase con `git add` por ruta; las sondas `Sonda*Test` que copian los corredores son archivos sin seguimiento y nunca se agregan.


## 4. Mapa de dependencias

```
F0 ✅ ─► F1 ✅ ─► F2 ✅ ─► F3 🔄 ─► F4b ─► F4c ─► F5 ─► F6 ─► F8 cierre
                           │        ▲                │     ▲
                           └► F4a ──┘                └► F7 ┘   (F7 corre en paralelo con F6, solo lectura)
```

- **Paralelizable**:
  - F4a (censo, solo lectura sobre salidas ya medidas y una sonda fuera del repo) puede arrancar mientras F3 se termina: no toca producción. Comparte el candado de JVM, así que no corre a la vez que una medición.
  - Las herramientas de F5 (`hechos.py` con la comparación contra la verdad de ejes, columna «alcanza pantalla» en el clasificador de ruido) se escriben durante F4b/F4c.
  - En F5, la lógica de `MovedByKeys` se arma y se prueba con `KeyWrite` y `ScreenReach` hechos a mano mientras F4c todavía se está midiendo: depende solo de la forma del record (que fija F4b).
  - F7 corre en paralelo con F6 (usa la salida de F5 y una sonda descartable).
- **En serie**: F4b → F4c → (medir) → F5 (medir) → F6: todo lo que toca `KeyFlow` comparte `setReg`/`label`/`setMem`, y las mediciones de los 24 juegos usan una sola JVM pesada a la vez.


## 5. Fases

### F0 — Herramientas: que la medición no mienta

**Objetivo.** Dejar el instrumental de medición exacto antes de tocar el seguidor.

**Archivos** (todos en `~/detodo/spectrum/investigacion/tools/mapas/sondas-flujo/`, fuera del repo; dueño de cada concepto):
- `alcance.sh` (dueño de «qué queda en `alcance-<juego>.txt`»): quitar el `cut -c1-260` de la línea que filtra `SONDA` (o subirlo a 4000). Hoy trunca la lista de hechos de las celdas pedidas y por eso `hechos.py` da a Wally `BC6C` «un lado: 5» cuando `MovedByKeys` da SI.
- `etapas.sh`: la última línea cuenta `grep -c 'dos teclas'` de `tabla.md` (criterio laxo). Reemplazarla por la salida estricta de `resumen-etapas.py` para la etiqueta; así no se vuelve a confundir.
- `resumen-etapas.py`: agregar `q1…q8` a `LABEL`.
- `hechos-banco.py` (nuevo, solo corredor: itera los 24 juegos con la lista `cells` de `alcance-banco.py` y llama a `hechos.sh`; deja `analisis-salida/hechos-qN/<juego>.tsv`). Se dice la ubicación aquí, antes de crearlo: es un corredor hermano de `alcance-banco.py`, no una segunda implementación de nada.
- `hechos.py`: opción `--cambios A B` que imprime solo las variables cuyo veredicto cambió, para cumplir la regla de salida de SI.

**Pruebas rojas.** Ninguna de producción. Verificación: rehacer `alcance-p9c` de **un** juego (Wally) con el `alcance.sh` nuevo y comprobar que `hechos.py` ya da SI en `BC6C` (7 sube, 6 baja) donde hoy dice «un lado».

**Efecto esperado.** Ninguno en producción. Cambian las lecturas de `hechos.py` en las celdas truncadas (Wally); se anota como corrección del instrumento, no del seguidor.

**Aceptación (medida).** Wally `BC6C` SI en `hechos.py`; `etapas.sh =p9c` imprime los números estrictos 11 / 13 / 9 (la medición de base sigue siendo `alcance-p9c`, no se repite los 24 juegos salvo que la truncación haya cambiado otra variable: se rehace el banco una vez como `q0` y se compara contra `p9c` con `hechos.py --cambios`).

**Líneas netas.** 0 en el repo.

**Riesgos.** Que sin el corte las salidas de Wally o JtN II crezcan mucho: se mira el tamaño del primer archivo antes de seguir.

### F1 — Diagnóstico del ruido de `MovedByKeys` (solo lectura)

**Objetivo.** Saber, con la salida medida, **por qué causa** entra cada hecho ruidoso, para elegir el filtro con datos y no por intuición. Reusa `SondaDiagnosticoF10Test` y `diagnostico-f10a.sh`, que ya replican la lógica de `MovedByKeys`.

**Qué se cuenta** (con `fewest` sacado, como `f10b-sin-fewest.diff`; sobre los 24 juegos con `hechos-banco.py`): cada hecho `moved_by_key`/`affected_by_key` se clasifica en una causa, sin umbrales:
- (a) lo escribe código de ROM (pc < 0x4000);
- (b) la misma baja/suba ocurre también en el grupo de control (con la tecla leída y no apretada);
- (c) una sola escritura por (tecla, celda) (muestra única; Switchblade `5E1D`, Wally `BC70` teclas 1 y 2);
- (d) la celda recibe el mismo signo con **todas** las teclas apretadas (contador puro);
- (e) otra.
Primero el conteo por causa, por juego; después tres ejemplos por causa.

**Pruebas rojas.** Ninguna (solo lectura). Entregable: nota `~/detodo/spectrum/investigacion/reports/Diagnóstico F1 tramo 2 - de qué causa es el ruido de MovedByKeys.md` con el conteo y la recomendación de reglas.

**Efecto esperado.** Una tabla causa × juego. Hipótesis a confirmar o refutar: Jack the Nipper II cae casi todo en (b) o (d); Monty en (a); Switchblade y Wally en (c).

**Aceptación (medida).** La suma de causas es el total de hechos nuevos (4.248 − 1.837 = 2.411 en `hechos-f10b`); (e) debe ser explicado ejemplo por ejemplo. Si (e) es más del 20 % del ruido el filtro no se escribe todavía y se vuelve a Fernando.

**Líneas netas.** 0.

**Riesgos.** Que el control de (b) no esté en las `KeyWrite` (si `KeyFlow` solo emite escrituras con alguna tecla apretada): se comprueba en la primera corrida; si falta, F5 necesita un cambio en `KeyFlow` y se anota.

### F2 — Separar la base del paso

**Objetivo.** En `X = X + paso`, que la etiqueta del resultado salga del **paso y de las decisiones abiertas**, no de lo que la X traía de antes. Saca el préstamo pasajero (Jack the Nipper), deja de arrastrar teclas viejas y es lo que habilita 3.2 y 3.3.

**Forma mínima a probar primero** (decisión de diseño, la fase la confirma con la prueba): no llevar dos juegos de etiquetas por byte (lo que propuso el estudio, toca todas las reglas) sino, en la aritmética con origen propio (la salida tiene el mismo origen que un operando de lectura), **no unir las etiquetas del operando-base**: el resultado toma las del otro operando y las del tramo. Se apoya en `regOrigin`/`memOrigin` y `keeps`, que ya existen, y en `arithmetic()` y `union()`. Si no alcanza, se pasa a dos juegos de etiquetas y se informa a Fernando antes (cambio de idea: es su llamado).

**Archivos.** `KeyFlow` (`arithmetic`, `union`, `setReg`/`setMem` si hace falta pasar «qué operando es la base»). `MovedByKeys` no cambia.

**Pruebas rojas** (en `MovedByKeysTest`):
- `aCellLoanedAndPaidBackWithNoDecisionOpenIsNotTheKeysDoing` (Jack the Nipper reducido: paso bajo la decisión, luego +15 y −15 sin decisión): el paso lleva la tecla, el préstamo no. Rojo hoy.
- `aStepOfACellKeepsItsKeyWhenTheBaseCarriedAnotherOne` (tecla A mueve la X; después la tecla B la mueve; el paso de B no lleva A). Rojo hoy.
- `aCellAddedToAConstantStillCarriesTheDecisionOfItsStretch` (que no se pierda el tramo: el caso de las 13 variables actuales).
- Las 64 pruebas actuales siguen verdes sin tocarlas; si una cambia, se explica y se pide aval.

**Efecto esperado.** A medir; sin carpeta de referencia. Apunta a las «mixtas» de la p9c (JtN `8800`, JSW II `5080`/`5081`, Abu Simbel `976E`, Sir Fred `8496`) y a que no baje ninguna de las 11 limpias. Sin vencimiento de la pulsación (F4) el efecto sobre Rex no se espera todavía.

**Aceptación (medida).** `qN` con criterio estricto contra `p9c`: limpias ≥ 11 y juegos ≥ 9, o cada variable que sale con razón escrita; `hechos.py --cambios p9c q2`; JSW (`85D3`) y DD (`C873`) intactos en `KeysOfTheGamesTest`. Informe: cuántas mixtas pasan a limpia, a un lado, o no cambian.

**Líneas netas.** Meta ≤ 0 en `KeyFlow` (la regla nueva reemplaza parte del mezclado); si suma, decir qué achicar. Pruebas +~40.

**Riesgos.** (a) El más grande del tramo: toca todas las reglas con origen; por eso se hace en dos pasos (primero solo aritmética de 8 y 16 bits y `INC`/`DEC`; después copias, `LDIR`, `EX`) y entre medio se mide. (b) Cortar etiquetas legítimas (la tecla que decide el signo del paso por datos, como Rex): lo vigilan las 13 variables. (c) Parada: si el primer paso no mejora ninguna mixta, se informa y se espera la decisión de Fernando; no se cambia de idea sola.

### F3 — La omisión (3.2, +38)

**Estado (2026-12-03).** Aprobada, ajustes menores en curso; medida estricta 12/14/10; deuda de Wally `BC6C`/`BC70` aceptada por Fernando.

**Objetivo.** Que lo que el otro camino de una decisión se vio escribir reciba las teclas de la decisión donde los caminos se juntan (Crimbo `8385`: DERECHA apretada salta por encima del `SET` que la delataría).

**Archivos.** `KeyFlow`: reescritura de la variante `e4.py` sobre el código actual (campo `could` en `Stretch`, `couldWrite`, `wouldHaveWritten`, la versión de `closeStretches` con la lista `met`, `could.set` en `setReg` y `label`). Los anclajes de `e4.py` parecen seguir presentes pero el efecto cambia con F2; el parche no se aplica a ciegas: se re-escribe, se mira el hunk y se achica.
**Reintento condicionado**: `p9a-acumulador-completo.diff` (CPL/SCF/CCF exactos) solo si la nueva `closeStretches` cierra el hueco de Antiriad `F8D2` (la decisión de salida del bucle de lectura de teclas cierra en su propio `join`). Se prueba una sola vez; si Antiriad cae, se vuelve a dejar afuera y se anota.

**Pruebas rojas.** De `variantes/pruebas.java.txt`: `aKeyThatPressedJumpsOverTheInstructionThatWouldHaveMarkedItStillMoves` (y el helper `kempston`). Rojo en HEAD, verde con la variante. Una más: el otro camino no visto nunca no inventa escrituras.

**Efecto esperado.** Crimbo `8385` limpia (DERECHA +1.051, IZQUIERDA −634 en el estudio con la pila vieja; a confirmar). Más escrituras alcanzadas (el estudio: 9,4 → 17,7 millones con las dos variantes): es lo que el cruce con la pantalla (F5) tiene que absorber.
**Aceptación (medida).** Criterio estricto; Crimbo `8385` limpia o razón escrita; ninguna otra limpia sale sin razón; el aumento de escrituras alcanzadas en el banco, por juego, con el tope de memoria del banco (Wally ya duplica por bloque; mirar `Xmx3g`).
**Líneas netas.** +38 esperadas (meta menos). Pruebas +~25.
**Riesgos.** Wally y Jack the Nipper: aparecen pasos en contra con las teclas de dirección (documentado en 3.2). Si F2 no los quita, se anota: la deuda de Wally `BC6C`/`BC70` (hecho de `MovedByKeys` perdido) se recupera en la nueva F5 por la vía de la pantalla (la celda, no la dirección por tecla).

### Lo común a F4–F6: la verdad y la medición del enfoque de dos lados

- **Verdad de variables.** Las celdas maestras de cada juego están en `cells` de `alcance-banco.py` (X, Y; Wally, Uwol, Saboteur y Kokotoni traen más de dos). Se agrega, en F4a, `verdad-ejes.tsv` (juego, celda, eje X/Y/otra, de dónde sale: `cells`, `verdad.json` o prueba de otra técnica). Los casos ambiguos (varias celdas por juego, el orden X/Y no siempre vale) los confirma Fernando antes de usarlos como criterio.
- **Las 12 «SI»** son las limpias estrictas de `q3` (`resumen-etapas.py q3`): Dynamite Dan `C873`, Crimbo `8385`, Jack the Nipper II `88E2`/`88E3`, Monty `FF02`, Antiriad `F8D2`, Bruce Lee `CCAB`, King's Valley `F275`, Kokotoni `7929`/`792A`, Finders Keepers `AA70`, Dan Dare `C013`: 12 variables en 10 juegos. Aparte, como hechos de `MovedByKeys` que no son «limpias»: JSW `85D3`, Wally `BC6C`/`BC70` (deuda de F3), Monty `FF03`, Antiriad `F904`. Se congelan en `verdad-ejes.tsv`, columna `si_q3`.
- **Cuatro medidas por juego** (las que cada fase informa):
  1. **Hallada**: la celda maestra aparece con hecho de posición (recall de punta a punta).
  2. **Eje**: sale con el eje correcto (X↔horizontal, Y↔vertical). «Ambigua» se cuenta aparte, no como acierto.
  3. **Sobrantes**: celdas con hecho de posición que no son maestras. Se cuenta primero y después se muestran tres por juego, explicando cada una (enemigo propio con tecla, cursor, etc.).
  4. **Ruido que saca el cruce**: de los hechos de F1 (clases a–e de `ruido-clasificar.py`), cuántos no alcanzan la pantalla, por clase.
- **Y nuevas** (hechos que hoy no existen): las maestras Y que `q3` da «un solo lado» o «llega sin ± k» (Rex `A0B7`, Bruce Lee `CCAC`, Zorro `CD06`, DD `C872`, Sir Fred `8497`, JSW II `5081`, Wally `BC70`/`B09D`, Dan Dare `C014`, Switchblade `5D00`/`5D01`, Abu Simbel `97B8`) se informan como lista aparte: cuántas pasan a «halladas con eje vertical».
- **Lo que no puede mejorar** este enfoque, y se lista para que no se lea como fallo: las maestras que `q3` da «no llega» (Uwol, Saboteur, Terramex salvo `5B04`, Three Weeks, Kokotoni `7923`/`7928`, King's Valley `F180`): la tecla no las alcanza ni débilmente, y el cruce necesita el lado de la tecla. Queda anotado como variante pendiente (candidatas solo por pantalla, sin tecla), que decide Fernando.
- **Herramientas** (fuera del repo, en `sondas-flujo/`): `hechos.sh` ya vuelca todos los hechos de `MovedByKeys`; los hechos de posición salen en el mismo `.tsv` con otro tipo. Se extienden **`hechos.py`** (columna de posición contra `verdad-ejes.tsv`, opción `--posiciones`) y **`ruido-clasificar.py`** (columna «alcanza pantalla»); no hay herramientas nuevas salvo `verdad-ejes.tsv`. Etiquetas de medición: `q3b` (cierre de F3), `q4` (F4: la salida estricta tiene que ser **idéntica** a `q3`), `q5` (F5), `q6` (F6), `q7` (F7, solo sonda), `q8` (cierre).

### F4 — El lado de la pantalla: etiquetas de dirección en `KeyFlow`

**Dónde va, en una línea (CLAUDE.md).** Todo en `KeyFlow` (dueño de «de qué depende cada valor»): la fuente nueva de etiquetas y el sumidero de pantalla son lo mismo que `in()`/`label()`/`setMem()` con otra fuente y otro destino; no hay clase nueva. La única pieza nueva es un `record ScreenReach` dentro de `Trace` (junto a `KeyWrite` y `Decided`, que es donde viven los records de la traza) y un `default screenReaches()` en `Trace` y en `KeyedTrace`, aditivo (es API binaria publicada: lo aprueba Fernando, pregunta 6).

**Cómo se generaliza lo que hay** (diseño a confirmar por las pruebas):

- Las etiquetas son `long` por bit, y las reglas (`logic`, `arithmetic`, `rotation`, `ripple`, `union`, `load`, `stack`) **no miran qué significan los bits**. Las teclas usan los bits 0–44 (`Keys.COUNT = 45`); los bits 45–63 (19 lugares) quedan libres. Una candidata, cuando se admite, recibe uno de esos bits («lugar»).
- **Fuente**: leer un byte de memoria cuya dirección es candidata pone el lugar de la candidata en la etiqueta del byte cargado (el mismo lugar donde `fromMemory` ya suma las etiquetas del índice).
- **Admisión**: al emitir un `KeyWrite` con `self` (en `setMem`) la celda se admite como candidata. Una sola pasada, sin repetir la grabación: lo anterior a la admisión se pierde, lo que está bien porque la X se mueve cuadro tras cuadro.
- **Qué no se arrastra**: los lugares de celda no entran en `stretched()` (la dependencia por decisión abierta se queda para teclas) ni vencen con `readSince` (solo hay `keyRead` para teclas). El flujo de direcciones es **dato puro**.
- **Sumidero**: en `setMem`, si el byte escrito está en pantalla (`4000–57FF`, y `5800–5AFF` marcado como atributos), se leen las etiquetas de los registros que armaron la dirección (`info.addrReads`, que ya usa `fromMemory`) por bit de dirección: bit `b` de la dirección = bit `b` de `L`/`E`/`C`… o bit `b-8` de `H`/`D`/`B`…. Se acumulan en `ScreenReach(pc, atributos, horizontal, vertical, valor, escrituras)` con las celdas decodificadas; se juntan por `(pc, alcance)` para no emitir un registro por byte (millones de escrituras).
- **Eje**: horizontal = bits 0–4 de la dirección; vertical = bits 5–12; el valor escrito va aparte.

**Tres riesgos de diseño** (se resuelven con F4a y las pruebas, y se le consultan a Fernando antes de cambiar de forma):

1. *Lugares* (19). Si F4a cuenta más candidatas por juego que lugares, opciones: (A) reciclar lugares de candidatas que nunca alcanzaron un sumidero; (B) un segundo plano de etiquetas de celda (`long` paralelo), con las mismas reglas aplicadas a las dos mitades; (C) repetir la grabación por tandas de 64 candidatas en la segunda pasada. Recomiendo (A) si F4a muestra ≤ 19 de verdad relevantes por juego, y (C) si no; (B) es el más caro en líneas y lo desaconsejo. **Decisión de Fernando con los datos de F4a** (pregunta 1).
2. *La tabla de filas*. `fromMemory` pone la etiqueta del índice en los **8** bits del valor: la fila sacada de una tabla indexada por Y llegaría a los bits 0–4 de la dirección y la Y parecería también horizontal. Por eso F4c cambia esa regla: la etiqueta del índice se pone **solo en los bits de salida que variaron entre ejecuciones de esa lectura** (se observa en el rastro: OR de las diferencias con el primer valor visto por `pc`; sin umbrales). La tabla de direcciones de filas varía los bits que hacen la fila y no los de columna.
3. *Búfer doble*. Si el sprite se dibuja en un búfer en `8000…` en la dirección que sale de Y y se copia a pantalla con `LDIR`, la dirección de pantalla (`DE`) no depende de Y: lo que depende de Y es **qué bytes están donde**. Regla propuesta: al escribir un byte en una dirección con etiquetas de celda, esas etiquetas pasan también al contenido del byte (lo escrito depende de dónde se escribió), y se anota por `pc` del store qué eje alcanzó esa dirección; en el `LDIR` el contenido lleva su lugar, y el sumidero de pantalla recupera el eje siguiendo `memOrigin` hacia atrás hasta el primer store con alcance (el mismo recorrido de `descends`). Si esto pide un plano nuevo por byte, se para y se consulta.

#### F4a — Censo (solo lectura, sin código de producción)

**Objetivo.** Decidir el diseño de F4b/F4c con números, y fijar la verdad de ejes.

**Archivos** (fuera del repo): `SondaHechosTest` / `hechos.sh` en modo censo (archivo sin seguimiento: se agrega el conteo), `hechos-banco.py` para correr los 24 juegos, `verdad-ejes.tsv` (nuevo, datos, no código), nota de resultados en `~/detodo/spectrum/investigacion/reports/Censo F4a - candidatas y escrituras a pantalla.md`.

**Qué se cuenta, por juego** (primero el conteo, después tres ejemplos de lo que sorprenda):
- candidatas = celdas con alguna escritura `self` etiquetada por alguna tecla (de `hechos-q3` y de las `KeyWrite` de la sonda), y cuántas pasan de 19;
- cuántas maestras de `cells` están entre las candidatas (recall del lado de la tecla), con la causa de cada ausente;
- escrituras a `4000–57FF` y a `5800–5AFF` por cuadro, y cuántos `pc` distintos las hacen (cuánto comprime el agrupado por `(pc, alcance)`);
- cuántos sitios arman la dirección con una tabla (lectura de memoria que alimenta `H/L`) y cuántos con `LDIR` desde un búfer: dicho en un ejemplo por juego, no en teoría;
- el caso de bits 11–12 (tercio) para confirmar la definición del eje vertical;
- tamaño de memoria con el plano de etiquetas (el banco corre con `Xmx3g`).

**Pruebas rojas.** Ninguna (medición). **Aceptación (medida).** La tabla juego × (candidatas, maestras halladas, sitios de pantalla, tabla, `LDIR`, atributos) completa en los 24 juegos; `verdad-ejes.tsv` confirmado por Fernando; la opción A/B/C de lugares elegida.
**Parada.** Si una de las 12 «SI» no está entre las candidatas, se frena y se informa (falla el recall, no el cruce). Si más de la mitad de los juegos pasan de 19 candidatas relevantes, no se empieza F4b sin la decisión de Fernando.
**Líneas netas.** 0 en el repo. **Riesgos.** Juegos con 128K o atributos de color solamente: se listan, F6 los trata.

#### F4b — El caso directo: la dirección armada con registros

**Objetivo.** `KeyFlow` emite `ScreenReach` para escrituras a pantalla cuya dirección sale de registros (`LD (HL),A`, `LD (DE),A`, `(IX+d)`, `PUSH` con `SP`, `LDI/LDIR` con `DE`) y las celdas candidatas llegan a los bits correctos.

**Archivos.** `KeyFlow` (fuente, admisión, sumidero; ver arriba), `Trace.java` (`record ScreenReach`, `default screenReaches()`), `KeyedTrace.java` (pasa la lista), `KeyTrace.java` (sin cambios si la lista sale del mismo `KeyFlow`; lo confirma la prueba).

**Pruebas rojas** (`MovedByKeysTest` o una prueba hermana de `KeyFlow` si `TinyZ80` lo pide; programas Z80 sintéticos con el preámbulo que ya usan las de `MovedByKeysTest`, una tecla que mueve la celda con `INC (nn)`):
- `aCellThatBuildsTheColumnOfAScreenAddressReachesTheHorizontalBits`: `LD A,(X)`, `AND 31`, `LD L,A`, `LD H,0x40`, `LD (HL),0xFF`.
- `aCellThatBuildsTheLineOfAScreenAddressReachesTheVerticalBits`: `Y` entra a `H` (línea de escaneo, bits 8–10) y a `L` (fila, bits 5–7); y otra con el tercio (bits 11–12).
- `aCellThatShiftsThePixelsButNotTheAddressReachesOnlyTheValue` (cuadro de animación o desplazamiento).
- `aCellMovedByNoKeyNeverReachesTheScreenAddress` (el enemigo: se mueve con un contador del juego; no hay candidata).
- `aStoreOutsideTheScreenHasNoReach` y `anAttributeStoreIsToldApart` (la fila y la columna de `5800+`).
- `aStoreThroughAConstantAddressHasNoCellInIt` (`LD (nn),A`).
- `theKeyWritesAreTheSameAsBefore`: la salida de `KeyWrite` de los programas existentes no cambia (las 68 pruebas siguen verdes sin tocarlas).

**Efecto esperado.** Los juegos de dirección directa (por ejemplo JSW, DD, Monty, Bruce Lee) muestran X con alcance horizontal; sin tablas todavía, las Y de tabla de filas salen mal o ambiguas (es lo que arregla F4c).
**Aceptación (medida).** `q4` con la salida **estricta idéntica a `q3`** (12/14/10 y `hechos.py --cambios q3 q4` vacío: el lado nuevo no toca lo viejo); un informe con el alcance de 6 juegos de dirección directa (la maestra X con alcance horizontal, la Y con vertical o «ambigua» con la causa); `KeysOfTheGamesTest` (JSW y DD).
**Parada.** Si `q4` cambia alguna de las 12, se frena: el lado nuevo no puede alterar el viejo. Si la memoria sube por encima de lo que el banco aguanta, se vuelve a la opción de lugares de F4a.
**Líneas netas esperadas.** `KeyFlow` +45 a +60, `Trace` +12, `KeyedTrace` +3; pruebas +90. Se achica en el mismo cambio lo que se pueda de `fromMemory`/`label` (el sumidero reusa `info.addrReads`, `whole` y `slice`; no hay segunda lectura de registros).
**Riesgos.** Que `addrReads` no cubra el `SP` de `PUSH` o el `DE` de `LDIR`: se comprueba con la prueba y, si falta, se dice qué instrucción antes de seguir.

#### F4c — Tablas, copias y búfer doble

**Objetivo.** Que la dirección que sale de una tabla de filas indexada por Y, de copias por memoria y de un búfer doble copiado con `LDIR` siga viendo a las candidatas, con el eje bien.

**Archivos.** `KeyFlow` (`fromMemory`, `setMem`/`label`, copias y `LDIR`; el recorrido de `memOrigin` para el eje). Nada más.

**Pruebas rojas.**
- `aRowTableIndexedByYGivesVerticalReachOnly`: tabla de 192 direcciones de fila; `LD L,Y; ADD HL,HL; …; LD E,(HL); INC HL; LD D,(HL)`; dibuja en `DE`. Rojo hoy con la regla de «los 8 bits» (la Y llegaría a los bits 0–4).
- `aTableThatAlsoKeepsTheColumnBitsConstantLeavesThemUntagged` (el OR de diferencias por `pc`).
- `anAddressSavedInMemoryAndReloadedKeepsItsCells` (copia por memoria: `LD (nn),HL` / `LD HL,(nn)`, y por `PUSH`/`POP`).
- `aSpriteDrawnIntoABufferAndCopiedWithLdirReachesTheScreenAlongTheSameAxes` (búfer doble).
- `aBufferCopiedWithTheSameOffsetEveryFrameHasNoCells` (contra-prueba: copia ciega, sin candidata).
- `anIxTableOfRowAddressesGivesVerticalReach` (filas por tabla leída con `(IX+d)`).
- `aRegionOfAttributesBehindABufferKeepsTheAttributeReach`.

**Efecto esperado.** Las Y de tabla (Dan Dare `C014`, Switchblade, Abu Simbel `97B8`) y las de búfer doble empiezan a aparecer con alcance vertical, sin que ninguna X se vuelva ambigua.
**Aceptación (medida).** `q4` (rehecho): salida estricta idéntica a `q3`; informe de alcance de los 24 juegos con las cuatro medidas y la lista de Y nuevas; ninguna de las 12 pierde su eje horizontal o vertical respecto de F4b.
**Parada.** Si la regla de «bits que variaron» deja a una X de las 12 sin su alcance, se vuelve a la regla de F4b para esa lectura y se informa; si el búfer doble pide un plano por byte, se consulta (riesgo 3).
**Líneas netas esperadas.** `KeyFlow` +40 a +55; pruebas +70. **Riesgos.** El OR de diferencias converge lento en tablas leídas pocas veces (se cuenta en el informe cuántas lecturas hacen falta); `LDIR` copia cientos de bytes por cuadro: costo de tiempo (se mide: el banco no debe pasar de una vez y media el tiempo de `q3`).

### F5 — El cruce, el eje y la raíz; sacar `fewest`

**Objetivo.** Que `MovedByKeys` intersecte lo que mueven las teclas (candidatas) con lo que alcanza la dirección de pantalla y entregue hechos de posición X/Y; y sacar `fewest`.

**Dónde va, en una línea.** En `MovedByKeys`, que ya es dueño de «qué se cree de lo emitido» y tiene `byKey`/`steps`; una técnica nueva (por ejemplo `PlayerCell`) sería un segundo dueño de «qué celdas son del jugador» junto a la que ya reúne las celdas que mueven las teclas. Cambia el javadoc (de «qué mueve cada tecla» a «qué mueve cada tecla y dónde está el jugador»). Pregunta 2.

**Archivos.** `MovedByKeys` (dueño); `MovedByKeysTest`. `KeyFlow` solo si F4 deja pendiente algo del alcance.

**Qué se hace.**
1. **Candidatas**: `steps` ya junta los `KeyWrite` con `self`; lo nuevo es admitir cualquier celda `self` etiquetada por alguna tecla, sin pedir signo, ni tecla sola ni tecla apretada (admisión débil). Los hechos `moved_by_key`/`affected_by_key` siguen saliendo con sus reglas.
2. **Cruce**: candidata ∩ celdas del alcance de pantalla (horizontal ∪ vertical).
3. **Eje** por la clase de bit alcanzada (horizontal → X, vertical → Y). Ambas → posición empaquetada, con los bits de la celda por eje. Solo valor → no es posición (F6 trata scroll).
4. **Raíz**: de las candidatas que alimentan la misma escritura, se queda la que es `self`; una copia (no `self`) no es candidata. Si hay dos `self` en cadena (una deriva de la otra), se informan las dos y se marca «raíz ambigua»; no se elige por tamaño ni por orden de aparición.
5. **Hechos nuevos** `position_x`, `position_y` y `position_xy` (empaquetada), con `Proof`: celda, teclas que la tocan (débiles), eje y bits alcanzados, cantidad de sitios de escritura a pantalla, raíz o «ambigua». Nombres a confirmar (pregunta 4).
6. **`fewest` sale** (−3 líneas, `f10b-sin-fewest.diff` como guía); la prueba `aKeyKeptInMemoryBeforeItIsUsedMovesThroughOneStore` se revisa: sin `fewest` pierde su razón y se decide en el informe si se borra o se reescribe. Es el efecto «Monty `FF02`/`FF03` dejan de ser descartadas por `fewest`» (F10a) sin filtros por rango ni ROM: las `5C01…` no llegan a la dirección y el cruce las tira.
7. **Wally** (deuda de F3): `BC6C`/`BC70` salen de «SI» en F3 por los pasos en contra. Acá se recupera la **celda**: la X y la Y de Wally aparecen como posición por el cruce aunque sus pasos sean mixtos. La **dirección por tecla** (qué tecla la sube y cuál la baja sin pasos en contra) no la devuelve esta fase: queda como medida B aparte. Si Fernando lo pide, una fase corta puede decidir el signo por el desplazamiento neto por tecla sobre celdas ya reconocidas como posición (sin umbral, pero es una regla nueva; pregunta 5).

**Pruebas rojas** (con `KeyWrite` y `ScreenReach` hechos a mano, rápidas):
- `aCellMovedByAKeyAndReachingTheColumnIsTheX` / `…TheRowIsTheY`.
- `aCellMovedByAKeyThatNeverReachesTheScreenIsNotAPosition` (variable de sistema, contador).
- `aCellThatReachesTheScreenAndNoKeyMovesIsNotAPosition` (el enemigo).
- `aCellWithOneSingleStepOfOneSideStillIsTheYWhenItReachesTheRows` (Y de salto, «un solo lado»).
- `aCopyOfTheXIsNotTheRoot` y `twoSelfCellsInAChainAreToldAmbiguous`.
- `aPackedByteGivesBothAxesWithItsBits`.
- `aCellKeptBehindAnIntermediateByteOfTheKeyIsStillReported` (Monty reducido, de `f10b-sin-fewest.diff`).
- `thePerKeyFactsAreTheSameAsBefore` (las 64 pruebas viejas, menos la revisada, siguen verdes).

**Efecto esperado.** Más hechos de posición que SI: las 12 SI salen con posición y eje correcto; Monty `FF02`/`FF03` se confirman como hechos de `MovedByKeys` (se mira en `hechos-q3`/`hechos-q5` cuáles estaban descartadas); Wally y JtN `8800`/JSW II `5080`/`5081` (mixtas) aparecen como posición aunque no sean «limpias»; las Y de un solo lado y las de tabla aparecen con eje vertical. Ruido que se va: el que no alcanza pantalla (las `5C01…` de Monty, el `-1` de JtN II en `FB00–FDFF` si no se dibuja).
**Aceptación (medida).** `q5`, las cuatro medidas por juego contra `verdad-ejes.tsv`:
1. **Hallada**: las 12 «SI» más JSW `85D3`, Monty `FF03`, Antiriad `F904` y las dos de Wally: todas las maestras que `q3` dice que llegan, o razón escrita por cada una que no.
2. **Eje**: sin una sola maestra con eje cambiado; las ambiguas listadas.
3. **Sobrantes**: conteo por juego y explicación de cada una; ninguno inexplicado.
4. **Ruido**: tabla de causas a–e de F1 × «alcanza pantalla», con el total que el cruce saca (la meta es explicarlo, no un número). Hechos totales antes/después con `hechos-banco.py`.
5. **Y nuevas**: cuántas de la lista pasan a halladas con eje vertical.
6. `resumen-etapas.py` estricto: `q5` ≥ `q3` en el conteo (las SI por tecla no se tocan); `KeysOfTheGamesTest`.
**Parada.** Si una de las 12 pierde hallada o eje, o si hay sobrantes sin explicar en más de un juego, se frena sin cerrar `fewest` y se informa; si sacar `fewest` hace salir una SI de hoy, se vuelve a ponerlo y se informa.
**Líneas netas esperadas.** `MovedByKeys` +35 a +45 neto (−3 de `fewest`); pruebas +80. `KeyFlow` 0.
**Riesgos.** (a) Posiciones de más: un contador de nivel o el cursor del menú que dibuja un marcador; se miden como sobrantes. (b) Dos `self` en cadena frecuentes (X en 16 bits con parte fraccionaria): el caso se mide antes de decidir cómo elegir la raíz. (c) El mismo byte que lleva X y Y al mismo tiempo (empaquetado): cubierto por la prueba. (d) La admisión débil trae a `moved_by_key`/`affected_by_key` más celdas si se reusa `steps`: se le da un mapa propio, no se afloja el existente.

### FK — La tecla que se pierde (agregado 2026-12-10, decisión de Fernando)

**De dónde sale.** Del oráculo nuevo (`sondas-flujo/oraculo-propuesto-2026-12-10.tsv`, aplicado a `verdad-ejes.tsv` el 2026-12-10): para cada maestra que `KeyFlow` no alcanza se leyó en el desensamblado la cadena tecla → X/Y y el eslabón donde se pierde. Las causas son cinco; cuatro son de `KeyFlow` y una de la medición. Van después de F5 (y de F5r) y antes de F6, en este orden; cada una con commit propio, prueba con `TinyZ80` que reproduce el patrón del juego, y medición de los 24 juegos.

| Fase | Causa | Juegos (maestra) | Regla de `KeyFlow` que la pierde |
|---|---|---|---|
| FK1 | Relectura antes de usar / estado de varios cuadros | Rex X `A0B6`, Crimbo Y `8386`, Horace Y `FC18`, Zorro Y `CD06`, Dan Dare Y `C012` (pasos 2+), King's Valley Y `F273`, Uwol Y, Terramex X/Y | vencimiento: la etiqueta se borra con cualquier relectura de la misma tecla |
| FK2 | Código automodificado | Switchblade `5D00`/`5D01` (`LD A,n` con n=`850D`), Saboteur `9C41`/`9C40` (`JP nn` con nn=`B8CE`) | el inmediato se toma sin etiquetas; un `JP nn` no es decisión |
| FK3 | Control indirecto | King's Valley Y (`JP (HL)` por estado `F270`, tabla de alturas por puntero `F27C`), Zorro Y (tabla por `CD34`), Horace Y (tabla por `FC1E`) | `JP (HL)` no abre tramo; el dato leído por un puntero etiquetado debería heredar la tecla (revisar `fromMemory`, que ya junta las teclas de la dirección) |
| FK4 | La ventana o la memoria 128K | Three Weeks `6CB6`/`6CB7`, Uwol | el código de la cadena no corre en los cuadros medidos (sonda `SondaTresSemanasTest`: 0 ejecuciones en 30.000) |

#### FK1 — Que la relectura no borre lo que la tecla sigue sosteniendo
**Qué se hace.** Hoy una relectura de la tecla vence toda etiqueta anterior de esa tecla. Se cambia a: la relectura vence solo si el estado de la tecla **cambió** (de apretada a suelta o al revés). Mientras la tecla siga igual, lo que escribió sigue siendo su obra. Para el estado que dura después de soltar (el salto que sigue solo), se mide primero si FK1 basta; la excepción «celda de estado que se actualiza solo desde sí misma conserva la etiqueta de origen» queda como variante FK1b, solo si FK1 no alcanza las Y de salto.
**Pruebas rojas.** `aStepSavedBetweenTwoReadsOfTheSameKeyKeepsTheKey` (Rex: guarda A091, relee FBFE, suma a A0B6); `aJumpStartedByAKeyHeldKeepsMovingTheYWithIt` (Crimbo/Horace: estado del salto, relectura, Y); `aKeyReleasedStillExpiresWhatItWrote` (la regla vieja sigue para la tecla que cambia).
**Riesgo.** El vencimiento se agregó para sacar ruido («una variable que se suma a sí misma queda marcada para siempre»): medir hechos totales y sobrantes; si el ruido sube más de lo que entra, se frena.
**Aceptación.** Las maestras de la tabla pasan a halladas o con causa escrita; ninguna SI ni hallada se pierde; hechos totales y sobrantes contados antes/después.

#### FK2 — Código automodificado
**Qué se hace.** (a) Cuando una instrucción lee un inmediato, el operando lleva las etiquetas que tiene ese byte en memoria (en `operand()`/`besideA()`, hoy `IMMEDIATE` sin teclas). (b) Un `JP nn`/`CALL nn` cuyo operando lleva teclas se trata como decisión: abre un tramo con esas teclas hasta el join (o hasta salir de la rutina).
**Pruebas rojas.** `aKeyStoredInTheOperandOfALoadReachesTheCell` (Switchblade reducido); `aKeyThatPicksTheTargetOfAJumpGovernsWhatItRuns` (Saboteur reducido).
**Aceptación.** Switchblade y Saboteur con X/Y halladas; sin cambio en los juegos que no se automodifican.

#### FK3 — Control indirecto
**Qué se hace.** `JP (HL)`/`JP (IX)` con la dirección etiquetada abre tramo (como un salto condicional). Se verifica con prueba que el dato leído por un puntero con teclas hereda las teclas (`fromMemory` ya lo hace por diseño); si no, se arregla ahí.
**Pruebas rojas.** `aJumpThroughATableIndexedByTheKeyGovernsWhatItRuns`; `aStepReadFromATableByAPointerTheKeySetCarriesTheKey`.
**Aceptación.** King's Valley Y; Zorro y Horace Y si FK1 no las trajo.

#### FK4 — La ventana y el 128K (medición primero)
**Qué se hace.** Sonda `SondaTresSemanasCuandoTest` (cuándo corre la cadena y cuándo cambia la X en toda la grabación). Si es la ventana: se mueve el inicio de la medición (perilla de cuadro inicial en los corredores, no en producción). Si es 128K: se mira cómo `InstructionEffects`/`KeyFlow` direccionan la memoria paginada; recién ahí se decide código.
**Aceptación.** Three Weeks y Uwol con causa cerrada; X/Y halladas si era la ventana.

**Orden y paradas.** FK4 (medición) puede correr en paralelo a cualquier otra porque es solo sonda. FK1 → FK2 → FK3 en serie (las tres tocan `KeyFlow`). Si FK1 sube el ruido sin traer maestras, se frena y se discute con Fernando antes de FK2.

### F6 — Casos de borde y la Y

**Objetivo.** Que los casos conocidos se **configuren** (no rompan) y medir cuántas Y llegan por la pantalla.

**Casos y cómo se tratan** (todos con prueba sintética antes):
- **Scroll (X = desplazamiento)**: la celda no arma la dirección de pantalla: arma la dirección de **lectura** del origen de una copia, o la cantidad de rotaciones. Llega por alcance de valor. Configuración: perilla `Knob` (como las de `RoomCell`) «si ninguna celda del juego llega por dirección, el alcance por valor de las candidatas cuenta como posición»; apagada por defecto.
- **Juego de solo atributos**: la región `5800–5AFF` pasa a ser la primaria cuando el bitmap no lo escribe una celda candidata; sin perilla, se decide por lo observado (las escrituras de atributos que llegan y no las de bitmap).
- **Posición empaquetada**: cubierta por F5 con sus bits; acá se prueba con X en la parte alta y Y en la baja de la misma celda de 16 bits.
- **Filas de sprite por tabla en IX**: cubierta por F4c; se mide acá en los juegos que lo usan.
- **Estado que dura** (Saboteur): la tecla cambia un estado y después la X se mueve sola. La admisión débil por `self` lo alcanza si el estado quedó etiquetado; si no, queda en «no llega» (ver «Qué NO entra»).

**Y como salto, medida.** Ya no es una regla de signos: es el eje vertical de F5. Esta fase mide, por las 14 Y de la lista, cuáles aparecen con alcance vertical y cuáles no, con la causa de cada ausente (etiqueta vencida: contingencia de la pulsación `e5.py`; celda que no se escribe de sí misma; sin lugar de etiqueta).

**Archivos.** `MovedByKeys` (perillas y la región primaria); `KeyFlow` solo si algo de F4 falta (el alcance por valor ya sale en F4b). `MovedByKeysTest`.
**Pruebas rojas.** `aScrollOffsetThatOnlyReachesTheValueIsNotAPositionByDefault` y `…IsTheXWhenTheKnobSaysSo`; `anAttributeOnlyGameFindsThePositionByAttributes`; `aPackedPositionInOneWordGivesXAndYWithTheirBits`; `anIxRowTableGivesTheYInTheRealGame` (de un juego del banco si el costo lo permite, si no sintética).
**Efecto esperado.** Sin cambios en las 12; más Y halladas; los juegos de scroll (si hay en el banco: Three Weeks, Terramex a mirar) quedan con una salida clara en lugar de vacíos.
**Aceptación (medida).** `q6` contra `q5`: ninguna maestra pierde hallada ni eje; las Y de la lista pasan a halladas o con causa escrita; hechos de scroll/atributos solo con la perilla.
**Parada.** Si una perilla cambia el resultado de un juego sin pedirlo, se saca. Si ninguna de las 14 Y nuevas llega, se frena y se informa antes de seguir (la hipótesis del enfoque estaría fallando).
**Líneas netas esperadas.** +15 a +25 en `MovedByKeys`; pruebas +60. **Riesgos.** Perillas con números (prohibido por CLAUDE.md/plan): las perillas son booleanas de comportamiento, no umbrales.

### F7 — La sala: definición operativa y primer paso medible (adaptada)

**Objetivo.** Igual que antes (definir «variable de sala» medida por flujo y compararla con la verdad, sin tocar producción), pero usando lo nuevo.

**Qué cambia.**
- **La X sale de los hechos de posición de F5** y no de `cells`: `la sala es la celda que cambia cuando la X cruza un borde` (condición 3) se mide con la X hallada, en los juegos donde antes no había X conocida.
- **Las «decisiones que miran la X» se miran por etiqueta**: con los lugares de celda de F4, una decisión cuyo registro de banderas lleva el lugar de la X mira la X o una copia de ella; resuelve los 0 candidatos de Monty, Abu Simbel, Sir Fred y Rex (donde la comparación era con una copia). Se prueba primero en una sonda descartable; si lo apoyan los números, `Decided` gana la lista de celdas (aditivo: se anota y se pregunta, pregunta 6).
- El resto (verdad de `verdad.json`, segunda verdad de `RoomCell`, filtro de candidatas dentro de `RoomCell`, no una técnica nueva) sigue como en el plan anterior (decisiones de Fernando del 2026-11-30).

**Aceptación (medida).** JSW: `8420` entre ≤ 3 candidatas; DD: `CFCA` entre ≤ 10 con la condición (3) (si no baja de 100, se informa y la sala por esta vía queda de segundo orden); en los juegos con 0 candidatas, la causa dicha (o ya no son 0). Salida: tabla juego × (verdad, candidatas, posición de la verdad), con `q7`.
**Líneas netas.** 0 en el repo (sonda). **Paralelizable** con F6 (usa la salida de F5).
**Riesgos.** Que la decisión no deje el lugar de la X en el registro de banderas (se compara con una copia tocada por `ADD`/`SUB`): ya lo cubren las reglas de arrastre por bit; se mira un ejemplo.

### F8 — Cierre

1. Corrida de los 24 juegos con el estado final (`q8`), `resumen-etapas.py p9c q3 q5 q6 q8` (estricto) y la tabla de las cuatro medidas (hallada, eje, sobrantes, ruido que saca el cruce) por juego, más las Y nuevas; se reescriben en el estudio las secciones 7, 8 y 3.13, no como notas al pie.
2. `KeysOfTheGamesTest`, `MovedByKeysTest`, `CodeMapTest` verdes.
3. Líneas netas fase por fase (producción y pruebas), qué se reusó, y el tamaño final de `KeyFlow` (911 al arrancar el tramo, 973 hoy con F3 sin commitear) y `MovedByKeys` (161).
4. Responder la pregunta de Fernando con números: X, Y y sala, por juego.
5. Actualizar `variantes/LEEME.md` (qué queda de `e5.py`/`f10b-*`: contingencias), la memoria del proyecto y `flujo-tecla-tramo-2-status.md`.

## 6. Tabla de referencias para comparar

| Fase | Contra qué se compara | Resultado esperado |
|---|---|---|
| F0–F3 | ver arriba | `q3`: estricto 12/14/10; `q3b` idéntico a `q3` |
| F4a | `hechos-q3`, `alcance-q3` | tabla de censo, sin cambios de código |
| F4b | `alcance-q3` | **idéntico** (el lado nuevo no toca el viejo); alcance de 6 juegos directos |
| F4c | `alcance-q3` y `q4` de F4b | idéntico; Y de tabla con alcance vertical |
| F5 | `alcance-q4` y `hechos-q3`/`hechos-f10b` | las 12 SI y las no limpias con posición y eje; sobrantes explicados; ruido por clase |
| F6 | `alcance-q5` | Y nuevas halladas o con causa; scroll/atributos con perilla |
| F7 | `alcance-p9c`, `q5` | verdad de sala entre las candidatas, sin JVM nueva |
| F8 | `alcance-p9c` | tabla final |

## 7. Qué NO entra

- **RLD/RRD y CPI/CPIR/CPD/CPDR**: no bloquean nada de acá (`Cpir` es una `RepeatingInstruction` y `decide()` no ve su salida).
- **CPL/SCF/CCF exactos**: solo el reintento condicionado de F3.
- **Paginado de 128K** (Terramex, Three Weeks): infraestructura de la repetición; sin tocar.
- **Saboteur** (estado que dura), **Zorro `CD06`** (RIGHT nunca escribe el bit 3 de `CD08` en la grabación) y las maestras «no llega» de `q3`: el cruce necesita el lado de la tecla. Una **variante «candidatas solo por pantalla»** (celdas que arman la dirección y se mueven solas, sin tecla) es la continuación natural; **la decide Fernando**, no se hace acá.
- **Dirección por tecla sin pasos en contra en Wally y las mixtas** (medida B de F5): no se resuelve acá salvo que Fernando acepte la regla del neto por tecla (pregunta 5).
- **Pulsación que sigue no vence (`e5.py`), filtro por control/ROM, hecho de salto por patrón**: reemplazadas (ver «Cambio de estrategia»); `e5.py` queda de contingencia de recall.
- **Ejecutar el otro camino en una copia**, **salidas no locales**, **el otro sentido como técnica**, **el corte diferencial**: pendientes 2, 4, 7 y 9 del estudio.
- **Pasar la sala a producción** más allá de, a lo sumo, un filtro dentro de `RoomCell`.
- Achicar `KeyFlow` por sí mismo: solo lo que cada fase permita (hoy 973 líneas).

## 8. Preguntas para Fernando

1. **Lugares de etiqueta (F4a decide).** Quedan 19 bits libres (45–63). Si el censo muestra más candidatas por juego, ¿reciclar lugares de las que nunca llegan a pantalla (recomendado si alcanza), repetir la grabación por tandas de 64 (si no alcanza) o abrir un segundo plano de etiquetas (lo desaconsejo)? Se contesta con la tabla de F4a.
2. **¿Dónde viven los hechos de posición?** Recomiendo `MovedByKeys` (ya tiene `byKey`/`steps` y es dueño de «qué se cree»), cambiando su descripción. La alternativa es una técnica nueva junto a ella, con un segundo dueño de «celdas del jugador».
3. **Admisión débil.** ¿Aceptás que candidata sea «cualquier celda que se escribe de sí misma con alguna tecla en su etiqueta», sin pedir signo ni tecla apretada? Es lo que permite que la Y de salto entre; el costo es que `MovedByKeys` ve muchas celdas más y el filtro es la pantalla.
4. **Nombres de los hechos**: `position_x`, `position_y`, `position_xy` (empaquetada) junto a `moved_by_key`/`affected_by_key`. ¿OK, o `x_of_player`/`y_of_player`?
5. **Wally y las mixtas, dirección por tecla.** La celda se recupera por la pantalla (medida A); la dirección «tecla que sube / tecla que baja» sin pasos en contra no. ¿Querés una fase corta con el signo por desplazamiento neto por tecla, solo sobre celdas ya reconocidas como posición, o se deja como deuda abierta?
6. **API aditiva**: un `record ScreenReach` en `Trace.java` con `default screenReaches()`, y a lo sumo una lista de celdas en `Decided` (F7). Es API binaria publicada, aditiva y sin romper `KeyWrite`. ¿OK?
7. **Eje vertical = bits 5–12** de la dirección (la indicación decía 5–10): ¿confirmás que el tercio (bits 11–12) también es vertical? Es la definición exacta de la memoria de pantalla del Spectrum; se verifica con un ejemplo en F4a.
8. **Los casos sin tecla** (Uwol, Saboteur, Terramex, Three Weeks, King's Valley `F180`, Kokotoni `7923`/`7928`): ¿se quedan afuera de este tramo, como dice el plan, o querés después la variante «candidatas solo por pantalla»?
9. **Commits**: un commit por fase aprobada, como acordado el 2026-11-30 (F4a no tiene commit; F4b y F4c, uno cada una).

### F6d — Desempate por cantidad (decisión de Fernando, 2026-12-14)
Una celda que queda en los dos ejes se queda con uno si sus escrituras a lo largo de ese eje son al menos MOSTLY (4) veces las del otro: lo poco es una dependencia real pero menor (las rampas de JSW II levantan la fila dibujada según X), no lo que la celda es. Si ninguno domina, sigue "xy". Implementado en MovedByKeys.positions con 3 pruebas; medición f6j.
