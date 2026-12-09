package br.pucminas.moedaestudantil.merito;

import br.pucminas.moedaestudantil.cadastro.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.server.ResponseStatusException;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import static br.pucminas.moedaestudantil.merito.MeritoDtos.*;

@Service
@Validated
@Transactional(readOnly = true)
public class MoedasService {
    private final UsuarioAtual atual;
    private final ContaRepository contas;
    private final MovimentacaoRepository movimentos;
    private final ProfessorRepository professores;
    private final AlunoRepository alunos;
    private final VantagemRepository vantagens;
    private final NotificacaoRepository notificacoes;
    private final ResgateRepository resgates;
    private final Map<CategoriaVantagem, EmissorComprovante> emissores;
    public MoedasService(UsuarioAtual atual, ContaRepository contas, MovimentacaoRepository movimentos,
                         ProfessorRepository professores, AlunoRepository alunos, VantagemRepository vantagens,
                         NotificacaoRepository notificacoes, ResgateRepository resgates,
                         List<EmissorComprovante> emissores) {
        this.atual = atual; this.contas = contas; this.movimentos = movimentos; this.professores = professores;
        this.alunos = alunos; this.vantagens = vantagens; this.notificacoes = notificacoes; this.resgates = resgates;
        this.emissores = emissores.stream()
            .collect(Collectors.toUnmodifiableMap(EmissorComprovante::categoria, Function.identity()));
    }
    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public ContaSaida consultar(String login) {
        var usuario = atual.exigir(login, "ALUNO", "PROFESSOR");
        var conta = contas.findByTitularId(usuario.getId()).orElseThrow();
        var extrato = movimentos.extrato(usuario.getId());
        var ids = extrato.stream().filter(m -> "RESGATE".equals(m.getTipo())).map(Movimentacao::getId).toList();
        Map<UUID, ResgateSituacao> situacoes = new HashMap<>();
        resgates.findAllById(ids).forEach(r -> situacoes.put(r.getId(), r.situacao()));
        return new ContaSaida(conta.getSaldo(), extrato.stream()
            .map(m -> saida(m, usuario.getId(), situacoes.get(m.getId()))).toList());
    }
    @Transactional
    public ExtratoSaida enviar(String login, @NotNull @Valid EnvioEntrada entrada) {
        var usuario = atual.exigir(login, "PROFESSOR");
        var anterior = movimentos.findBySolicitanteIdAndRequisicaoId(usuario.getId(), entrada.requisicaoId());
        if (anterior.isPresent()) return repetirEnvio(anterior.get(), entrada, usuario.getId());
        var professor = professores.findById(usuario.getId()).orElseThrow();
        var aluno = alunos.findById(entrada.alunoId())
                .filter(a -> a.getUsuario().isAtivo())
                .orElseThrow(() -> erro(HttpStatus.BAD_REQUEST, "Selecione um aluno ativo."));
        if (!professor.getInstituicao().getId().equals(aluno.getInstituicao().getId())) {
            throw erro(HttpStatus.BAD_REQUEST, "Selecione um aluno ativo da sua instituição. Recarregue a lista se o vínculo foi alterado.");
        }
        var bloqueadas = contas.bloquearTitulares(List.of(usuario.getId(), aluno.getId()));
        var origem = conta(bloqueadas, usuario.getId());
        var destino = conta(bloqueadas, aluno.getId());
        anterior = movimentos.findBySolicitanteIdAndRequisicaoId(usuario.getId(), entrada.requisicaoId());
        if (anterior.isPresent()) return repetirEnvio(anterior.get(), entrada, usuario.getId());
        if (entrada.quantidade() <= 0 || entrada.quantidade() > origem.getSaldo()) {
            throw erro(HttpStatus.BAD_REQUEST, "Saldo insuficiente ou quantidade inválida.");
        }
        creditar(destino, entrada.quantidade());
        origem.debitar(entrada.quantidade());
        var movimento = movimentos.save(Movimentacao.reconhecimento(origem, destino, entrada.quantidade(),
                entrada.motivo().strip(), entrada.requisicaoId()));
        notificacoes.save(new NotificacaoEmail(movimento, aluno.getEmail(), "Você recebeu moedas estudantis", "Olá, " + aluno.getNome()
                + ".\n\nVocê recebeu " + entrada.quantidade() + " moedas de " + professor.getNome()
                + ".\nMotivo: " + entrada.motivo().strip() + "\n\nConsulte seu saldo e extrato no sistema."));
        movimentos.flush();
        return saida(movimento, usuario.getId(), null);
    }
    public CotacaoSaida cotar(String login, UUID vantagemId) {
        var aluno = atual.exigir(login, "ALUNO");
        var vantagem = vantagemDisponivel(vantagemId);
        var conta = contas.findByTitularId(aluno.getId()).orElseThrow();
        long custo = vantagem.calcularCusto(conta.getSaldo());
        return new CotacaoSaida(custo, conta.getSaldo() >= custo);
    }

    @Transactional
    public ExtratoSaida resgatar(String login, @NotNull @Valid ResgateEntrada entrada) {
        var usuario = atual.exigir(login, "ALUNO");
        var anterior = movimentos.findBySolicitanteIdAndRequisicaoId(usuario.getId(), entrada.requisicaoId());
        if (anterior.isPresent()) return repetirResgate(anterior.get(), entrada, usuario.getId());
        var origem = conta(contas.bloquearTitulares(List.of(usuario.getId())), usuario.getId());
        anterior = movimentos.findBySolicitanteIdAndRequisicaoId(usuario.getId(), entrada.requisicaoId());
        if (anterior.isPresent()) return repetirResgate(anterior.get(), entrada, usuario.getId());
        var vantagem = vantagemDisponivel(entrada.vantagemId());
        long custo = vantagem.calcularCusto(origem.getSaldo());
        if (entrada.custoEsperado() == null && vantagem.getParametrosBeneficio().politica() != PoliticaBeneficio.CUSTO_FIXO) {
            throw erro(HttpStatus.CONFLICT, "Consulte o custo da vantagem antes de confirmar o resgate.");
        }
        if (entrada.custoEsperado() != null && entrada.custoEsperado() != custo) {
            throw erro(HttpStatus.CONFLICT, "O custo mudou. Confira o novo valor e confirme novamente.");
        }
        if (custo > origem.getSaldo()) throw erro(HttpStatus.BAD_REQUEST, "Saldo insuficiente para resgatar esta vantagem.");
        origem.debitar(custo);
        var movimento = movimentos.save(Movimentacao.resgate(origem, vantagem, custo, entrada.requisicaoId()));
        var resgate = resgates.save(new Resgate(movimento));
        var aluno = alunos.findById(usuario.getId()).orElseThrow();
        String corpo = emissores.get(vantagem.getCategoria()).emitir(movimento, aluno);
        notificacoes.save(new NotificacaoEmail(movimento, aluno.getEmail(), "Seu cupom de vantagem estudantil", corpo, true));
        notificacoes.save(new NotificacaoEmail(movimento, vantagem.getEmpresa().getEmail(), "Cupom resgatado na sua empresa", corpo));
        movimentos.flush();
        return saida(movimento, usuario.getId(), resgate.situacao());
    }
    private ExtratoSaida repetirEnvio(Movimentacao m, EnvioEntrada entrada, UUID usuario) {
        if (!"RECONHECIMENTO".equals(m.getTipo()) || m.getQuantidade() != entrada.quantidade()
                || !m.getDestino().getTitular().getId().equals(entrada.alunoId())
                || !Objects.equals(m.getMotivo(), entrada.motivo().strip())) throw conflito();
        return saida(m, usuario, null);
    }
    private ExtratoSaida repetirResgate(Movimentacao m, ResgateEntrada entrada, UUID usuario) {
        if (!"RESGATE".equals(m.getTipo()) || !m.getVantagem().getId().equals(entrada.vantagemId())
                || (entrada.custoEsperado() != null && entrada.custoEsperado() != m.getQuantidade())) throw conflito();
        return saida(m, usuario, resgates.findById(m.getId()).map(Resgate::situacao).orElse(null));
    }

    private Vantagem vantagemDisponivel(UUID id) {
        return vantagens.findById(id)
            .filter(vantagem -> vantagem.getEmpresa().getUsuario().isAtivo())
            .orElseThrow(() -> erro(HttpStatus.BAD_REQUEST, "Vantagem indisponível."));
    }
    private Conta conta(List<Conta> lista, UUID titular) {
        return lista.stream().filter(c -> c.getTitular().getId().equals(titular)).findFirst()
                .orElseThrow(() -> erro(HttpStatus.CONFLICT, "Conta de moedas não encontrada."));
    }
    private void creditar(Conta conta, long quantidade) {
        try { conta.creditar(quantidade); }
        catch (ArithmeticException e) { throw erro(HttpStatus.CONFLICT, "O saldo de destino excederia o limite suportado."); }
    }
    private ExtratoSaida saida(Movimentacao m, UUID usuario, ResgateSituacao resgate) {
        boolean entrada = m.getDestino() != null && m.getDestino().getTitular().getId().equals(usuario);
        String descricao;
        String contraparte = null;
        switch (m.getTipo()) {
            case "CREDITO_SEMESTRAL" -> descricao = "Crédito do " + m.getSemestre() + "º semestre de " + m.getAno();
            case "RECONHECIMENTO" -> {
                descricao = entrada ? "Reconhecimento recebido" : "Reconhecimento enviado";
                contraparte = entrada ? professores.findById(m.getOrigem().getTitular().getId()).orElseThrow().getNome()
                        : alunos.findById(m.getDestino().getTitular().getId()).orElseThrow().getNome();
            }
            case "RESGATE" -> { descricao = m.getDescricaoVantagem(); contraparte = m.getVantagem().getEmpresa().getNome(); }
            case "DEVOLUCAO_RESGATE" -> {
                descricao = "Devolução de resgate: " + m.getDescricaoVantagem();
                contraparte = m.getVantagem().getEmpresa().getNome();
            }
            default -> throw new IllegalStateException("Tipo de movimentação desconhecido.");
        }
        return new ExtratoSaida(m.getId(), m.getTipo(), m.getDataHora(), m.getQuantidade(), entrada ? "ENTRADA" : "SAIDA",
                descricao, contraparte, m.getMotivo(), m.getCupomCodigo(), resgate);
    }
    private ResponseStatusException conflito() { return erro(HttpStatus.CONFLICT, "Identificação já utilizada para outra operação. Atualize os dados antes de tentar novamente."); }
    private ResponseStatusException erro(HttpStatus status, String mensagem) { return new ResponseStatusException(status, mensagem); }
}
