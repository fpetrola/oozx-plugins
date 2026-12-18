## Phase FK3 Complete: Control indirecto

Un `JP (HL)`/`(IX)`/`(IY)` cuyo registro lleva la tecla abre tramo de decisión.

**Files created/changed:**
- libs/zx-trace/src/main/java/com/fpetrola/z80/analysis/KeyFlow.java
- libs/zx-trace/src/test/java/com/fpetrola/z80/analysis/MovedByKeysTest.java

**Medición:** fk3: X 19/26, Y 20/25, igual que fk2b (las Y de King's Valley, Zorro y Horace ya salían con FK1/FK2); +4 sobrantes. Commiteado por decisión de Fernando (mecanismo correcto).

**Review Status:** APPROVED (Fable)

**Git Commit Message:**
feature: el salto por una tabla elegida con la tecla decide (f0311d7)
