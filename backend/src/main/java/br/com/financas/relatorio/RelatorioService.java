package br.com.financas.relatorio;

import static br.com.financas.dominio.TipoMovimentacao.DESPESA;
import static br.com.financas.dominio.TipoMovimentacao.RECEITA;

import br.com.financas.config.UsuarioLogado;
import br.com.financas.dominio.CalculadoraFinanceira;
import br.com.financas.dominio.Lancamento;
import br.com.financas.dominio.Resumo;
import br.com.financas.dominio.TipoMovimentacao;
import br.com.financas.movimentacao.MovimentacaoRepository;
import br.com.financas.orcamento.OrcamentoService;
import br.com.financas.recorrencia.Recorrencia;
import br.com.financas.recorrencia.RecorrenciaRepository;
import br.com.financas.relatorio.RelatorioMensal.Comparativo;
import br.com.financas.relatorio.RelatorioMensal.Previsao;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.YearMonth;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RelatorioService {
    private static final int MESES_EVOLUCAO = 6;

    private final MovimentacaoRepository movimentacoes;
    private final RecorrenciaRepository recorrencias;
    private final OrcamentoService orcamentos;
    private final UsuarioLogado logado;
    private final Clock relogio;

    public RelatorioService(MovimentacaoRepository movimentacoes, RecorrenciaRepository recorrencias,
                            OrcamentoService orcamentos, UsuarioLogado logado, Clock relogio) {
        this.movimentacoes = movimentacoes;
        this.recorrencias = recorrencias;
        this.orcamentos = orcamentos;
        this.logado = logado;
        this.relogio = relogio;
    }

    @Transactional(readOnly = true)
    public RelatorioMensal gerar(YearMonth mes) {
        List<Lancamento> periodo = movimentacoes.lancamentos(logado.id(),
                mes.minusMonths(MESES_EVOLUCAO - 1).atDay(1), mes.atEndOfMonth());
        List<Lancamento> atual = doMes(periodo, mes);
        Resumo resumo = CalculadoraFinanceira.resumir(atual);
        Resumo anterior = CalculadoraFinanceira.resumir(doMes(periodo, mes.minusMonths(1)));

        return new RelatorioMensal(mes, resumo,
                new Comparativo(CalculadoraFinanceira.variacao(anterior.receitas(), resumo.receitas()),
                        CalculadoraFinanceira.variacao(anterior.despesas(), resumo.despesas())),
                prever(mes, resumo),
                CalculadoraFinanceira.agruparPorCategoria(atual, DESPESA),
                CalculadoraFinanceira.agruparPorCategoria(atual, RECEITA),
                CalculadoraFinanceira.evolucao(periodo, mes, MESES_EVOLUCAO),
                orcamentos.avaliar(mes, atual));
    }

    @Transactional(readOnly = true)
    public List<LinhaExtrato> extrato(YearMonth mes) {
        return movimentacoes.doPeriodo(logado.id(), mes.atDay(1), mes.atEndOfMonth()).stream()
                .map(m -> new LinhaExtrato(m.getData(), m.getTipo(), m.getCategoria().getNome(),
                        m.getDescricao(), m.getValor()))
                .toList();
    }

    private Previsao prever(YearMonth mes, Resumo resumo) {
        if (mes.isBefore(YearMonth.now(relogio))) return null;
        List<Recorrencia> todas = recorrencias.doUsuario(logado.id());
        BigDecimal receitas = aVencer(todas, RECEITA, mes);
        BigDecimal despesas = aVencer(todas, DESPESA, mes);
        return new Previsao(receitas, despesas, resumo.saldo().add(receitas).subtract(despesas));
    }

    private static BigDecimal aVencer(List<Recorrencia> recorrencias, TipoMovimentacao tipo, YearMonth mes) {
        return recorrencias.stream()
                .filter(r -> r.getTipo() == tipo)
                .map(r -> r.getValor().multiply(
                        BigDecimal.valueOf(r.previstas(mes.atDay(1), mes.atEndOfMonth()).size())))
                .reduce(BigDecimal.ZERO.setScale(2), BigDecimal::add);
    }

    private static List<Lancamento> doMes(List<Lancamento> lancamentos, YearMonth mes) {
        return lancamentos.stream().filter(l -> YearMonth.from(l.data()).equals(mes)).toList();
    }
}
