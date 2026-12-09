ALTER TABLE vantagem
    ADD COLUMN politica_beneficio VARCHAR(24) NOT NULL DEFAULT 'CUSTO_FIXO',
    ADD COLUMN desconto_moedas BIGINT,
    ADD COLUMN faixa_saldo BIGINT,
    ADD COLUMN percentual_por_faixa INTEGER,
    ADD CONSTRAINT ck_vantagem_politica CHECK (
        (politica_beneficio = 'CUSTO_FIXO' AND desconto_moedas IS NULL
            AND faixa_saldo IS NULL AND percentual_por_faixa IS NULL)
        OR (politica_beneficio = 'DESCONTO_FIXO' AND desconto_moedas IS NOT NULL
            AND desconto_moedas > 0 AND desconto_moedas < custo
            AND faixa_saldo IS NULL AND percentual_por_faixa IS NULL)
        OR (politica_beneficio = 'PROGRESSIVO' AND desconto_moedas IS NULL
            AND faixa_saldo IS NOT NULL AND faixa_saldo > 0
            AND percentual_por_faixa IS NOT NULL AND percentual_por_faixa BETWEEN 1 AND 100)
    );
