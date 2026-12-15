package br.com.financas.movimentacao;

import br.com.financas.categoria.Categoria;
import br.com.financas.categoria.CategoriaService;
import br.com.financas.config.UsuarioLogado;
import br.com.financas.dominio.TipoMovimentacao;
import br.com.financas.erro.RegraNegocioException;
import br.com.financas.movimentacao.MovimentacaoController.ExtratoResponse;
import br.com.financas.movimentacao.MovimentacaoController.MovimentacaoRequest;
import br.com.financas.movimentacao.MovimentacaoController.MovimentacaoResponse;
import br.com.financas.usuario.UsuarioRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import java.math.BigDecimal;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MovimentacaoService {
    private static final Sort MAIS_RECENTES = Sort.by(Sort.Direction.DESC, "data", "id");

    private final MovimentacaoRepository movimentacoes;
    private final CategoriaService categorias;
    private final UsuarioRepository usuarios;
    private final UsuarioLogado logado;
    private final EntityManager em;

    public MovimentacaoService(MovimentacaoRepository movimentacoes, CategoriaService categorias,
                               UsuarioRepository usuarios, UsuarioLogado logado, EntityManager em) {
        this.movimentacoes = movimentacoes;
        this.categorias = categorias;
        this.usuarios = usuarios;
        this.logado = logado;
        this.em = em;
    }

    @Transactional(readOnly = true)
    public ExtratoResponse listar(FiltroMovimentacao filtro, int pagina, int tamanho) {
        if (filtro.inicio() != null && filtro.fim() != null && filtro.fim().isBefore(filtro.inicio())) {
            throw RegraNegocioException.invalido("A data final é anterior à inicial.");
        }
        Specification<Movimentacao> condicoes = filtro.paraUsuario(logado.id());
        Page<Movimentacao> resultado = movimentacoes.findAll(condicoes, PageRequest.of(
                Math.max(pagina, 0), Math.clamp(tamanho, 1, 100), MAIS_RECENTES));
        BigDecimal receitas = somar(condicoes, TipoMovimentacao.RECEITA);
        BigDecimal despesas = somar(condicoes, TipoMovimentacao.DESPESA);
        return new ExtratoResponse(resultado.map(MovimentacaoResponse::de).getContent(),
                resultado.getNumber(), resultado.getTotalPages(), resultado.getTotalElements(),
                receitas, despesas, receitas.subtract(despesas));
    }

    @Transactional
    public MovimentacaoResponse criar(MovimentacaoRequest dados) {
        Categoria categoria = categorias.buscarParaUso(dados.categoriaId(), dados.tipo(), null);
        return MovimentacaoResponse.de(movimentacoes.save(new Movimentacao(usuarios.getReferenceById(logado.id()),
                categoria, null, dados.descricao().strip(), dados.valor(), dados.data())));
    }

    @Transactional
    public MovimentacaoResponse alterar(Long id, MovimentacaoRequest dados) {
        Movimentacao m = buscar(id);
        Categoria categoria = categorias.buscarParaUso(dados.categoriaId(), dados.tipo(), m.getCategoria().getId());
        m.alterar(categoria, dados.descricao().strip(), dados.valor(), dados.data());
        return MovimentacaoResponse.de(m);
    }

    @Transactional
    public void remover(Long id) {
        movimentacoes.delete(buscar(id));
    }

    private Movimentacao buscar(Long id) {
        return movimentacoes.findByIdAndUsuarioId(id, logado.id())
                .orElseThrow(() -> RegraNegocioException.naoEncontrado("Movimentação não encontrada."));
    }

    /** Soma tudo o que o filtro alcança, não só a página exibida. */
    private BigDecimal somar(Specification<Movimentacao> condicoes, TipoMovimentacao tipo) {
        CriteriaBuilder cb = em.getCriteriaBuilder();
        CriteriaQuery<BigDecimal> consulta = cb.createQuery(BigDecimal.class);
        Root<Movimentacao> m = consulta.from(Movimentacao.class);
        consulta.select(cb.sum(m.<BigDecimal>get("valor")))
                .where(cb.and(condicoes.toPredicate(m, consulta, cb), cb.equal(m.get("tipo"), tipo)));
        BigDecimal total = em.createQuery(consulta).getSingleResult();
        return total == null ? BigDecimal.ZERO.setScale(2) : total;
    }
}
