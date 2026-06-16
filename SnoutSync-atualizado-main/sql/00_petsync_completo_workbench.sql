DROP DATABASE IF EXISTS petsync;

CREATE DATABASE petsync
DEFAULT CHARACTER SET utf8mb4
DEFAULT COLLATE utf8mb4_unicode_ci;

USE petsync;

CREATE TABLE usuario (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    usuario VARCHAR(50) NOT NULL UNIQUE,
    senha VARCHAR(100) NOT NULL,
    perfil ENUM('ADMIN','ATENDENTE') NOT NULL DEFAULT 'ATENDENTE',
    ativo BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE cliente (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    telefone VARCHAR(20),
    tipo ENUM('AVULSO','PLANO') NOT NULL DEFAULT 'AVULSO'
);

CREATE TABLE pet (
    id INT AUTO_INCREMENT PRIMARY KEY,
    cliente_id INT NOT NULL,
    nome VARCHAR(100) NOT NULL,
    especie VARCHAR(50),
    raca VARCHAR(50),
    peso DECIMAL(5,2),
    porte ENUM('P','M','G'),
    FOREIGN KEY (cliente_id) REFERENCES cliente(id)
);

CREATE TABLE servico (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    descricao TEXT,
    preco_pequeno DECIMAL(10,2),
    preco_medio DECIMAL(10,2),
    preco_grande DECIMAL(10,2),
    duracao_pequeno INT,
    duracao_medio INT,
    duracao_grande INT
);

CREATE TABLE plano (
    id INT AUTO_INCREMENT PRIMARY KEY,
    cliente_id INT UNIQUE,
    data_inicio DATE,
    data_fim DATE,
    preco_mensal DECIMAL(10,2) NOT NULL DEFAULT 200,
    banhos_utilizados INT DEFAULT 0,
    banhos_limite INT DEFAULT 4,
    FOREIGN KEY (cliente_id) REFERENCES cliente(id)
);

CREATE TABLE agendamento (
    id INT AUTO_INCREMENT PRIMARY KEY,
    pet_id INT NOT NULL,
    servico_id INT NOT NULL,
    data DATE NOT NULL,
    hora TIME NOT NULL,
    status ENUM('AGENDADO','EM_ANDAMENTO','CONCLUIDO','CANCELADO') DEFAULT 'AGENDADO',
    observacoes TEXT,
    FOREIGN KEY (pet_id) REFERENCES pet(id),
    FOREIGN KEY (servico_id) REFERENCES servico(id)
);

CREATE TABLE atendimento (
    id INT AUTO_INCREMENT PRIMARY KEY,
    agendamento_id INT UNIQUE,
    valor_cobrado DECIMAL(10,2),
    forma_pagamento VARCHAR(50),
    data_hora_conclusao DATETIME,
    FOREIGN KEY (agendamento_id) REFERENCES agendamento(id)
);

INSERT INTO usuario (nome, usuario, senha, perfil, ativo) VALUES
('Leonardo Administrador', 'leonardo', '123456', 'ADMIN', TRUE),
('Atendente SnoutSync', 'atendente', '123456', 'ATENDENTE', TRUE);

INSERT INTO cliente (nome, telefone, tipo) VALUES
('Joao Silva', '(11) 99999-1111', 'PLANO'),
('Maria Souza', '(11) 99999-2222', 'AVULSO'),
('Carlos Lima', '(11) 99999-3333', 'PLANO');

INSERT INTO pet (cliente_id, nome, especie, raca, peso, porte) VALUES
(1, 'Thor', 'Cachorro', 'Golden Retriever', 25.5, 'G'),
(2, 'Luna', 'Cachorro', 'Shih-tzu', 4.2, 'P'),
(3, 'Mel', 'Cachorro', 'Poodle', 7.0, 'M');

INSERT INTO servico (nome, descricao, preco_pequeno, preco_medio, preco_grande, duracao_pequeno, duracao_medio, duracao_grande) VALUES
('Banho', 'Banho completo', 30, 40, 50, 30, 40, 50),
('Tosa', 'Tosa completa', 30, 40, 50, 30, 45, 60),
('Banho + Tosa', 'Banho completo com tosa', 55, 75, 95, 60, 75, 90);

INSERT INTO plano (cliente_id, data_inicio, data_fim, preco_mensal) VALUES
(1, CURDATE(), DATE_ADD(CURDATE(), INTERVAL 1 MONTH), 200),
(3, CURDATE(), DATE_ADD(CURDATE(), INTERVAL 1 MONTH), 200);

INSERT INTO agendamento (pet_id, servico_id, data, hora, status, observacoes) VALUES
(1, 1, CURDATE(), '10:00:00', 'AGENDADO', ''),
(2, 3, CURDATE(), '11:30:00', 'AGENDADO', ''),
(3, 2, CURDATE(), '14:00:00', 'CANCELADO', '');

SELECT 'Banco petsync criado com sucesso.' AS resultado;
