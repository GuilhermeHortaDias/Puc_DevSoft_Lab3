package br.pucminas.moedaestudantil.merito;

import br.pucminas.moedaestudantil.cadastro.EmpresaRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.server.ResponseStatusException;
import javax.imageio.ImageIO;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.List;
import java.util.UUID;
import static br.pucminas.moedaestudantil.merito.MeritoDtos.*;

@Service
@Validated
@Transactional(readOnly = true)
public class CatalogoService {
    private final UsuarioAtual atual;
    private final EmpresaRepository empresas;
    private final VantagemRepository vantagens;
    public CatalogoService(UsuarioAtual atual, EmpresaRepository empresas, VantagemRepository vantagens) {
        this.atual = atual; this.empresas = empresas; this.vantagens = vantagens;
    }
    public List<VantagemSaida> listar(String login) {
        var usuario = atual.exigir(login, "ALUNO", "EMPRESA");
        var lista = "EMPRESA".equals(usuario.getPerfil()) ? vantagens.findByEmpresaIdOrderByDescricao(usuario.getId())
                : vantagens.findByEmpresaUsuarioAtivoTrueOrderByDescricao();
        return lista.stream().map(this::saida).toList();
    }
    @Transactional
    public VantagemSaida cadastrar(String login, @NotNull @Valid VantagemEntrada entrada) {
        var usuario = atual.exigir(login, "EMPRESA");
        var categoria = entrada.categoria() != null ? entrada.categoria() : CategoriaVantagem.GERAL;
        var dados = dadosComprovante(categoria, entrada);
        var politica = entrada.politica() == null ? PoliticaBeneficio.CUSTO_FIXO : entrada.politica();
        var parametros = new ParametrosBeneficio(politica, entrada.descontoMoedas(),
            entrada.faixaSaldo(), entrada.percentualPorFaixa());
        if (!politica.aceita(entrada.custo(), parametros)) {
            throw erro(HttpStatus.BAD_REQUEST, "Confira os parâmetros da política. O desconto fixo deve ser menor que o custo base.");
        }
        var arquivo = entrada.foto();
        if (arquivo.isEmpty() || arquivo.getSize() > 2 * 1024 * 1024) {
            throw erro(HttpStatus.BAD_REQUEST, "Adicione uma foto PNG ou JPEG de até 2 MB.");
        }
        try {
            byte[] foto = arquivo.getBytes();
            String tipo;
            try (var imagem = ImageIO.createImageInputStream(new ByteArrayInputStream(foto))) {
                var leitores = ImageIO.getImageReaders(imagem);
                if (!leitores.hasNext()) throw erro(HttpStatus.BAD_REQUEST, "Foto inválida. Use PNG ou JPEG.");
                var leitor = leitores.next();
                try {
                    leitor.setInput(imagem);
                    tipo = switch (leitor.getFormatName().toLowerCase(java.util.Locale.ROOT)) {
                        case "png" -> "image/png";
                        case "jpeg", "jpg" -> "image/jpeg";
                        default -> throw erro(HttpStatus.BAD_REQUEST, "Formato de foto não aceito. Use PNG ou JPEG.");
                    };
                    long pixels = (long) leitor.getWidth(0) * leitor.getHeight(0);
                    if (pixels <= 0 || pixels > 8_000_000) throw erro(HttpStatus.BAD_REQUEST, "Use uma imagem com até 8 megapixels.");
                    leitor.read(0);
                } finally { leitor.dispose(); }
            }
            var empresa = empresas.findById(usuario.getId()).orElseThrow();
            return saida(vantagens.saveAndFlush(new Vantagem(empresa, entrada.descricao().strip(),
                entrada.custo(), foto, tipo, categoria, dados, parametros)));
        } catch (IOException exception) {
            throw erro(HttpStatus.BAD_REQUEST, "Não foi possível ler a foto. Use PNG ou JPEG válido.");
        }
    }
    public FotoSaida foto(String login, UUID id) {
        var usuario = atual.exigir(login, "ALUNO", "EMPRESA");
        var vantagem = vantagens.findById(id).orElseThrow(() -> erro(HttpStatus.NOT_FOUND, "Vantagem não encontrada."));
        if ("EMPRESA".equals(usuario.getPerfil()) && !vantagem.getEmpresa().getId().equals(usuario.getId())) {
            throw erro(HttpStatus.FORBIDDEN, "Você pode acessar somente suas próprias ofertas.");
        }
        if (!vantagem.getEmpresa().getUsuario().isAtivo()) throw erro(HttpStatus.NOT_FOUND, "Vantagem indisponível.");
        return new FotoSaida(vantagem.getTipoFoto(), vantagem.getFoto());
    }
    private VantagemSaida saida(Vantagem vantagem) {
        var dados = vantagem.getDadosComprovante();
        var parametros = vantagem.getParametrosBeneficio();
        return new VantagemSaida(vantagem.getId(), vantagem.getEmpresa().getId(), vantagem.getEmpresa().getNome(),
                vantagem.getDescricao(), vantagem.getCusto(), "/api/vantagens/" + vantagem.getId() + "/foto",
                vantagem.getCategoria(), dados == null ? null : dados.percentual(),
                dados == null ? null : dados.valor(), dados == null ? null : dados.produto(),
                parametros.politica(), parametros.descontoMoedas(), parametros.faixaSaldo(),
                parametros.percentualPorFaixa());
    }

    private DadosComprovante dadosComprovante(CategoriaVantagem categoria, VantagemEntrada entrada) {
        var percentual = entrada.percentualBeneficio();
        var valor = entrada.valorBeneficio();
        return switch (categoria) {
            case GERAL -> null;
            case RESTAURANTE -> {
                if ((percentual == null) == (valor == null) || !StringUtils.hasText(entrada.instrucoes())) {
                    throw erro(HttpStatus.BAD_REQUEST, "Informe um desconto em percentual ou em reais e as instruções de uso.");
                }
                yield new DadosComprovante(percentual, valor, null, entrada.instrucoes().strip());
            }
            case MENSALIDADE -> {
                if (valor == null) throw erro(HttpStatus.BAD_REQUEST, "Informe o valor do desconto na mensalidade.");
                yield new DadosComprovante(null, valor, null, null);
            }
            case PRODUTO -> {
                if (!StringUtils.hasText(entrada.produto()) || !StringUtils.hasText(entrada.instrucoes())) {
                    throw erro(HttpStatus.BAD_REQUEST, "Informe o produto e as instruções de retirada.");
                }
                yield new DadosComprovante(null, null, entrada.produto().strip(), entrada.instrucoes().strip());
            }
        };
    }
    private ResponseStatusException erro(HttpStatus status, String mensagem) { return new ResponseStatusException(status, mensagem); }
}
