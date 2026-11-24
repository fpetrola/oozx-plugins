#!/bin/sh
# Mira armarse el mapa de una grabacion: ./ver-el-mapa.sh partida.rzx [carpeta para dejar fotos en vez de abrir la ventana]
# Corre como los tests: sin plugins y con target/home como carpeta de usuario, asi no toca la configuracion real de oozx.
# La primera vez compila y arma el classpath con lo de este repositorio (tarda un minuto); borrar target/classpath.txt lo rehace.
here="$(cd "$(dirname "$0")" && pwd)"
recording="$(realpath "$1")"; shift
cd "$here/../.." || exit 1
[ -f tools/map/target/classpath.txt ] || mvn -q -o test-compile dependency:build-classpath -pl tools/map -am -Dmdep.includeScope=test -Dmdep.outputFile="$here/target/classpath.txt" || exit 1
cd "$here" && exec java -Xmx3g -Doozx.plugins=off -Duser.home="$here/target/home" -cp "target/test-classes:target/classes:$(cat target/classpath.txt)" com.fpetrola.oozx.speccy.tools.map.WatchTheMapBeingMade "$recording" "$@"
