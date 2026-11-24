package com.fpetrola.z80.opcodeinfo;

/**
 * La identidad de los CANALES por los que viaja un dato en el Z80: los 23 slots de registro,
 * mas la memoria y la pila. Un canal es "por que medio llego esta dependencia al sitio que
 * la consume", y es la unidad con la que hablan las dos tuberias de analisis: la de traza
 * (que anota por que canal entro cada valor) y la de taint (que propaga procedencia por
 * canal, con su rol V/A/COND).
 *
 * <p>Vivia adentro de Tracer, que es una de las dos tuberias. Eso ponia al reves la
 * dependencia —la tabla de opcodes necesitaba conocer al tracer para nombrar sus canales—
 * y era el unico ciclo que tenia el paquete analysis. Los numeros y el orden son los
 * mismos: CH_NAME se indexa con estas constantes y el volcado de la traza los escribe.
 */
public final class Channels {

  /** slots de procedencia por registro (el ultimo sitio que escribio cada uno). */
  public static final int R_A = 0, R_F = 1, R_B = 2, R_C = 3, R_D = 4, R_E = 5, R_H = 6, R_L = 7,
      R_IXH = 8, R_IXL = 9, R_IYH = 10, R_IYL = 11, R_SP = 12,
      R_AX = 13, R_FX = 14, R_BX = 15, R_CX = 16, R_DX = 17, R_EX = 18, R_HX = 19, R_LX = 20,
      R_I = 21, R_R = 22, REG_SLOTS = 23;

  /** 0..22 = los slots de arriba; MEM = valor leido de memoria; STK = via pop. */
  public static final int CH_MEM = REG_SLOTS, CH_STK = REG_SLOTS + 1, CHANNELS = REG_SLOTS + 2;

  public static final String[] CH_NAME = {
      "A", "F", "B", "C", "D", "E", "H", "L", "IXH", "IXL", "IYH", "IYL", "SP",
      "AX", "FX", "BX", "CX", "DX", "EX", "HX", "LX", "I", "R", "MEM", "STK"};

  private Channels() {
  }
}
