-- (Atendentes/Admins)
CREATE TABLE usuario (
    id SERIAL PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    login VARCHAR(50) UNIQUE NOT NULL,
    senha VARCHAR(255) NOT NULL, -- Aqui vai o hash do BCrypt depois
    tipo VARCHAR(20) NOT NULL, -- 'ADMIN', 'VENDEDOR'
    telefone VARCHAR(20),
    email VARCHAR(100) UNIQUE,
    cpf VARCHAR(14) UNIQUE,
    ativo BOOLEAN DEFAULT TRUE
);

 
CREATE TABLE cliente (
    id SERIAL PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE,
    contato VARCHAR(20),
    cpf_cnpj VARCHAR(20) UNIQUE,
    tipo VARCHAR(20) NOT NULL CHECK (tipo IN ('ATACADO', 'VAREJO', 'ATC/VRJ')),
    endereco TEXT,
    data_cadastro TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 
CREATE TABLE produto (
    id SERIAL PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    categoria VARCHAR(50),
    descricao TEXT,
    preco_custo NUMERIC(10, 2) NOT NULL,
    valor_final NUMERIC(10, 2) NOT NULL,
    data_adicao TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    atributos_variados JSONB -- "cor": "azul", "voltagem": "220v"
);

-- 
CREATE TABLE venda (
    id SERIAL PRIMARY KEY,
    codigo_nota VARCHAR(50),
    data_venda TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    desconto NUMERIC(10, 2) DEFAULT 0.00,
    subtotal NUMERIC(10, 2) NOT NULL,
    valor_final NUMERIC(10, 2) NOT NULL,
    meio_pagamento VARCHAR(50) NOT NULL,
    tipo_venda VARCHAR(20) NOT NULL, -- 'ATACADO' ou 'VAREJO'
    cliente_id INTEGER REFERENCES cliente(id), -- Pode ser nulo se for venda balcão sem cadastro
    usuario_id INTEGER NOT NULL REFERENCES usuario(id) -- Quem atendeu
);

-- 
CREATE TABLE item_venda (
    id SERIAL PRIMARY KEY,
    venda_id INTEGER NOT NULL REFERENCES venda(id) ON DELETE CASCADE,
    produto_id INTEGER NOT NULL REFERENCES produto(id),
    quantidade INTEGER NOT NULL,
    preco_unitario NUMERIC(10, 2) NOT NULL 
);

-- Índices para as buscas voarem baixo
CREATE INDEX idx_produto_nome ON produto(nome);
CREATE INDEX idx_cliente_nome ON cliente(nome);
CREATE INDEX idx_venda_data ON venda(data_venda);
CREATE INDEX idx_produto_attrs ON produto USING GIN (atributos_variados);
