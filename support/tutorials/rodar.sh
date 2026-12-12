#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/../.."
fx=${JAVAFX_LIB:-/usr/share/openjfx/lib}
[[ -r "$fx/javafx.controls.jar" ]] || { echo 'Informe JAVAFX_LIB com a pasta lib do JavaFX.' >&2; exit 1; }
if command -v javac >/dev/null; then javac_bin=javac
else
    candidatos=(/snap/eclipse/current/plugins/org.eclipse.justj.*/jre/bin/javac)
    javac_bin=${candidatos[0]}
    [[ -x $javac_bin ]] || { echo 'Instale um JDK 21.' >&2; exit 1; }
fi
java_bin="$(dirname "$(readlink -f "$(command -v "$javac_bin")")")/java"
opcoes=(--module-path "$fx" --add-modules javafx.controls)
saida=build-terminal/login
mkdir -p "$saida"
mapfile -d '' fontes < <(find src/br/edu/login -name '*.java' -type f -print0)
"$javac_bin" --release 21 -encoding UTF-8 "${opcoes[@]}" -d "$saida" "${fontes[@]}"
cp -R resources/fonts resources/styles "$saida/"
if [[ ${1:-} == --compilar ]]; then echo 'Sistema de Login: compilação concluída.'; exit 0; fi
jdbc=${MYSQL_CONNECTOR_JAR:-$HOME/Downloads/mysql-connector-j-26.7.0/mysql-connector-j-26.7.0.jar}
[[ -r "$jdbc" ]] || { echo 'Informe MYSQL_CONNECTOR_JAR com o caminho do MySQL Connector/J.' >&2; exit 1; }
exec "$java_bin" "${opcoes[@]}" -cp "$saida:$jdbc" br.edu.login.Main "$@"
