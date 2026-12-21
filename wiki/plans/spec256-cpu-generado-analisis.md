# Spec256 con el CPU generado: análisis

Pregunta: ¿hay una forma simple de correr los 9 CPUs de Spec256 (máquina + 8 seguidores) con el core generado en vez del OOP?

Respuesta corta: sí para los **8 seguidores**, sin tocar el generador ni el switch. La máquina conviene dejarla en OOP en la primera fase (es la que graba las direcciones). Ganancia esperada: ~2x, no 9x.

## Lo que se verificó

1. **Acceso a memoria del generado.** `GeneratedSpectrumZ80` no usa el `Memory` del `State`: todo pasa por dos métodos privados `read(address, fetching)` / `write(address, value)` que indexan `Covering[] reading/writing` (las tablas del `DecodedMemoryBus`, recibidas en el constructor). El fetch del opcode es `read(PC, 1)` en `step()`. No hay otros caminos a bytes crudos (los `bytes[` están sólo en read/write; `reading[` además en los `contendNxM`, que sólo miran si la página está contendida).
   - El camino lento de `read/write` llama a `((Registers) covering.memory).read(base + (address & 0x7FF))`. `Registers` es `public non-sealed abstract` y `Covering` es público con campos públicos. Con `base = page << 11` el offset que llega es **la dirección completa**. Ahí está el gancho, sin cambiar el generador.
   - Lo que se pierde: `Registers.read` no recibe `fetching`. Se recupera de la grabación de la máquina (ver más abajo).
   - Las interrupciones/NMI de `GeneratedZ80Cpu` las hace `OOZ80` y pasan por `State.getMemory()`, no por las tablas.
2. **9 instancias independientes.** Sí. Los registros son campos de la instancia (`UnrolledRegisterBank`), las tablas estáticas (`SZ53`, `PARITY`...) son constantes, y no hay estado de clase mutable. Cada instancia tiene su clock, ula, io y tablas propias (por constructor). `attach(State)` sólo guarda el `State` (para halt/IFF/IM). El banco de registros **es** el core: el `State` del seguidor se arma con `bank = la instancia generada`.
   - Cuidado: `read/write` suman T-states a `clock` → cada seguidor necesita su propio `SpectrumZ80Clock` de descarte. Con `contended = false` en sus coverings no toca la `ula`. `io` = el `DEAF` que ya existe.
3. **Registros por paso.** Se leen de campos en cada `step()`; no hay cache entre pasos (salvo `_nextPC*` del HALT). `Alignment.Aligned.now()` escribe por los `NamedRegister` del banco unrolled, que escriben esos mismos campos. Así que el copiado por instrucción (1PSs, T) funciona igual.
4. **¿La secuencia de accesos es idéntica?** Casi siempre, pero no siempre:
   - Difieren las condicionales que dependen de lo que el seguidor guarda: el **carry** (nunca se alinea: `RET C`, `CALL C`, `JR C`, `ADC/SBC` no cambian el acceso pero los saltos sí) y **B/BC** (`DJNZ`, `LDIR/CPIR`: la repetición sale del BC propio; igual el PC se realinea en la próxima instrucción).
   - Puertos: los `IN` del seguidor van a `DEAF` y `LockstepZ80` copia el valor después; no consumen memoria.
   - R: se copia; no afecta a la memoria. Sin prefetch en el generado.
   - **Riesgo principal sin medir:** que la máquina OOP (`DefaultInstructionFetcher`) y el generado no lean en el mismo orden o la misma cantidad de veces (operandos, `(IX+d)`, lecturas de 16 bits, MEMPTR). Hay que comprobarlo con una prueba que grabe las dos secuencias sobre el mismo snapshot.
   - Regla con desalineación: si el i-ésimo acceso del seguidor no tiene par (otro tipo o se pasó de largo), usa **su propia** dirección y `fetching = 0`. El PC se realinea igual en la instrucción siguiente.
   - Mapeo de la "tabla" por acceso: `ours` = la dirección que trae el generado del seguidor, `his` = la i-ésima de la máquina; `ours == his || machinesPointers ? his : !aPictureIsThere.test(his) ? ours : his`. Es la misma regla de `Alignment.Addressing.read()`, pero aplicada a **todo** acceso y no sólo a los que salen de registros (`targets().address(...)` y las de bloque). Diferencia: `LD A,(nn)` con `nn` distinto en el plano ahora también se alinea. Hay que verificar que no rompe ningún juego.
   - Orden: hoy los seguidores corren **antes** que la máquina (`takenByAll` y después `super.execute()`). Para grabar tiene que ser al revés: `aligned[i].now()` para los 8 (copia los registros pre-instrucción) → la máquina ejecuta grabando → los 8 consumen la grabación.
5. **Dependencias.** `devices/spec256` hoy no depende de `machine/generated`. Para construir `GeneratedSpectrumZ80` hay dos caminos:
   - Dependencia maven a `machine/generated` y reflexión sobre `GeneratedCores.loaded()` (package-private) o el constructor de la clase (que es pública y tiene un constructor público de 13 parámetros: DecodedMemoryBus, Ula, SpectrumZ80Clock, Display, IO, 6 tablas `noMreqRun`, `Covering[]` x2).
   - Mejor: algo en `Core` / `GeneratedCores` del estilo "dame un core generado sobre estas tablas de memoria y este clock" (ej. `GeneratedCores.over(Covering[] reading, Covering[] writing, IO io)`). Es superficie nueva del core del emulador → **necesita la firma de cerco de Fernando**.
   - Bajo el harness de tests `GeneratedCores.Tap` da OOP (`takesACoreThatReachesMemoryItself`). Para los seguidores no importa: no usan la memoria instrumentada, usan su plano.
6. **Tiempos** (SpeedProbe, Cybernoid, harness = OOP, -Xmx700m, hoy 2026-12-21):
   - un core, con imagen: **0,42 ms/frame**
   - nueve, imagen apagada: **5,56**
   - nueve, imagen Sinclair: **6,24**
   - nueve, 256 colores: **6,65**
   (El commit 46c5d90 midió 4,31 / 5,24 en otra corrida: hay ruido entre máquinas/carga.)
   Los nueve cuestan ~13 veces uno. Es más o menos 9 x 0,42 = 3,8 de CPUs más ~1,7 de alineación, lockstep y planos. No se midió el generado solo (el harness no lo da). Estimado razonable: 3-5x más rápido que el OOP por instrucción. Pero el seguidor paga una llamada virtual a `Registers.read/write` por acceso, más la consulta de la grabación.
   **Estimación:** 8 seguidores de ~3,4 a ~0,8-1,2 ms → total ~2,5-3,5 ms/frame (≈2x). Con la máquina también generada (fase 3) se ganarían ~0,3 ms más; lo que queda es la alineación.

## Diseño más simple

- `Grabacion` (en spec256): arrays `int[] address`, `byte[] kind/fetching` y un contador. Se resetea por instrucción. La llena el `Memory` que ya envuelve `Spec256Core.wrapping()` (agregar `read`, que hoy sólo pasa).
- `PlanoAlineado extends Registers(0x10000)`: `read(offset)` toma el i-ésimo de la grabación y aplica la regla de arriba. Para el valor: fetch → `machine.peek`; dato → la regla de `Planes.plane` (RAM propia, ROM según `romColoured`). `write` → el plano (sólo `>= RAM`), con la misma regla de dirección.
- Por seguidor: `Covering[32]` lectura/escritura apuntando todos a su `PlanoAlineado`, `base = page<<11`, `contended=false`, `bytes=null`. Más `GeneratedSpectrumZ80` con clock propio, `DEAF` y `GeneratedZ80Cpu(State propio, core)`.
- `LockstepZ80.execute`: alinear a todos → máquina (grabando) → seguidores. `interruption/nmi` no cambian (van por el `State`).
- AND/OR/XOR por niveles (`rules.levelledAnd/Or/Xor`): si alguno está prendido, seguidores OOP como hoy. Ningún .cfg de Spec256-Games los usa.

## Bloqueos / dudas

- Igualdad de la secuencia OOP-máquina vs generado-seguidor (punto 4): es lo primero que hay que probar.
- Que la regla se aplique ahora a todos los accesos y no sólo a los que salen de registros: comparar capturas de los 18 juegos.
- `GeneratedSpectrumZ80` está especializado contra la memoria del Spectrum (`instanceof Storage/Rom/Ram/Registers`). Si cambia el `DecodedMemoryBus`, el truco de `Registers` puede cambiar con él.
- 128K/paginado: `planes.followThePaging()` / `permutations` siguen en la máquina; el plano alineado tiene que leer el banco que corresponde, igual que `Planes.plane`.

## Fases

1. **Prueba de secuencias** (sin cambiar código de producción): test en spec256 que corra un snapshot con la máquina OOP grabando y un `GeneratedSpectrumZ80` sobre coverings `Registers` grabando, y compare por instrucción. Sale cuánto difieren y en qué opcodes.
2. **Seguidores generados** detrás de un `Rules`/preferencia (`seguidoresGenerados`), con fallback a OOP para levelled. Comparar las capturas de los 18 juegos (OOP vs generado) y SpeedProbe. Si se usa reflexión sobre la clase pública, no hace falta cerco. Si se agrega un constructor/fábrica en `GeneratedCores` o `Core`, **firma de cerco**.
3. (Opcional) **Máquina generada**: el generador tendría que emitir un gancho de grabación en `read/write`, o `protected` para poder sobreescribirlos. Es un cambio del generador en oozx → **firma de cerco**. Se gana poco (~0,3 ms) frente al costo de la alineación.
