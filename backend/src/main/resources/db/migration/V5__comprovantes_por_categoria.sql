ALTER TABLE vantagem
    ADD COLUMN categoria VARCHAR(16) NOT NULL DEFAULT 'GERAL',
    ADD COLUMN percentual_beneficio INTEGER CHECK (percentual_beneficio BETWEEN 1 AND 100),
    ADD COLUMN valor_beneficio NUMERIC(12, 2) CHECK (valor_beneficio > 0),
    ADD COLUMN produto VARCHAR(200),
    ADD COLUMN instrucoes VARCHAR(1000),
    ADD CONSTRAINT ck_vantagem_categoria CHECK (
        (categoria = 'GERAL' AND percentual_beneficio IS NULL AND valor_beneficio IS NULL
            AND produto IS NULL AND instrucoes IS NULL)
        OR (categoria = 'RESTAURANTE' AND ((percentual_beneficio IS NULL) <> (valor_beneficio IS NULL))
            AND produto IS NULL AND instrucoes IS NOT NULL AND btrim(instrucoes) <> '')
        OR (categoria = 'MENSALIDADE' AND percentual_beneficio IS NULL AND valor_beneficio IS NOT NULL
            AND produto IS NULL AND instrucoes IS NULL)
        OR (categoria = 'PRODUTO' AND percentual_beneficio IS NULL AND valor_beneficio IS NULL
            AND produto IS NOT NULL AND btrim(produto) <> '' AND instrucoes IS NOT NULL AND btrim(instrucoes) <> '')
    );

ALTER TABLE resgate
    ADD COLUMN categoria_comprovante VARCHAR(16) NOT NULL DEFAULT 'GERAL'
    CHECK (categoria_comprovante IN ('GERAL', 'RESTAURANTE', 'MENSALIDADE', 'PRODUTO'));
