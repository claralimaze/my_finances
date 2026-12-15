package br.com.financas.relatorio;

import br.com.financas.dominio.TipoMovimentacao;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.format.DateTimeFormatter;
import java.util.List;

/** CSV no formato que o Excel em português abre direto: ponto e vírgula, vírgula decimal e UTF-8 com BOM. */
public final class ExportadorCsv {
    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private ExportadorCsv() {}

    public static byte[] exportar(List<LinhaExtrato> linhas) {
        StringBuilder csv = new StringBuilder("﻿Data;Tipo;Categoria;Descrição;Valor\r\n");
        for (LinhaExtrato l : linhas) {
            boolean despesa = l.tipo() == TipoMovimentacao.DESPESA;
            BigDecimal valor = despesa ? l.valor().negate() : l.valor();
            csv.append(DATA.format(l.data())).append(';')
                    .append(despesa ? "Despesa" : "Receita").append(';')
                    .append(texto(l.categoria())).append(';')
                    .append(texto(l.descricao())).append(';')
                    .append(valor.toPlainString().replace('.', ',')).append("\r\n");
        }
        return csv.toString().getBytes(StandardCharsets.UTF_8);
    }

    private static String texto(String valor) {
        // Planilhas executam células que começam com estes caracteres como fórmula ("CSV injection").
        String seguro = !valor.isEmpty() && "=+-@\t\r".indexOf(valor.charAt(0)) >= 0 ? "'" + valor : valor;
        return '"' + seguro.replace("\"", "\"\"") + '"';
    }
}
