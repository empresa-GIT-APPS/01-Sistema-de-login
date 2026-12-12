#!/usr/bin/env bash
set -euo pipefail
export LC_ALL=C
umask 077
cd "$(dirname "$0")"
if (( EUID == 0 )); then echo 'Rode com o seu usuário normal, sem sudo no script inteiro.' >&2; exit 1; fi
autorizado=false
if [[ ${1:-} == --autorizado ]]; then autorizado=true; shift; fi
grafico=false
if [[ ${1:-} == --grafico ]]; then grafico=true; shift; fi
if (( $# > 1 )) || [[ $grafico == true && ( $autorizado != true || $# != 0 ) ]]; then
    echo 'Uso: bash database/scripts/configurar-banco.sh [USUARIO_ADMIN]' >&2; exit 2
fi
if [[ $autorizado == false ]]; then
    read -r -p 'Autoriza preparar dbLogin e as tabelas do login? [s/N] ' resp || resp=''
    case "$resp" in s|S|sim|Sim|SIM) ;; *) echo 'Cancelado.'; exit 0 ;; esac
fi
command -v mysql >/dev/null || { echo 'O cliente mysql precisa estar instalado e no PATH.' >&2; exit 1; }
reserva=()
if [[ $grafico == true ]]; then
    [[ -x ${SUDO_ASKPASS:-} ]] || { echo 'A janela gráfica de autorização não está disponível.' >&2; exit 1; }
    [[ -x /usr/bin/mysql ]] || { echo 'O cliente do sistema precisa estar em /usr/bin/mysql.' >&2; exit 1; }
    admin=(sudo -A -k -- /usr/bin/mysql --no-defaults --protocol=SOCKET --user=root)
    reserva=(sudo -A -- /usr/bin/mysql --defaults-file=/etc/mysql/debian.cnf --protocol=SOCKET)
elif (( $# == 1 )); then
    admin=(mysql --protocol=SOCKET -u "$1" -p)
else
    admin=(sudo -- /usr/bin/mysql --no-defaults --protocol=SOCKET --user=root)
    reserva=(sudo -- /usr/bin/mysql --defaults-file=/etc/mysql/debian.cnf --protocol=SOCKET)
fi
dir="$HOME/.config/prosacode"
config="$dir/login.properties"
novo=false
if [[ -e $config ]]; then
    usuario=$(sed -n 's/^user=//p' "$config")
    senha=$(sed -n 's/^password=//p' "$config")
else
    command -v openssl >/dev/null || { echo 'Instale openssl para gerar as credenciais locais.' >&2; exit 1; }
    login=$(openssl rand -hex 5)
    segredo=$(openssl rand -hex 24)
    usuario="login_$login"
    senha="Aa9_$segredo"
    novo=true
fi
[[ $usuario =~ ^login_[0-9a-f]{10}$ && $senha =~ ^Aa9_[0-9a-f]{48}$ ]] || { echo 'Formato de configuração inválido. Nada foi alterado no servidor.' >&2; exit 1; }
consultar_como_app() {
    mysql --defaults-extra-file=<(printf '[client]\nuser=%s\npassword=%s\n' "$usuario" "$senha") \
        --connect-timeout=3 --protocol=TCP -h localhost dbLogin -Nse "$1" >/dev/null 2>&1
}
reparar=false
if [[ $novo == false ]] && ! consultar_como_app 'SELECT 1'; then reparar=true; fi
emitir_sql() {
    printf 'CREATE DATABASE IF NOT EXISTS dbLogin CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;\nUSE dbLogin;\n'
    cat estrutura.sql
    # Corrige uma credencial desatualizada sem repetir a senha de uma conta já válida.
    if [[ $reparar == true ]]; then
        printf "ALTER USER IF EXISTS '%s'@'localhost' IDENTIFIED WITH caching_sha2_password BY '%s';\n" "$usuario" "$senha"
    fi
    printf "CREATE USER IF NOT EXISTS '%s'@'localhost' IDENTIFIED WITH caching_sha2_password BY '%s';\n" "$usuario" "$senha"
    printf "GRANT SELECT, INSERT ON dbLogin.UsuarioLogin TO '%s'@'localhost';\n" "$usuario"
}

# Não reproduza mensagens brutas do cliente: um erro SQL pode incluir parte de um comando com credenciais.
aplicar_sql() {
    local mensagem
    if mensagem=$(emitir_sql | "$@" 2>&1); then return 0; fi
    if [[ $mensagem =~ (^|$'\n')ERROR[[:blank:]]+([0-9]{4})[[:blank:]] ]]; then
        case "${BASH_REMATCH[2]}" in
            1045|1698) return 21 ;;
            1524) return 24 ;;
            2002|2003) return 25 ;;
            *) printf 'Código do MySQL: %s\n' "${BASH_REMATCH[2]}" >&2; return 22 ;;
        esac
    fi
    if [[ $mensagem =~ (^|$'\n')sudo: ]]; then return 20; fi
    return 22
}

resultado=0
aplicar_sql "${admin[@]}" || resultado=$?
if [[ ( $resultado == 21 || $resultado == 24 ) && ${#reserva[@]} -gt 0 && -f /etc/mysql/debian.cnf ]]; then
    primario=$resultado
    resultado=0
    aplicar_sql "${reserva[@]}" || resultado=$?
    # Se a outra conta também foi recusada, preserve o diagnóstico do root.
    if [[ $primario == 24 && $resultado == 21 ]]; then resultado=24; fi
fi
case "$resultado" in
    0) ;;
    20) echo 'O sudo não autorizou a preparação.' >&2; exit 20 ;;
    21) echo 'O MySQL recusou o acesso administrativo. Use um administrador do MySQL.' >&2; exit 21 ;;
    24) echo 'MySQL 1524: o método de autenticação do administrador não está disponível no servidor.' >&2; exit 24 ;;
    25) echo 'Não foi possível conectar ao servidor MySQL pelo socket local.' >&2; exit 25 ;;
    *) echo 'O MySQL não conseguiu preparar a estrutura de dbLogin.' >&2; exit 22 ;;
esac

if ! consultar_como_app 'SELECT id, usuario FROM UsuarioLogin LIMIT 0'; then
    echo 'A conta de aplicação ainda não conseguiu se conectar ao dbLogin.' >&2
    exit 23
fi
if [[ $novo == true ]]; then
    mkdir -p -- "$dir"
    tmp=$(mktemp "$dir/.login.XXXXXXXX")
    trap 'rm -f -- "$tmp"' EXIT
    printf 'user=%s\npassword=%s\n' "$usuario" "$senha" > "$tmp"
    if ! ln -- "$tmp" "$config"; then
        echo 'A configuração local já foi criada por outra execução. Confira-a antes de tentar novamente.' >&2
        exit 1
    fi
fi
echo 'Banco do login preparado.'
