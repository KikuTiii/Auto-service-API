CREATE TABLE usuario (
    usuario_id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    username varchar(120) NOT NULL,
    senha_hash varchar(100) NOT NULL,
    papel varchar(12) NOT NULL CHECK (papel IN ('ADMIN', 'CLIENTE')),
    cliente_id bigint UNIQUE REFERENCES cliente (cliente_id),
    ativo boolean NOT NULL DEFAULT true,
    CONSTRAINT ck_usuario_cliente_papel CHECK (
        (papel = 'CLIENTE' AND cliente_id IS NOT NULL) OR
        (papel = 'ADMIN' AND cliente_id IS NULL)
    )
);

CREATE UNIQUE INDEX uq_usuario_username_ci ON usuario (lower(username));
