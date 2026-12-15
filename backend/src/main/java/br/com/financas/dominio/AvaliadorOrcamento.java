package br.com.financas.dominio;

import br.com.financas.dominio.SituacaoOrcamento.Status;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;

public final class AvaliadorOrcamento {

    /** A partir desta fração do limite, o orçamento entra em atenção. */
    private static final BigDecimal FRACAO_ALERTA = new BigDecimal("0.80");

    private AvaliadorOrcamento() {}

    public static SituacaoOrcamento avaliar(BigDecimal limite, BigDecimal gasto, YearMonth mes, LocalDate hoje) {
        if (limite.signum() <= 0) throw new IllegalArgumentException("O limite deve ser maior que zero");
        BigDecimal restante = limite.subtract(gasto);
        // O status compara valores exatos, não o percentual arredondado: 100,04% vira "100,0%", mas já estourou.
        Status status = gasto.compareTo(limite) > 0 ? Status.ESTOURADO
                : gasto.compareTo(limite.multiply(FRACAO_ALERTA)) >= 0 ? Status.ATENCAO
                : Status.DENTRO;
        return new SituacaoOrcamento(limite, gasto, restante,
                CalculadoraFinanceira.percentual(gasto, limite), status, porDia(restante, mes, hoje));
    }

    private static BigDecimal porDia(BigDecimal restante, YearMonth mes, LocalDate hoje) {
        YearMonth atual = YearMonth.from(hoje);
        if (mes.isBefore(atual)) return null;
        int dias = mes.equals(atual) ? mes.lengthOfMonth() - hoje.getDayOfMonth() + 1 : mes.lengthOfMonth();
        // Arredonda para baixo: sugerir um centavo a mais por dia estouraria o limite.
        return restante.max(BigDecimal.ZERO).divide(BigDecimal.valueOf(dias), 2, RoundingMode.DOWN);
    }
}
