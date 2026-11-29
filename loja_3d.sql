CREATE DATABASE IF NOT EXISTS loja_3d;
USE loja_3d;

CREATE TABLE clientes (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    telefone VARCHAR(20) NOT NULL
);

CREATE TABLE pedidos (
    id INT AUTO_INCREMENT PRIMARY KEY,
    cliente_id INT NOT NULL,
    nome_peca VARCHAR(100) NOT NULL,
    tipo_filamento VARCHAR(30) NOT NULL,
    peso_gramas DOUBLE NOT NULL,
    tempo_horas DOUBLE NOT NULL,
    valor_total DECIMAL(10, 2) NOT NULL,
    status_producao VARCHAR(pedidos30) DEFAULT 'Confirmado',
    tag_financeira VARCHAR(30) DEFAULT 'Aguardando Pagamento',
    FOREIGN KEY (cliente_id) REFERENCES clientes(id)
);