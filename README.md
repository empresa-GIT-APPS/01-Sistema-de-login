# 🔐 01 - Sistema de Login e Autenticação

[![Java](https://img.shields.io/badge/Java-21%2B-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)](https://www.oracle.com/java/)
[![JavaFX](https://img.shields.io/badge/GUI-JavaFX%20%2F%20CSS-blue?style=for-the-badge&logo=java&logoColor=white)](https://openjfx.io/)
[![License](https://img.shields.io/badge/License-MIT-green.svg?style=for-the-badge)](LICENSE)
[![Status](https://img.shields.io/badge/Status-Em%20Andamento-yellow?style=for-the-badge)](#)

> **Projeto Final de Programação Orientada a Objetos (POO) – 2026.2**  
> **Professor:** Roger Moura Sarmento.
> **Instituição:** Instituto Federal de Educação, Ciência e Tecnologia do Ceará (IFCE).
> **Startup:** Prosa Code.

---

## 📝 Descrição

O **Sistema de Login** é o primeiro módulo obrigatório desenvolvido pela nossa Startup (**Prosa Code**) na disciplina de Programação Orientada a Objetos (POO). 

A aplicação permite cadastrar uma conta e autenticar o usuário em uma interface **JavaFX e CSS** com estilo *pixel art* botânico/café. Esta versão roda sozinha, sem abrir ou incluir os outros módulos.

---

## 🎯 Funcionalidades

- **Login e cadastro:** crie uma conta com nome, usuário, e-mail e senha. Entre com seu usuário ou e-mail.
- **Autenticação:** o `dbLogin` armazena hashes de senha com salt. Não há conta padrão.
- **Sessão:** após autenticar, a tela confirma o acesso e permite sair da conta.
- **Primeiro uso no Linux:** a tela pede autorização antes de preparar o banco e abre a janela do `sudo` quando necessário.

## ▶️ Como executar

### Opção 1 — Baixar a aplicação

[![Baixar Prosa Code](https://img.shields.io/badge/Baixar-Prosa%20Code-blue?style=for-the-badge)](https://github.com/empresa-GIT-APPS/03-Prosa-Code/releases/latest)

Acesse o lançamento para baixar a aplicação e consultar
o guia de instalação e execução.

### Opção 2 — Executar pelo código-fonte

Com JDK 21, JavaFX, MySQL e Connector/J disponíveis:

```bash
bash support/tutorials/rodar.sh
```

Veja o [guia de execução](support/tutorials/execucao.md)
para definir os caminhos das dependências e preparar o banco.

Os diagramas, wireframes e roteiros estão no
[índice da documentação](docs/README.md).

## 🛠️ Tecnologias Utilizadas

- **Linguagem de Programação:** Java
- **Interface Gráfica (GUI):** JavaFX
- **Paradigma:** Programação Orientada a Objetos (POO)
- **Gerenciamento de Versão:** Git & GitHub (Fluxo de Branches e Pull Requests)

---

## 📂 Organização do Projeto

A estrutura de diretórios deste repositório segue rigorosamente o padrão adotado pela nossa Startup, conforme orientado no Guia de Organização do GitHub (Versão 2.0)

```text
🔐 01-sistema-login/
├── 📖 README.md
├── ⚖️ LICENSE
├── 🚫 .gitignore
├── 💻 database/
│
├── 💻 src/
│
├── 🎨 resources/
│   ├── 🔹 icons/
│   └── 🖼️ images/
│
├── 📚 docs/
│   ├── 📐 uml/
│   ├── 🎨 ui-ux/
│   │   ├── ✏️ wireframes/
│   │   ├── 🖼️ mockups/
│   │   └── 📱 prototypes/
│   ├── 📊 diagrams/
│   └── 📑 presentations/
│
└── 🧰 support/
    ├── 📄 documents/
    ├── 🎥 videos/
    ├── 📚 tutorials/
    └── 🔗 references/
```
