# Executar o Sistema de Login (Linux)

Use JDK 21 ou superior, JavaFX, MySQL local na porta 3306, MySQL Connector/J e `openssl`. Se o lançador não encontrar o JavaFX ou o Connector/J, informe os respectivos caminhos:

```bash
export JAVAFX_LIB="/caminho/do/javafx/lib"
export MYSQL_CONNECTOR_JAR="/caminho/do/mysql-connector-j.jar"
bash support/tutorials/rodar.sh
```

No primeiro uso, clique em **Verificar e preparar MySQL** e confirme. Quando a janela do `sudo` aparecer, use a senha do seu usuário Linux. Essa senha não é gravada pelo aplicativo. Depois, clique em **Ainda não tenho conta** e faça o cadastro.

O banco `dbLogin` contém apenas `UsuarioLogin`. As credenciais da conta de aplicação são geradas localmente em `~/.config/prosacode/login.properties`; não envie esse arquivo ao Git. Esta versão não usa as contas dos módulos integrados.

Se a conta administrativa padrão do MySQL não funcionar, use outra conta administradora válida com `bash database/scripts/configurar-banco.sh SEU_ADMIN`. Digite a senha do MySQL apenas quando for solicitada. O erro **1524** indica que o método de autenticação da conta administrativa está indisponível; redigitar a senha do Linux não corrige isso.

Para verificar só a compilação, rode `bash support/tutorials/rodar.sh --compilar`.
