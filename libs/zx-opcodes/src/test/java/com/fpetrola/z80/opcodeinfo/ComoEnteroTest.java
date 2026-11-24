package com.fpetrola.z80.opcodeinfo;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * El texto del operando inmediato tiene que ser EL NÚMERO, venga envuelto como venga.
 *
 * <p>Este test existe por un agujero real (migración del emulador, T-2): la forma obvia de
 * escribir el helper neutral era apoyarse en {@code toString()}, y cinco de las seis
 * implementaciones de {@code WordNumber} devuelven {@code value + ""} — pero
 * {@code DefaultWordNumberOperation} devuelve {@code getClass().getSimpleName() + ": " + i}.
 * Con esa forma la ecuación de un sitio pasaba de {@code 5} a
 * {@code DefaultWordNumberOperation: 5} sin que nada fallara al compilar y sin que ningún gate
 * lo viera, porque la ecuación viaja al deducido y no a la pantalla.
 *
 * <p>Cuando este módulo pase a `0.0.2-alu`, los casos de {@code WordNumber} se caen solos
 * (el tipo deja de existir) y queda el de {@code Integer}, que es la forma que trae alu.
 */
class ComoEnteroTest {

  @Test
  void elIntegerDeAluDaSuNumero() {
    assertEquals("5", Z80OpcodeInfo.comoEntero(5));
    assertEquals("65535", Z80OpcodeInfo.comoEntero(65535));
  }

  // El caso de las envolturas del fork (IntegerWordNumber y las tres de `se`) se fue con la
  // migracion a `0.0.2-alu`: esos tipos ya no existen. Lo que queda es el Integer que trae alu
  // y el doble de abajo, que es el que protege el contrato de verdad.

  /**
   * El caso que motivó el test: su {@code toString} NO es el número, así que un helper que se
   * apoyara en él devolvería basura acá y sólo acá.
   */
  @Test
  void unaEnvolturaCuyoToStringNoEsElNumeroIGUAL_daElNumero() {
    // replica lo que hace DefaultWordNumberOperation, la sexta implementacion: su toString es
    // getClass().getSimpleName() + ": " + i. Se usa un doble y no la clase real porque es
    // abstracta y su constructor pide un TraceableWordNumber; lo que se protege es el
    // CONTRATO —no leer el numero de toString—, no una clase concreta.
    Object raro = new Object() {
      @SuppressWarnings("unused")
      public int intValue() {
        return 5;
      }

      @Override
      public String toString() {
        return getClass().getSimpleName() + ": 5";
      }
    };
    assertEquals("5", Z80OpcodeInfo.comoEntero(raro));
    assertNotEquals(String.valueOf(raro), Z80OpcodeInfo.comoEntero(raro),
        "si se leyera de toString, aca saldria basura y nadie se enteraria");
  }

  @Test
  void sinValorDevuelveNull() {
    assertNull(Z80OpcodeInfo.comoEntero(null));
    assertNull(Z80OpcodeInfo.comoEntero(new Object()), "sin intValue() no hay numero que dar");
  }
}
