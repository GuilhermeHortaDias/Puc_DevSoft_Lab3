package br.pucminas.moedaestudantil.merito;

import br.pucminas.moedaestudantil.cadastro.EmpresaParceira;
import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "vantagem")
public class Vantagem {
    @Id private UUID id;
    @ManyToOne(optional = false, fetch = FetchType.LAZY) @JoinColumn(name = "empresa_id") private EmpresaParceira empresa;
    @Column(nullable = false, length = 2000) private String descricao;
    @Column(nullable = false) private long custo;
    @Column(nullable = false, columnDefinition = "bytea") private byte[] foto;
    @Column(name = "tipo_foto", nullable = false, length = 40) private String tipoFoto;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private CategoriaVantagem categoria;
    @Embedded
    private DadosComprovante dadosComprovante;
    @Embedded
    private ParametrosBeneficio parametrosBeneficio;

    protected Vantagem() {}
    public Vantagem(EmpresaParceira empresa, String descricao, long custo, byte[] foto, String tipoFoto,
                    CategoriaVantagem categoria, DadosComprovante dadosComprovante,
                    ParametrosBeneficio parametrosBeneficio) {
        id = UUID.randomUUID(); this.empresa = empresa; this.descricao = descricao; this.custo = custo;
        this.foto = foto; this.tipoFoto = tipoFoto;
        this.categoria = categoria;
        this.dadosComprovante = dadosComprovante;
        this.parametrosBeneficio = parametrosBeneficio;
    }
    public UUID getId() { return id; }
    public EmpresaParceira getEmpresa() { return empresa; }
    public String getDescricao() { return descricao; }
    public long getCusto() { return custo; }
    public byte[] getFoto() { return foto; }
    public String getTipoFoto() { return tipoFoto; }
    public CategoriaVantagem getCategoria() { return categoria; }
    DadosComprovante getDadosComprovante() { return dadosComprovante; }
    ParametrosBeneficio getParametrosBeneficio() { return parametrosBeneficio; }

    long calcularCusto(long saldo) {
        return parametrosBeneficio.calcular(custo, saldo);
    }
}
