package br.com.financas.orcamento;

import br.com.financas.categoria.Categoria;
import br.com.financas.categoria.CategoriaService;
import br.com.financas.config.UsuarioLogado;
import br.com.financas.dominio.AvaliadorOrcamento;
import br.com.financas.dominio.CalculadoraFinanceira;
import br.com.financas.dominio.Lancamento;
import br.com.financas.dominio.TipoMovimentacao;
import br.com.financas.erro.RegraNegocioException;
import br.com.financas.movimentacao.MovimentacaoRepository;
import br.com.financas.orcamento.OrcamentoController.OrcamentoRequest;
import br.com.financas.orcamento.OrcamentoController.OrcamentoResponse;
import br.com.financas.usuario.UsuarioRepository;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrcamentoService {
    private final OrcamentoRepository orcamentos;
    private final MovimentacaoRepository movimentacoes;
    private final CategoriaService categorias;
    private final UsuarioRepository usuarios;
    private final UsuarioLogado logado;
    private final Clock relogio;

    public OrcamentoService(OrcamentoRepository orcamentos, MovimentacaoRepository movimentacoes,
                            CategoriaService categorias, UsuarioRepository usuarios,
                            UsuarioLogado logado, Clock relogio) {
        this.orcamentos = orcamentos;
        this.movimentacoes = movimentacoes;
        this.categorias = categorias;
        this.usuarios = usuarios;
        this.logado = logado;
        this.relogio = relogio;
    }

    @Transactional(readOnly = true)
    public List<OrcamentoResponse> listar(YearMonth mes) {
        return avaliar(mes, movimentacoes.lancamentos(logado.id(), mes.atDay(1), mes.atEndOfMonth()));
    }

    /** Orçamento geral primeiro; depois as categorias, da mais comprometida para a menos. */
    @Transactional(readOnly = true)
    public List<OrcamentoResponse> avaliar(YearMonth mes, List<Lancamento> lancamentosDoMes) {
        LocalDate hoje = LocalDate.now(relogio);
        return orcamentos.doMes(logado.id(), mes.atDay(1)).stream()
                .map(o -> {
                    List<Lancamento> alcance = o.getCategoria() == null ? lancamentosDoMes
                            : lancamentosDoMes.stream()
                                    .filter(l -> l.categoriaId().equals(o.getCategoriaId())).toList();
                    BigDecimal gasto = CalculadoraFinanceira.somar(alcance, TipoMovimentacao.DESPESA);
                    return OrcamentoResponse.de(o, AvaliadorOrcamento.avaliar(o.getLimite(), gasto, mes, hoje));
                })
                .sorted(Comparator.comparing((OrcamentoResponse o) -> o.categoria() != null)
                        .thenComparing(o -> o.situacao().percentual(), Comparator.reverseOrder()))
                .toList();
    }

    /** Cria ou atualiza o limite: só existe um orçamento por categoria em cada mês. */
    @Transactional
    public void definir(OrcamentoRequest dados) {
        Orcamento existente = orcamentos.doMes(logado.id(), dados.mes().atDay(1)).stream()
                .filter(o -> Objects.equals(o.getCategoriaId(), dados.categoriaId()))
                .findFirst().orElse(null);
        if (existente != null) {
            existente.setLimite(dados.limite());
            return;
        }
        Categoria categoria = dados.categoriaId() == null ? null
                : categorias.buscarParaUso(dados.categoriaId(), TipoMovimentacao.DESPESA, null);
        orcamentos.save(new Orcamento(usuarios.getReferenceById(logado.id()), categoria, dados.mes(), dados.limite()));
    }

    /** Copia os limites do mês anterior sem mexer nos que já foram definidos. Devolve quantos copiou. */
    @Transactional
    public int copiarDoMesAnterior(YearMonth mes) {
        Set<Long> jaDefinidos = orcamentos.doMes(logado.id(), mes.atDay(1)).stream()
                .map(Orcamento::getCategoriaId).collect(Collectors.toSet());
        List<Orcamento> copias = orcamentos.doMes(logado.id(), mes.minusMonths(1).atDay(1)).stream()
                .filter(o -> !jaDefinidos.contains(o.getCategoriaId()))
                .filter(o -> o.getCategoria() == null || !o.getCategoria().isArquivada())
                .map(o -> new Orcamento(usuarios.getReferenceById(logado.id()), o.getCategoria(), mes, o.getLimite()))
                .toList();
        orcamentos.saveAll(copias);
        return copias.size();
    }

    @Transactional
    public void remover(Long id) {
        orcamentos.delete(orcamentos.findByIdAndUsuarioId(id, logado.id())
                .orElseThrow(() -> RegraNegocioException.naoEncontrado("Orçamento não encontrado.")));
    }
}
