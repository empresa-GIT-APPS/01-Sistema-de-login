# Fluxo do sistema de login

```mermaid
flowchart TD
    A[Abrir a tela de login] --> B{Banco disponível?}
    B -- Não --> C[Solicitar autorização e preparar dbLogin]
    C --> B
    B -- Sim --> D{Entrar ou criar conta?}
    D -- Criar conta --> E[Validar dados e salvar hash da senha]
    D -- Entrar --> F[Buscar por usuário ou e-mail e verificar senha]
    E --> G{Operação bem-sucedida?}
    F --> G
    G -- Não --> H[Mostrar mensagem no formulário]
    H --> D
    G -- Sim --> I[Mostrar acesso liberado]
    I --> J[Sair da conta]
    J --> D
```
