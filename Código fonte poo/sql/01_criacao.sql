CREATE DATABASE IF NOT EXISTS sistema_financeiro DEFAULT CHARACTER SET utf8mb4;
USE sistema_financeiro;
CREATE TABLE IF NOT EXISTS categoria_custo (
 id INT AUTO_INCREMENT PRIMARY KEY, descricao TINYTEXT
);
CREATE TABLE IF NOT EXISTS instituicao (
 id INT AUTO_INCREMENT PRIMARY KEY, nome VARCHAR(150), cidade VARCHAR(100), cnpj VARCHAR(18), telefone VARCHAR(20)
);
CREATE TABLE IF NOT EXISTS contas (
 id INT AUTO_INCREMENT PRIMARY KEY, id_instituicao INT NOT NULL, banco VARCHAR(100), agencia VARCHAR(20), conta VARCHAR(30), status BOOLEAN DEFAULT TRUE,
 CONSTRAINT fk_contas_instituicao FOREIGN KEY (id_instituicao) REFERENCES instituicao(id)
);
CREATE TABLE IF NOT EXISTS pendencia (
 id INT AUTO_INCREMENT PRIMARY KEY, id_categoria INT NOT NULL, data_criacao DATE, data_pagamento DATE, data_vencimento DATE NOT NULL, descricao TEXT, valor DECIMAL(12,2) NOT NULL,
 CONSTRAINT fk_pendencia_categoria FOREIGN KEY (id_categoria) REFERENCES categoria_custo(id)
);
CREATE TABLE IF NOT EXISTS rateio (
 id INT AUTO_INCREMENT PRIMARY KEY, id_pendencia INT NOT NULL, id_conta INT NOT NULL, valor DECIMAL(12,2) NOT NULL,
 CONSTRAINT fk_rateio_pendencia FOREIGN KEY (id_pendencia) REFERENCES pendencia(id),
 CONSTRAINT fk_rateio_conta FOREIGN KEY (id_conta) REFERENCES contas(id)
);
