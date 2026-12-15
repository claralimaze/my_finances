package br.com.financas.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import br.com.financas.dominio.SituacaoOrcamento.Status;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import org.junit.jupiter.api.Test;

class AvaliadorOrcamentoTest {
    private static final YearMonth DEZEMBRO = YearMonth.of(2026, 12);
    private static final LocalDate HOJE = LocalDate.of(2026, 12, 22); // faltam 10 dias, contando hoje

    private static SituacaoOrcamento avaliar(String limite, String gasto) {
        return AvaliadorOrcamento.avaliar(new BigDecimal(limite), new BigDecimal(gasto), DEZEMBRO, HOJE);
    }

    @Test
    void statusMudaNosLimitesCertos() {
        assertEquals(Status.DENTRO, avaliar("1000.00", "799.99").status());
        assertEquals(Status.ATENCAO, avaliar("1000.00", "800.00").status());
        assertEquals(Status.ATENCAO, avaliar("1000.00", "1000.00").status());
        assertEquals(Status.ESTOURADO, avaliar("1000.00", "1000.01").status());
    }

    @Test
    void divideORestanteEntreOsDiasArredondandoParaBaixo() {
        assertEquals(new BigDecimal("10.00"), avaliar("200.00", "100.00").disponivelPorDia());
        assertEquals(new BigDecimal("9.99"), avaliar("200.00", "100.01").disponivelPorDia());
    }

    @Test
    void orcamentoEstouradoNaoTemNadaDisponivel() {
        SituacaoOrcamento s = avaliar("100.00", "150.00");
        assertEquals(new BigDecimal("-50.00"), s.restante());
        assertEquals(new BigDecimal("0.00"), s.disponivelPorDia());
        assertEquals(new BigDecimal("150.0"), s.percentual());
    }

    @Test
    void mesEncerradoNaoTemValorPorDia() {
        assertNull(AvaliadorOrcamento.avaliar(BigDecimal.TEN, BigDecimal.ONE, DEZEMBRO.minusMonths(1), HOJE).disponivelPorDia());
    }

    @Test
    void ultimoDiaDoMesUsaTodoORestante() {
        assertEquals(new BigDecimal("30.00"), AvaliadorOrcamento.avaliar(new BigDecimal("100.00"),
                new BigDecimal("70.00"), DEZEMBRO, LocalDate.of(2026, 12, 31)).disponivelPorDia());
    }

    @Test
    void recusaLimiteZero() {
        assertThrows(IllegalArgumentException.class, () -> avaliar("0.00", "1.00"));
    }
}
