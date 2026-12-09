CREATE TABLE resgate (
    movimentacao_id UUID PRIMARY KEY REFERENCES movimentacao(id),
    estado VARCHAR(24) NOT NULL CHECK (estado IN ('SOLICITADO', 'AGUARDANDO_UTILIZACAO', 'CONFIRMADO', 'CANCELADO', 'EXPIRADO')),
    expira_em TIMESTAMPTZ,
    CONSTRAINT ck_resgate_validade CHECK (
        (estado = 'SOLICITADO' AND expira_em IS NULL)
        OR estado = 'CANCELADO'
        OR (estado IN ('AGUARDANDO_UTILIZACAO', 'CONFIRMADO', 'EXPIRADO') AND expira_em IS NOT NULL)
    )
);
CREATE INDEX idx_resgate_expiracao ON resgate(expira_em) WHERE estado = 'AGUARDANDO_UTILIZACAO';

ALTER TABLE movimentacao
    ADD COLUMN resgate_original_id UUID UNIQUE REFERENCES resgate(movimentacao_id),
    DROP CONSTRAINT movimentacao_tipo_check,
    DROP CONSTRAINT movimentacao_check,
    ADD CONSTRAINT ck_movimentacao_formato CHECK (
      (tipo = 'CREDITO_SEMESTRAL' AND origem_id IS NULL AND destino_id IS NOT NULL
        AND ano IS NOT NULL AND semestre IS NOT NULL AND motivo IS NULL
        AND vantagem_id IS NULL AND descricao_vantagem IS NULL AND cupom_codigo IS NULL AND resgate_original_id IS NULL)
      OR (tipo = 'RECONHECIMENTO' AND origem_id IS NOT NULL AND destino_id IS NOT NULL
        AND origem_id <> destino_id AND motivo IS NOT NULL AND btrim(motivo) <> ''
        AND vantagem_id IS NULL AND descricao_vantagem IS NULL AND cupom_codigo IS NULL
        AND ano IS NULL AND semestre IS NULL AND resgate_original_id IS NULL)
      OR (tipo = 'RESGATE' AND origem_id IS NOT NULL AND destino_id IS NULL
        AND vantagem_id IS NOT NULL AND descricao_vantagem IS NOT NULL AND cupom_codigo IS NOT NULL
        AND motivo IS NULL AND ano IS NULL AND semestre IS NULL AND resgate_original_id IS NULL)
      OR (tipo = 'DEVOLUCAO_RESGATE' AND origem_id IS NULL AND destino_id IS NOT NULL
        AND vantagem_id IS NOT NULL AND descricao_vantagem IS NOT NULL AND cupom_codigo IS NULL
        AND motivo IS NULL AND ano IS NULL AND semestre IS NULL AND resgate_original_id IS NOT NULL)
    );

ALTER TABLE notificacao
    ADD COLUMN libera_resgate BOOLEAN NOT NULL DEFAULT FALSE,
    DROP CONSTRAINT notificacao_estado_check,
    ADD CONSTRAINT ck_notificacao_estado CHECK (estado IN ('PENDENTE', 'ENVIADA', 'FALHA', 'DISPENSADA'));

DROP INDEX idx_notificacao_pendente;
CREATE INDEX idx_notificacao_pendente ON notificacao(proxima_tentativa) WHERE estado IN ('PENDENTE', 'FALHA');
