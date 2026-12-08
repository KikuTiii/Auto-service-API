ALTER TABLE ordem_servico DROP CONSTRAINT ck_os_status;

ALTER TABLE ordem_servico ADD CONSTRAINT ck_os_status CHECK (status IN (
    'RECEBIDA',
    'EM_DIAGNOSTICO',
    'AGUARDANDO_APROVACAO',
    'EM_EXECUCAO',
    'FINALIZADA',
    'ENTREGUE',
    'REJEITADA'
));
