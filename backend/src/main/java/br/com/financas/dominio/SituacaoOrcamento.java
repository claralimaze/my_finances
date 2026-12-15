package br.com.financas.dominio;

import java.math.BigDecimal;

/**
 * @param restante         negativo quando o limite foi ultrapassado
 * @param disponivelPorDia quanto dá para gastar por dia sem estourar; nulo em meses encerrados
 */
public record SituacaoOrcamento(BigDecimal limite, BigDecimal gasto, BigDecimal restante, BigDecimal percentual,
                                Status status, BigDecimal disponivelPorDia) {
    public enum Status { DENTRO, ATENCAO, ESTOURADO }
}
