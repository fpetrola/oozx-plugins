#!/bin/sh
# Compila el emulador y los plugins de este arbol y deja los jars en ~/.oozx/plugins para probarlos.
# Uso: ./probar-local.sh            (spec256, snapshots, games y map)
#      ./probar-local.sh devices/spec256 tools/map   (solo esos)
here="$(cd "$(dirname "$0")" && pwd)"
oozx="$here/../oozx"
modules="${*:-devices/spec256 devices/snapshots tools/games tools/map}"
# El rol de las cajas por color es un plugin del que dependen spec256 y map: va con cualquiera de los dos.
case " $modules " in *" devices/spec256 "*|*" tools/map "*) modules="libs/coloured-boxes $modules" ;; esac
set -e
echo "== emulador (oozx)"
mvn -q -o -DskipTests install -f "$oozx/pom.xml"
echo "== plugins: $modules"
cd "$here"
mvn -q -o -DskipTests install -pl "$(echo $modules | tr ' ' ',')" -am
mkdir -p "$HOME/.oozx/plugins"
for m in $modules; do
  for jar in "$m"/target/*.jar; do
    case "$jar" in *-tests.jar|*-sources.jar) continue ;; esac
    cp -v "$jar" "$HOME/.oozx/plugins/"
  done
done
echo "Listo: abri el emulador."
