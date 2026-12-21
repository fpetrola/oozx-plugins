# Ventana Spec256: trabajo sin commitear (en pausa)

Sin commitear en devices/spec256: ColoursOfAGame.java (nuevo), Spec256Peripheral.java, Spec256Frame.java,
TheColoursBackOnTest.java y WhichColoursAGameHasTest.java (nuevos).

Hecho: un solo control "Colours" (apagado = procesador normal, también en RZX, se recuerda); volver a encender
(elegir un gfx los enciende; encender a mitad de RZX ajusta a la memoria); servicio ColoursOfAGame
(dentro del snapshot / por nombre / hasta 5 copias / elegido) y lista desplegable en la ventana.
Se quitó de la ventana la vista previa de paleta solamente (inItsColours sigue en el periférico).

Revisión: NEEDS_REVISION (pruebas sin correr por memoria; las nuevas nunca se vieron fallar). Falta:
1. [MAJOR] La ventana pide la lista de gfx cada 250 ms en el hilo de Swing (lee snapshots, lista carpetas,
   pregunta a la biblioteca): calcularla una vez por cambio de juego/elección, fuera del EDT, y que refresh lea la caché.
2. [MAJOR] Prueba en devices/all: RZX sin colores, encenderlos a mitad, y que registros y memoria de la
   máquina coincidan con una reproducción que siguió sin colores.
3. [MINOR] colouredBy: con colores encendidos se rechaza elegir archivo a mitad de RZX, pero encenderlos sí se permite; unificar o documentar.
4. [MINOR] Inline de los delegados besideOf/read/withTheSameName; hasItsOwn sin uso; volatile en loaded/chosen/cameFrom.
5. Mutaciones: quitar `colourless = false` en colouredBy; quitar la línea `again && aRecording` en take.
6. Correr devices/spec256 completo y devices/all -Dtest=ARecordingGoesOnWithoutItsColoursTest,ARecordingFindsItsColoursTest,TheColoursOfAnotherCopyTest.

Ojo: ~/.m2 tiene instalado device-spec256 con este código sin commitear.
Relación: es parte de la fase 2 del plan el-juego (ColoursOfAGame pasa a usar TheGame más adelante).
