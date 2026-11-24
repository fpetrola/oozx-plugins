# Encontrar la X y la Y del personaje en cualquier juego de plataformas

Plan del 24 de noviembre de 2026. Reemplaza a la pasada C de la etapa 5 de
`plan-mapas-con-deduccion.md` (ubicar el dibujo siguiendo el flujo de datos), que no cerró.

## Para qué es

Que el plugin de mapas encuentre solo, en cualquier juego de plataformas 2D de pantallas fijas, en
qué variables guarda el juego la posición del personaje, **sin depender del flujo de datos** y sin
umbrales ajustados a mano. El flujo de datos desde la tecla funciona en JSW y Dynamite Dan, pero cada
juego nuevo le va a traer casos especiales. Acá se mira otra cosa: **cómo cambian los valores de la
memoria y de la pantalla a lo largo de la partida**, con técnicas de zx-method que dejan hechos en
la pizarra y se realimentan en el punto fijo.

El resultado que se busca es un hecho PROBADO en la pizarra: las variables de la X y de la Y, cómo se
lee cada una (por ejemplo "columna = v & 31") y qué caja de la pantalla ocupa el personaje. De paso
salen las coordenadas de los enemigos, la variable de sala y los momentos en que se cambia de sala.

**Cuándo se da por cerrado:**

1. En los tres juegos con verdad (`tools/map/src/test/resources/verdad.json`: JSW, Dynamite Dan y
   Dizzy) la pizarra da las mismas variables, probadas.
2. Diez juegos nuevos seguidos del banco salen bien sin tocar ninguna técnica. Es la misma regla del
   plan de traducción: contar adaptaciones hasta que no haga falta ninguna.

## Palabras que usa este plan

- **Variable** (antes dije "celda"): una posición de memoria donde el juego guarda un número. En JSW,
  85D3 guarda dónde está Willy.
- **Tic**: una vuelta del bucle principal del juego. No es lo mismo que un cuadro de video: una vuelta
  de JSW dura casi siempre 4 cuadros.
- **Muestra**: la foto de la memoria y de la pantalla que se toma una vez por tic, siempre en el mismo
  punto de la vuelta.
- **Línea de tiempo**: la partida entera como lista de muestras: en cada tic, qué teclas leyó el juego
  y qué posiciones de memoria cambiaron.
- **Lectura**: la recta que convierte el valor de una variable en un lugar de la pantalla. Ejemplos
  medidos: columna = v & 31 (JSW), fila = v / 2 (JSW), columna = v / 2 + 1 (Dizzy),
  fila = 181 − v (Dizzy, que mide la altura desde abajo).
- **Caja**: las columnas y filas, contadas desde ese lugar, donde la pantalla cambia siempre. Es el
  tamaño del dibujo: Willy mide 2 columnas por 16 filas.
- **Par**: una variable de columna y una de fila que nombran juntas un solo lugar de la pantalla.
- **Copia de la pantalla**: un byte de un buffer donde el juego arma el dibujo antes de pasarlo a la
  pantalla. No es una variable del juego.

## Lo que ya está medido

Todo sobre las grabaciones completas, con sondas descartables. Están en
`~/detodo/spectrum/investigacion/tools/mapas/sondas-coordenadas`, con un LEEME para repetir los números;
no son para copiarlas al plugin.

| qué | JSW | Dynamite Dan | Dizzy |
|---|---|---|---|
| cuadros de la grabación | 85.368 | 52.878 | 9.533 |
| volcar la línea de tiempo (núcleo generado) | 9,3 s, 20 MB | 8,7 s, 15 MB | 2,6 s, 2 MB |
| tics | 21.686, de 3 a 5 cuadros | 20.863, de 2 o 3 cuadros | 8.029, de 1 o 2 cuadros |
| copias de la pantalla entre las candidatas | 1.452 de 1.510 | 0 de 502 | 1 de 46 |
| variables que la pantalla sigue, por columna y por fila | 9 y 8 | 47 y 23, algunas dudosas | X y, con la recta libre, Y |
| pares probados | 6: cinco guardianes y Willy | 2: Dan y un objeto | sin medir |
| el par del personaje | 85D3 con 85CF: 100,0 % de 9.588 muestras | C873 con C872: 100,0 % de 6.080 | por separado: E76D 100 % de 251 cambios y E76F 100 % de 835 |
| el mismo par leído con otros valores (control) | 8 % | 13 % | — |
| cuánto mandan las teclas en el personaje | X 0,58; Y 0,73 | X 0,89; Y 0,85 | X 0,71 |
| cuánto mandan en los demás pares | 0,00 a 0,01 | 0,00 | — |

Las dos últimas filas usan dos medidas, las dos de 0 a 1 y descontando lo que pasa por casualidad:
para la X, que una tecla la mande para un lado y otra para el otro; para la Y, que una tecla la ponga
en marcha cuando estaba quieta.

Seis cosas que salieron de medir y que ordenan el plan:

1. **El reloj correcto es el del juego, no el del video.** JSW lee el teclado en cinco lugares de su
   bucle principal, una vez por vuelta (21.686 veces cada uno), y cada vuelta dura 3, 4 o 5 cuadros.
   Mirando la memoria al final de cada cuadro, la pantalla cambia donde dice la X de Willy solo el
   77 % de las veces y donde dice la Y el 64 %, porque el dibujo llega uno o dos cuadros después.
   Tomando la muestra en el momento en que el juego vuelve a leer el teclado, las dos dan 100 %.
2. **Hay dos pruebas exactas que alcanzan.** La pantalla cambia donde la variable dice (por columna o
   por fila), y una variable de columna con una de fila nombran una sola caja. La segunda no deja
   pasar ninguna pareja cruzada: la X de Willy con la Y de un guardián no pasa.
3. **Con eso, las teclas solo tienen que separar al personaje de los objetos mecánicos**, y ahí la
   distancia es enorme (0,58 contra 0,01). Antes, las mismas medidas de teclas sobre miles de
   candidatas dejaban márgenes de 0,62 contra 0,58.
4. **Las copias de la pantalla se separan solas.** En JSW la pantalla refleja entre el 90 y el 100 %
   de los cambios de un byte de buffer y menos del 10 % de los de una variable; en el medio no hay
   nada. En Dynamite Dan, que dibuja directo en la pantalla, ninguna pasa del 70 %.
5. **Las variables dudosas se caen solas en la prueba del par.** En Dynamite Dan la prueba por columna
   dejaba pasar raspando al contador del salto y a sus copias (C876, CFCB, DA87). Ninguna tiene una
   pareja de fila con la que nombrar una caja, y no llegan a par.
6. **La lista de lecturas tiene que admitir rectas en los dos sentidos y con cualquier corrimiento.**
   La Y de Dizzy (E76F, que no figuraba en `verdad.json`) solo apareció así.

Lo que se probó y no sirve:

- **Descartar la pila por zona de memoria:** en Dizzy el SP pasea de 5BF5 a FFEE y la zona se lleva
  puesta la X.
- **Ventanas de tiempo en cuadros** ("cambia hasta 3 cuadros después de la tecla"): dependen de cuánto
  dura la vuelta de cada juego.
- **Elegir por puntaje entre miles de candidatas:** funcionó en JSW y DD, pero con cortes puestos a
  mano (0,25, la mitad de los pasos, 25 cuadros) y con el 30 % de la grabación ya elegía mal en DD.
- **Que una variable "se prediga sola"** como descarte general: la Y del personaje se predice sola en
  el 91 % de sus cambios (el salto es una curva fija), casi igual que un guardián.

## La idea, en una definición

> Las coordenadas del personaje son las variables que **dicen dónde cambia la pantalla** y que
> **las teclas gobiernan**.

Las dos cosas se observan sin seguir el flujo de datos. Todo lo demás del plan son descartes que
achican la búsqueda, le ponen nombre a cada variable que no es y dejan explicadas las excepciones.

```
grabación ──► línea de tiempo (una muestra por tic: teclas + cambios de memoria y pantalla)
                 │
                 ├─ copias de la pantalla ─────────────► fuera
                 ├─ relojes, contadores, ciclos ───────► fuera, con su nombre
                 ├─ la pantalla cambia donde dice ─────► variables de columna y de fila, con su lectura
                 │        └─ dos de ellas nombran una caja ─► pares: todo lo que se mueve en pantalla
                 │                 └─ las teclas lo gobiernan ─► el personaje
                 └─ lo que cambia al redibujar todo ───► cambios de sala, variable de sala, fichas de enemigos
```

## El catálogo: qué clases de variables hay y cómo se reconoce cada una

Es la parte que pediste analizar. Las variables de un juego de plataformas caen en pocas clases, y
cada una deja una marca propia en la línea de tiempo. La columna "prueba" dice la relación exacta que
la reconoce. "Medido" quiere decir que la relación se vio en las grabaciones; "hipótesis", que falta
medirla; "zx-lift" indica que ya existe una técnica parecida allá, sobre otros datos.

**No son variables del juego**

| clase | ejemplo | prueba | estado |
|---|---|---|---|
| nunca cambia (código, gráficos, tablas) | — | ningún cambio entre tics | trivial |
| copia de la pantalla | JSW 6000–7FFF | cada cambio aparece con el mismo valor en un byte fijo de la pantalla, en ese tic o el siguiente | medido |
| pila | — | por debajo del SP de la muestra es basura; no se descarta por zona | hipótesis |
| trabajo interno de una vuelta | contadores de bucle | al muestrear por tic se ven quietos | sale solo |

**Relojes y contadores: se mueven solos**

| clase | ejemplo | prueba | estado |
|---|---|---|---|
| contador de vueltas | JSW 85CB | cambia en todos los tics con el mismo paso | medido |
| diente de sierra | JSW 85D5, DD C876 | paso constante y, después de cada caída, siempre el mismo valor | medido a mano |
| cuenta regresiva | DD C87C (−2 por tic) | solo baja con paso fijo; sube de golpe en un evento | visto en un tramo |
| ciclo (animación, parpadeo) | — | repite la misma secuencia con período fijo | hipótesis |
| azar | — | toma los 256 valores sin paso dominante | zx-lift (`random`) |

**Marcador y progreso**

| clase | ejemplo | prueba | estado |
|---|---|---|---|
| dígitos del puntaje | — | un dígito vuelve a cero exactamente las veces que su vecino avanza | zx-lift (`DigitCascade`) |
| vidas | JSW 85CC | baja de a uno, solo en los tics de muerte | zx-lift (`ExhaustingCounter`) |
| banderas de una sola vez (objetos juntados) | — | dos valores; cambia y no vuelve | zx-lift (`flag`) |

**El mundo**

| clase | ejemplo | prueba | estado |
|---|---|---|---|
| número de sala | JSW 8420, DD CFCA | cada cambio suyo va junto a un redibujo de toda la pantalla (en ese tic o el siguiente) y a un salto de la coordenada del personaje de un borde al otro | hipótesis |
| datos de la sala | JSW 8000–81FF | sus vecinas cambian en bloque en esos mismos tics | hipótesis |
| coordenada de un enemigo u objeto | JSW 8102 y 8103 | forma par en pantalla; ninguna tecla la gobierna | medido |
| otros campos de la misma ficha | JSW: fichas de 8 bytes | está a la misma distancia de una coordenada probada en todas las fichas | hipótesis |

**El personaje: lo que las teclas gobiernan**

| clase | ejemplo | prueba | estado |
|---|---|---|---|
| X | JSW 85D3, DD C873, Dizzy E76D | forma par en pantalla y una tecla la manda para un lado y otra para el otro | medido |
| Y | JSW 85CF, DD C872, Dizzy E76F | es la pareja en pantalla de esa X; además una tecla la pone en marcha | medido |
| parte fina de una coordenada | DD C875 (0 a 3) sobre C873 | da la vuelta exactamente cuando la gruesa avanza un paso | medido a mano |
| hacia dónde mira | JSW 85D0, DD bit 2 de C875 | dos valores; cambia solo al arrancar una tecla de dirección | hipótesis |
| contador y estado del salto | JSW 85D5, DD C876 y DA87 | diente de sierra que arranca con la tecla de salto | medido |
| copia o cuenta de otra variable | DD CFCB sobre DA87; Dizzy E76E = E76D | cada vez que cambia, su fuente cambió en ese tic o el anterior, y el valor de la fuente fija el suyo | medido |
| espejo de las teclas | — | su valor depende solo de las teclas de ese tic | hipótesis |
| resto de la ficha del personaje | JSW 85CB–85E2 | tramo de variables vivas pegadas a la X, entre posiciones que nunca cambian | zx-lift (`LiveRecord`) |

Lo que no entra en ninguna clase queda AMBIGUO y se informa. No se fuerza un nombre.

**Qué clases hacen falta para encontrar la X y la Y.** Solo cuatro: copia de la pantalla, variable de
columna o de fila, par y gobernada por teclas. Las demás sirven para tres cosas: que la búsqueda cueste
menos, que el informe diga por qué cayó cada candidata y que las excepciones de las pruebas exactas
queden explicadas (por ejemplo, "en este tic la pantalla no cambió ahí porque se estaba cambiando de
sala"). Por eso entran después, de a una, cuando el banco muestre que alguna hace falta.

## Las técnicas y cómo se realimentan

Cada técnica lee la línea de tiempo y la pizarra de la vuelta anterior, y deja hechos con su prueba
(probado, ambiguo o refutado) y sus números. Los descartes también son hechos: así el informe puede
decir por qué cayó cada candidata. Los nombres van en inglés, como en zx-lift.

| técnica | qué lee de la pizarra | qué deja | etapa |
|---|---|---|---|
| `ScreenCopies` | nada | qué posiciones son copia de la pantalla | B |
| `Redraws` | nada | los tics donde se redibuja todo (hechos en el tiempo) | B |
| `ScreenAxis` | copias, redibujos | variables de columna y de fila, con su recta y su caja | B |
| `OnScreenPairs` | variables de columna y de fila | pares: lo que se mueve en pantalla | B |
| `GovernedByKeys` | pares | qué tecla manda cada variable de un par, o la pone en marcha | B |
| `PlayerPosition` | pares, teclas, derivadas, partes finas | la X y la Y del personaje | B |
| `Autonomous` | cambios de sala | relojes, dientes de sierra, cuentas regresivas, ciclos | D |
| `DerivedCells` | variables de columna y de fila | qué variable es copia o cuenta de cuál | D |
| `CarriedParts` | pares | parte fina y parte gruesa de una coordenada | D |
| `RoomChanges` y `RoomCell` | redibujos, personaje | cambios de sala y la variable de sala | E |
| `EntityRecords` | pares, cambios de sala | las fichas de los enemigos y su tamaño | E |
| `MovedByKeys` (ya existe, por flujo de datos) | nada | un testigo aparte de qué mueve cada tecla | opcional |

**Qué pasa en cada vuelta del punto fijo:**

1. **Primera vuelta.** La pizarra está vacía. Corren las que solo miran la línea de tiempo: copias de
   la pantalla y redibujos. `ScreenAxis` corre con lo que hay y deja variables de columna y de fila
   todavía ambiguas, porque algunos de sus cambios caen en tics que nadie explicó.
2. **Segunda vuelta.** `ScreenAxis` ya sabe qué es copia de la pantalla y qué tics son redibujos: los
   saca de la cuenta y sus hechos pasan a probados. `OnScreenPairs` arma los pares.
3. **Tercera vuelta.** `GovernedByKeys` mide las teclas solo sobre las variables de los pares, que son
   unas pocas decenas. `PlayerPosition` elige el par gobernado.
4. **Cuarta vuelta.** Con el personaje conocido, `RoomChanges` distingue un cambio de sala (la X salta
   de un borde al otro) de una muerte o un cartel. Con los cambios de sala, `Autonomous` puede exigir
   que un guardián se prediga solo al 100 % dentro de cada sala, y las pruebas de pantalla pueden
   explicar sus últimas excepciones.
5. **Vuelta siguiente:** no cambia nada. Punto fijo.

El motor ya da lo que esto necesita, y está verificado en el código de `zx-method`: la pizarra se
rehace en cada vuelta, las técnicas que no la consultan no se vuelven a correr, los hechos pueden ser
sobre memoria o sobre tiempo (`Fact.inTime`), cada umbral lleva su razón (`Knob`) y hay invariantes
que revisan cada pizarra.

## Qué quiere decir "determinístico" acá

Tres reglas, para que no vuelvan los cortes ajustados a mano:

1. **Una prueba exacta se cumple en todas las muestras.** Si falla en algunas, cada falla tiene que
   quedar explicada por un hecho en el tiempo (un redibujo, un cambio de sala). Si queda una sola sin
   explicar, el hecho es ambiguo, no probado.
2. **Con pocas muestras no se afirma nada.** Menos de 20 cambios deja el hecho ambiguo por falta de
   datos; no lo refuta.
3. **Las comparaciones se hacen solo entre hechos ya probados.** "El par que las teclas gobiernan" se
   decide entre media docena de pares, y el informe muestra el segundo. Si el segundo queda cerca,
   el resultado es ambiguo (dos jugadores, o un enemigo que persigue).

Números que quedan, cada uno declarado con su razón:

| número | para qué | cómo se piensa sacar |
|---|---|---|
| 20 muestras mínimas | no afirmar con casualidades | queda; es el mismo tipo de piso que `ValuePlane` de zx-lift (ahí son 4 cambios) |
| más de 1.024 bytes de pantalla cambiados = redibujo | no contar esos tics en las pruebas | cambiarlo por "se reescribieron los datos de la sala", que sale del punto fijo |
| pendientes de la recta: ±1/8 a ±8, en potencias de dos | la lista de lecturas | es de la máquina: la pantalla mide 32 por 192 y los juegos escalan con desplazamientos |
| lejanía del control: una caja de distancia | medir cuánto cambia la pantalla en otro lado | sale del tamaño de la caja medida, no se elige |

El banco informa, para cada número, la distancia que quedó entre lo aceptado y lo rechazado en cada
juego. Un número cuya distancia se achica en algún juego es el próximo que se cambia por una relación.

## La captura rápida: la línea de tiempo

**Qué guarda:** la imagen inicial de la memoria y, por cada tic, las teclas que el juego leyó (45 bits:
40 del teclado y 5 de Kempston, como `InputsSeen`), el número de cuadro, y las posiciones de 4000 a
FFFF que cambiaron con su valor nuevo. La pantalla va incluida porque es memoria.

**Cómo se arma:** se reproduce la grabación una sola vez con `RzxSession` sobre el núcleo generado,
como hace `WholeRecordingTime` (JSW entera en 5,4 s). No hace falta tocar el núcleo: las lecturas de
teclado pasan por el reproductor (`RZXPlayerIO.addInListener`) y la memoria se lee cuando el juego
llega a su lectura de teclado del bucle principal.

**El reloj.** Una pasada previa de unos segundos cuenta en qué lugares del código se lee el teclado. La
regla propuesta: el lugar en RAM presente en más cuadros marca el tic; como mucho un tic por cuadro;
una vuelta sin cambios de memoria no cuenta; si el juego solo lee el teclado desde la ROM, el tic es
el cuadro. En las sondas el lugar lo pasé a mano (JSW 8AAE, DD C83C, Dizzy E56C): la regla
automática hay que verificarla en el banco.

**Dónde va el código:**

- El contrato va en `zx-method`, como un puerto más de `Capture`, al lado de `values()`. No va en
  `Trace` porque `Trace` es la traza de instrucciones del flujo de datos, y esto es otra observación,
  mucho más barata. La línea de tiempo también puede contestar `values()`, así `ValuePlane` de zx-lift
  podría correr sobre ella sin cambios.
- El que la arma va en `zx-trace`, junto a `Z80Replay`, que es donde vive todo lo que convierte una
  grabación en captura. `zx-trace` ya depende del módulo `rzx`, donde está `RzxSession`. El núcleo
  generado hoy es dependencia solo de los tests de `rzx`: los tests de `zx-trace` lo necesitan igual,
  y dentro de la aplicación lo pone la máquina.
- `RzxSession` necesita un acceso público para escuchar las lecturas de puerto. Hoy la sonda lo saca
  por reflexión.
- La decodificación de teclas queda con un solo dueño. Hoy está tres veces: `InputsSeen`,
  `MovedByKeys.KEYS` y la sonda.

## El banco: pruebas intermedias en segundos

- **Líneas de tiempo guardadas.** Cada grabación se vuelca una vez (10 s, 2 a 20 MB) y queda en disco
  con la huella del archivo y la versión del formato. El plan anterior decía "sin caché"; con las
  técnicas cambiando seguido, reproducir cada vez es lo que más pesa.
- **Una corrida del motor por juego sobre lo guardado.** Hoy la sonda tarda de 4 a 11 s por juego sin
  optimizar. Objetivo: 30 juegos en menos de 3 minutos, uno por vez en la misma JVM (la máquina
  tiene 6,7 GB).
- **Tablero por juego**, comparado con el de la corrida anterior: ¿encontró el reloj?, ¿cuántos pares?,
  ¿personaje probado, ambiguo o ninguno?, ¿coincide con la verdad?
- **Hoja de verificación a ojo.** Para los juegos sin verdad, una imagen con una docena de momentos de
  la partida y la caja dibujada donde la pizarra dice que está el personaje. Mirarla lleva segundos,
  y lo comprobado entra en `verdad.json` con esa fuente.
- **Líneas de tiempo escritas a mano para los tests.** Cada técnica tiene su test chico, y cada caso
  raro que aparezca en un juego entra primero como test rojo.
- **Con qué juegos.** Primero los tres con verdad. Después plataformas de pantalla fija que ya están
  en el disco: Manic Miner, Dynamite Dan II, Everyone's a Wally, Monty on the Run, Abu Simbel,
  Sir Fred, Saboteur, Bruce Lee, Exolon, Equinox, Jack the Nipper II, Three Weeks in Paradise y Rex.
  Para la racha de diez, el archivo grande de grabaciones (`rzx-archive`, unas 1.177 entradas).

## Etapas

Una etapa no empieza hasta que la anterior cumplió su salida.

| etapa | qué | salida |
|---|---|---|
| A | la línea de tiempo y el reloj | las tres grabaciones se vuelcan en menos de 15 s, dos veces dan el mismo archivo, y dan los tics medidos (21.686, 20.863 y 8.029) |
| B | el núcleo exacto: las seis técnicas marcadas B y su escenario | JSW, DD y Dizzy dan X e Y probadas e iguales a la verdad, en menos de 10 s por juego; la Y de Dizzy entra en `verdad.json` después de verla en la hoja |
| C | el banco: lista de juegos, líneas guardadas, tablero y hoja a ojo | tablero de al menos 12 juegos, con cada falla clasificada por causa |
| D | los descartes del catálogo, en el orden que pida el tablero | cada técnica nueva entra con su test rojo y mejora algún juego sin empeorar otro |
| E | sala, salidas y fichas de enemigos desde la misma línea de tiempo | en los tres juegos con verdad, la variable de sala probada coincide con `verdad.json` |
| F | el plugin en vivo usa los hechos | jugando JSW, DD y Dizzy, el mapa sigue al personaje con las variables probadas |
| G | cierre | diez juegos nuevos seguidos sin tocar técnicas |

Reglas de las iteraciones, las mismas del plan grande: sin perillas por juego, un caso raro entra como
test antes que como arreglo, y el tablero se compara juego por juego.

## Qué pasa con el código que hay

| archivo | líneas | destino |
|---|---|---|
| `PlaceFlow` (zx-trace) | 295 | se borra en la etapa B: era el seguimiento del dibujo por flujo de datos. Con él salen `Trace.Placed`, `placements()` y `madeOf()` |
| `PlacedOnScreen` (zx-map-techniques) | 162 | pasa a ser `ScreenAxis` sobre la línea de tiempo; conserva la geometría de la pantalla, que sigue con un solo dueño |
| `KeyFlow`, `InstructionEffects`, `KeyTrace`, `KeyedTrace`, `MovedByKeys` | 1.121 | quedan como testigo opcional por flujo de datos; no se les agregan casos especiales |
| `PlayerVariable` (tools/map) | 441 | en la etapa F pasa a seguir las variables probadas; se van sus 11 constantes ajustadas a mano |
| `RoomVariable` (tools/map) | 297 | en la etapa E recibe la variable de sala probada como testigo |
| `InputsSeen` (tools/map) | 91 | sigue: es quien ve las teclas jugando en vivo |

En la etapa B el neto va a ser positivo: sale `PlaceFlow` con lo que arrastra y entran la línea de
tiempo y seis técnicas. Baja en la etapa F, cuando `PlayerVariable` deja de detectar y solo sigue. Se
informa con cada commit.

## Riesgos y cómo se ven a tiempo

| riesgo | dónde aparece | qué se hace |
|---|---|---|
| el juego no lee el teclado en su bucle (lo hace la ROM en la interrupción, o usa solo joystick) | etapa C | el tic pasa a ser el cuadro; si las pruebas pierden exactitud, se prueba otro reloj: el contador de vueltas del propio juego |
| el lugar elegido para el tic no es una vez por vuelta | etapa A y C | el tablero muestra cuántos cuadros dura cada tic; un reloj bueno da una duración casi fija |
| pantallas muy movidas (fondos animados grandes) | etapa C | la prueba por eje pierde fuerza y decide la del par; los juegos con scroll quedan fuera |
| el personaje guarda la posición de otra forma (16 bits, dirección de pantalla, punto fijo) | etapa C y D | una lectura más en la lista o `CarriedParts`; cada una con su test |
| un enemigo que persigue al jugador parece gobernado por las teclas | etapa C | se informa el segundo par; si queda cerca, ambiguo |
| el personaje no salta en la grabación | etapa C | la Y sale igual, por ser la pareja de la X |
| juegos de 128K: la misma dirección es otro banco | etapa C | quedan fuera por ahora; después se guarda el banco paginado en cada tic |
| en vivo, tomar la muestra al leer el teclado sobre el núcleo que tenga puesto el usuario | etapa F | verificar que `InputsSeen` puede avisar en ese momento; si no, muestra por cuadro con el reloj deducido |

## Lo que no se verificó

- La regla automática para elegir el reloj. En las sondas el lugar se eligió a mano mirando el conteo.
- La Y de Dizzy contra una fuente independiente. Sale de esta misma prueba (100 % de 835 cambios) y
  de que está pegada a la X, cada una con su copia al lado.
- `GovernedByKeys` medida en tics y sobre la lectura (el paso de la columna, no del byte). Los números
  de teclas de la tabla son por cuadros o con ventanas pensadas para cuadros; en tics deberían mejorar.
- Los pares en Dizzy, porque la sonda todavía no usa la recta libre en la prueba conjunta.
- Las técnicas de las etapas D y E: lo que figura como "hipótesis", "medido a mano" o "visto en un
  tramo" en el catálogo. En particular, que el número de sala cambie siempre junto a un redibujo.
- Que el núcleo generado esté disponible donde corre el plugin y no solo en los tests de `rzx`.
- Ningún juego fuera de los tres.

## Decisiones que hacen falta antes de empezar

1. **Que la línea de tiempo sea un puerto nuevo de `Capture`** y no parte de `Trace`. Lo recomiendo:
   es otra observación, y así las técnicas de valores no cargan con la traza de instrucciones.
2. **Guardar las líneas de tiempo en disco en el banco.** Lo recomiendo; cambia el "sin caché" del
   plan grande.
3. **Qué hacer con el flujo de datos de teclas** (`KeyFlow` y `MovedByKeys`, 1.121 líneas con sus
   ayudantes). Recomiendo dejarlo como testigo opcional y no extenderlo. La otra opción es borrarlo
   cuando la etapa B pase en los tres juegos.
4. **Borrar `PlaceFlow` en la etapa B.** Lo recomiendo: es lo que no cerró.

## Fuera de este plan

- Juegos con scroll, isométricos o de otra vista.
- Saber qué gráfico es cada dibujo. Eso es el taint de zx-lift, que sigue allá.
- Extender el flujo de datos de teclas a más juegos.

## Tablero del banco, 24 de noviembre de 2026 (etapas A, B y C hechas)

Dieciséis plataformas de pantalla fija, con las seis técnicas del núcleo y sin tocar nada por juego.
La tabla completa está en `doc/banco/coordenadas-2026-11-24.tsv`. Con las líneas de tiempo guardadas
el banco entero tarda 34 segundos; la primera vez, que las arma, 285.

| resultado | juegos | qué falta |
|---|---|---|
| probado y correcto | Jet Set Willy, Dynamite Dan, Dizzy, Sir Fred, Equinox | nada |
| variables correctas, hecho ambiguo | Manic Miner, Abu Simbel, Bruce Lee | la pantalla no sigue al par en algunos cambios: hay que explicar esas fallas |
| variables correctas, hecho ambiguo | Monty on the Run, Exolon | otro par está gobernado casi igual: seguramente una copia de la posición (`DerivedCells`) |
| candidato equivocado, marcado ambiguo | Everyone's a Wally, Jack the Nipper II | Wally tiene cinco personajes y un minijuego; en Jack la caja cae fuera de la pantalla |
| nada | Dynamite Dan II, Saboteur, Rex, Three Weeks in Paradise | sin mirar. Three Weeks no lee el teclado desde RAM y quedó con el cuadro como reloj |

Ningún hecho probado resultó falso. Lo correcto se comprobó con `verdad.json` (JSW, Dynamite Dan) o
mirando la hoja de doce momentos de cada juego, y quedó anotado en `verdad.json` con esa fuente.

## Primera vuelta de la etapa D (24 de noviembre, tablero en `doc/banco/coordenadas-2026-11-24b.tsv`)

Lo que se miró: los cinco juegos con las variables correctas y el hecho ambiguo.

- **Las fallas eran pocas y casi todas dibujo que llega tarde.** Manic Miner 1 de 7.063, Abu Simbel 9 de
  8.505, Monty 4 de 15.593, Exolon 3 de 25.248, Bruce Lee 30 de 2.755. Ahora el par espera al dibujo
  mientras el lugar no vuelva a moverse (hasta 8 tics), y no solo "ese tic o el siguiente".
- **Hay celdas hermanas que llevan la misma posición un tic antes o después:** a dónde va el personaje
  (Sir Fred 8498, Bruce Lee CCAB y CCAC, Abu Simbel 9786) o dónde estaba (Monty FF02). Dos reglas
  nuevas: entre dos pares que comparten una celda gana el que la pantalla sigue antes, y `DerivedCells`
  reconoce la celda que solo toma valores que otra ya tenía, para que no cuente como "siguiente par".
  La hoja a ojo no distingue una hermana de la otra, y `verdad.json` las acepta (`jugador_tambien`).

| resultado | antes | ahora |
|---|---|---|
| probado y correcto | JSW, Dynamite Dan, Dizzy, Sir Fred, Equinox | los mismos y Abu Simbel |
| variables correctas, hecho ambiguo | Manic Miner, Abu Simbel, Bruce Lee, Monty, Exolon | Manic Miner, Bruce Lee, Monty, Exolon |
| candidato sin comprobar, ambiguo | Wally, Jack the Nipper II | los mismos, Dynamite Dan II y Rex |
| nada | Dynamite Dan II, Saboteur, Rex, Three Weeks | Saboteur, Three Weeks |

Sigue sin haber un probado falso. Lo que queda en los cuatro correctos y ambiguos son fallas sueltas sin
explicar (1 en Manic Miner) y, en Exolon, otro par gobernado casi igual que no es copia.

## Segunda vuelta de la etapa D (24 de noviembre, tablero en `doc/banco/coordenadas-2026-11-24c.tsv`)

- **Lo que un personaje tira no es el personaje.** En Exolon el otro par gobernado eran las balas: la
  tecla de disparo las pone en marcha. El personaje es el par cuya columna una tecla manda para un lado
  y otra para el otro; "la pone en marcha" solo cuenta donde nada en pantalla se camina.
- **El paso que nunca se dibujó.** Un cambio que la pantalla no muestra y después del cual el lugar
  salta más lejos que el tamaño del dibujo no se cuenta contra el par, y se informa aparte.
- **Dynamite Dan II** da ahora las variables correctas (5BE9 y 5BEA, comprobadas en la hoja). **Rex** da
  un candidato que en la hoja parece correcto (A019 y A0B0), sin anotar todavía como verdad.
  **Everyone's a Wally** sigue mal: la caja sigue un objeto de un minijuego.

Fallas que quedan sin explicar en los pares correctos: Manic Miner 1 de 7.063, Exolon 3 de 25.248,
Monty 4 de 15.593, Bruce Lee 5 de 2.834, Dynamite Dan II 49 de 8.028. En la de Manic Miner, Willy camina
normalmente y durante cuatro tics no cambia ningún pixel en su caja; no se sabe por qué.

| resultado | juegos |
|---|---|
| probado y correcto (6) | JSW, Dynamite Dan, Dizzy, Sir Fred, Equinox, Abu Simbel |
| variables correctas, hecho ambiguo (5) | Manic Miner, Bruce Lee, Monty, Exolon, Dynamite Dan II |
| candidato que parece correcto, sin anotar (1) | Rex |
| candidato equivocado, marcado ambiguo (2) | Everyone's a Wally, Jack the Nipper II |
| nada (2) | Saboteur, Three Weeks in Paradise |

## Tolerancia decidida (24 de noviembre, tablero en `doc/banco/coordenadas-2026-11-24d.tsv`)

Fernando decidió aceptar una tolerancia: un par sigue probado si la pantalla no lo acompaña en hasta 1 de
cada 1.000 cambios (`unshown.most` en `OnScreenPairs`, con su razón). Con eso pasan a probados Manic Miner
y Monty: ocho probados, todos correctos. Siguen ambiguos Bruce Lee (5 en 2.834), Dynamite Dan II (49 en
8.028) y Exolon (las balas quedan a menos del doble de gobernadas). Rex quedó comprobado en la hoja
ampliada y anotado en `verdad.json`.

Los dos que no dan nada, y por qué:

- **Three Weeks in Paradise** lee el teclado solo desde la ROM, así que su reloj cae al cuadro de video, y
  por cuadro ninguna variable llega al 90 % en la prueba de pantalla (lo mismo que se midió en JSW). Le
  falta otro reloj.
- **Saboteur** tiene 234 tics de redibujo en 7.345 y un personaje grande: salen 7 variables de columna y
  106 de fila, pero ningún par. Sin mirar todavía.

## Los mapas con las coordenadas deducidas (24 de noviembre, `doc/banco/coordenadas-con-mapas-2026-11-24.tsv`)

Se adelantó la conexión de la etapa F: `PlayerVariable.told` recibe la columna y la fila de pantalla del
personaje, leídas de las variables que dejó la pizarra, y el armador de mapas del plugin (`Mapper`,
`RoomVariable`, `Rooms`) hace el resto como siempre. El banco lo corre con `-Dcoordenadas.mapas=true`
(7 minutos los dieciséis) y deja un mapa por juego en `target/banco-coordenadas/mapa-*.png`.

| juego | salas | caminos votados | no dibujados como se votaron |
|---|---|---|---|
| Jet Set Willy | 59 | 63 | 2 |
| Dynamite Dan | 34 | 38 | 2 |
| Dizzy (grabación corta) | 5 | 3 | 0 |
| Manic Miner | 20 | 11 | 1 |
| Monty on the Run | 45 | 17 | 3 |
| Abu Simbel Profanation | 44 | 42 | 5 |
| Sir Fred | 16 | 13 | 0 |
| Bruce Lee | 23 | 13 | 1 |
| Exolon | 124 | 109 | 11 |
| Equinox | 128 | 124 | 3 |
| Rex | 28 | 11 | 2 |
| Dynamite Dan II | 1 | 0 | 0 |

Dynamite Dan II no arma mapa: el detector de sala del plugin no encontró ninguna memoria de sala (0 bytes).
Que las salas estén donde el juego las pone solo se miró a ojo en Jet Set Willy, Sir Fred y Abu Simbel; no
hay verdad de disposición para comparar salvo la de JSW y Dynamite Dan en los tests viejos del mapa.

## El mapa por los saltos del personaje, sin memoria de sala (24 de noviembre)

Fernando miró los mapas del armador del plugin y la mayoría están mal: solo Jet Set Willy y Dynamite Dan
salen bien. Propuso no depender del número de sala: si la coordenada pasa del máximo al mínimo, se cambió
de sala y se sabe hacia dónde; si la pantalla se redibuja sin ese salto, es un teletransporte o una muerte.

Probado en el banco (`byLeaps`, sobre la línea de tiempo, segundos por juego; tabla en
`doc/banco/coordenadas-por-saltos-2026-11-24.tsv`):

1. **Salida por un lado:** la columna o la fila salta de una punta de su rango a la otra y la pantalla se
   redibuja cerca. La sala nueva es la casilla de al lado.
2. **Redibujo sin salto:** no dice lado. La sala es la casilla cuya imagen coincide con la nueva (muerte,
   vuelta a una sala conocida) o, si ninguna coincide, la primera de un bloque nuevo.
3. **La imagen manda también al entrar por un lado:** si la sala a la que se llegó es igual a una conocida
   en otra casilla, es esa. Sin esto Abu Simbel repetía cuatro salas en una columna.

Comparado con maps.speccy.cz: **Sir Fred** queda bien (las salas visitadas en el orden de la referencia;
el mundo da la vuelta y un tramo aparece del otro lado). **Abu Simbel** queda con el ancho correcto (5
salas) y sin repeticiones, pero partido en 5 bloques que no se sabe cómo unir. Los demás no se compararon.

Falta: unir bloques, comparar los otros juegos con la referencia, y pasar esto de la prueba del banco a
técnicas (`RoomChanges`) y al armador del plugin. Dos números puestos a mano en la prueba: una imagen es
la misma sala si coinciden 4 de cada 5 bytes dibujados, y una estadía de menos de 5 tics no cuenta.

### Tres arreglos que propuso Fernando al mapa por saltos (tabla en `doc/banco/coordenadas-por-saltos-2026-11-24b.tsv`)

1. **Recorte por la zona de juego.** La zona sale de hasta dónde llega el personaje en toda la partida
   (columna y fila mínimas y máximas, más el tamaño de su dibujo, redondeado a celdas de 8 píxeles). Cada
   casilla se dibuja recortada a esa zona, y las salas se comparan solo ahí: el puntaje y los tableros ya
   no hacen distinta a una misma sala. Medido: Equinox filas 48..191, Dizzy 64..167, Bruce Lee 16..183.
2. **Cambio de nivel.** Si se entra por un lado a una casilla que ya tiene otra sala, se abre un bloque
   aparte en vez de pisarla. Equinox queda con un bloque por nivel, cada uno continuo por dentro.
3. **Enganche.** Si entrando por un lado desde un bloque se llega a una sala conocida en otro, el bloque
   entero se corre para encajar, siempre que no choque con salas distintas.

Para la 2 hizo falta medir cuánto se parecen dos imágenes de la misma sala: entre 0,52 y 0,80 de los bytes
dibujados (guardianes en otro lugar, objetos juntados), contra 0,00 a 0,28 de salas distintas en JSW y
Dynamite Dan. El corte quedó en 0,40. En todo el banco hay choques hasta 0,37, así que el margen es fino.

| juego | bloques antes | bloques ahora |
|---|---|---|
| Bruce Lee | 9 | 4 |
| Abu Simbel | 5 | 4 |
| Monty on the Run | 5 | 7 |
| Equinox | 17 | 17, ya sin mezclar niveles |
| Jet Set Willy | 1 | 3 |
| Dynamite Dan | 2 | 3 |
| Sir Fred | 1 | 2 |

JSW, Dynamite Dan y Sir Fred pierden un poco: ahí una casilla ocupada por otra sala parte el mapa donde
antes quedaba unido (JSW tiene salas que no encajan en una grilla). Mirados a ojo: Bruce Lee y Equinox.
