package br.com.financas.recorrencia;

import static org.junit.jupiter.api.Assertions.assertEquals;

import br.com.financas.categoria.Categoria;
import br.com.financas.dominio.Frequencia;
import br.com.financas.dominio.TipoMovimentacao;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

class RecorrenciaTest {
    private static final LocalDate HOJE = LocalDate.of(2026, 12, 15);

    private static Recorrencia mensal(String inicio) {
        Categoria categoria = new Categoria(null, "Moradia", TipoMovimentacao.DESPESA, "#257de0");
        return new Recorrencia(null, categoria, "Aluguel", new BigDecimal("900.00"), Frequencia.MENSAL, LocalDate.parse(inicio), null);
    }

    @Test
    void consumirDuasVezesNaoDuplica() {
        Recorrencia r = mensal("2026-11-10");
        assertEquals(2, r.consumirVencimentos(HOJE).size());
        assertEquals(List.of(), r.consumirVencimentos(HOJE));
        assertEquals(List.of(LocalDate.of(2027, 1, 10)), r.consumirVencimentos(LocalDate.of(2027, 1, 20)));
    }

    @Test
    void comecandoHojeJaLanca() {
        assertEquals(List.of(HOJE), mensal("2026-12-15").consumirVencimentos(HOJE));
    }

    @Test
    void comInicioFuturoEsperaAData() {
        Recorrencia r = mensal("2027-01-05");
        assertEquals(List.of(), r.consumirVencimentos(HOJE));
        assertEquals(List.of(LocalDate.of(2027, 1, 5)), r.consumirVencimentos(LocalDate.of(2027, 1, 5)));
    }

    @Test
    void retomarNaoLancaOPeriodoPausado() {
        Recorrencia r = mensal("2026-08-10");
        r.consumirVencimentos(LocalDate.of(2026, 9, 15));
        r.pausar();
        assertEquals(List.of(), r.consumirVencimentos(HOJE));
        r.retomar(HOJE);
        assertEquals(List.of(), r.consumirVencimentos(HOJE));
        assertEquals(List.of(LocalDate.of(2027, 1, 10)), r.consumirVencimentos(LocalDate.of(2027, 1, 10)));
    }

    @Test
    void previsaoIgnoraOQueJaFoiLancado() {
        Recorrencia r = mensal("2026-12-10");
        r.consumirVencimentos(HOJE);
        assertEquals(List.of(), r.previstas(LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31)));
        assertEquals(1, r.previstas(LocalDate.of(2027, 1, 1), LocalDate.of(2027, 1, 31)).size());
    }
}
