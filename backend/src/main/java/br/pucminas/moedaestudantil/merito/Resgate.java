package br.pucminas.moedaestudantil.merito;

import jakarta.persistence.*;
import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "resgate")
public class Resgate {
    private static final Duration VALIDADE = Duration.ofDays(7);

    @Id
    @Column(name = "movimentacao_id")
    private UUID id;

    @MapsId
    @OneToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "movimentacao_id")
    private Movimentacao movimentacao;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 24)
    private EstadoResgate estado;

    @Column(name = "expira_em")
    private Instant expiraEm;

    @Enumerated(EnumType.STRING)
    @Column(name = "categoria_comprovante", nullable = false, length = 16)
    private CategoriaVantagem categoriaComprovante;

    protected Resgate() {}

    Resgate(Movimentacao movimentacao) {
        this.movimentacao = movimentacao;
        estado = EstadoResgate.SOLICITADO;
        categoriaComprovante = movimentacao.getVantagem().getCategoria();
    }

    void registrarEnvio(Instant agora) {
        var proximo = estado.aposEnvio();
        if (proximo != estado) {
            estado = proximo;
            expiraEm = agora.plus(VALIDADE);
        }
    }

    boolean confirmar(Instant agora) {
        var proximo = estado.confirmar(agora, expiraEm);
        if (proximo == estado) return false;
        estado = proximo;
        return true;
    }

    boolean cancelar(Instant agora) {
        var proximo = estado.cancelar(agora, expiraEm);
        if (proximo == estado) return false;
        estado = proximo;
        return true;
    }

    boolean expirar(Instant agora) {
        var proximo = estado.expirar(agora, expiraEm);
        if (proximo == estado) return false;
        estado = proximo;
        return true;
    }

    boolean admiteEmail(Instant agora) {
        return estado != EstadoResgate.CANCELADO && estado != EstadoResgate.EXPIRADO
            && (estado != EstadoResgate.AGUARDANDO_UTILIZACAO || agora.isBefore(expiraEm));
    }

    MeritoDtos.ResgateSituacao situacao() {
        return new MeritoDtos.ResgateSituacao(estado, expiraEm, categoriaComprovante);
    }

    UUID getId() { return id; }
    EstadoResgate getEstado() { return estado; }
    Movimentacao getMovimentacao() { return movimentacao; }
}
