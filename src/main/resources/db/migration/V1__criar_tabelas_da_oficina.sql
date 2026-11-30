CREATE TABLE cliente (
    cliente_id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    nome varchar(150) NOT NULL,
    tipo_documento varchar(4) NOT NULL,
    documento varchar(14) NOT NULL,
    CONSTRAINT uq_cliente_documento UNIQUE (documento),
    CONSTRAINT ck_cliente_documento CHECK (
        (tipo_documento = 'CPF' AND documento ~ '^[0-9]{11}$') OR
        (tipo_documento = 'CNPJ' AND documento ~ '^[A-Z0-9]{12}[0-9]{2}$')
    )
);

CREATE TABLE veiculo (
    veiculo_id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    cliente_id bigint NOT NULL REFERENCES cliente (cliente_id),
    placa varchar(7) NOT NULL,
    marca varchar(80) NOT NULL,
    modelo varchar(80) NOT NULL,
    ano integer NOT NULL CHECK (ano > 0),
    CONSTRAINT uq_veiculo_placa UNIQUE (placa),
    CONSTRAINT ck_veiculo_placa CHECK (placa ~ '^[A-Z]{3}[0-9][A-Z0-9][0-9]{2}$'),
    CONSTRAINT uq_veiculo_cliente UNIQUE (veiculo_id, cliente_id)
);

CREATE TABLE servico (
    servico_id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    nome varchar(150) NOT NULL,
    preco_atual numeric(12, 2) NOT NULL CHECK (preco_atual >= 0)
);

CREATE TABLE peca_insumo (
    peca_insumo_id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    nome varchar(150) NOT NULL,
    tipo varchar(6) NOT NULL CHECK (tipo IN ('PECA', 'INSUMO')),
    preco_atual numeric(12, 2) NOT NULL CHECK (preco_atual >= 0),
    quantidade_estoque integer NOT NULL DEFAULT 0 CHECK (quantidade_estoque >= 0)
);

CREATE TABLE ordem_servico (
    ordem_servico_id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    cliente_id bigint NOT NULL REFERENCES cliente (cliente_id),
    veiculo_id bigint NOT NULL,
    status varchar(24) NOT NULL DEFAULT 'RECEBIDA',
    data_solicitacao timestamptz NOT NULL DEFAULT CURRENT_TIMESTAMP,
    inicio_execucao timestamptz,
    fim_execucao timestamptz,
    data_entrega timestamptz,
    CONSTRAINT fk_os_veiculo_cliente FOREIGN KEY (veiculo_id, cliente_id)
        REFERENCES veiculo (veiculo_id, cliente_id),
    CONSTRAINT ck_os_status CHECK (status IN (
        'RECEBIDA', 'EM_DIAGNOSTICO', 'AGUARDANDO_APROVACAO',
        'EM_EXECUCAO', 'FINALIZADA', 'ENTREGUE'
    ))
);

CREATE TABLE item_servico_os (
    item_servico_id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    ordem_servico_id bigint NOT NULL REFERENCES ordem_servico (ordem_servico_id),
    servico_id bigint NOT NULL REFERENCES servico (servico_id),
    preco_unitario_aplicado numeric(12, 2) NOT NULL CHECK (preco_unitario_aplicado >= 0)
);

CREATE TABLE item_peca_os (
    item_peca_os_id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    ordem_servico_id bigint NOT NULL REFERENCES ordem_servico (ordem_servico_id),
    peca_insumo_id bigint NOT NULL REFERENCES peca_insumo (peca_insumo_id),
    quantidade integer NOT NULL CHECK (quantidade > 0),
    preco_unitario_aplicado numeric(12, 2) NOT NULL CHECK (preco_unitario_aplicado >= 0)
);

CREATE INDEX idx_veiculo_cliente ON veiculo (cliente_id);
CREATE INDEX idx_os_cliente ON ordem_servico (cliente_id);
CREATE INDEX idx_os_veiculo_cliente ON ordem_servico (veiculo_id, cliente_id);
CREATE INDEX idx_item_servico_os_ordem ON item_servico_os (ordem_servico_id);
CREATE INDEX idx_item_servico_os_servico ON item_servico_os (servico_id);
CREATE INDEX idx_item_peca_os_ordem ON item_peca_os (ordem_servico_id);
CREATE INDEX idx_item_peca_os_peca_insumo ON item_peca_os (peca_insumo_id);
