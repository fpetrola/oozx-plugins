## Phase 1 Complete: La interrupción la toman los nueve

Con una grabación RZX, la INT/NMI ahora la atienden las nueve CPUs (máquina + 8 planos) antes de que ninguna ejecute otra instrucción; además, al empezar a seguir, los planos no se quedan con líneas propias viejas.

**Files created/changed:**
- devices/spec256/src/main/java/com/fpetrola/oozx/speccy/devices/spec256/LockstepZ80.java
- devices/spec256/src/test/java/model/tests/devices/NineInStepTest.java
- wiki/plans/rzx-spec256-plan.md (respuestas a las preguntas abiertas)

**Functions created/changed:**
- LockstepZ80.execute()
- LockstepZ80.startFollowing()

**Tests created/changed:**
- aLineHeldUpIsAnsweredByAllNineBeforeAnyOfThemRunsAnotherInstruction
- theInstructionAfterAnEIIsRunByAllNineBeforeTheyAnswer
- aNonMaskableInterruptIsAnsweredByAllNine
- anNMILatchedAsTheFollowersStartIsAnsweredOnceByAllNine
- aLineUpUnderDIAsTheFollowersStartIsNotAnsweredAfterItWentDown
- aHaltedMachineIsWokenWithAllNine

**Review Status:** APPROVED (recomendaciones menores incorporadas). devices/spec256: 73 tests, 0 fallos.

**Git Commit Message:**
fix: la interrupción la toman los nueve a la vez

- LockstepZ80 atiende INT y NMI en los nueve antes de avanzar
- Los planos no heredan líneas al empezar a seguir
- Tests de INT, EI, NMI, HALT y líneas al arrancar
