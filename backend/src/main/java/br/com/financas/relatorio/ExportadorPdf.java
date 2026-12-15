package br.com.financas.relatorio;

import br.com.financas.dominio.Resumo;
import br.com.financas.dominio.SituacaoOrcamento;
import br.com.financas.dominio.TipoMovimentacao;
import br.com.financas.dominio.TotalCategoria;
import br.com.financas.orcamento.OrcamentoController.OrcamentoResponse;
import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import org.openpdf.text.Document;
import org.openpdf.text.Element;
import org.openpdf.text.Font;
import org.openpdf.text.FontFactory;
import org.openpdf.text.PageSize;
import org.openpdf.text.Paragraph;
import org.openpdf.text.Phrase;
import org.openpdf.text.pdf.PdfPCell;
import org.openpdf.text.pdf.PdfPTable;
import org.openpdf.text.pdf.PdfWriter;

public final class ExportadorPdf {
    private static final Locale BRASIL = Locale.of("pt", "BR");
    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter MES = DateTimeFormatter.ofPattern("MMMM 'de' yyyy", BRASIL);
    private static final Color LINHA = new Color(0xD5, 0xDB, 0xE1);
    private static final Font TITULO = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18);
    private static final Font SECAO = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12);
    private static final Font NEGRITO = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9);
    private static final Font NORMAL = FontFactory.getFont(FontFactory.HELVETICA, 9);

    private ExportadorPdf() {}

    public static byte[] exportar(RelatorioMensal relatorio, List<LinhaExtrato> extrato) {
        ByteArrayOutputStream saida = new ByteArrayOutputStream();
        Document doc = new Document(PageSize.A4, 48, 48, 48, 48);
        PdfWriter.getInstance(doc, saida);
        String titulo = "Relatório de " + MES.format(relatorio.mes());
        doc.addTitle(titulo);
        doc.open();
        doc.add(new Paragraph(titulo, TITULO));

        Resumo r = relatorio.resumo();
        PdfPTable resumo = tabela(doc, "Resumo", 1, new float[] {3, 2});
        linha(resumo, "Receitas", moeda(r.receitas()));
        linha(resumo, "Despesas", moeda(r.despesas()));
        linha(resumo, "Saldo", moeda(r.saldo()));
        linha(resumo, "Parte da receita que sobrou", r.taxaPoupanca() == null ? "Sem receita" : percentual(r.taxaPoupanca()));
        doc.add(resumo);

        if (!relatorio.despesasPorCategoria().isEmpty()) {
            PdfPTable t = tabela(doc, "Despesas por categoria", 1, new float[] {3, 2, 1}, "Categoria", "Total", "Parte");
            for (TotalCategoria c : relatorio.despesasPorCategoria()) {
                linha(t, c.categoria(), moeda(c.total()), percentual(c.percentual()));
            }
            doc.add(t);
        }
        if (!relatorio.orcamentos().isEmpty()) {
            PdfPTable t = tabela(doc, "Orçamento", 1, new float[] {3, 2, 2, 1.5f}, "Categoria", "Limite", "Gasto", "Usado");
            for (OrcamentoResponse o : relatorio.orcamentos()) {
                SituacaoOrcamento s = o.situacao();
                linha(t, o.categoria() == null ? "Geral do mês" : o.categoria().nome(),
                        moeda(s.limite()), moeda(s.gasto()), percentual(s.percentual()));
            }
            doc.add(t);
        }
        if (extrato.isEmpty()) {
            doc.add(new Paragraph("Nenhuma movimentação neste mês.", NORMAL));
        } else {
            PdfPTable t = tabela(doc, "Movimentações", 3, new float[] {1.4f, 3.6f, 2, 2}, "Data", "Descrição", "Categoria", "Valor");
            for (LinhaExtrato l : extrato) {
                BigDecimal valor = l.tipo() == TipoMovimentacao.DESPESA ? l.valor().negate() : l.valor();
                adicionar(t, NORMAL, 3, DATA.format(l.data()), l.descricao(), l.categoria(), moeda(valor));
            }
            doc.add(t);
        }
        doc.close();
        return saida.toByteArray();
    }

    private static PdfPTable tabela(Document doc, String titulo, int primeiraNumerica, float[] larguras, String... cabecalho) {
        Paragraph p = new Paragraph(titulo, SECAO);
        p.setSpacingBefore(16);
        p.setSpacingAfter(6);
        doc.add(p);
        PdfPTable tabela = new PdfPTable(larguras);
        tabela.setWidthPercentage(100);
        if (cabecalho.length > 0) {
            adicionar(tabela, NEGRITO, primeiraNumerica, cabecalho);
            tabela.setHeaderRows(1); // repete o cabeçalho quando a tabela muda de página
        }
        return tabela;
    }

    /** Tudo depois da primeira coluna é valor. */
    private static void linha(PdfPTable tabela, String... celulas) { adicionar(tabela, NORMAL, 1, celulas); }

    /** Alinha à direita as colunas a partir de {@code primeiraNumerica}. */
    private static void adicionar(PdfPTable tabela, Font fonte, int primeiraNumerica, String... celulas) {
        for (int i = 0; i < celulas.length; i++) {
            PdfPCell celula = new PdfPCell(new Phrase(celulas[i], fonte));
            celula.setBorder(PdfPCell.BOTTOM);
            celula.setBorderColor(LINHA);
            celula.setPadding(5);
            if (i >= primeiraNumerica) celula.setHorizontalAlignment(Element.ALIGN_RIGHT);
            tabela.addCell(celula);
        }
    }

    private static String moeda(BigDecimal valor) {
        return NumberFormat.getCurrencyInstance(BRASIL).format(valor);
    }

    private static String percentual(BigDecimal valor) {
        return valor.toPlainString().replace('.', ',') + "%";
    }
}
