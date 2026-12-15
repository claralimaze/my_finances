package br.com.financas.dominio;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * Cálculos financeiros puros: não conhecem Spring nem banco, por isso são fáceis de testar.
 * Dinheiro é sempre BigDecimal; double acumula erro de arredondamento.
 */
public final class CalculadoraFinanceira {

    private static final BigDecimal CEM = BigDecimal.valueOf(100);

    private CalculadoraFinanceira() {}

    public static Resumo resumir(Collection<Lancamento> lancamentos) {
        BigDecimal receitas = somar(lancamentos, TipoMovimentacao.RECEITA);
        BigDecimal despesas = somar(lancamentos, TipoMovimentacao.DESPESA);
        BigDecimal saldo = receitas.subtract(despesas);
        return new Resumo(receitas, despesas, saldo, percentual(saldo, receitas));
    }

    /** Variação em % de um período para outro; nula se não há base de comparação. */
    public static BigDecimal variacao(BigDecimal anterior, BigDecimal atual) {
        return percentual(atual.subtract(anterior), anterior);
    }

    /** parte / total em %, com uma casa; nulo quando o total é zero. */
    public static BigDecimal percentual(BigDecimal parte, BigDecimal total) {
        if (total.signum() == 0) return null;
        return parte.multiply(CEM).divide(total, 1, RoundingMode.HALF_UP);
    }

    /** Totais por categoria, do maior para o menor. Os percentuais sempre somam exatamente 100,0. */
    public static List<TotalCategoria> agruparPorCategoria(Collection<Lancamento> lancamentos, TipoMovimentacao tipo) {
        Map<Long, List<Lancamento>> grupos = lancamentos.stream()
                .filter(l -> l.tipo() == tipo)
                .collect(Collectors.groupingBy(Lancamento::categoriaId, LinkedHashMap::new, Collectors.toList()));
        if (grupos.isEmpty()) return List.of();

        record Grupo(Lancamento exemplo, BigDecimal total) {}
        List<Grupo> ordenados = grupos.values().stream()
                .map(g -> new Grupo(g.getFirst(), somar(g, tipo)))
                .sorted(Comparator.comparing(Grupo::total).reversed()
                        .thenComparing(g -> g.exemplo().categoria()))
                .toList();

        List<BigDecimal> percentuais = distribuirPercentuais(ordenados.stream().map(Grupo::total).toList());
        return IntStream.range(0, ordenados.size()).mapToObj(i -> {
            Grupo g = ordenados.get(i);
            return new TotalCategoria(g.exemplo().categoriaId(), g.exemplo().categoria(), g.exemplo().cor(),
                    g.total(), percentuais.get(i));
        }).toList();
    }

    /** Um ponto por mês, inclusive os meses sem movimentação, terminando em {@code ultimo}. */
    public static List<PontoMensal> evolucao(Collection<Lancamento> lancamentos, YearMonth ultimo, int meses) {
        Map<YearMonth, List<Lancamento>> porMes = lancamentos.stream()
                .collect(Collectors.groupingBy(l -> YearMonth.from(l.data())));
        List<PontoMensal> pontos = new ArrayList<>();
        for (int i = meses - 1; i >= 0; i--) {
            YearMonth mes = ultimo.minusMonths(i);
            Resumo r = resumir(porMes.getOrDefault(mes, List.of()));
            pontos.add(new PontoMensal(mes, r.receitas(), r.despesas(), r.saldo()));
        }
        return pontos;
    }

    public static BigDecimal somar(Collection<Lancamento> lancamentos, TipoMovimentacao tipo) {
        return lancamentos.stream()
                .filter(l -> l.tipo() == tipo)
                .map(Lancamento::valor)
                .reduce(BigDecimal.ZERO.setScale(2), BigDecimal::add);
    }

    /**
     * Método dos maiores restos: arredonda tudo para baixo e distribui os décimos que sobraram
     * para quem perdeu mais. Sem isso, três categorias iguais somariam 99,9%.
     */
    private static List<BigDecimal> distribuirPercentuais(List<BigDecimal> totais) {
        BigDecimal soma = totais.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal mil = BigDecimal.valueOf(1000);
        int[] decimos = new int[totais.size()];
        BigDecimal[] restos = new BigDecimal[totais.size()];
        int faltam = 1000;
        for (int i = 0; i < decimos.length; i++) {
            BigDecimal[] qr = totais.get(i).multiply(mil).divideAndRemainder(soma);
            decimos[i] = qr[0].intValueExact();
            restos[i] = qr[1];
            faltam -= decimos[i];
        }
        IntStream.range(0, decimos.length).boxed()
                .sorted(Comparator.comparing((Integer i) -> restos[i]).reversed())
                .limit(faltam)
                .forEach(i -> decimos[i]++);
        return IntStream.of(decimos).mapToObj(d -> BigDecimal.valueOf(d, 1)).toList();
    }
}
