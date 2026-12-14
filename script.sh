#!/bin/bash
set -e

# Le javac par defaut est Java 8 : forcer Java 17 s'il est installe,
# sinon la compilation echoue (String.isBlank, jakarta.servlet, ...).
javac_major() { javac -version 2>&1 | grep -oE '[0-9]+' | head -1; }
if [ -x /usr/lib/jvm/java-17-openjdk-amd64/bin/javac ]; then
    if [ -z "${JAVA_HOME:-}" ] || [ "$(javac_major)" -lt 17 ] 2>/dev/null; then
        export JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64
        export PATH="$JAVA_HOME/bin:$PATH"
    fi
fi
echo "Compilation avec : $(javac -version 2>&1) ($JAVA_HOME)"

TOMCAT_HOME="${TOMCAT_HOME:-/home/tsiory/Bureau/programmation/JSP/tomcat/tomcat}"
SERVLET_JAR="$TOMCAT_HOME/lib/servlet-api.jar"
MYSQL_CONNECTOR="web dyn/framework/lib/mysql-connector-j-8.0.31.jar"
TARGET_DIR="$TOMCAT_HOME/webapps/sprint1"
BIN_DIR="bin"

if [ ! -f "$SERVLET_JAR" ]; then
    echo "Erreur : servlet-api.jar introuvable dans $TOMCAT_HOME/lib"
    echo "Définissez une autre installation avec: TOMCAT_HOME=/chemin/vers/tomcat ./script.sh"
    exit 1
fi

if [ ! -f "$MYSQL_CONNECTOR" ]; then
    echo "Erreur : connecteur MySQL introuvable: $MYSQL_CONNECTOR"
    exit 1
fi

rm -rf "$BIN_DIR" framework.jar test/WEB-INF/classes
mkdir -p "$BIN_DIR" test/WEB-INF/classes test/WEB-INF/lib

javac -encoding UTF-8 -parameters -d "$BIN_DIR" -cp "$SERVLET_JAR:framework/lib/servlet-api.jar" \
    framework/src/itu/webdynamique/framework/*.java \
    framework/src/itu/webdynamique/framework/annotation/*.java \
    framework/src/itu/webdynamique/framework/util/*.java
jar -cvf framework.jar -C "$BIN_DIR" .

javac -encoding UTF-8 -parameters -d test/WEB-INF/classes \
    -cp "framework.jar:$SERVLET_JAR:framework/lib/servlet-api.jar:$MYSQL_CONNECTOR:test/WEB-INF/lib/*" \
    test/src/itu/webdynamique/app/model/*.java \
    test/src/itu/webdynamique/app/service/*.java \
    test/src/itu/webdynamique/app/controller/*.java

mkdir -p "$TARGET_DIR/WEB-INF/lib" "$TARGET_DIR/WEB-INF/classes" "$TARGET_DIR/qrcodes"
cp test/WEB-INF/web.xml "$TARGET_DIR/WEB-INF/"
cp -r test/WEB-INF/classes/* "$TARGET_DIR/WEB-INF/classes/"
cp -r test/WEB-INF/views "$TARGET_DIR/WEB-INF/"
cp test/WEB-INF/lib/*.jar "$TARGET_DIR/WEB-INF/lib/"
cp framework.jar "$TARGET_DIR/WEB-INF/lib/"
cp "$MYSQL_CONNECTOR" "$TARGET_DIR/WEB-INF/lib/"

echo "Sprint 1 MySQL deployé dans $TARGET_DIR"
