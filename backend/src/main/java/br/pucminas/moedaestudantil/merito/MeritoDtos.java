package br.pucminas.moedaestudantil.merito;

import jakarta.validation.constraints.*;
import org.springframework.web.multipart.MultipartFile;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public final class MeritoDtos {
    private MeritoDtos() {}
    public record ProfessorSaida(UUID id, String login, String nome, String cpf, String departamento,
                                  String instituicao, Long instituicaoId) {}
    public record AlunoResumo(UUID id, String nome, String curso) {}
    public record VantagemEntrada(@NotBlank @Size(max = 2000) String descricao,
                                  @NotNull @Positive Long custo, @NotNull MultipartFile foto,
                                  CategoriaVantagem categoria,
                                  @Min(1) @Max(100) Integer percentualBeneficio,
                                  @Positive @Digits(integer = 10, fraction = 2) BigDecimal valorBeneficio,
                                  @Size(max = 200) String produto, @Size(max = 1000) String instrucoes,
                                  PoliticaBeneficio politica, @Positive Long descontoMoedas,
                                  @Positive Long faixaSaldo, @Min(1) @Max(100) Integer percentualPorFaixa) {}
    public record VantagemSaida(UUID id, UUID empresaId, String empresa, String descricao, long custo,
                                String fotoUrl, CategoriaVantagem categoria, Integer percentualBeneficio,
                                BigDecimal valorBeneficio, String produto, PoliticaBeneficio politica,
                                Long descontoMoedas, Long faixaSaldo, Integer percentualPorFaixa) {}
    public record FotoSaida(String tipo, byte[] bytes) {}
    public record EnvioEntrada(@NotNull UUID alunoId, @Positive long quantidade,
                              @NotBlank @Size(max = 2000) String motivo, @NotNull UUID requisicaoId) {}
    public record CotacaoSaida(long custo, boolean saldoSuficiente) {}
    public record ResgateEntrada(@NotNull UUID vantagemId, @NotNull UUID requisicaoId, @Positive Long custoEsperado) {}
    public record ConfirmacaoCupomEntrada(@NotBlank @Size(max = 40) String codigo) {}
    public record ResgateSituacao(EstadoResgate estado, Instant expiraEm, CategoriaVantagem categoriaComprovante) {}
    public record ExtratoSaida(UUID id, String tipo, Instant dataHora, long quantidade, String direcao,
                              String descricao, String contraparte, String motivo, String cupomCodigo,
                              ResgateSituacao resgate) {}
    public record ContaSaida(long saldo, List<ExtratoSaida> extrato) {}
}
