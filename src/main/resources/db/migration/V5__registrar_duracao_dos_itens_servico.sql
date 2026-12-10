ALTER TABLE item_servico_os
    ADD COLUMN duracao_execucao_minutos integer;

ALTER TABLE item_servico_os
    ADD CONSTRAINT ck_item_servico_duracao_positiva
    CHECK (duracao_execucao_minutos IS NULL OR duracao_execucao_minutos > 0);
