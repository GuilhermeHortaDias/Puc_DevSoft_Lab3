package br.pucminas.moedaestudantil.merito;

import br.pucminas.moedaestudantil.cadastro.Aluno;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;

public abstract class EmissorComprovante {
    abstract CategoriaVantagem categoria();

    final String emitir(Movimentacao movimento, Aluno aluno) {
        var vantagem = movimento.getVantagem();
        var documento = criarDocumento(vantagem.getDadosComprovante(), aluno);
        return """
            %s

            Código: %s
            Aluno: %s
            Empresa: %s
            Vantagem: %s
            Custo: %d moedas%s

            Apresente este código na empresa em até sete dias após o envio ao aluno.
            """.formatted(documento.titulo(), movimento.getCupomCodigo(), aluno.getNome(),
                vantagem.getEmpresa().getNome(), movimento.getDescricaoVantagem(),
                movimento.getQuantidade(), documento.detalhes());
    }

    abstract Documento criarDocumento(DadosComprovante dados, Aluno aluno);

    interface Documento {
        String titulo();
        String detalhes();
    }

    static String reais(BigDecimal valor) {
        return NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR")).format(valor);
    }
}

@Component
class EmissorGeral extends EmissorComprovante {
    @Override CategoriaVantagem categoria() { return CategoriaVantagem.GERAL; }

    @Override Documento criarDocumento(DadosComprovante dados, Aluno aluno) {
        return new CupomGeral();
    }

    private record CupomGeral() implements Documento {
        @Override public String titulo() { return "Cupom de vantagem estudantil"; }
        @Override public String detalhes() { return ""; }
    }
}

@Component
class EmissorRestaurante extends EmissorComprovante {
    @Override CategoriaVantagem categoria() { return CategoriaVantagem.RESTAURANTE; }

    @Override Documento criarDocumento(DadosComprovante dados, Aluno aluno) {
        String desconto = dados.percentual() != null ? dados.percentual() + "%" : reais(dados.valor());
        return new CupomRestaurante(desconto, dados.instrucoes());
    }

    private record CupomRestaurante(String desconto, String instrucoes) implements Documento {
        @Override public String titulo() { return "Cupom de desconto em restaurante"; }
        @Override public String detalhes() {
            return "\nDesconto: " + desconto + "\nComo utilizar: " + instrucoes;
        }
    }
}

@Component
class EmissorMensalidade extends EmissorComprovante {
    @Override CategoriaVantagem categoria() { return CategoriaVantagem.MENSALIDADE; }

    @Override Documento criarDocumento(DadosComprovante dados, Aluno aluno) {
        return new ComprovanteMensalidade(dados.valor(), aluno.getCurso());
    }

    private record ComprovanteMensalidade(BigDecimal valor, String curso) implements Documento {
        @Override public String titulo() { return "Comprovante de desconto em mensalidade"; }
        @Override public String detalhes() {
            return "\nValor do benefício: " + reais(valor) + "\nCurso do aluno: " + curso;
        }
    }
}

@Component
class EmissorProduto extends EmissorComprovante {
    @Override CategoriaVantagem categoria() { return CategoriaVantagem.PRODUTO; }

    @Override Documento criarDocumento(DadosComprovante dados, Aluno aluno) {
        return new VoucherProduto(dados.produto(), dados.instrucoes());
    }

    private record VoucherProduto(String produto, String instrucoes) implements Documento {
        @Override public String titulo() { return "Voucher de retirada de produto"; }
        @Override public String detalhes() {
            return "\nProduto: " + produto + "\nComo retirar: " + instrucoes;
        }
    }
}
