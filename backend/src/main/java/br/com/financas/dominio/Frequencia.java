package br.com.financas.dominio;

import java.time.LocalDate;

public enum Frequencia {
    SEMANAL, MENSAL, ANUAL;

    /**
     * Data da n-ésima ocorrência, sempre contada a partir do início. Somar mês a mês sobre a data
     * anterior faria 31/jan virar 28/fev e ficar preso no dia 28 para sempre.
     */
    public LocalDate ocorrencia(LocalDate inicio, long n) {
        return switch (this) {
            case SEMANAL -> inicio.plusWeeks(n);
            case MENSAL -> inicio.plusMonths(n);
            case ANUAL -> inicio.plusYears(n);
        };
    }
}
