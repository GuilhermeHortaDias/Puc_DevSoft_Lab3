package br.pucminas.moedaestudantil.merito;

public enum PoliticaBeneficio {
    CUSTO_FIXO {
        @Override long calcular(long custo, long saldo, ParametrosBeneficio parametros) {
            return custo;
        }

        @Override boolean aceita(long custo, ParametrosBeneficio parametros) {
            return parametros.descontoMoedas() == null && parametros.faixaSaldo() == null
                && parametros.percentualPorFaixa() == null;
        }
    },
    DESCONTO_FIXO {
        @Override long calcular(long custo, long saldo, ParametrosBeneficio parametros) {
            return custo - parametros.descontoMoedas();
        }

        @Override boolean aceita(long custo, ParametrosBeneficio parametros) {
            return parametros.descontoMoedas() != null && parametros.descontoMoedas() > 0
                && parametros.descontoMoedas() < custo && parametros.faixaSaldo() == null
                && parametros.percentualPorFaixa() == null;
        }
    },
    PROGRESSIVO {
        @Override long calcular(long custo, long saldo, ParametrosBeneficio parametros) {
            long faixas = Math.min(100, saldo / parametros.faixaSaldo());
            long percentual = Math.min(100, faixas * parametros.percentualPorFaixa());
            // Calcular em duas parcelas mantém a precisão e evita multiplicar o custo inteiro.
            long desconto = (custo / 100) * percentual + (custo % 100) * percentual / 100;
            return Math.max(1, custo - desconto);
        }

        @Override boolean aceita(long custo, ParametrosBeneficio parametros) {
            var percentual = parametros.percentualPorFaixa();
            return parametros.descontoMoedas() == null && parametros.faixaSaldo() != null
                && parametros.faixaSaldo() > 0 && percentual != null && percentual >= 1 && percentual <= 100;
        }
    };

    abstract long calcular(long custo, long saldo, ParametrosBeneficio parametros);
    abstract boolean aceita(long custo, ParametrosBeneficio parametros);
}
