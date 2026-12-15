package br.com.financas.relatorio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.com.financas.dominio.CalculadoraFinanceira;
import br.com.financas.dominio.Lancamento;
import br.com.financas.dominio.TipoMovimentacao;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import org.junit.jupiter.api.Test;

class ExportadoresTest {
    private static final LocalDate DIA = LocalDate.of(2026, 12, 5);

    private static LinhaExtrato despesa(String descricao) {
        return new LinhaExtrato(DIA, TipoMovimentacao.DESPESA, "Lazer", descricao, new BigDecimal("1234.50"));
    }

    private static String csv(String descricao) {
        return new String(ExportadorCsv.exportar(List.of(despesa(descricao))), StandardCharsets.UTF_8);
    }

    @Test
    void csvUsaFormatoBrasileiro() {
        assertEquals("﻿Data;Tipo;Categoria;Descrição;Valor\r\n05/12/2026;Despesa;\"Lazer\";\"Cinema\";-1234,50\r\n", csv("Cinema"));
    }

    @Test
    void csvEscapaAspasENeutralizaFormulas() {
        assertTrue(csv("Livro \"Java\"; usado").contains("\"Livro \"\"Java\"\"; usado\""));
        assertTrue(csv("=1+1").contains("\"'=1+1\""));
    }

    @Test
    void pdfEhGeradoComMovimentacoesESemElas() {
        for (List<LinhaExtrato> extrato : List.of(List.of(despesa("Cinema com pipoca")), List.<LinhaExtrato>of())) {
            List<Lancamento> lancamentos = extrato.stream()
                    .map(l -> new Lancamento(l.data(), l.tipo(), 1L, l.categoria(), "#257de0", l.valor())).toList();
            RelatorioMensal relatorio = new RelatorioMensal(YearMonth.of(2026, 12), CalculadoraFinanceira.resumir(lancamentos),
                    null, null, CalculadoraFinanceira.agruparPorCategoria(lancamentos, TipoMovimentacao.DESPESA),
                    List.of(), List.of(), List.of());
            byte[] pdf = ExportadorPdf.exportar(relatorio, extrato);
            assertEquals("%PDF", new String(pdf, 0, 4, StandardCharsets.US_ASCII));
        }
    }
}
