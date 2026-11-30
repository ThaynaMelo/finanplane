-- =====================================================================
--  FinanPlane - Sistema de Controle Financeiro e Previsão de Gastos
--  Projeto Integrador (Senac) - Etapa 4 - Banco de dados MySQL
--  Responsável: Thayná Souza de Melo
--  Executar no MySQL Workbench: File > Open SQL Script > Execute (raio)
-- =====================================================================

DROP DATABASE IF EXISTS finanplane;
CREATE DATABASE finanplane CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE finanplane;

-- ---------------------------------------------------------------------
-- Tabela: usuario
-- ---------------------------------------------------------------------
CREATE TABLE usuario (
    id_usuario     INT AUTO_INCREMENT PRIMARY KEY,
    nome           VARCHAR(100) NOT NULL,
    email          VARCHAR(120) NOT NULL UNIQUE,
    senha_hash     CHAR(64)     NOT NULL,          -- SHA-256 em hexadecimal
    renda_mensal   DECIMAL(12,2) NOT NULL DEFAULT 0,
    data_cadastro  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- Tabela: categoria (de receita ou de despesa, por usuário)
-- ---------------------------------------------------------------------
CREATE TABLE categoria (
    id_categoria   INT AUTO_INCREMENT PRIMARY KEY,
    id_usuario     INT          NOT NULL,
    nome           VARCHAR(60)  NOT NULL,
    tipo           ENUM('RECEITA','DESPESA') NOT NULL,
    descricao      VARCHAR(200),
    CONSTRAINT fk_categoria_usuario FOREIGN KEY (id_usuario)
        REFERENCES usuario(id_usuario) ON DELETE CASCADE,
    CONSTRAINT uk_categoria UNIQUE (id_usuario, nome, tipo)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- Tabela: lancamento (movimentações financeiras)
-- ---------------------------------------------------------------------
CREATE TABLE lancamento (
    id_lancamento  INT AUTO_INCREMENT PRIMARY KEY,
    id_usuario     INT           NOT NULL,
    id_categoria   INT           NOT NULL,
    descricao      VARCHAR(150)  NOT NULL,
    valor          DECIMAL(12,2) NOT NULL CHECK (valor > 0),
    data_lancamento DATE         NOT NULL,
    tipo           ENUM('RECEITA','DESPESA') NOT NULL,
    forma_pagamento VARCHAR(30),
    observacao     VARCHAR(255),
    CONSTRAINT fk_lancamento_usuario FOREIGN KEY (id_usuario)
        REFERENCES usuario(id_usuario) ON DELETE CASCADE,
    CONSTRAINT fk_lancamento_categoria FOREIGN KEY (id_categoria)
        REFERENCES categoria(id_categoria) ON DELETE RESTRICT,
    INDEX idx_lancamento_data (id_usuario, data_lancamento)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- Tabela: orcamento (limite mensal de gasto por categoria)
-- ---------------------------------------------------------------------
CREATE TABLE orcamento (
    id_orcamento   INT AUTO_INCREMENT PRIMARY KEY,
    id_usuario     INT           NOT NULL,
    id_categoria   INT           NOT NULL,
    mes            TINYINT       NOT NULL CHECK (mes BETWEEN 1 AND 12),
    ano            SMALLINT      NOT NULL,
    valor_limite   DECIMAL(12,2) NOT NULL CHECK (valor_limite > 0),
    CONSTRAINT fk_orcamento_usuario FOREIGN KEY (id_usuario)
        REFERENCES usuario(id_usuario) ON DELETE CASCADE,
    CONSTRAINT fk_orcamento_categoria FOREIGN KEY (id_categoria)
        REFERENCES categoria(id_categoria) ON DELETE CASCADE,
    CONSTRAINT uk_orcamento UNIQUE (id_usuario, id_categoria, mes, ano)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- Tabela: meta (objetivo de economia)
-- ---------------------------------------------------------------------
CREATE TABLE meta (
    id_meta        INT AUTO_INCREMENT PRIMARY KEY,
    id_usuario     INT           NOT NULL,
    titulo         VARCHAR(100)  NOT NULL,
    valor_objetivo DECIMAL(12,2) NOT NULL CHECK (valor_objetivo > 0),
    valor_atual    DECIMAL(12,2) NOT NULL DEFAULT 0,
    data_limite    DATE,
    CONSTRAINT fk_meta_usuario FOREIGN KEY (id_usuario)
        REFERENCES usuario(id_usuario) ON DELETE CASCADE
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- View: resumo mensal por usuário (usada em relatórios)
-- ---------------------------------------------------------------------
CREATE VIEW vw_resumo_mensal AS
SELECT  l.id_usuario,
        YEAR(l.data_lancamento)  AS ano,
        MONTH(l.data_lancamento) AS mes,
        SUM(CASE WHEN l.tipo = 'RECEITA' THEN l.valor ELSE 0 END) AS total_receitas,
        SUM(CASE WHEN l.tipo = 'DESPESA' THEN l.valor ELSE 0 END) AS total_despesas,
        SUM(CASE WHEN l.tipo = 'RECEITA' THEN l.valor ELSE -l.valor END) AS saldo
FROM lancamento l
GROUP BY l.id_usuario, YEAR(l.data_lancamento), MONTH(l.data_lancamento);

-- =====================================================================
--  DADOS INICIAIS PARA TESTE
--  Login de teste:  e-mail: thayna@finanplane.com   senha: 123456
--                   e-mail: teste@finanplane.com    senha: teste123
-- =====================================================================
INSERT INTO usuario (nome, email, senha_hash, renda_mensal) VALUES
('Thayná Souza de Melo', 'thayna@finanplane.com', SHA2('123456', 256), 3500.00),
('Usuário Teste',        'teste@finanplane.com',  SHA2('teste123', 256), 2000.00);

INSERT INTO categoria (id_usuario, nome, tipo, descricao) VALUES
(1, 'Salário',        'RECEITA', 'Salário mensal'),
(1, 'Freelance',      'RECEITA', 'Trabalhos extras'),
(1, 'Moradia',        'DESPESA', 'Condomínio, água, luz, internet'),
(1, 'Alimentação',    'DESPESA', 'Mercado e refeições'),
(1, 'Transporte',     'DESPESA', 'Combustível, aplicativo, ônibus'),
(1, 'Educação',       'DESPESA', 'Curso técnico e livros'),
(1, 'Lazer',          'DESPESA', 'Passeios, streaming'),
(1, 'Saúde',          'DESPESA', 'Farmácia e consultas'),
(2, 'Salário',        'RECEITA', 'Salário mensal'),
(2, 'Alimentação',    'DESPESA', 'Mercado');

-- Lançamentos de set, out e nov/2026 (usuário 1) - base para a previsão
INSERT INTO lancamento (id_usuario, id_categoria, descricao, valor, data_lancamento, tipo, forma_pagamento) VALUES
(1, 1, 'Salário setembro',        3500.00, '2026-09-05', 'RECEITA', 'Transferência'),
(1, 3, 'Condomínio',               450.00, '2026-09-10', 'DESPESA', 'Boleto'),
(1, 3, 'Conta de luz',             160.40, '2026-09-12', 'DESPESA', 'Débito automático'),
(1, 3, 'Internet',                  99.90, '2026-09-15', 'DESPESA', 'Cartão de crédito'),
(1, 4, 'Mercado do mês',           620.00, '2026-09-08', 'DESPESA', 'Cartão de débito'),
(1, 5, 'Combustível',              280.00, '2026-09-18', 'DESPESA', 'Cartão de crédito'),
(1, 6, 'Mensalidade curso técnico', 320.00, '2026-09-10', 'DESPESA', 'Boleto'),
(1, 7, 'Streaming',                 55.90, '2026-09-20', 'DESPESA', 'Cartão de crédito'),

(1, 1, 'Salário outubro',         3500.00, '2026-10-05', 'RECEITA', 'Transferência'),
(1, 2, 'Site para cliente',        600.00, '2026-10-22', 'RECEITA', 'PIX'),
(1, 3, 'Condomínio',               450.00, '2026-10-10', 'DESPESA', 'Boleto'),
(1, 3, 'Conta de luz',             148.70, '2026-10-12', 'DESPESA', 'Débito automático'),
(1, 3, 'Internet',                  99.90, '2026-10-15', 'DESPESA', 'Cartão de crédito'),
(1, 4, 'Mercado do mês',           580.00, '2026-10-07', 'DESPESA', 'Cartão de débito'),
(1, 4, 'Restaurante',               95.00, '2026-10-19', 'DESPESA', 'PIX'),
(1, 5, 'Combustível',              300.00, '2026-10-17', 'DESPESA', 'Cartão de crédito'),
(1, 6, 'Mensalidade curso técnico', 320.00, '2026-10-10', 'DESPESA', 'Boleto'),
(1, 7, 'Cinema',                    70.00, '2026-10-25', 'DESPESA', 'Cartão de crédito'),
(1, 8, 'Farmácia',                  85.30, '2026-10-28', 'DESPESA', 'Cartão de débito'),

(1, 1, 'Salário novembro',        3500.00, '2026-11-05', 'RECEITA', 'Transferência'),
(1, 3, 'Condomínio',               450.00, '2026-11-10', 'DESPESA', 'Boleto'),
(1, 3, 'Conta de luz',             171.20, '2026-11-12', 'DESPESA', 'Débito automático'),
(1, 3, 'Internet',                  99.90, '2026-11-15', 'DESPESA', 'Cartão de crédito'),
(1, 4, 'Mercado do mês',           655.00, '2026-11-06', 'DESPESA', 'Cartão de débito'),
(1, 5, 'Combustível',              290.00, '2026-11-16', 'DESPESA', 'Cartão de crédito'),
(1, 6, 'Mensalidade curso técnico', 320.00, '2026-11-10', 'DESPESA', 'Boleto'),
(1, 7, 'Streaming',                 55.90, '2026-11-20', 'DESPESA', 'Cartão de crédito'),

(2, 9,  'Salário novembro',       2000.00, '2026-11-05', 'RECEITA', 'Transferência'),
(2, 10, 'Mercado',                 400.00, '2026-11-09', 'DESPESA', 'PIX');

INSERT INTO orcamento (id_usuario, id_categoria, mes, ano, valor_limite) VALUES
(1, 3, 11, 2026, 750.00),
(1, 4, 11, 2026, 600.00),
(1, 5, 11, 2026, 300.00),
(1, 7, 11, 2026, 100.00),
(1, 3, 12, 2026, 750.00),
(1, 4, 12, 2026, 700.00);

INSERT INTO meta (id_usuario, titulo, valor_objetivo, valor_atual, data_limite) VALUES
(1, 'Reserva de emergência', 10000.00, 2500.00, '2027-12-31'),
(1, 'Notebook novo',          4000.00,  800.00, '2027-06-30');

-- Conferência rápida
SELECT * FROM vw_resumo_mensal ORDER BY id_usuario, ano, mes;
