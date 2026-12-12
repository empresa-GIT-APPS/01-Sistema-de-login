# Banco do sistema de login

O esquema local `dbLogin` tem uma tabela, `UsuarioLogin`. A definição que o programa instala está em [`scripts/estrutura.sql`](scripts/estrutura.sql).

| Coluna | Tipo | Regra |
| --- | --- | --- |
| `id` | `BIGINT UNSIGNED` | Chave primária gerada automaticamente. |
| `nome` | `VARCHAR(100)` | Nome exibido após o login. |
| `usuario` | `VARCHAR(32)` | Identificador único de login. |
| `email` | `VARCHAR(254)` | Endereço único para autenticação alternativa. |
| `senha_hash` | `VARCHAR(255)` | Hash com salt, nunca a senha em texto puro. |

A conta de aplicação recebe apenas `SELECT` e `INSERT` na tabela. Para a preparação inicial, siga o [guia de execução](../support/tutorials/execucao.md).
