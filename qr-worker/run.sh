#!/bin/bash
# Programme autonome : doit rester ouvert pendant la creation de patients.
# Il ecoute RabbitMQ et genere les QR codes dans qrcodes/.
set -e
cd "$(dirname "$0")"
# Compile seulement si les .class sont absents ou plus vieux que les sources.
# Pour forcer une compilation : ./qr-worker/build.sh
if [ ! -f build/classes/qrworker/QrWorkerMain.class ] || [ -n "$(find src -name '*.java' -newer build/classes/qrworker/QrWorkerMain.class)" ]; then
    ./build.sh
else
    echo "qr-worker : classes a jour, compilation ignoree (relancer ./build.sh pour forcer)"
fi
JAVA_BIN="${JAVA_HOME:-/usr/lib/jvm/java-17-openjdk-amd64}/bin"
[ -x "$JAVA_BIN/java" ] || JAVA_BIN="."
JAVA_PREFIX="$JAVA_BIN"
export QR_OUTPUT_DIR="${QR_OUTPUT_DIR:-/home/tsiory/Bureau/programmation/JSP/tomcat/tomcat/webapps/sprint1/qrcodes}"
export QR_MIRROR_DIR="${QR_MIRROR_DIR:-$PWD/../test/WEB-INF/qrcodes}"
exec $JAVA_PREFIX/java -cp "build/classes:lib/*" qrworker.QrWorkerMain "$@"
