package br.com.financas.dominio;

import static br.com.financas.dominio.TipoMovimentacao.DESPESA;
import static br.com.financas.dominio.TipoMovimentacao.RECEITA;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import org.junit.jupiter.api.Test;

class CalculadoraFinanceiraTest {

    private static Lancamento l(String data, TipoMovimentacao tipo, long categoria, String valor) {
        return new Lancamento(LocalDate.parse(data), tipo, categoria, "Cat " + categoria, "#257de0", new BigDecimal(valor));
    }

    private static BigDecimal d(String v) { return new BigDecimal(v); }

    @Test
    void resumeReceitasDespesasSaldoETaxaDePoupanca() {
        Resumo r = CalculadoraFinanceira.resumir(List.of(
                l("2026-12-05", RECEITA, 1, "3000.00"),
                l("2026-12-06", DESPESA, 2, "1200.10"),
                l("2026-12-07", DESPESA, 3, "299.90")));
        assertEquals(d("3000.00"), r.receitas());
        assertEquals(d("1500.00"), r.despesas());
        assertEquals(d("1500.00"), r.saldo());
        assertEquals(d("50.0"), r.taxaPoupanca());
    }

    @Test
    void somaDeCentavosEhExata() {
        Resumo r = CalculadoraFinanceira.resumir(List.of(
                l("2026-12-01", DESPESA, 1, "0.10"), l("2026-12-01", DESPESA, 1, "0.20")));
        assertEquals(d("0.30"), r.despesas()); // com double daria 0.30000000000000004
    }

    @Test
    void semReceitaNaoHaTaxaDePoupanca() {
        Resumo r = CalculadoraFinanceira.resumir(List.of(l("2026-12-01", DESPESA, 1, "10.00")));
        assertNull(r.taxaPoupanca());
        assertEquals(d("-10.00"), r.saldo());
    }

    @Test
    void mesVazioResultaEmZeros() {
        Resumo r = CalculadoraFinanceira.resumir(List.of());
        assertEquals(d("0.00"), r.saldo());
    }

    @Test
    void variacaoEntrePeriodos() {
        assertEquals(d("25.0"), CalculadoraFinanceira.variacao(d("200"), d("250")));
        assertEquals(d("-50.0"), CalculadoraFinanceira.variacao(d("200"), d("100")));
        assertNull(CalculadoraFinanceira.variacao(d("0.00"), d("100")));
    }

    @Test
    void agrupaDoMaiorParaOMenorIgnorandoOutroTipo() {
        List<TotalCategoria> t = CalculadoraFinanceira.agruparPorCategoria(List.of(
                l("2026-12-01", DESPESA, 1, "25.00"), l("2026-12-02", DESPESA, 2, "50.00"),
                l("2026-12-03", DESPESA, 1, "0.00"), l("2026-12-04", RECEITA, 3, "900.00"),
                l("2026-12-05", DESPESA, 2, "25.00")), DESPESA);
        assertEquals(List.of(2L, 1L), t.stream().map(TotalCategoria::categoriaId).toList());
        assertEquals(d("75.00"), t.getFirst().total());
        assertEquals(d("75.0"), t.getFirst().percentual());
    }

    @Test
    void percentuaisSempreSomamCem() {
        List<TotalCategoria> t = CalculadoraFinanceira.agruparPorCategoria(List.of(
                l("2026-12-01", DESPESA, 1, "10.00"), l("2026-12-01", DESPESA, 2, "10.00"),
                l("2026-12-01", DESPESA, 3, "10.00")), DESPESA);
        BigDecimal soma = t.stream().map(TotalCategoria::percentual).reduce(BigDecimal.ZERO, BigDecimal::add);
        assertEquals(d("100.0"), soma);
    }

    @Test
    void evolucaoIncluiMesesSemMovimentacaoEViraOAno() {
        List<PontoMensal> p = CalculadoraFinanceira.evolucao(List.of(
                l("2026-11-30", RECEITA, 1, "100.00"), l("2027-01-01", DESPESA, 2, "40.00")), YearMonth.of(2027, 1), 3);
        assertEquals(List.of(YearMonth.of(2026, 11), YearMonth.of(2026, 12), YearMonth.of(2027, 1)),
                p.stream().map(PontoMensal::mes).toList());
        assertEquals(d("0.00"), p.get(1).saldo());
        assertEquals(d("-40.00"), p.get(2).saldo());
        assertTrue(p.get(0).saldo().signum() > 0);
    }
}
