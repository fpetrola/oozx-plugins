# Pendiente: la biblioteca no se entera de formatos nuevos

**Problema:** `~/.oozx/library.json` no tiene ningún `.ezx` (ni `.sp`): la carpeta se escaneó cuando el plugin de snapshots
no estaba enchufado y nada vuelve a escanear cuando aparece un formato. Por eso Head Over Heels (y los 25 `.ezx`)
no ofrecen sus colores solos en la ventana de Spec256. Verificado en una copia: escaneado, el `.ezx` de HoH queda
como 0002259 con `carried=[cfg, gf0, gf1, gf7, gfa, gfb, gfx]` y encaja 0,93 con la memoria de `head.rzx`.

**Hoy:** tocar "Look again" en el buscador después de instalar plugins de formatos.

**Opciones (recomendada la 1):**
1. La biblioteca guarda con qué formatos se escaneó; al abrir, si el conjunto cambió, vuelve a escanear en segundo plano.
   Exacta; cambia la forma de library.json (hoy un arreglo) → migración automática.
2. Volver a escanear todo en segundo plano cada vez que se abre el buscador. Simple, pero recorre toda la carpeta.
3. Dejarlo y documentar "Look again".

Detalle menor de la revisión de b15f56d: `SnapshotPayload.opens` devuelve false ante un IOException; mejor true
("no se puede leer ahora" no es "no es un snapshot").

Relación: encaja con el plan el-juego (fase 5, biblioteca).
