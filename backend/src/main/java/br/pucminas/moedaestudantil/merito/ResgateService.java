package br.pucminas.moedaestudantil.merito;

import br.pucminas.moedaestudantil.cadastro.ContaRepository;
import org.springframework.data.domain.Limit;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
@Transactional
public class ResgateService {
    private final ResgateRepository resgates;
    private final MovimentacaoRepository movimentos;
    private final ContaRepository contas;
    private final UsuarioAtual atual;

    public ResgateService(ResgateRepository resgates, MovimentacaoRepository movimentos,
                          ContaRepository contas, UsuarioAtual atual) {
        this.resgates = resgates;
        this.movimentos = movimentos;
        this.contas = contas;
        this.atual = atual;
    }

    public MeritoDtos.ResgateSituacao confirmar(String login, String codigo) {
        var empresa = atual.exigir(login, "EMPRESA");
        var movimento = movimentos.findByCupomCodigo(codigo.strip().toLowerCase(Locale.ROOT))
            .filter(m -> m.getVantagem().getEmpresa().getId().equals(empresa.getId()))
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cupom indisponível para esta empresa."));
        var resgate = bloquear(movimento.getId());
        if (resgate.getEstado() == EstadoResgate.CONFIRMADO) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Este cupom já foi utilizado.");
        }
        if (!resgate.confirmar(Instant.now())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "O cupom precisa estar ativo e dentro da validade.");
        }
        return resgate.situacao();
    }

    public MeritoDtos.ResgateSituacao cancelar(String login, UUID id) {
        var aluno = atual.exigir(login, "ALUNO");
        var resgate = bloquear(id);
        if (!resgate.getMovimentacao().getOrigem().getTitular().getId().equals(aluno.getId())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Resgate não encontrado.");
        }
        if (resgate.getEstado() == EstadoResgate.CANCELADO) return resgate.situacao();
        if (!resgate.cancelar(Instant.now())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "O resgate não está disponível para cancelamento.");
        }
        devolver(resgate.getMovimentacao());
        return resgate.situacao();
    }

    @Transactional(readOnly = true)
    public List<UUID> vencidos() {
        return resgates.idsPorValidade(EstadoResgate.AGUARDANDO_UTILIZACAO, Instant.now(), Limit.of(100));
    }

    public void expirar(UUID id) {
        var resgate = bloquear(id);
        if (resgate.expirar(Instant.now())) devolver(resgate.getMovimentacao());
    }

    private Resgate bloquear(UUID id) {
        return resgates.bloquear(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Resgate com controle de situação não encontrado."));
    }

    private void devolver(Movimentacao original) {
        var aluno = original.getOrigem().getTitular();
        var conta = contas.bloquearTitulares(List.of(aluno.getId())).stream().findFirst()
            .orElseThrow(() -> new IllegalStateException("Conta do resgate não encontrada."));
        try {
            conta.creditar(original.getQuantidade());
        } catch (ArithmeticException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "O saldo excederia o limite de moedas.");
        }
        movimentos.save(Movimentacao.devolucao(original, conta));
    }
}
