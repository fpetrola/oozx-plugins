## Phase 2 Complete: Separar la base del paso

KeyFlow lleva un segundo juego de etiquetas con solo las teclas del paso; al volver a su propia celda se guarda el paso y no la base. Jack the Nipper 8800 pierde ~1250 escrituras espurias (tecla 6 +603→+17) sin perder ninguna variable SI ni JSW 85D3 / Dynamite Dan C873.

**Files created/changed:**
- libs/zx-trace/src/main/java/com/fpetrola/z80/analysis/KeyFlow.java (+101/−69, neto +32)
- libs/zx-trace/src/test/java/com/fpetrola/z80/analysis/MovedByKeysTest.java (+147)

**Functions created/changed:**
- KeyFlow: `regStep`, `Operand.step`, `arithmetic()` (elección de base), `ripple`, `stepOnly`, `wide`, `owns`, `stretched`, `slice`, `without`, `setReg`, `setMem`, `expire`, `swap`, `load`, `label`; `adds` cubre Add16/Adc16 (sale `commutes`)

**Tests created/changed:**
- aCellLoanedAndPaidBackWithNoDecisionOpenIsNotTheKeysDoing
- aStepOfACellKeepsItsKeyWhenTheBaseCarriedAnotherOne
- aCellAddedToAConstantStillCarriesTheDecisionOfItsStretch
- aCellAddedToAConstantAndStoredInAnotherCellStillCarriesTheKeysOfTheSource
- aPairLoanedAndPaidBackWithNoDecisionOpenIsNotTheKeysDoing
- aStepOfAPairKeepsItsKeyWhenTheBaseCarriedAnotherOne
- aStepKeptInTheAlternateAccumulatorKeepsItsKeyWhenTheBaseCarriedAnotherOne

**Medición:** estricto q0 11/13/9 → q2 11/13/9 (q2b idéntico tras el recorte); hechos 1837 → 1757, `--cambios` vacío (mismas 12 variables).

**Review Status:** APPROVED (tras una revisión menor: recorte y pruebas de 16 bits / EX AF)

**Git Commit Message:** debf83c
```
feature: el paso de una celda se separa de su base

- KeyFlow lleva un segundo juego de etiquetas con solo las del paso
- la base de la aritmética es el operando con origen; CP queda afuera
- al volver a su propia celda se guarda solo el paso, si no las teclas unidas
- slice y without reúnen los cortes de a 8 bits y las teclas vencidas
- pruebas de celda y par prestados, paso con otra base y EX AF,AF'
```
