
-- =====================================================
-- PROSA CODE | ESTRUTURA DO SISTEMA DE LOGIN
-- =====================================================
-- Criação da tabela responsável pelo armazenamento
-- dos dados de cadastro e autenticação dos usuários.
-- =====================================================

CREATE TABLE IF NOT EXISTS UsuarioLogin (

    -- Identificador único de cada usuário
    id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,

    -- Nome completo do usuário
    nome VARCHAR(100) NOT NULL,

    -- Nome de usuário, com comparação sensível a maiúsculas
    usuario VARCHAR(32)
        CHARACTER SET ascii
        COLLATE ascii_bin
        NOT NULL,

    -- Endereço de e-mail exclusivo
    email VARCHAR(254) NOT NULL UNIQUE,

    -- Hash da senha para armazenamento seguro
    senha_hash VARCHAR(255) NOT NULL,

    -- Impede o cadastro de nomes de usuário duplicados
    UNIQUE KEY ux_login_usuario (usuario)

) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_unicode_ci;

-- =====================================================
-- FIM DA ESTRUTURA DO SISTEMA DE LOGIN
-- =====================================================
