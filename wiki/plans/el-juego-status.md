# El juego: estado

Plan: `wiki/plans/el-juego-plan.md`

## Tabla de estado

| Fase | Objetivo | Estado |
|------|----------|--------|
| 0 | Inventario de consumidores, duplicaciones y firmas públicas usadas por plugins | ✅ Hecho (pendiente commit) |
| 1 | `TheGame`, `KindOfFile`, armador y datos de cada plugin por juego con fuentes enchufables (al lado, adentro, guardado) [cerco] | ⬜ pendiente |
| 2 | Spec256: `ColoursOfAGame` sobre los datos por juego, combo con origen y gfx elegido por juego [plugins] | ⬜ pendiente |
| 3 | Abrir/cargar/openRecording pasan por el juego [cerco] | ⬜ pendiente |
| 4 | Puentes con default para los roles con String; `BesideTheGame` sin estáticos [cerco] | ⬜ pendiente |
| 5 | RzxSession, TheGamesKnown y la huella usan el juego [plugins] | ⬜ pendiente |
| 6 | Buscador, recientes y favoritos guardan y entregan juegos | ⬜ pendiente |
| 7 | Dispositivos reciben el archivo correcto del juego | ⬜ pendiente |
| 7b | Varios medios por juego | ⬜ pendiente |
| 8 | tools/map guarda y lee su JSON como datos por juego [plugins] | ⬜ pendiente |
| 9 | Retirar firmas con String, `Desk.Game` viejo y estáticos [cerco] | ⬜ pendiente |
| 10 | Fuente remota: repo de GitHub con los gfx de Spec256 [plugins] | ⬜ pendiente |

## Pausa (Fernando, 2026-12-21)
Plan en pausa por crédito. Se deja terminar la fase 0 (inventario) y se retoma otro día por la fase 1 (necesita firma cerco).

**Last Action:** Fase 0: inventario en `wiki/plans/el-juego-fase-0-inventario.md` (consumidores, duplicaciones, firmas usadas por plugins publicados, datos guardados, correcciones al plan).

**Next Action:** Que Fernando revise las correcciones del inventario (§5: clave por id de catálogo y no por huella, identidad y foto del rzx como roles, sin gfx global que migrar, fase 7 más chica, `DownloadAndUnzip` como superficie usada) y después arrancar la fase 1.
