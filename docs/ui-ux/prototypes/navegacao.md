# Protótipo de navegação — Login independente

Para interagir com a tela, use a aplicação JavaFX conforme o [guia de execução](../../../support/tutorials/execucao.md).

| Estado inicial | Ação | Resultado esperado |
| --- | --- | --- |
| Login | Selecionar **Ainda não tenho conta** | Abre o formulário de cadastro. |
| Cadastro | Selecionar **Voltar para entrar** | Volta ao login sem cadastrar. |
| Cadastro | Confirmar com senhas diferentes | Exibe erro e volta o foco à confirmação. |
| Login | Enviar uma senha incorreta | Mostra o erro sem abrir a tela autenticada. |
| Acesso liberado | Selecionar **Sair da conta** | Retorna ao formulário de login. |
| Banco não preparado | Selecionar **Verificar e preparar MySQL** | Pede confirmação; cancelar mantém o formulário aberto. |

Verificação visual sugerida: reduza a janela até o tamanho mínimo e confira se todos os campos e botões podem ser alcançados com rolagem e com a tecla `Tab`.
