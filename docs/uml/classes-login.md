# UML — Classes do módulo de autenticação

```mermaid
classDiagram
    Main --> Contas : cadastro e login
    Main --> Banco : disponibilidade
    Main ..> PixelArte : decoração
    Main ..> SolicitarSudo : preparação autorizada via script
    Contas --> Banco : conexão JDBC
    Contas ..> Senha : gera e verifica hash
    class Main
    class Contas
    class Banco
    class Senha
    class PixelArte
    class SolicitarSudo
```

`Main` monta os formulários JavaFX. `Contas` valida dados e consulta `UsuarioLogin` por meio de `Banco`. `Senha` cuida do hash, enquanto `SolicitarSudo` é o auxiliar gráfico usado somente na preparação do servidor local.
